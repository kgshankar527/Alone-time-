package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AttendanceRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In is required.")

    private fun profileDoc(uid: String) =
        db.collection("users").document(uid).collection("profile").document("company")

    private fun workersCol(uid: String) =
        db.collection("users").document(uid).collection("workers")

    private fun recordsCol(uid: String) =
        db.collection("users").document(uid).collection("records")

    fun observeCompanyProfile(userId: String): Flow<CompanyProfile?> = flow {
        val path = "users/$userId/profile/company"
        emitAll(
            profileDoc(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            CompanyProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeWorkers(userId: String): Flow<List<Worker>> = flow {
        val path = "users/$userId/workers"
        emitAll(
            workersCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Worker::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy<Worker> { it.sortOrder }.thenBy { it.createdAt ?: Timestamp(0, 0) })
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRecords(userId: String): Flow<List<AttendanceRecord>> = flow {
        val path = "users/$userId/records"
        emitAll(
            recordsCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        parseRecordSafely(doc)
                    }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    private fun parseRecordSafely(doc: DocumentSnapshot): AttendanceRecord? {
        return try {
            val data = doc.data ?: return null
            val rawDays = data["days"] as? Map<*, *>
            val parsedDays = mutableMapOf<String, Map<String, String>>()
            rawDays?.forEach { (dayKey, dayVal) ->
                val k = dayKey?.toString() ?: return@forEach
                val vMap = dayVal as? Map<*, *> ?: return@forEach
                parsedDays[k] = buildMap {
                    put("st", vMap["st"]?.toString().orEmpty())
                    put("at", vMap["at"]?.toString().orEmpty())
                    put("upad", vMap["upad"]?.toString().orEmpty())
                    put("sign", vMap["sign"]?.toString().orEmpty())
                    val inStr = vMap["in"]?.toString().orEmpty()
                    val outStr = vMap["out"]?.toString().orEmpty()
                    if (inStr.isNotBlank()) put("in", inStr)
                    if (outStr.isNotBlank()) put("out", outStr)
                }
            }
            AttendanceRecord(
                id = doc.id,
                userId = data["userId"]?.toString().orEmpty(),
                workerId = data["workerId"]?.toString().orEmpty(),
                month = data["month"]?.toString() ?: AttendanceCalculations.currentMonthKey(),
                rate = (data["rate"] as? Number)?.toDouble() ?: 0.0,
                otRate = (data["otRate"] as? Number)?.toDouble() ?: 0.0,
                useCustomOtRate = data["useCustomOtRate"] as? Boolean ?: false,
                workerSign = data["workerSign"]?.toString().orEmpty(),
                salaryPaid = data["salaryPaid"] as? Boolean ?: false,
                salaryPaidDate = data["salaryPaidDate"]?.toString().orEmpty(),
                days = parsedDays,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun ensureInitialData(userId: String): Result<Unit> = runCatchingFirestore(
        OperationType.WRITE,
        "users/$userId/profile/company"
    ) {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }

        val pDoc = profileDoc(uid).get().await()
        val wSnap = workersCol(uid).limit(1).get().await()

        val initialWorkerId = if (wSnap.isEmpty) {
            val wId = "w1"
            val workerPayload = mapOf(
                "userId" to uid,
                "name" to "",
                "card" to "",
                "address" to "",
                "sortOrder" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            workersCol(uid).document(wId).set(workerPayload).await()
            wId
        } else {
            wSnap.documents.first().id
        }

        if (!pDoc.exists()) {
            val profilePayload = mapOf(
                "userId" to uid,
                "companyName" to "",
                "companyAddr" to "",
                "authSign" to "",
                "workerSignLabel" to "Worker Signature",
                "authSignLabel" to "Authorized Signature",
                "selectedWorkerId" to initialWorkerId,
                "selectedMonth" to AttendanceCalculations.currentMonthKey(),
                "sectionHidden" to false,
                "calcHidden" to false,
                "driveAutoBackup" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profileDoc(uid).set(profilePayload).await()
        }
    }

    suspend fun saveCompanyProfile(
        profile: CompanyProfile,
        existsInCloud: Boolean
    ): Result<Unit> = runCatchingFirestore(
        if (existsInCloud) OperationType.UPDATE else OperationType.CREATE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/company"
    ) {
        val uid = requireUserId()
        val month = if (AttendanceCalculations.isValidMonthKey(profile.selectedMonth)) {
            profile.selectedMonth
        } else {
            AttendanceCalculations.currentMonthKey()
        }

        val docRef = profileDoc(uid)
        val shouldUpdate = existsInCloud || profile.createdAt != null
        if (shouldUpdate) {
            val updateMap = mutableMapOf<String, Any>(
                "companyName" to profile.companyName.take(120),
                "companyAddr" to profile.companyAddr.take(240),
                "authSign" to profile.authSign.take(100),
                "workerSignLabel" to profile.workerSignLabel.ifBlank { "Worker Signature" }.take(60),
                "authSignLabel" to profile.authSignLabel.ifBlank { "Authorized Signature" }.take(60),
                "selectedWorkerId" to profile.selectedWorkerId.take(128),
                "selectedMonth" to month,
                "sectionHidden" to profile.sectionHidden,
                "calcHidden" to profile.calcHidden,
                "driveAutoBackup" to profile.driveAutoBackup,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profile.driveLastBackupAt?.takeIf { it.isNotBlank() }?.let {
                updateMap["driveLastBackupAt"] = it.take(64)
            }
            profile.driveFileId?.takeIf { it.isNotBlank() }?.let {
                updateMap["driveFileId"] = it.take(128)
            }
            docRef.update(updateMap).await()
        } else {
            val createMap = mutableMapOf<String, Any>(
                "userId" to uid,
                "companyName" to profile.companyName.take(120),
                "companyAddr" to profile.companyAddr.take(240),
                "authSign" to profile.authSign.take(100),
                "workerSignLabel" to profile.workerSignLabel.ifBlank { "Worker Signature" }.take(60),
                "authSignLabel" to profile.authSignLabel.ifBlank { "Authorized Signature" }.take(60),
                "selectedWorkerId" to profile.selectedWorkerId.take(128),
                "selectedMonth" to month,
                "sectionHidden" to profile.sectionHidden,
                "calcHidden" to profile.calcHidden,
                "driveAutoBackup" to profile.driveAutoBackup,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profile.driveLastBackupAt?.takeIf { it.isNotBlank() }?.let {
                createMap["driveLastBackupAt"] = it.take(64)
            }
            profile.driveFileId?.takeIf { it.isNotBlank() }?.let {
                createMap["driveFileId"] = it.take(128)
            }
            docRef.set(createMap).await()
        }
    }

    suspend fun saveWorker(worker: Worker, isNew: Boolean): Result<String> = runCatchingFirestore(
        if (isNew) OperationType.CREATE else OperationType.UPDATE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}/workers/${worker.id}"
    ) {
        val uid = requireUserId()
        val safeId = AttendanceCalculations.sanitizeId(
            if (isNew || worker.id.isBlank()) "w_${System.currentTimeMillis()}" else worker.id,
            "w"
        )
        val docRef = workersCol(uid).document(safeId)
        val safeOrder = worker.sortOrder.coerceIn(0L, 100000L)
        if (!isNew && worker.createdAt != null) {
            docRef.update(
                mapOf(
                    "name" to worker.name.trim().take(120),
                    "card" to worker.card.trim().take(60),
                    "address" to worker.address.trim().take(240),
                    "sortOrder" to safeOrder,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to worker.name.trim().take(120),
                    "card" to worker.card.trim().take(60),
                    "address" to worker.address.trim().take(240),
                    "sortOrder" to safeOrder,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        safeId
    }

    suspend fun deleteWorker(workerId: String): Result<Unit> = runCatchingFirestore(
        OperationType.DELETE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}/workers/$workerId"
    ) {
        val uid = requireUserId()
        require(workerId.isNotBlank()) { "Worker ID cannot be blank" }
        workersCol(uid).document(workerId).delete().await()
    }

    suspend fun saveRecord(record: AttendanceRecord): Result<Unit> = runCatchingFirestore(
        if (record.createdAt != null) OperationType.UPDATE else OperationType.CREATE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}/records/${record.id}"
    ) {
        val uid = requireUserId()
        val safeWorkerId = AttendanceCalculations.sanitizeId(record.workerId, "w")
        val safeMonth = if (AttendanceCalculations.isValidMonthKey(record.month)) {
            record.month
        } else {
            AttendanceCalculations.currentMonthKey()
        }
        val docId = AttendanceCalculations.recordId(safeWorkerId, safeMonth)
        val docRef = recordsCol(uid).document(docId)

        // Filter out blank days so Firestore doc stays lean and within size bounds
        val cleanDays = mutableMapOf<String, Map<String, String>>()
        record.days.forEach { (key, value) ->
            val dayNum = key.toIntOrNull()
            if (dayNum != null && dayNum in 1..31) {
                val entry = DayAttendance.fromMap(value)
                if (!entry.isEmpty()) {
                    cleanDays[dayNum.toString()] = entry.toFieldMap()
                }
            }
        }

        val safeRate = record.rate.coerceIn(0.0, 1_000_000.0)
        val safeOtRate = record.otRate.coerceIn(0.0, 1_000_000.0)

        if (record.createdAt != null) {
            docRef.update(
                mapOf(
                    "rate" to safeRate,
                    "otRate" to safeOtRate,
                    "useCustomOtRate" to record.useCustomOtRate,
                    "workerSign" to record.workerSign.take(100),
                    "salaryPaid" to record.salaryPaid,
                    "salaryPaidDate" to record.salaryPaidDate.take(32),
                    "days" to cleanDays,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "workerId" to safeWorkerId,
                    "month" to safeMonth,
                    "rate" to safeRate,
                    "otRate" to safeOtRate,
                    "useCustomOtRate" to record.useCustomOtRate,
                    "workerSign" to record.workerSign.take(100),
                    "salaryPaid" to record.salaryPaid,
                    "salaryPaidDate" to record.salaryPaidDate.take(32),
                    "days" to cleanDays,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun deleteRecord(recordId: String): Result<Unit> = runCatchingFirestore(
        OperationType.DELETE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}/records/$recordId"
    ) {
        val uid = requireUserId()
        require(recordId.isNotBlank()) { "Record ID cannot be blank" }
        recordsCol(uid).document(recordId).delete().await()
    }

    suspend fun pruneExpiredRecords(
        records: List<AttendanceRecord>,
        activeMonth: String
    ): Result<Int> = runCatchingFirestore(
        OperationType.DELETE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}/records"
    ) {
        val uid = requireUserId()
        val toDelete = records.filter { rec ->
            rec.month != activeMonth && !AttendanceCalculations.isWithinRetentionWindow(rec.month)
        }
        toDelete.forEach { rec ->
            recordsCol(uid).document(rec.id).delete().await()
        }
        toDelete.size
    }

    suspend fun applyBackupPayload(
        payload: AttendanceBackupPayload,
        choices: Map<String, ConflictChoice>,
        currentProfile: CompanyProfile,
        currentWorkers: List<Worker>,
        currentRecords: List<AttendanceRecord>
    ): Result<Unit> = runCatchingFirestore(
        OperationType.WRITE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    ) {
        val uid = requireUserId()
        val workerById = currentWorkers.associateBy { it.id }
        val recordById = currentRecords.associateBy { it.id }

        val useIncomingCompanyName = choices["company_name"] != ConflictChoice.KEEP_CURRENT
        val updatedProfile = currentProfile.copy(
            userId = uid,
            companyName = if (useIncomingCompanyName) payload.company.name.take(120) else currentProfile.companyName,
            companyAddr = payload.company.addr.ifBlank { currentProfile.companyAddr }.take(240),
            authSign = payload.company.authSign.ifBlank { currentProfile.authSign }.take(100),
            workerSignLabel = payload.company.workerSignLabel.ifBlank { "Worker Signature" }.take(60),
            authSignLabel = payload.company.authSignLabel.ifBlank { "Authorized Signature" }.take(60),
            selectedMonth = if (AttendanceCalculations.isValidMonthKey(payload.selectedMonth)) payload.selectedMonth else currentProfile.selectedMonth,
            selectedWorkerId = payload.selectedWorkerId.ifBlank { currentProfile.selectedWorkerId },
            sectionHidden = payload.sectionHidden,
            calcHidden = payload.calcHidden
        )
        saveCompanyProfile(updatedProfile, existsInCloud = currentProfile.createdAt != null).getOrThrow()

        payload.workers.forEachIndexed { idx, iw ->
            val safeId = AttendanceCalculations.sanitizeId(iw.id.ifBlank { "w_${idx + 1}" }, "w")
            val choice = choices["worker_${iw.id}"]
            val existing = workerById[safeId]
            if (choice == ConflictChoice.KEEP_CURRENT && existing != null) {
                return@forEachIndexed
            }
            val worker = Worker(
                id = safeId,
                userId = uid,
                name = iw.name.take(120),
                card = iw.card.take(60),
                address = iw.address.take(240),
                sortOrder = existing?.sortOrder ?: idx.toLong(),
                createdAt = existing?.createdAt
            )
            saveWorker(worker, isNew = existing == null).getOrThrow()
        }

        payload.records.forEach { (key, ir) ->
            if (choices["record_$key"] == ConflictChoice.KEEP_CURRENT) return@forEach
            val splitIdx = key.lastIndexOf('_')
            if (splitIdx <= 0 || splitIdx >= key.lastIndex) return@forEach
            val workerId = AttendanceCalculations.sanitizeId(key.substring(0, splitIdx), "w")
            val month = key.substring(splitIdx + 1)
            if (!AttendanceCalculations.isValidMonthKey(month)) return@forEach
            if (!AttendanceCalculations.isWithinRetentionWindow(month) && month != updatedProfile.selectedMonth) {
                return@forEach
            }

            val dayMap = mutableMapOf<String, Map<String, String>>()
            ir.rows.forEachIndexed { idx, row ->
                val dayEntry = DayAttendance(
                    status = row.st,
                    allTime = row.at,
                    upad = row.upad,
                    sign = row.sign,
                    inTime = row.inTime,
                    outTime = row.outTime
                )
                if (!dayEntry.isEmpty() && idx in 0..30) {
                    dayMap[(idx + 1).toString()] = dayEntry.toFieldMap()
                }
            }
            val docId = AttendanceCalculations.recordId(workerId, month)
            val existing = recordById[docId]
            val parsedRate = ir.rate.toDoubleOrNull() ?: 0.0
            val parsedOt = ir.otRate.toDoubleOrNull() ?: 0.0
            val record = AttendanceRecord(
                id = docId,
                userId = uid,
                workerId = workerId,
                month = month,
                rate = parsedRate,
                otRate = parsedOt,
                useCustomOtRate = ir.otRate.isNotBlank(),
                workerSign = ir.workerSign.take(100),
                salaryPaid = ir.salaryPaid,
                salaryPaidDate = ir.salaryPaidDate.take(32),
                days = dayMap,
                createdAt = existing?.createdAt
            )
            saveRecord(record).getOrThrow()
        }
    }

    private suspend inline fun <T> runCatchingFirestore(
        operationType: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, operationType, path)
            Result.failure(e)
        }
    }
}
