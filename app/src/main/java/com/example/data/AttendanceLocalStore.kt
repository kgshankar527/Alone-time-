package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class LocalGuestSnapshot(
    val profile: CompanyProfile,
    val workers: List<Worker>,
    val records: List<AttendanceRecord>
)

/**
 * Device-local JSON storage for users who choose "Skip Login".
 * Uses the exact same Moshi AttendanceBackupPayload schema as local Backup/Restore
 * so guest mode works completely offline with zero Firebase/auth calls.
 */
class AttendanceLocalStore(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val storeFile: File
        get() = File(context.filesDir, FILE_NAME)

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(AttendanceBackupPayload::class.java)

    fun isGuestModeSelected(): Boolean = prefs.getBoolean(KEY_SKIP_LOGIN, false)

    fun setGuestModeSelected(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SKIP_LOGIN, enabled).apply()
    }

    suspend fun loadSnapshot(): LocalGuestSnapshot = withContext(Dispatchers.IO) {
        val currentMonth = AttendanceCalculations.currentMonthKey()
        val parsed = try {
            if (storeFile.exists()) {
                val text = storeFile.readText(Charsets.UTF_8)
                adapter.fromJson(text)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }

        if (parsed == null) {
            val defaultWorker = Worker(
                id = "w1",
                userId = GUEST_USER_ID,
                name = "",
                card = "",
                address = "",
                sortOrder = 0L
            )
            val defaultProfile = CompanyProfile(
                userId = GUEST_USER_ID,
                selectedWorkerId = defaultWorker.id,
                selectedMonth = currentMonth
            )
            return@withContext LocalGuestSnapshot(
                profile = defaultProfile,
                workers = listOf(defaultWorker),
                records = emptyList()
            )
        }

        val workers = parsed.workers.mapIndexed { idx, bw ->
            Worker(
                id = AttendanceCalculations.sanitizeId(bw.id.ifBlank { "w_${idx + 1}" }, "w"),
                userId = GUEST_USER_ID,
                name = bw.name,
                card = bw.card,
                address = bw.address,
                sortOrder = idx.toLong()
            )
        }.ifEmpty {
            listOf(Worker(id = "w1", userId = GUEST_USER_ID, sortOrder = 0L))
        }

        val records = parsed.records.mapNotNull { (key, br) ->
            val splitIdx = key.lastIndexOf('_')
            if (splitIdx <= 0 || splitIdx >= key.lastIndex) return@mapNotNull null
            val workerId = AttendanceCalculations.sanitizeId(key.substring(0, splitIdx), "w")
            val month = key.substring(splitIdx + 1)
            if (!AttendanceCalculations.isValidMonthKey(month)) return@mapNotNull null
            val dayMap = mutableMapOf<String, Map<String, String>>()
            br.rows.forEachIndexed { idx, row ->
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
            AttendanceRecord(
                id = AttendanceCalculations.recordId(workerId, month),
                userId = GUEST_USER_ID,
                workerId = workerId,
                month = month,
                rate = br.rate.toDoubleOrNull() ?: 0.0,
                otRate = br.otRate.toDoubleOrNull() ?: 0.0,
                useCustomOtRate = br.otRate.isNotBlank(),
                workerSign = br.workerSign,
                salaryPaid = br.salaryPaid,
                salaryPaidDate = br.salaryPaidDate,
                days = dayMap
            )
        }

        val selectedWorkerId = parsed.selectedWorkerId
            .takeIf { id -> workers.any { it.id == id } }
            ?: workers.first().id
        val selectedMonth = parsed.selectedMonth
            .takeIf { AttendanceCalculations.isValidMonthKey(it) }
            ?: currentMonth

        val profile = CompanyProfile(
            userId = GUEST_USER_ID,
            companyName = parsed.company.name,
            companyAddr = parsed.company.addr,
            authSign = parsed.company.authSign,
            workerSignLabel = parsed.company.workerSignLabel.ifBlank { "Worker Signature" },
            authSignLabel = parsed.company.authSignLabel.ifBlank { "Authorized Signature" },
            selectedWorkerId = selectedWorkerId,
            selectedMonth = selectedMonth,
            sectionHidden = parsed.sectionHidden,
            calcHidden = parsed.calcHidden,
            driveAutoBackup = false
        )

        LocalGuestSnapshot(profile = profile, workers = workers, records = records)
    }

    suspend fun saveSnapshot(
        profile: CompanyProfile,
        workers: List<Worker>,
        records: List<AttendanceRecord>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = AttendanceCalculations.buildBackupPayload(profile, workers, records)
            val tmpFile = File(context.filesDir, "$FILE_NAME.tmp")
            tmpFile.writeText(adapter.toJson(payload), Charsets.UTF_8)
            if (!tmpFile.renameTo(storeFile)) {
                storeFile.writeText(adapter.toJson(payload), Charsets.UTF_8)
                tmpFile.delete()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val GUEST_USER_ID = "local_guest"
        private const val PREFS_NAME = "app_mode_prefs"
        private const val KEY_SKIP_LOGIN = "skip_login_enabled"
        private const val FILE_NAME = "guest_attendance_v1.json"
    }
}
