package com.example.ui

import android.app.PendingIntent
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceBackupPayload
import com.example.data.AttendanceCalculations
import com.example.data.AttendanceLocalStore
import com.example.data.AttendanceRecord
import com.example.data.AttendanceRepository
import com.example.data.AttendanceSummary
import com.example.data.CompanyProfile
import com.example.data.ConflictChoice
import com.example.data.DayAttendance
import com.example.data.DriveAuthOutcome
import com.example.data.GoogleDriveBackupService
import com.example.data.PendingRestore
import com.example.data.Worker
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AttendanceUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val profile: CompanyProfile = CompanyProfile(),
    val profileExistsInCloud: Boolean = false,
    val workers: List<Worker> = emptyList(),
    val records: List<AttendanceRecord> = emptyList(),
    val selectedWorkerId: String = "",
    val selectedMonth: String = AttendanceCalculations.currentMonthKey(),
    val activeCellRef: String = "A1",
    val formulaBarText: String = "Attendance Sheet",
    val lastSavedLabel: String = "✓ Auto-saved",
    val prunedCount: Int = 0,
    val showReportScreen: Boolean = false,
    val showSettingsScreen: Boolean = false,
    val showInOutScreen: Boolean = false,
    val inOutSelectedDay: Int? = null,
    val showDashboardScreen: Boolean = true,
    val returnToDashboard: Boolean = true,
    val isSynced: Boolean = false,
    val isGuestMode: Boolean = false,
    // Google Drive Auto Backup state
    val driveAuthorized: Boolean = false,
    val driveBackupInProgress: Boolean = false,
    val driveStatusText: String = "Google Drive Auto Backup is off — tap to enable.",
    val pendingDriveConsent: PendingIntent? = null,
    val pendingDriveAction: PendingDriveAction = PendingDriveAction.NONE,
    // Conflict dialog for backup/Drive restore
    val pendingRestore: PendingRestore? = null
) {
    val activeWorker: Worker?
        get() = workers.firstOrNull { it.id == selectedWorkerId } ?: workers.firstOrNull()

    val activeWorkerIndex: Int
        get() {
            val idx = workers.indexOfFirst { it.id == activeWorker?.id }
            return if (idx >= 0) idx else 0
        }

    val activeRecord: AttendanceRecord?
        get() {
            val w = activeWorker ?: return null
            val key = AttendanceCalculations.recordId(w.id, selectedMonth)
            return records.firstOrNull { it.id == key }
        }

    val activeSummary: AttendanceSummary
        get() = AttendanceCalculations.calculateSummary(activeRecord)
}

enum class PendingDriveAction {
    NONE, ENABLE_AND_BACKUP, BACKUP_NOW, RESTORE
}

class AttendanceViewModel(
    private val repository: AttendanceRepository?,
    private val localStore: AttendanceLocalStore?,
    private val driveService: GoogleDriveBackupService,
    private val currentUserId: String,
    private val userEmail: String,
    private val isGuestMode: Boolean = false
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AttendanceUiState(
            isGuestMode = isGuestMode,
            driveStatusText = if (isGuestMode) {
                "Local Mode — sign in with Google to enable Drive Auto Backup."
            } else {
                "Google Drive Auto Backup is off — tap to enable."
            }
        )
    )
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    private var cachedDriveToken: String? = null
    private var profileSaveJob: Job? = null
    private var recordSaveJob: Job? = null
    private var driveAutoBackupJob: Job? = null
    private var localProfileDirty = false
    private val timeFmt = SimpleDateFormat("hh:mm a", Locale("en", "IN"))

    init {
        if (isGuestMode) {
            loadLocalGuestData()
        } else {
            bootstrapAndObserve()
        }
    }

    private fun loadLocalGuestData() {
        val store = localStore ?: return
        viewModelScope.launch {
            val snap = store.loadSnapshot()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isGuestMode = true,
                    isSynced = false,
                    profile = snap.profile,
                    workers = snap.workers,
                    records = snap.records,
                    selectedWorkerId = snap.profile.selectedWorkerId,
                    selectedMonth = snap.profile.selectedMonth,
                    lastSavedLabel = "✓ Saved on phone (Local Mode)"
                )
            }
        }
    }

    private fun saveGuestSnapshotAsync() {
        val store = localStore ?: return
        val state = _uiState.value
        viewModelScope.launch {
            store.saveSnapshot(state.profile, state.workers, state.records)
                .onSuccess {
                    val now = timeFmt.format(Date())
                    _uiState.update { it.copy(lastSavedLabel = "✓ Saved on phone ($now)") }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Failed to save local data: ${e.localizedMessage}") }
                }
        }
    }

    private fun bootstrapAndObserve() {
        val repo = repository ?: return
        viewModelScope.launch {
            val initResult = repo.ensureInitialData(currentUserId)
            initResult.onFailure { e ->
                _uiState.update { it.copy(errorMessage = "Cloud initialization error: ${e.localizedMessage}") }
            }

            // Observe company profile
            launch {
                repo.observeCompanyProfile(currentUserId)
                    .catch { error -> handleStreamError("Profile", error) }
                    .collect { cloudProfile ->
                        _uiState.update { state ->
                            if (cloudProfile == null) {
                                state.copy(isLoading = false, profileExistsInCloud = false)
                            } else {
                                val effectiveProfile = if (localProfileDirty) state.profile else cloudProfile
                                val driveLabel = when {
                                    state.driveBackupInProgress -> "Backing up to Google Drive…"
                                    cloudProfile.driveAutoBackup && !cloudProfile.driveLastBackupAt.isNullOrBlank() ->
                                        "✓ Drive Auto Backup active (${cloudProfile.driveLastBackupAt})"
                                    cloudProfile.driveAutoBackup && state.driveAuthorized ->
                                        "✓ Drive Auto Backup active — saves automatically on changes"
                                    cloudProfile.driveAutoBackup ->
                                        "Drive Auto Backup enabled — tap to verify permission"
                                    !cloudProfile.driveLastBackupAt.isNullOrBlank() ->
                                        "Last Drive Backup: ${cloudProfile.driveLastBackupAt}"
                                    else ->
                                        "Gmail connected — Cloud sync active; Drive Auto Backup is optional."
                                }
                                state.copy(
                                    isLoading = false,
                                    isSynced = true,
                                    profileExistsInCloud = true,
                                    profile = effectiveProfile.copy(
                                        createdAt = cloudProfile.createdAt,
                                        driveLastBackupAt = cloudProfile.driveLastBackupAt ?: effectiveProfile.driveLastBackupAt,
                                        driveFileId = cloudProfile.driveFileId ?: effectiveProfile.driveFileId
                                    ),
                                    selectedWorkerId = state.selectedWorkerId.ifBlank { cloudProfile.selectedWorkerId },
                                    selectedMonth = if (state.isLoading) cloudProfile.selectedMonth else state.selectedMonth,
                                    driveStatusText = driveLabel
                                )
                            }
                        }
                    }
            }

            // Observe workers
            launch {
                repo.observeWorkers(currentUserId)
                    .catch { error -> handleStreamError("Workers", error) }
                    .collect { cloudWorkers ->
                        _uiState.update { state ->
                            val resolvedWorkerId = when {
                                cloudWorkers.any { it.id == state.selectedWorkerId } -> state.selectedWorkerId
                                cloudWorkers.any { it.id == state.profile.selectedWorkerId } -> state.profile.selectedWorkerId
                                else -> cloudWorkers.firstOrNull()?.id.orEmpty()
                            }
                            state.copy(
                                workers = cloudWorkers,
                                selectedWorkerId = resolvedWorkerId,
                                isSynced = true
                            )
                        }
                    }
            }

            // Observe records + prune >3 months automatically
            launch {
                repo.observeRecords(currentUserId)
                    .catch { error -> handleStreamError("Records", error) }
                    .collect { cloudRecords ->
                        _uiState.update { state ->
                            state.copy(
                                records = cloudRecords,
                                isSynced = true,
                                isLoading = false
                            )
                        }
                        val expired = cloudRecords.filter {
                            it.month != _uiState.value.selectedMonth &&
                                !AttendanceCalculations.isWithinRetentionWindow(it.month)
                        }
                        if (expired.isNotEmpty()) {
                            repo.pruneExpiredRecords(cloudRecords, _uiState.value.selectedMonth)
                                .onSuccess { count ->
                                    if (count > 0) {
                                        _uiState.update { it.copy(prunedCount = it.prunedCount + count) }
                                    }
                                }
                        }
                    }
            }
        }
    }

    private fun handleStreamError(source: String, error: Throwable) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: error
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = "$source sync error: ${root.message ?: "Check internet connection"}"
            )
        }
    }

    private fun markAutoSaved() {
        val now = timeFmt.format(Date())
        _uiState.update { it.copy(lastSavedLabel = "✓ Auto-saved ($now)") }
    }

    fun updateActiveCell(cellRef: String, value: String) {
        _uiState.update {
            it.copy(activeCellRef = cellRef, formulaBarText = value.ifBlank { "Attendance Sheet" })
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun openReportScreen() {
        _uiState.update {
            it.copy(
                returnToDashboard = it.showDashboardScreen || (it.returnToDashboard && (it.showSettingsScreen || it.showReportScreen || it.showInOutScreen)),
                showReportScreen = true,
                showSettingsScreen = false,
                showInOutScreen = false,
                showDashboardScreen = false
            )
        }
    }

    fun closeReportScreen() {
        _uiState.update {
            it.copy(
                showReportScreen = false,
                showDashboardScreen = it.returnToDashboard
            )
        }
    }

    fun openSettingsScreen() {
        _uiState.update {
            it.copy(
                returnToDashboard = it.showDashboardScreen || (it.returnToDashboard && (it.showSettingsScreen || it.showReportScreen || it.showInOutScreen)),
                showSettingsScreen = true,
                showReportScreen = false,
                showInOutScreen = false,
                showDashboardScreen = false
            )
        }
    }

    fun closeSettingsScreen() {
        _uiState.update {
            it.copy(
                showSettingsScreen = false,
                showDashboardScreen = it.returnToDashboard
            )
        }
    }

    fun openInOutScreen(initialDay: Int? = null) {
        _uiState.update {
            it.copy(
                returnToDashboard = it.showDashboardScreen || (it.returnToDashboard && (it.showSettingsScreen || it.showReportScreen || it.showInOutScreen)),
                showInOutScreen = true,
                inOutSelectedDay = initialDay?.coerceIn(1, AttendanceCalculations.daysInMonth(it.selectedMonth)) ?: it.inOutSelectedDay,
                showReportScreen = false,
                showSettingsScreen = false,
                showDashboardScreen = false
            )
        }
    }

    fun selectInOutDay(day: Int, targetMonth: String? = null) {
        val nextMonth = targetMonth?.takeIf { AttendanceCalculations.isValidMonthKey(it) }
        if (nextMonth != null && nextMonth != _uiState.value.selectedMonth) {
            selectMonth(nextMonth)
        }
        val activeMonth = nextMonth ?: _uiState.value.selectedMonth
        val maxDay = AttendanceCalculations.daysInMonth(activeMonth)
        _uiState.update {
            it.copy(inOutSelectedDay = day.coerceIn(1, maxDay))
        }
    }

    fun closeInOutScreen() {
        _uiState.update {
            it.copy(
                showInOutScreen = false,
                showDashboardScreen = it.returnToDashboard
            )
        }
    }

    fun openDashboardScreen() {
        _uiState.update {
            it.copy(
                showDashboardScreen = true,
                showReportScreen = false,
                showSettingsScreen = false,
                showInOutScreen = false,
                returnToDashboard = true
            )
        }
    }

    fun closeDashboardScreen() {
        _uiState.update {
            it.copy(
                showDashboardScreen = false,
                showInOutScreen = false,
                returnToDashboard = false
            )
        }
    }

    fun showInfoMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun triggerCloudSyncNow() {
        if (isGuestMode || repository == null) {
            _uiState.update { it.copy(statusMessage = "Please sign in with Google / Gmail first to use Cloud Sync.") }
            return
        }
        val state = _uiState.value
        persistProfile(state.profile, immediate = true)
        state.activeRecord?.let { optimisticUpdateAndSaveRecord(it, immediate = true) }
        _uiState.update { it.copy(statusMessage = "✓ Cloud sync completed") }
    }

    // ==================== COMPANY PROFILE UPDATES ====================

    fun updateCompanyDetails(
        companyName: String,
        companyAddr: String,
        authSign: String,
        workerSignLabel: String,
        authSignLabel: String
    ) {
        val updated = _uiState.value.profile.copy(
            userId = currentUserId,
            companyName = companyName.trim().take(120),
            companyAddr = companyAddr.trim().take(240),
            authSign = authSign.trim().take(100),
            workerSignLabel = workerSignLabel.trim().ifBlank { "Worker Signature" }.take(60),
            authSignLabel = authSignLabel.trim().ifBlank { "Authorized Signature" }.take(60)
        )
        persistProfile(updated)
    }

    fun toggleSectionHidden() {
        val updated = _uiState.value.profile.copy(
            userId = currentUserId,
            sectionHidden = !_uiState.value.profile.sectionHidden
        )
        persistProfile(updated)
    }

    fun toggleCalcHidden() {
        val updated = _uiState.value.profile.copy(
            userId = currentUserId,
            calcHidden = !_uiState.value.profile.calcHidden
        )
        persistProfile(updated)
    }

    private fun persistProfile(updated: CompanyProfile, immediate: Boolean = false) {
        localProfileDirty = true
        _uiState.update { it.copy(profile = updated) }
        profileSaveJob?.cancel()
        profileSaveJob = viewModelScope.launch {
            if (!immediate) delay(300L)
            if (isGuestMode || repository == null) {
                localProfileDirty = false
                saveGuestSnapshotAsync()
                return@launch
            }
            val exists = _uiState.value.profileExistsInCloud
            val result = repository.saveCompanyProfile(updated, existsInCloud = exists)
            localProfileDirty = false
            result.onSuccess {
                markAutoSaved()
                scheduleDriveAutoBackupIfEnabled()
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = "Could not save company details: ${e.localizedMessage}") }
            }
        }
    }

    // ==================== WORKER MANAGEMENT ====================

    fun stepWorker(delta: Int) {
        val list = _uiState.value.workers
        if (list.size <= 1) return
        val cur = _uiState.value.activeWorkerIndex
        val next = (cur + delta + list.size) % list.size
        selectWorker(list[next].id)
    }

    fun selectWorker(workerId: String) {
        _uiState.update { it.copy(selectedWorkerId = workerId) }
        val updated = _uiState.value.profile.copy(userId = currentUserId, selectedWorkerId = workerId)
        persistProfile(updated)
    }

    fun selectMonth(monthKey: String) {
        if (!AttendanceCalculations.isValidMonthKey(monthKey)) return
        _uiState.update { it.copy(selectedMonth = monthKey) }
        val updated = _uiState.value.profile.copy(userId = currentUserId, selectedMonth = monthKey)
        persistProfile(updated)
    }

    fun shiftMonth(delta: Int) {
        selectMonth(AttendanceCalculations.shiftMonth(_uiState.value.selectedMonth, delta))
    }

    fun addWorker(name: String, card: String, address: String) {
        val nextOrder = (_uiState.value.workers.maxOfOrNull { it.sortOrder } ?: -1L) + 1L
        val newWorker = Worker(
            id = "w_${System.currentTimeMillis()}",
            userId = currentUserId,
            name = name.trim(),
            card = card.trim(),
            address = address.trim(),
            sortOrder = nextOrder
        )
        if (isGuestMode || repository == null) {
            _uiState.update { state ->
                val updatedProfile = state.profile.copy(selectedWorkerId = newWorker.id)
                state.copy(
                    workers = state.workers + newWorker,
                    selectedWorkerId = newWorker.id,
                    profile = updatedProfile,
                    statusMessage = "✓ New worker added"
                )
            }
            saveGuestSnapshotAsync()
            return
        }
        viewModelScope.launch {
            repository.saveWorker(newWorker, isNew = true)
                .onSuccess { savedId ->
                    selectWorker(savedId)
                    _uiState.update { it.copy(statusMessage = "✓ New worker added") }
                    scheduleDriveAutoBackupIfEnabled()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Could not add worker: ${e.localizedMessage}") }
                }
        }
    }

    fun editWorker(worker: Worker, name: String, card: String, address: String) {
        val updated = worker.copy(
            name = name.trim(),
            card = card.trim(),
            address = address.trim()
        )
        if (isGuestMode || repository == null) {
            _uiState.update { state ->
                state.copy(
                    workers = state.workers.map { if (it.id == updated.id) updated else it },
                    statusMessage = "✓ Worker details updated"
                )
            }
            saveGuestSnapshotAsync()
            return
        }
        viewModelScope.launch {
            repository.saveWorker(updated, isNew = false)
                .onSuccess {
                    markAutoSaved()
                    _uiState.update { it.copy(statusMessage = "✓ Worker details updated") }
                    scheduleDriveAutoBackupIfEnabled()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Worker update failed: ${e.localizedMessage}") }
                }
        }
    }

    fun deleteCurrentWorker() {
        val state = _uiState.value
        val current = state.activeWorker ?: return
        if (state.workers.size <= 1) {
            _uiState.update {
                it.copy(errorMessage = "At least one worker is required. Use Edit to update details.")
            }
            return
        }
        if (isGuestMode || repository == null) {
            val remaining = state.workers.filter { it.id != current.id }
            val nextId = remaining.first().id
            _uiState.update {
                it.copy(
                    workers = remaining,
                    records = it.records.filter { r -> r.workerId != current.id },
                    selectedWorkerId = nextId,
                    profile = it.profile.copy(selectedWorkerId = nextId),
                    statusMessage = "✓ Worker removed"
                )
            }
            saveGuestSnapshotAsync()
            return
        }
        viewModelScope.launch {
            repository.deleteWorker(current.id)
                .onSuccess {
                    val remaining = _uiState.value.workers.filter { it.id != current.id }
                    remaining.firstOrNull()?.let { selectWorker(it.id) }
                    _uiState.update { it.copy(statusMessage = "✓ Worker removed") }
                    scheduleDriveAutoBackupIfEnabled()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Error deleting worker: ${e.localizedMessage}") }
                }
        }
    }

    // ==================== ATTENDANCE RECORD UPDATES ====================

    private fun currentOrEmptyRecord(): AttendanceRecord? {
        val state = _uiState.value
        val worker = state.activeWorker ?: return null
        val recId = AttendanceCalculations.recordId(worker.id, state.selectedMonth)
        return state.records.firstOrNull { it.id == recId } ?: AttendanceRecord(
            id = recId,
            userId = currentUserId,
            workerId = worker.id,
            month = state.selectedMonth
        )
    }

    fun updateDayEntry(dayNumber: Int, entry: DayAttendance, cellRef: String, displayVal: String) {
        val base = currentOrEmptyRecord() ?: return
        val newDays = base.days.toMutableMap()
        if (entry.isEmpty()) {
            newDays.remove(dayNumber.toString())
        } else {
            newDays[dayNumber.toString()] = entry.toFieldMap()
        }
        val updated = base.copy(days = newDays)
        _uiState.update {
            it.copy(
                activeCellRef = cellRef,
                formulaBarText = displayVal.ifBlank { "Attendance Sheet" }
            )
        }
        optimisticUpdateAndSaveRecord(updated)
    }

    fun updateRate(rateText: String) {
        val base = currentOrEmptyRecord() ?: return
        val parsed = rateText.toDoubleOrNull()?.coerceIn(0.0, 1_000_000.0) ?: 0.0
        optimisticUpdateAndSaveRecord(base.copy(rate = parsed))
    }

    fun updateOtRate(otRateText: String) {
        val base = currentOrEmptyRecord() ?: return
        val hasCustom = otRateText.isNotBlank()
        val parsed = otRateText.toDoubleOrNull()?.coerceIn(0.0, 1_000_000.0) ?: 0.0
        optimisticUpdateAndSaveRecord(base.copy(otRate = parsed, useCustomOtRate = hasCustom))
    }

    fun updateWorkerSign(signText: String) {
        val base = currentOrEmptyRecord() ?: return
        optimisticUpdateAndSaveRecord(base.copy(workerSign = signText.take(100)))
    }

    fun resetCurrentMonth() {
        val base = currentOrEmptyRecord() ?: return
        val cleared = base.copy(days = emptyMap(), workerSign = "")
        optimisticUpdateAndSaveRecord(cleared, immediate = true)
        _uiState.update { it.copy(statusMessage = "✓ This month's data has been cleared") }
    }

    fun toggleSalaryPaid(workerId: String, monthKey: String = _uiState.value.selectedMonth) {
        val state = _uiState.value
        val recId = AttendanceCalculations.recordId(workerId, monthKey)
        val base = state.records.firstOrNull { it.id == recId } ?: AttendanceRecord(
            id = recId,
            userId = currentUserId,
            workerId = workerId,
            month = monthKey
        )
        val nextPaid = !base.salaryPaid
        val paidDate = if (nextPaid) {
            SimpleDateFormat("dd MMM yyyy", Locale("en", "IN")).format(Date())
        } else {
            ""
        }
        val updated = base.copy(salaryPaid = nextPaid, salaryPaidDate = paidDate)
        _uiState.update { current ->
            val exists = current.records.any { it.id == updated.id }
            val newList = if (exists) {
                current.records.map { if (it.id == updated.id) updated else it }
            } else {
                current.records + updated
            }
            current.copy(
                records = newList,
                statusMessage = if (nextPaid) "✓ Salary marked as Paid ($paidDate)" else "Salary marked as Unpaid"
            )
        }
        viewModelScope.launch {
            if (isGuestMode || repository == null) {
                saveGuestSnapshotAsync()
                return@launch
            }
            repository.saveRecord(updated)
                .onSuccess {
                    markAutoSaved()
                    scheduleDriveAutoBackupIfEnabled()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Could not update payment status: ${e.localizedMessage}") }
                }
        }
    }

    fun updateDayInOutTime(
        workerId: String,
        monthKey: String,
        dayNumber: Int,
        inTime: String,
        outTime: String,
        toastMessage: String? = null
    ) {
        if (!AttendanceCalculations.isValidMonthKey(monthKey) || dayNumber !in 1..31) return
        val state = _uiState.value
        val recId = AttendanceCalculations.recordId(workerId, monthKey)
        val base = state.records.firstOrNull { it.id == recId } ?: AttendanceRecord(
            id = recId,
            userId = currentUserId,
            workerId = workerId,
            month = monthKey
        )
        val existingEntry = DayAttendance.fromMap(base.days[dayNumber.toString()])
        val nextEntry = existingEntry.copy(
            inTime = inTime.trim().take(8),
            outTime = outTime.trim().take(8)
        )
        val newDays = base.days.toMutableMap()
        if (nextEntry.isEmpty()) {
            newDays.remove(dayNumber.toString())
        } else {
            newDays[dayNumber.toString()] = nextEntry.toFieldMap()
        }
        val updated = base.copy(days = newDays)
        _uiState.update { current ->
            val exists = current.records.any { it.id == updated.id }
            val newList = if (exists) {
                current.records.map { if (it.id == updated.id) updated else it }
            } else {
                current.records + updated
            }
            current.copy(
                records = newList,
                statusMessage = toastMessage ?: current.statusMessage
            )
        }
        viewModelScope.launch {
            if (isGuestMode || repository == null) {
                saveGuestSnapshotAsync()
                return@launch
            }
            repository.saveRecord(updated)
                .onSuccess {
                    markAutoSaved()
                    scheduleDriveAutoBackupIfEnabled()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Could not save In/Out time: ${e.localizedMessage}") }
                }
        }
    }

    private fun optimisticUpdateAndSaveRecord(updated: AttendanceRecord, immediate: Boolean = false) {
        _uiState.update { state ->
            val exists = state.records.any { it.id == updated.id }
            val newList = if (exists) {
                state.records.map { if (it.id == updated.id) updated else it }
            } else {
                state.records + updated
            }
            state.copy(records = newList)
        }
        recordSaveJob?.cancel()
        recordSaveJob = viewModelScope.launch {
            if (!immediate) delay(450L)
            if (isGuestMode || repository == null) {
                saveGuestSnapshotAsync()
                return@launch
            }
            repository.saveRecord(updated)
                .onSuccess {
                    markAutoSaved()
                    scheduleDriveAutoBackupIfEnabled()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Could not save attendance: ${e.localizedMessage}") }
                }
        }
    }

    // ==================== GOOGLE DRIVE AUTO BACKUP & RESTORE ====================

    fun onDriveAutoBackupToggleOrButton() {
        val currentlyEnabled = _uiState.value.profile.driveAutoBackup
        if (currentlyEnabled && _uiState.value.driveAuthorized) {
            // Perform manual backup now
            triggerDriveAction(PendingDriveAction.BACKUP_NOW)
        } else {
            triggerDriveAction(PendingDriveAction.ENABLE_AND_BACKUP)
        }
    }

    fun disableDriveAutoBackup() {
        val updated = _uiState.value.profile.copy(userId = currentUserId, driveAutoBackup = false)
        persistProfile(updated, immediate = true)
        _uiState.update {
            it.copy(
                driveStatusText = "Google Drive Auto Backup disabled. (Firebase Sync active)",
                statusMessage = "Drive Auto Backup disabled"
            )
        }
    }

    fun triggerDriveAction(action: PendingDriveAction) {
        if (isGuestMode) {
            _uiState.update {
                it.copy(statusMessage = "Please sign in with Google / Gmail first to use Google Drive Backup.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    driveBackupInProgress = true,
                    pendingDriveAction = action,
                    driveStatusText = "Connecting to Google Drive…"
                )
            }
            when (val outcome = driveService.requestDriveAccess(userEmail)) {
                is DriveAuthOutcome.Authorized -> {
                    cachedDriveToken = outcome.accessToken
                    _uiState.update { it.copy(driveAuthorized = true) }
                    executeDriveAction(outcome.accessToken, action)
                }
                is DriveAuthOutcome.ResolutionRequired -> {
                    _uiState.update {
                        it.copy(
                            driveBackupInProgress = false,
                            pendingDriveConsent = outcome.pendingIntent,
                            driveStatusText = "Waiting for Google Drive permission…"
                        )
                    }
                }
                is DriveAuthOutcome.Failed -> {
                    _uiState.update {
                        it.copy(
                            driveBackupInProgress = false,
                            pendingDriveAction = PendingDriveAction.NONE,
                            driveStatusText = outcome.message,
                            errorMessage = outcome.message
                        )
                    }
                }
            }
        }
    }

    fun onDriveConsentResult(intent: Intent?, resultOk: Boolean) {
        val pendingAction = _uiState.value.pendingDriveAction
        _uiState.update { it.copy(pendingDriveConsent = null) }
        if (!resultOk) {
            _uiState.update {
                it.copy(
                    pendingDriveAction = PendingDriveAction.NONE,
                    driveStatusText = "Google Drive permission was cancelled.",
                    errorMessage = "Permission is required for Google Drive backup."
                )
            }
            return
        }
        val token = driveService.extractTokenFromResolution(intent)
        if (token.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    pendingDriveAction = PendingDriveAction.NONE,
                    driveStatusText = "Could not obtain Drive access token.",
                    errorMessage = "Could not get Drive permission. Please try again."
                )
            }
            return
        }
        cachedDriveToken = token
        _uiState.update { it.copy(driveAuthorized = true) }
        viewModelScope.launch {
            executeDriveAction(token, pendingAction)
        }
    }

    private suspend fun executeDriveAction(token: String, action: PendingDriveAction) {
        when (action) {
            PendingDriveAction.ENABLE_AND_BACKUP, PendingDriveAction.BACKUP_NOW -> {
                val enableAuto = action == PendingDriveAction.ENABLE_AND_BACKUP ||
                    _uiState.value.profile.driveAutoBackup
                performDriveUpload(token, enableAutoFlag = enableAuto)
            }
            PendingDriveAction.RESTORE -> {
                performDriveRestore(token)
            }
            PendingDriveAction.NONE -> {
                _uiState.update { it.copy(driveBackupInProgress = false) }
            }
        }
    }

    private suspend fun performDriveUpload(token: String, enableAutoFlag: Boolean) {
        val state = _uiState.value
        val payload = AttendanceCalculations.buildBackupPayload(
            profile = state.profile,
            workers = state.workers,
            records = state.records
        )
        _uiState.update {
            it.copy(
                driveBackupInProgress = true,
                driveStatusText = "Uploading backup to Google Drive…"
            )
        }
        val result = driveService.uploadBackup(
            accessToken = token,
            knownFileId = state.profile.driveFileId,
            payload = payload
        )
        result.onSuccess { res ->
            val stamp = SimpleDateFormat("dd MMM, hh:mm a", Locale("en", "IN")).format(Date())
            val updatedProfile = _uiState.value.profile.copy(
                userId = currentUserId,
                driveAutoBackup = enableAutoFlag,
                driveLastBackupAt = stamp,
                driveFileId = res.fileId.ifBlank { state.profile.driveFileId }
            )
            persistProfile(updatedProfile, immediate = true)
            _uiState.update {
                it.copy(
                    driveBackupInProgress = false,
                    pendingDriveAction = PendingDriveAction.NONE,
                    driveStatusText = "✓ Drive Auto Backup secured ($stamp)",
                    statusMessage = "✓ Backup saved to Google Drive ($stamp)"
                )
            }
        }.onFailure { e ->
            _uiState.update {
                it.copy(
                    driveBackupInProgress = false,
                    pendingDriveAction = PendingDriveAction.NONE,
                    driveStatusText = "Drive Backup error: ${e.localizedMessage}",
                    errorMessage = "Drive Backup failed: ${e.localizedMessage}"
                )
            }
        }
    }

    private suspend fun performDriveRestore(token: String) {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                driveBackupInProgress = true,
                driveStatusText = "Searching for backup on Google Drive…"
            )
        }
        val result = driveService.downloadBackup(token, state.profile.driveFileId)
        result.onSuccess { payload ->
            _uiState.update {
                it.copy(
                    driveBackupInProgress = false,
                    pendingDriveAction = PendingDriveAction.NONE,
                    driveStatusText = "✓ Drive backup loaded — review changes"
                )
            }
            stageBackupRestore("Google Drive", payload)
        }.onFailure { e ->
            _uiState.update {
                it.copy(
                    driveBackupInProgress = false,
                    pendingDriveAction = PendingDriveAction.NONE,
                    driveStatusText = "Drive Restore error: ${e.localizedMessage}",
                    errorMessage = e.localizedMessage ?: "Could not restore from Drive."
                )
            }
        }
    }

    private fun scheduleDriveAutoBackupIfEnabled() {
        val profile = _uiState.value.profile
        val token = cachedDriveToken
        if (!profile.driveAutoBackup || token.isNullOrBlank()) return
        driveAutoBackupJob?.cancel()
        driveAutoBackupJob = viewModelScope.launch {
            delay(4000L)
            performDriveUpload(token, enableAutoFlag = true)
        }
    }

    // ==================== LOCAL JSON BACKUP & RESTORE ====================

    fun exportBackupJson(): String {
        val state = _uiState.value
        val payload = AttendanceCalculations.buildBackupPayload(
            profile = state.profile,
            workers = state.workers,
            records = state.records
        )
        return driveService.serializeBackup(payload)
    }

    fun suggestedBackupFileName(): String {
        val slug = _uiState.value.profile.companyName
            .ifBlank { "Attendance" }
            .trim()
            .replace(Regex("\\s+"), "_")
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "${slug}_3M_Backup_${dateStr}.json"
    }

    fun importBackupJson(jsonText: String) {
        val parsed = driveService.deserializeBackup(jsonText)
        parsed.onSuccess { payload ->
            stageBackupRestore("Local Backup File", payload)
        }.onFailure { e ->
            _uiState.update {
                it.copy(errorMessage = "Invalid backup file: ${e.localizedMessage}")
            }
        }
    }

    private fun stageBackupRestore(sourceLabel: String, payload: AttendanceBackupPayload) {
        val state = _uiState.value
        val conflicts = AttendanceCalculations.detectConflicts(
            currentProfile = state.profile,
            currentWorkers = state.workers,
            currentRecords = state.records,
            incoming = payload
        )
        if (conflicts.isEmpty()) {
            viewModelScope.launch {
                applyBackupNow(payload, emptyMap(), sourceLabel)
            }
        } else {
            _uiState.update {
                it.copy(pendingRestore = PendingRestore(sourceLabel, payload, conflicts))
            }
        }
    }

    fun updateConflictChoice(key: String, choice: ConflictChoice) {
        _uiState.update { state ->
            val pending = state.pendingRestore ?: return@update state
            val updatedConflicts = pending.conflicts.map {
                if (it.key == key) it.copy(choice = choice) else it
            }
            state.copy(pendingRestore = pending.copy(conflicts = updatedConflicts))
        }
    }

    fun applyPendingRestore() {
        val pending = _uiState.value.pendingRestore ?: return
        val choices = pending.conflicts.associate { it.key to it.choice }
        _uiState.update { it.copy(pendingRestore = null) }
        viewModelScope.launch {
            applyBackupNow(pending.payload, choices, pending.sourceLabel)
        }
    }

    fun dismissPendingRestore() {
        _uiState.update { it.copy(pendingRestore = null) }
    }

    private suspend fun applyBackupNow(
        payload: AttendanceBackupPayload,
        choices: Map<String, ConflictChoice>,
        sourceLabel: String
    ) {
        val state = _uiState.value
        if (isGuestMode || repository == null) {
            val useIncomingCompany = choices["company_name"] != ConflictChoice.KEEP_CURRENT
            val updatedProfile = state.profile.copy(
                userId = currentUserId,
                companyName = if (useIncomingCompany) payload.company.name.take(120) else state.profile.companyName,
                companyAddr = payload.company.addr.ifBlank { state.profile.companyAddr }.take(240),
                authSign = payload.company.authSign.ifBlank { state.profile.authSign }.take(100),
                workerSignLabel = payload.company.workerSignLabel.ifBlank { "Worker Signature" }.take(60),
                authSignLabel = payload.company.authSignLabel.ifBlank { "Authorized Signature" }.take(60),
                selectedMonth = if (AttendanceCalculations.isValidMonthKey(payload.selectedMonth)) payload.selectedMonth else state.profile.selectedMonth,
                sectionHidden = payload.sectionHidden,
                calcHidden = payload.calcHidden
            )
            val currentWorkersById = state.workers.associateBy { it.id }.toMutableMap()
            payload.workers.forEachIndexed { idx, iw ->
                val safeId = AttendanceCalculations.sanitizeId(iw.id.ifBlank { "w_${idx + 1}" }, "w")
                if (choices["worker_${iw.id}"] == ConflictChoice.KEEP_CURRENT && currentWorkersById.containsKey(safeId)) {
                    return@forEachIndexed
                }
                val existing = currentWorkersById[safeId]
                currentWorkersById[safeId] = Worker(
                    id = safeId,
                    userId = currentUserId,
                    name = iw.name.take(120),
                    card = iw.card.take(60),
                    address = iw.address.take(240),
                    sortOrder = existing?.sortOrder ?: idx.toLong()
                )
            }
            val currentRecordsById = state.records.associateBy { it.id }.toMutableMap()
            payload.records.forEach { (key, ir) ->
                if (choices["record_$key"] == ConflictChoice.KEEP_CURRENT) return@forEach
                val splitIdx = key.lastIndexOf('_')
                if (splitIdx <= 0 || splitIdx >= key.lastIndex) return@forEach
                val workerId = AttendanceCalculations.sanitizeId(key.substring(0, splitIdx), "w")
                val month = key.substring(splitIdx + 1)
                if (!AttendanceCalculations.isValidMonthKey(month)) return@forEach
                val dayMap = mutableMapOf<String, Map<String, String>>()
                ir.rows.forEachIndexed { idx, row ->
                    val entry = DayAttendance(
                        status = row.st,
                        allTime = row.at,
                        upad = row.upad,
                        sign = row.sign,
                        inTime = row.inTime,
                        outTime = row.outTime
                    )
                    if (!entry.isEmpty() && idx in 0..30) {
                        dayMap[(idx + 1).toString()] = entry.toFieldMap()
                    }
                }
                val docId = AttendanceCalculations.recordId(workerId, month)
                currentRecordsById[docId] = AttendanceRecord(
                    id = docId,
                    userId = currentUserId,
                    workerId = workerId,
                    month = month,
                    rate = ir.rate.toDoubleOrNull() ?: 0.0,
                    otRate = ir.otRate.toDoubleOrNull() ?: 0.0,
                    useCustomOtRate = ir.otRate.isNotBlank(),
                    workerSign = ir.workerSign.take(100),
                    salaryPaid = ir.salaryPaid,
                    salaryPaidDate = ir.salaryPaidDate.take(32),
                    days = dayMap
                )
            }
            val nextWorkers = currentWorkersById.values.sortedBy { it.sortOrder }.ifEmpty { state.workers }
            val nextSelectedWorker = payload.selectedWorkerId
                .takeIf { id -> nextWorkers.any { it.id == id } }
                ?: nextWorkers.firstOrNull()?.id.orEmpty()
            _uiState.update {
                it.copy(
                    profile = updatedProfile.copy(selectedWorkerId = nextSelectedWorker),
                    workers = nextWorkers,
                    records = currentRecordsById.values.toList(),
                    selectedWorkerId = nextSelectedWorker,
                    selectedMonth = updatedProfile.selectedMonth,
                    statusMessage = "✓ Data restored successfully from $sourceLabel!"
                )
            }
            saveGuestSnapshotAsync()
            return
        }
        repository.applyBackupPayload(
            payload = payload,
            choices = choices,
            currentProfile = state.profile,
            currentWorkers = state.workers,
            currentRecords = state.records
        ).onSuccess {
            _uiState.update { it.copy(statusMessage = "✓ Data restored successfully from $sourceLabel!") }
        }.onFailure { e ->
            _uiState.update { it.copy(errorMessage = "Error restoring data: ${e.localizedMessage}") }
        }
    }

    fun getDisplayEmail(): String = userEmail

    override fun onCleared() {
        cachedDriveToken = null
        profileSaveJob?.cancel()
        recordSaveJob?.cancel()
        driveAutoBackupJob?.cancel()
        super.onCleared()
    }
}
