package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.squareup.moshi.JsonClass
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

@Keep
@IgnoreExtraProperties
data class CompanyProfile(
    val userId: String = "",
    val companyName: String = "",
    val companyAddr: String = "",
    val authSign: String = "",
    val workerSignLabel: String = "Worker Signature",
    val authSignLabel: String = "Authorized Signature",
    val selectedWorkerId: String = "",
    val selectedMonth: String = AttendanceCalculations.currentMonthKey(),
    val sectionHidden: Boolean = false,
    val calcHidden: Boolean = false,
    val driveAutoBackup: Boolean = false,
    val driveLastBackupAt: String? = null,
    val driveFileId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Worker(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val card: String = "",
    val address: String = "",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workerId: String = "",
    val month: String = AttendanceCalculations.currentMonthKey(),
    val rate: Double = 0.0,
    val otRate: Double = 0.0,
    val useCustomOtRate: Boolean = false,
    val workerSign: String = "",
    val days: Map<String, Map<String, String>> = emptyMap(),
    val salaryPaid: Boolean = false,
    val salaryPaidDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class DayAttendance(
    val status: String = "",
    val allTime: String = "",
    val upad: String = "",
    val sign: String = "",
    val inTime: String = "",
    val outTime: String = ""
) {
    fun toFieldMap(): Map<String, String> = buildMap {
        put("st", status.take(4))
        put("at", allTime.take(12))
        put("upad", upad.take(14))
        put("sign", sign.take(40))
        if (inTime.isNotBlank()) put("in", inTime.take(8))
        if (outTime.isNotBlank()) put("out", outTime.take(8))
    }

    fun isEmpty(): Boolean =
        status.isBlank() && allTime.isBlank() && upad.isBlank() && sign.isBlank() &&
            inTime.isBlank() && outTime.isBlank()

    companion object {
        fun fromMap(map: Map<String, String>?): DayAttendance {
            if (map == null) return DayAttendance()
            return DayAttendance(
                status = map["st"].orEmpty(),
                allTime = map["at"].orEmpty(),
                upad = map["upad"].orEmpty(),
                sign = map["sign"].orEmpty(),
                inTime = map["in"].orEmpty(),
                outTime = map["out"].orEmpty()
            )
        }
    }
}

data class AttendanceSummary(
    val present: Int = 0,
    val half: Int = 0,
    val absent: Int = 0,
    val totalHours: Double = 0.0,
    val effectiveDays: Double = 0.0,
    val grossPay: Long = 0L,
    val totalUpad: Long = 0L,
    val netSalary: Long = 0L
)

// Moshi JSON backup schema (shared between Drive Auto Backup and local SAF backup/restore)
@JsonClass(generateAdapter = true)
data class BackupCompany(
    val name: String = "",
    val addr: String = "",
    val authSign: String = "",
    val workerSignLabel: String = "Worker Signature",
    val authSignLabel: String = "Authorized Signature"
)

@JsonClass(generateAdapter = true)
data class BackupWorker(
    val id: String = "",
    val name: String = "",
    val card: String = "",
    val address: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupDayRow(
    val st: String = "",
    val at: String = "",
    val upad: String = "",
    val sign: String = "",
    val inTime: String = "",
    val outTime: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupRecord(
    val rate: String = "",
    val otRate: String = "",
    val workerSign: String = "",
    val salaryPaid: Boolean = false,
    val salaryPaidDate: String = "",
    val rows: List<BackupDayRow> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AttendanceBackupPayload(
    val version: Int = 1,
    val exportedAt: String = "",
    val company: BackupCompany = BackupCompany(),
    val workers: List<BackupWorker> = emptyList(),
    val selectedWorkerId: String = "",
    val selectedMonth: String = "",
    val sectionHidden: Boolean = false,
    val calcHidden: Boolean = false,
    val records: Map<String, BackupRecord> = emptyMap()
)

enum class ConflictChoice { KEEP_CURRENT, USE_INCOMING }

data class ConflictItem(
    val key: String,
    val title: String,
    val currentSummary: String,
    val incomingSummary: String,
    val choice: ConflictChoice = ConflictChoice.USE_INCOMING
)

data class PendingRestore(
    val sourceLabel: String,
    val payload: AttendanceBackupPayload,
    val conflicts: List<ConflictItem>
)

object AttendanceCalculations {
    private val indianLocale = Locale("en", "IN")
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)
    private val shortMonthFormat = SimpleDateFormat("MMM yyyy", indianLocale)
    private val fullMonthFormat = SimpleDateFormat("MMMM yyyy", indianLocale)

    fun currentMonthKey(): String = monthFormat.format(Date())

    fun recordId(workerId: String, month: String): String = "${workerId}_${month}"

    fun isValidMonthKey(month: String): Boolean = Regex("^\\d{4}-\\d{2}$").matches(month)

    fun daysInMonth(monthKey: String): Int {
        if (!isValidMonthKey(monthKey)) return 31
        val parts = monthKey.split("-")
        val year = parts[0].toIntOrNull() ?: return 31
        val month = parts[1].toIntOrNull() ?: return 31
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun shiftMonth(monthKey: String, deltaMonths: Int): String {
        val cal = Calendar.getInstance()
        if (isValidMonthKey(monthKey)) {
            val parts = monthKey.split("-")
            cal.set(Calendar.YEAR, parts[0].toInt())
            cal.set(Calendar.MONTH, parts[1].toInt() - 1)
            cal.set(Calendar.DAY_OF_MONTH, 1)
        }
        cal.add(Calendar.MONTH, deltaMonths)
        return monthFormat.format(cal.time)
    }

    fun formatMonthLabel(monthKey: String, full: Boolean = false): String {
        if (!isValidMonthKey(monthKey)) return "-"
        val parts = monthKey.split("-")
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, parts[0].toInt())
        cal.set(Calendar.MONTH, parts[1].toInt() - 1)
        cal.set(Calendar.DAY_OF_MONTH, 2)
        return if (full) fullMonthFormat.format(cal.time) else shortMonthFormat.format(cal.time)
    }

    /**
     * 12-month retention window so the Yearly Payroll Graph retains all monthly salary totals.
     */
    fun isWithinRetentionWindow(monthKey: String, referenceMonth: String = currentMonthKey()): Boolean {
        if (!isValidMonthKey(monthKey) || !isValidMonthKey(referenceMonth)) return true
        val oldestAllowed = shiftMonth(referenceMonth, -11)
        return monthKey >= oldestAllowed
    }

    fun getLogoInitials(companyName: String): String {
        val trimmed = companyName.trim()
        if (trimmed.isEmpty()) return "LOGO"
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size == 1) {
            words[0].take(3).uppercase(Locale.US)
        } else {
            words.take(3).mapNotNull { it.firstOrNull() }.joinToString("").uppercase(Locale.US)
        }
    }

    fun calculateSummary(record: AttendanceRecord?): AttendanceSummary {
        if (record == null) return AttendanceSummary()
        var p = 0
        var h = 0
        var a = 0
        var totalHours = 0.0
        var totalUpad = 0.0
        record.days.values.forEach { raw ->
            val st = raw["st"].orEmpty()
            when (st) {
                "P" -> p++
                "½" -> h++
                "A" -> a++
            }
            totalHours += raw["at"]?.toDoubleOrNull() ?: 0.0
            totalUpad += raw["upad"]?.toDoubleOrNull() ?: 0.0
        }
        val eff = p + (h * 0.5)
        val dayRate = record.rate.coerceAtLeast(0.0)
        val otRate = if (record.useCustomOtRate) record.otRate.coerceAtLeast(0.0) else (dayRate / 8.0)
        val gross = (eff * dayRate) + (totalHours * otRate)
        val net = gross - totalUpad
        return AttendanceSummary(
            present = p,
            half = h,
            absent = a,
            totalHours = totalHours,
            effectiveDays = eff,
            grossPay = gross.roundToLong(),
            totalUpad = totalUpad.roundToLong(),
            netSalary = net.roundToLong()
        )
    }

    fun formatInr(amount: Long): String {
        val nf = NumberFormat.getIntegerInstance(indianLocale)
        return "₹${nf.format(amount)}"
    }

    fun formatCompactInr(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0L) "-" else ""
        return when {
            abs >= 100_000L -> {
                val lakhs = abs / 100_000.0
                val formatted = if (lakhs % 1.0 < 0.05) String.format(Locale.US, "%.0f", lakhs) else String.format(Locale.US, "%.1f", lakhs)
                "${sign}${formatted}L"
            }
            abs >= 1_000L -> {
                val k = abs / 1_000.0
                val formatted = if (k >= 10.0 || k % 1.0 < 0.05) String.format(Locale.US, "%.0f", k) else String.format(Locale.US, "%.1f", k)
                "${sign}${formatted}k"
            }
            abs > 0L -> "${sign}${abs}"
            else -> "0"
        }
    }

    fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }

    fun sanitizeId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return if (cleaned.isNotBlank()) cleaned.take(120) else "${fallbackPrefix}_${System.currentTimeMillis()}"
    }

    fun buildBackupPayload(
        profile: CompanyProfile,
        workers: List<Worker>,
        records: List<AttendanceRecord>
    ): AttendanceBackupPayload {
        val nowIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
        val recordMap = linkedMapOf<String, BackupRecord>()
        records.forEach { rec ->
            val maxDays = daysInMonth(rec.month)
            val rows = (1..maxDays).map { day ->
                val d = DayAttendance.fromMap(rec.days[day.toString()])
                BackupDayRow(
                    st = d.status,
                    at = d.allTime,
                    upad = d.upad,
                    sign = d.sign,
                    inTime = d.inTime,
                    outTime = d.outTime
                )
            }
            val rateStr = if (rec.rate > 0.0) formatNumber(rec.rate) else ""
            val otStr = if (rec.useCustomOtRate) formatNumber(rec.otRate) else ""
            recordMap[recordId(rec.workerId, rec.month)] = BackupRecord(
                rate = rateStr,
                otRate = otStr,
                workerSign = rec.workerSign,
                salaryPaid = rec.salaryPaid,
                salaryPaidDate = rec.salaryPaidDate,
                rows = rows
            )
        }
        return AttendanceBackupPayload(
            version = 1,
            exportedAt = nowIso,
            company = BackupCompany(
                name = profile.companyName,
                addr = profile.companyAddr,
                authSign = profile.authSign,
                workerSignLabel = profile.workerSignLabel,
                authSignLabel = profile.authSignLabel
            ),
            workers = workers.map {
                BackupWorker(id = it.id, name = it.name, card = it.card, address = it.address)
            },
            selectedWorkerId = profile.selectedWorkerId,
            selectedMonth = profile.selectedMonth,
            sectionHidden = profile.sectionHidden,
            calcHidden = profile.calcHidden,
            records = recordMap
        )
    }

    fun detectConflicts(
        currentProfile: CompanyProfile,
        currentWorkers: List<Worker>,
        currentRecords: List<AttendanceRecord>,
        incoming: AttendanceBackupPayload
    ): List<ConflictItem> {
        val conflicts = mutableListOf<ConflictItem>()
        if (currentProfile.companyName.isNotBlank() &&
            incoming.company.name != currentProfile.companyName
        ) {
            conflicts.add(
                ConflictItem(
                    key = "company_name",
                    title = "Company Name",
                    currentSummary = currentProfile.companyName,
                    incomingSummary = incoming.company.name.ifBlank { "(Empty)" }
                )
            )
        }
        val workerById = currentWorkers.associateBy { it.id }
        incoming.workers.forEach { iw ->
            val cw = workerById[iw.id]
            if (cw != null && (cw.name != iw.name || cw.card != iw.card || cw.address != iw.address)) {
                conflicts.add(
                    ConflictItem(
                        key = "worker_${iw.id}",
                        title = "Worker: ${cw.name.ifBlank { iw.id }}",
                        currentSummary = "${cw.name} • ID:${cw.card.ifBlank { "-" }}",
                        incomingSummary = "${iw.name} • ID:${iw.card.ifBlank { "-" }}"
                    )
                )
            }
        }
        val recById = currentRecords.associateBy { it.id }
        incoming.records.forEach { (key, ir) ->
            val cr = recById[key] ?: return@forEach
            val incomingNonEmpty = ir.rows.count {
                it.st.isNotBlank() || it.at.isNotBlank() || it.upad.isNotBlank() ||
                    it.sign.isNotBlank() || it.inTime.isNotBlank() || it.outTime.isNotBlank()
            }
            val currentNonEmpty = cr.days.values.count { !DayAttendance.fromMap(it).isEmpty() }
            val currentSum = calculateSummary(cr)
            val incomingRate = ir.rate.toDoubleOrNull() ?: 0.0
            val incomingP = ir.rows.count { it.st == "P" }
            val incomingH = ir.rows.count { it.st == "½" }
            val incomingA = ir.rows.count { it.st == "A" }
            if (incomingNonEmpty != currentNonEmpty || incomingP != currentSum.present || incomingH != currentSum.half || incomingA != currentSum.absent || incomingRate != cr.rate) {
                conflicts.add(
                    ConflictItem(
                        key = "record_$key",
                        title = "Attendance Record (${cr.month})",
                        currentSummary = "P:${currentSum.present}, ½:${currentSum.half}, A:${currentSum.absent}, Rate:₹${formatNumber(cr.rate)}",
                        incomingSummary = "P:$incomingP, ½:$incomingH, A:$incomingA, Rate:₹${formatNumber(incomingRate)}"
                    )
                )
            }
        }
        return conflicts
    }

    fun isValidBackup(payload: AttendanceBackupPayload): Boolean {
        return payload.workers.size <= 500 && payload.records.size <= 2000
    }
}
