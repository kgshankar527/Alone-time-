package com.example.ui

import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceCalculations
import com.example.data.DayAttendance
import com.example.ui.theme.ActionDriveBlue
import com.example.ui.theme.BrandRose
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MutedText
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusPresentGreen
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal object IstTimeHelper {
    val timeZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val indianLocale = Locale("en", "IN")

    fun nowCalendar(): Calendar = Calendar.getInstance(timeZone)

    fun currentMonthKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM", Locale.US).apply { timeZone = this@IstTimeHelper.timeZone }
        return fmt.format(Date())
    }

    fun currentDayOfMonth(): Int = nowCalendar().get(Calendar.DAY_OF_MONTH)

    fun currentTimeKeyHHmm(): String {
        val fmt = SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = this@IstTimeHelper.timeZone }
        return fmt.format(Date())
    }

    fun formatLiveClock(millis: Long, use24Hour: Boolean): String {
        val pattern = if (use24Hour) "HH:mm:ss" else "hh:mm:ss a"
        val fmt = SimpleDateFormat(pattern, indianLocale).apply { timeZone = this@IstTimeHelper.timeZone }
        return fmt.format(Date(millis)).uppercase(Locale.US)
    }

    fun formatLiveDate(millis: Long): String {
        val fmt = SimpleDateFormat("EEE, dd MMM yyyy", indianLocale).apply { timeZone = this@IstTimeHelper.timeZone }
        return fmt.format(Date(millis))
    }

    fun parseHourMinute(raw: String): Pair<Int, Int>? {
        val parts = raw.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h to m
    }

    fun formatHHmm(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun formatTimeDisplay(rawHHmm: String, use24Hour: Boolean): String {
        val (h, m) = parseHourMinute(rawHHmm) ?: return "--:--"
        return if (use24Hour) {
            String.format(Locale.US, "%02d:%02d", h, m)
        } else {
            val amPm = if (h < 12) "AM" else "PM"
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            String.format(Locale.US, "%02d:%02d %s", h12, m, amPm)
        }
    }

    fun calculateDurationMinutes(inHHmm: String, outHHmm: String): Int? {
        val inHm = parseHourMinute(inHHmm) ?: return null
        val outHm = parseHourMinute(outHHmm) ?: return null
        val inTotal = inHm.first * 60 + inHm.second
        var outTotal = outHm.first * 60 + outHm.second
        if (outTotal < inTotal) {
            outTotal += 24 * 60 // handles overnight shifts cleanly
        }
        return outTotal - inTotal
    }

    fun formatDuration(minutes: Int?): String {
        if (minutes == null) return "--"
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }
}

private data class WorkerInOutRow(
    val workerId: String,
    val name: String,
    val card: String,
    val status: String,
    val inTime: String,
    val outTime: String,
    val durationMinutes: Int?
)

@Composable
fun InOutTimeScreen(
    state: AttendanceUiState,
    onBack: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onUpdateInOut: (workerId: String, monthKey: String, dayNumber: Int, inTime: String, outTime: String, toastMessage: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var use24Hour by rememberSaveable { mutableStateOf(false) }

    // Live IST clock tick
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val istTodayMonth = remember { IstTimeHelper.currentMonthKey() }
    val istTodayDay = remember { IstTimeHelper.currentDayOfMonth() }
    val daysInSelectedMonth = remember(state.selectedMonth) {
        AttendanceCalculations.daysInMonth(state.selectedMonth)
    }

    var selectedDay by rememberSaveable(state.selectedMonth) {
        val defaultDay = if (state.selectedMonth == istTodayMonth) istTodayDay else 1
        mutableIntStateOf(defaultDay.coerceIn(1, daysInSelectedMonth))
    }
    val safeDay = selectedDay.coerceIn(1, daysInSelectedMonth)
    val isIstToday = state.selectedMonth == istTodayMonth && safeDay == istTodayDay

    val recordMap = remember(state.records) { state.records.associateBy { it.id } }

    val workerRows = remember(state.workers, recordMap, state.selectedMonth, safeDay) {
        state.workers.mapIndexed { idx, w ->
            val rec = recordMap[AttendanceCalculations.recordId(w.id, state.selectedMonth)]
            val entry = DayAttendance.fromMap(rec?.days?.get(safeDay.toString()))
            WorkerInOutRow(
                workerId = w.id,
                name = w.name.ifBlank { "Worker ${idx + 1}" },
                card = w.card.ifBlank { "-" },
                status = entry.status,
                inTime = entry.inTime,
                outTime = entry.outTime,
                durationMinutes = IstTimeHelper.calculateDurationMinutes(entry.inTime, entry.outTime)
            )
        }
    }

    var clockedInCount = 0
    var completedCount = 0
    var pendingCount = 0
    var totalMinutes = 0
    workerRows.forEach { row ->
        when {
            row.inTime.isNotBlank() && row.outTime.isNotBlank() -> {
                clockedInCount++
                completedCount++
            }
            row.inTime.isNotBlank() -> clockedInCount++
            else -> pendingCount++
        }
        row.durationMinutes?.let { totalMinutes += it }
    }

    val liveClockText = remember(nowMillis, use24Hour) {
        IstTimeHelper.formatLiveClock(nowMillis, use24Hour)
    }
    val liveDateText = remember(nowMillis) {
        IstTimeHelper.formatLiveDate(nowMillis)
    }
    val selectedMonthShort = remember(state.selectedMonth) {
        AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = false)
    }

    fun openTimePicker(
        initialRaw: String,
        onPicked: (String) -> Unit
    ) {
        val (initH, initM) = IstTimeHelper.parseHourMinute(initialRaw) ?: run {
            val cal = IstTimeHelper.nowCalendar()
            cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
        }
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                onPicked(IstTimeHelper.formatHHmm(hourOfDay, minute))
            },
            initH,
            initM,
            use24Hour
        ).show()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEEF2FF),
                        Color(0xFFFDF2F8),
                        Color(0xFFECFEFF)
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 26.dp)
        ) {
            // ── 1. Gradient Hero Header with Live IST Clock & 12H/24H Toggle ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0B1E3B),
                                Color(0xFF1A3A6E),
                                Color(0xFF312E81)
                            )
                        )
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF06B6D4).copy(alpha = 0.30f), Color.Transparent),
                                center = Offset(size.width * 0.90f, size.height * 0.14f),
                                radius = size.width * 0.58f
                            ),
                            center = Offset(size.width * 0.90f, size.height * 0.14f),
                            radius = size.width * 0.58f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF10B981).copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(size.width * 0.08f, size.height * 0.88f),
                                radius = size.width * 0.50f
                            ),
                            center = Offset(size.width * 0.08f, size.height * 0.88f),
                            radius = size.width * 0.50f
                        )
                    }
                    .padding(bottom = 18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Top Bar: Back + Title + 12H/24H Segmented Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 12.dp, top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("inout_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.15f))
                                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily In / Out Time",
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Indian Standard Time (IST • UTC+5:30)",
                                color = Color(0xFFBAE6FD),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 12H / 24H Segmented Toggle Pill
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = CircleShape,
                            border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.26f)),
                            modifier = Modifier.testTag("inout_format_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FormatToggleChip(
                                    label = "12H",
                                    selected = !use24Hour,
                                    onClick = { use24Hour = false },
                                    modifier = Modifier.testTag("inout_format_12h")
                                )
                                FormatToggleChip(
                                    label = "24H",
                                    selected = use24Hour,
                                    onClick = { use24Hour = true },
                                    modifier = Modifier.testTag("inout_format_24h")
                                )
                            }
                        }
                    }

                    // Live IST Clock Glass Card
                    Surface(
                        color = Color.White.copy(alpha = 0.11f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(0.95.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4ADE80))
                                )
                                Text(
                                    text = "LIVE IST • ${if (use24Hour) "24-HOUR" else "12-HOUR"} FORMAT",
                                    color = Color(0xFFDCFCE7),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            Text(
                                text = liveClockText,
                                color = Color.White,
                                fontSize = 31.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = JetBrainsMono,
                                letterSpacing = 1.sp,
                                modifier = Modifier.testTag("inout_live_clock")
                            )
                            Text(
                                text = "$liveDateText • Asia/Kolkata",
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )

                            HorizontalDivider(
                                thickness = 0.7.dp,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InOutStatCell("CLOCKED IN", "$clockedInCount", Color(0xFF93C5FD), Modifier.weight(1f))
                                VerticalDivider(modifier = Modifier.height(24.dp), thickness = 0.7.dp, color = Color.White.copy(alpha = 0.22f))
                                InOutStatCell("COMPLETED", "$completedCount", Color(0xFF86EFAC), Modifier.weight(1f))
                                VerticalDivider(modifier = Modifier.height(24.dp), thickness = 0.7.dp, color = Color.White.copy(alpha = 0.22f))
                                InOutStatCell("PENDING", "$pendingCount", Color(0xFFFDE68A), Modifier.weight(1f))
                                VerticalDivider(modifier = Modifier.height(24.dp), thickness = 0.7.dp, color = Color.White.copy(alpha = 0.22f))
                                InOutStatCell(
                                    "TOTAL HRS",
                                    if (totalMinutes > 0) IstTimeHelper.formatDuration(totalMinutes) else "0h",
                                    Color(0xFFFDA4AF),
                                    Modifier.weight(1.1f)
                                )
                            }
                        }
                    }

                    // Date Switcher Bar inside Hero
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = CircleShape,
                            border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = {
                                        if (safeDay > 1) {
                                            selectedDay = safeDay - 1
                                        } else {
                                            val prevMonth = AttendanceCalculations.shiftMonth(state.selectedMonth, -1)
                                            onShiftMonth(-1)
                                            selectedDay = AttendanceCalculations.daysInMonth(prevMonth)
                                        }
                                    },
                                    modifier = Modifier.testTag("inout_prev_day")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous Day",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = if (isIstToday) {
                                        "● Today • $safeDay $selectedMonthShort"
                                    } else {
                                        "$safeDay $selectedMonthShort"
                                    },
                                    color = if (isIstToday) Color(0xFF86EFAC) else Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                IconButton(
                                    onClick = {
                                        if (safeDay < daysInSelectedMonth) {
                                            selectedDay = safeDay + 1
                                        } else {
                                            onShiftMonth(1)
                                            selectedDay = 1
                                        }
                                    },
                                    modifier = Modifier.testTag("inout_next_day")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next Day",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (!isIstToday) {
                            Surface(
                                color = Color(0xFF16A34A).copy(alpha = 0.35f),
                                shape = CircleShape,
                                border = BorderStroke(0.9.dp, Color(0xFF86EFAC).copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        if (state.selectedMonth != istTodayMonth) {
                                            // Shift delta toward IST today month
                                            val curParts = state.selectedMonth.split("-")
                                            val tgtParts = istTodayMonth.split("-")
                                            if (curParts.size == 2 && tgtParts.size == 2) {
                                                val diff = (tgtParts[0].toInt() - curParts[0].toInt()) * 12 +
                                                    (tgtParts[1].toInt() - curParts[1].toInt())
                                                if (diff != 0) onShiftMonth(diff)
                                            }
                                        }
                                        selectedDay = istTodayDay
                                    }
                                    .testTag("inout_jump_today")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Today,
                                        contentDescription = "Today",
                                        tint = Color(0xFFDCFCE7),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Today",
                                        color = Color(0xFFDCFCE7),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 2. Worker Daily In / Out Cards ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "WORKER PUNCH LOG",
                        color = Color(0xFF7C3AED),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Tap time to edit manually",
                        color = MutedText,
                        fontSize = 10.sp
                    )
                }

                if (workerRows.isEmpty()) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(0.9.dp, Color(0xFFE0E7FF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No workers added yet",
                                color = SlateNavy,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Add a worker from the Dashboard to track daily In/Out time.",
                                color = MutedText,
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    workerRows.forEach { row ->
                        WorkerInOutCard(
                            row = row,
                            use24Hour = use24Hour,
                            onPickInTime = {
                                openTimePicker(row.inTime) { picked ->
                                    onUpdateInOut(
                                        row.workerId,
                                        state.selectedMonth,
                                        safeDay,
                                        picked,
                                        row.outTime,
                                        "✓ IN time saved: ${IstTimeHelper.formatTimeDisplay(picked, use24Hour)}"
                                    )
                                }
                            },
                            onPickOutTime = {
                                openTimePicker(row.outTime) { picked ->
                                    onUpdateInOut(
                                        row.workerId,
                                        state.selectedMonth,
                                        safeDay,
                                        row.inTime,
                                        picked,
                                        "✓ OUT time saved: ${IstTimeHelper.formatTimeDisplay(picked, use24Hour)}"
                                    )
                                }
                            },
                            onPunchInNow = {
                                val nowHHmm = IstTimeHelper.currentTimeKeyHHmm()
                                onUpdateInOut(
                                    row.workerId,
                                    state.selectedMonth,
                                    safeDay,
                                    nowHHmm,
                                    row.outTime,
                                    "✓ ${row.name} Punched IN at ${IstTimeHelper.formatTimeDisplay(nowHHmm, use24Hour)} IST"
                                )
                            },
                            onPunchOutNow = {
                                val nowHHmm = IstTimeHelper.currentTimeKeyHHmm()
                                onUpdateInOut(
                                    row.workerId,
                                    state.selectedMonth,
                                    safeDay,
                                    row.inTime,
                                    nowHHmm,
                                    "✓ ${row.name} Punched OUT at ${IstTimeHelper.formatTimeDisplay(nowHHmm, use24Hour)} IST"
                                )
                            },
                            onClearTimes = {
                                onUpdateInOut(
                                    row.workerId,
                                    state.selectedMonth,
                                    safeDay,
                                    "",
                                    "",
                                    "Cleared In/Out time for ${row.name}"
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                DeveloperCreditBadge()
            }
        }
    }
}

@Composable
private fun FormatToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = if (selected) Color.White else Color.Transparent,
            shape = CircleShape
        ) {
            Text(
                text = label,
                color = if (selected) SlateNavy else Color.White.copy(alpha = 0.85f),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMono,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun InOutStatCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = JetBrainsMono,
            maxLines = 1
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.68f),
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun WorkerInOutCard(
    row: WorkerInOutRow,
    use24Hour: Boolean,
    onPickInTime: () -> Unit,
    onPickOutTime: () -> Unit,
    onPunchInNow: () -> Unit,
    onPunchOutNow: () -> Unit,
    onClearTimes: () -> Unit
) {
    val isComplete = row.inTime.isNotBlank() && row.outTime.isNotBlank()
    val isOnDuty = row.inTime.isNotBlank() && row.outTime.isBlank()
    val hasAnyTime = row.inTime.isNotBlank() || row.outTime.isNotBlank()
    val initial = row.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "W"

    val borderColor = when {
        isComplete -> StatusPresentGreen.copy(alpha = 0.42f)
        isOnDuty -> StatusBlue.copy(alpha = 0.42f)
        else -> Color(0xFFE0E7FF)
    }

    val statusText = when {
        isComplete -> "DONE"
        isOnDuty -> "ON DUTY"
        else -> "PENDING"
    }
    val statusColor = when {
        isComplete -> StatusPresentGreen
        isOnDuty -> StatusBlue
        else -> MutedText
    }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp,
        border = BorderStroke(0.95.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inout_worker_card_${row.workerId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Avatar + Name + Status & Duration Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                when {
                                    isComplete -> listOf(Color(0xFF16A34A), Color(0xFF0D9488))
                                    isOnDuty -> listOf(DrawerBlueTop, ActionDriveBlue)
                                    else -> listOf(SlateNavy, Color(0xFF6366F1))
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.name,
                        color = InkDark,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("ID: ${row.card}")
                            if (row.status.isNotBlank()) append("  •  Status: ${row.status}")
                        },
                        color = MutedText,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        color = statusColor.copy(alpha = 0.12f),
                        shape = CircleShape,
                        border = BorderStroke(0.65.dp, statusColor.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = statusText,
                            color = statusColor,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (row.durationMinutes != null) {
                        Text(
                            text = IstTimeHelper.formatDuration(row.durationMinutes),
                            color = InkDark,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMono
                        )
                    }
                }
            }

            // Middle Row: Tappable IN TIME and OUT TIME Displays
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimeDisplayBox(
                    label = "IN TIME (IST)",
                    timeText = IstTimeHelper.formatTimeDisplay(row.inTime, use24Hour),
                    filled = row.inTime.isNotBlank(),
                    accent = StatusPresentGreen,
                    onClick = onPickInTime,
                    modifier = Modifier.weight(1f).testTag("inout_pick_in_${row.workerId}")
                )
                TimeDisplayBox(
                    label = "OUT TIME (IST)",
                    timeText = IstTimeHelper.formatTimeDisplay(row.outTime, use24Hour),
                    filled = row.outTime.isNotBlank(),
                    accent = BrandRose,
                    onClick = onPickOutTime,
                    modifier = Modifier.weight(1f).testTag("inout_pick_out_${row.workerId}")
                )
            }

            // Bottom Row: One-Tap Punch IN / Punch OUT (Now IST) + Optional Clear
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF15803D), Color(0xFF10B981))
                            )
                        )
                        .clickable(onClick = onPunchInNow)
                        .testTag("inout_punch_in_${row.workerId}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Login,
                            contentDescription = "Punch In Now",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Punch IN",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(BrandRose, Color(0xFFE11D48))
                            )
                        )
                        .clickable(onClick = onPunchOutNow)
                        .testTag("inout_punch_out_${row.workerId}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Punch Out Now",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Punch OUT",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                if (hasAnyTime) {
                    IconButton(
                        onClick = onClearTimes,
                        modifier = Modifier.testTag("inout_clear_${row.workerId}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StatusAbsentRed.copy(alpha = 0.10f))
                                .border(0.8.dp, StatusAbsentRed.copy(alpha = 0.28f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear Times",
                                tint = StatusAbsentRed,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeDisplayBox(
    label: String,
    timeText: String,
    filled: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (filled) accent.copy(alpha = 0.08f) else Color(0xFFF8FAFC),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            0.9.dp,
            if (filled) accent.copy(alpha = 0.42f) else Color(0xFFE2E8F0)
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = if (filled) accent else MutedText,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = label,
                    color = if (filled) accent else MutedText,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                    maxLines = 1
                )
            }
            Text(
                text = timeText,
                color = if (filled) InkDark else Color(0xFF94A3B8),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMono,
                maxLines = 1
            )
        }
    }
}
