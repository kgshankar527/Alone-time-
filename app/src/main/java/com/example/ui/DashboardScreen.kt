package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AttendanceCalculations
import com.example.data.AttendanceRecord
import com.example.data.DayAttendance
import com.example.data.Worker
import com.example.ui.theme.ActionAddGreen
import com.example.ui.theme.ActionDriveBlue
import com.example.ui.theme.ActionReportTeal
import com.example.ui.theme.BrandRose
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MutedText
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusHalfGold
import com.example.ui.theme.StatusPresentGreen
import java.util.Calendar

private data class YearlyMonthPayroll(
    val monthKey: String,
    val shortLetter: String,
    val shortName: String,
    val netTotal: Long
)

private data class DayWorkerEntry(
    val workerId: String,
    val name: String,
    val status: String,
    val otHours: Double,
    val upad: Double,
    val inTime: String = "",
    val outTime: String = "",
    val dutyMinutes: Int? = null
)

private data class DayAggregate(
    val present: Int,
    val half: Int,
    val absent: Int,
    val otHours: Double,
    val totalUpad: Double,
    val inCount: Int = 0,
    val outCount: Int = 0,
    val totalDutyMinutes: Int = 0,
    val entries: List<DayWorkerEntry>
) {
    val hasInOut: Boolean
        get() = inCount > 0 || outCount > 0

    val hasAnyActivity: Boolean
        get() = present > 0 || half > 0 || absent > 0 || otHours > 0.0 || totalUpad > 0.0 || hasInOut
}

@Composable
fun DashboardScreen(
    state: AttendanceUiState,
    userPhotoUrl: String?,
    userEmail: String,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenCard: () -> Unit,
    onOpenReport: () -> Unit,
    onAddWorker: () -> Unit,
    onExportPdf: () -> Unit,
    onSelectWorkerAndOpenCard: (String) -> Unit,
    onShiftMonth: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isHomeScreen: Boolean = true,
    onSelectMonth: (String) -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onToggleSalaryPaid: (String) -> Unit = {},
    onOpenInOut: () -> Unit = {}
) {
    if (!isHomeScreen) {
        BackHandler(onBack = onBack)
    }

    val recordMap = remember(state.records) { state.records.associateBy { it.id } }
    val currentMonthKey = remember { AttendanceCalculations.currentMonthKey() }
    val isCurrentMonth = state.selectedMonth == currentMonthKey
    val todayDay = remember { Calendar.getInstance().get(Calendar.DAY_OF_MONTH) }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    // Popup opens ONLY when the user taps a specific date in the calendar
    var popupDay by remember(state.selectedMonth) { mutableStateOf<Int?>(null) }

    val daysCount = remember(state.selectedMonth) { AttendanceCalculations.daysInMonth(state.selectedMonth) }

    var sumP = 0
    var sumH = 0
    var sumA = 0
    var sumEff = 0.0
    var sumOt = 0.0
    var sumNet = 0L
    var paidCount = 0
    var paidAmount = 0L
    var unpaidAmount = 0L
    state.workers.forEach { w ->
        val rec = recordMap[AttendanceCalculations.recordId(w.id, state.selectedMonth)]
        val summary = AttendanceCalculations.calculateSummary(rec)
        sumP += summary.present
        sumH += summary.half
        sumA += summary.absent
        sumEff += summary.effectiveDays
        sumOt += summary.totalHours
        sumNet += summary.netSalary
        if (rec?.salaryPaid == true) {
            paidCount++
            paidAmount += summary.netSalary
        } else {
            unpaidAmount += summary.netSalary
        }
    }

    val selectedYear = remember(state.selectedMonth) {
        state.selectedMonth.take(4).takeIf { it.length == 4 && it.all(Char::isDigit) }
            ?: AttendanceCalculations.currentMonthKey().take(4)
    }
    val workerIdSet = remember(state.workers) { state.workers.map { it.id }.toSet() }
    val yearlyPayroll = remember(state.records, workerIdSet, selectedYear) {
        val letters = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
        val shortNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val sumsByMonth = LongArray(12)
        state.records.forEach { rec ->
            if (rec.month.startsWith("$selectedYear-") && rec.workerId in workerIdSet) {
                val mIdx = rec.month.substringAfter("-").toIntOrNull()?.minus(1)
                if (mIdx != null && mIdx in 0..11) {
                    sumsByMonth[mIdx] += AttendanceCalculations.calculateSummary(rec).netSalary.coerceAtLeast(0L)
                }
            }
        }
        (0..11).map { i ->
            val mm = (i + 1).toString().padStart(2, '0')
            YearlyMonthPayroll(
                monthKey = "$selectedYear-$mm",
                shortLetter = letters[i],
                shortName = shortNames[i],
                netTotal = sumsByMonth[i]
            )
        }
    }
    val yearlyTotalNet = remember(yearlyPayroll) { yearlyPayroll.sumOf { it.netTotal } }

    val dayAggregates = remember(state.workers, recordMap, state.selectedMonth, daysCount) {
        val map = mutableMapOf<Int, DayAggregate>()
        for (d in 1..daysCount) {
            var p = 0
            var h = 0
            var a = 0
            var otTotal = 0.0
            var upadTotal = 0.0
            var inCount = 0
            var outCount = 0
            var totalDutyMinutes = 0
            val entries = mutableListOf<DayWorkerEntry>()
            state.workers.forEachIndexed { idx, w ->
                val rec = recordMap[AttendanceCalculations.recordId(w.id, state.selectedMonth)]
                val entry = DayAttendance.fromMap(rec?.days?.get(d.toString()))
                val ot = entry.allTime.toDoubleOrNull() ?: 0.0
                val upad = entry.upad.toDoubleOrNull() ?: 0.0
                val inTime = entry.inTime.trim()
                val outTime = entry.outTime.trim()
                val dutyMins = IstTimeHelper.calculateDurationMinutes(inTime, outTime)
                when (entry.status) {
                    "P" -> p++
                    "½" -> h++
                    "A" -> a++
                }
                otTotal += ot
                upadTotal += upad
                if (inTime.isNotEmpty()) inCount++
                if (outTime.isNotEmpty()) outCount++
                if (dutyMins != null) totalDutyMinutes += dutyMins
                entries.add(
                    DayWorkerEntry(
                        workerId = w.id,
                        name = w.name.ifBlank { "Worker ${idx + 1}" },
                        status = entry.status,
                        otHours = ot,
                        upad = upad,
                        inTime = inTime,
                        outTime = outTime,
                        dutyMinutes = dutyMins
                    )
                )
            }
            map[d] = DayAggregate(
                present = p,
                half = h,
                absent = a,
                otHours = otTotal,
                totalUpad = upadTotal,
                inCount = inCount,
                outCount = outCount,
                totalDutyMinutes = totalDutyMinutes,
                entries = entries
            )
        }
        map
    }

    val totalMarked = sumP + sumH + sumA
    val attendanceRatePct = if (totalMarked > 0) {
        (((sumP + sumH * 0.5) / totalMarked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    } else {
        0
    }

    val fullMonth = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true)
    val shortMonth = remember(state.selectedMonth) {
        AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = false).substringBefore(" ")
    }
    val companyTitle = state.profile.companyName.ifBlank { stringResource(R.string.app_name) }

    // Tap-to-view Day Detail Popup (shown ONLY after clicking a calendar date)
    popupDay?.let { day ->
        val agg = dayAggregates[day] ?: DayAggregate(0, 0, 0, 0.0, 0.0, entries = emptyList())
        CalendarDayDetailDialog(
            dayNum = day,
            monthLabel = shortMonth,
            yearLabel = selectedYear,
            isToday = isCurrentMonth && day == todayDay,
            aggregate = agg,
            onDismiss = { popupDay = null },
            onOpenWorkerCard = { workerId ->
                popupDay = null
                onSelectWorkerAndOpenCard(workerId)
            },
            onOpenAttendanceCard = {
                popupDay = null
                onOpenCard()
            },
            onOpenInOut = {
                popupDay = null
                onOpenInOut()
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEEF2FF), // soft indigo wash
                        Color(0xFFFDF2F8), // soft rose tint
                        Color(0xFFECFEFF)  // soft aqua mint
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
            // ── 1. Rich Gradient Hero Header with Clean Interactive Calendar ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0B1E3B),
                                Color(0xFF1A3A6E),
                                Color(0xFF3B1D5E)
                            )
                        )
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFF43F5E).copy(alpha = 0.38f), Color.Transparent),
                                center = Offset(size.width * 0.94f, size.height * 0.08f),
                                radius = size.width * 0.65f
                            ),
                            center = Offset(size.width * 0.94f, size.height * 0.08f),
                            radius = size.width * 0.65f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF06B6D4).copy(alpha = 0.28f), Color.Transparent),
                                center = Offset(size.width * 0.06f, size.height * 0.88f),
                                radius = size.width * 0.60f
                            ),
                            center = Offset(size.width * 0.06f, size.height * 0.88f),
                            radius = size.width * 0.60f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF10B981).copy(alpha = 0.20f), Color.Transparent),
                                center = Offset(size.width * 0.72f, size.height * 0.76f),
                                radius = size.width * 0.45f
                            ),
                            center = Offset(size.width * 0.72f, size.height * 0.76f),
                            radius = size.width * 0.45f
                        )
                    }
                    .padding(bottom = 18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top Greeting & Action Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isHomeScreen) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(BrandRose, Color(0xFFA855F7))
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = "Dashboard",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        } else {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("dashboard_back_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.16f))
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
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$greeting 👋",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            Text(
                                text = companyTitle,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("dashboard_profile_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        1.8.dp,
                                        Brush.linearGradient(listOf(Color(0xFFFDA4AF), Color(0xFF67E8F9))),
                                        CircleShape
                                    )
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ProfileAvatarCircle(
                                    photoUrl = userPhotoUrl,
                                    email = userEmail,
                                    isGuest = state.isGuestMode,
                                    sizeDp = 31.dp
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.testTag("dashboard_menu_button")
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
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = stringResource(R.string.cd_open_menu),
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Month Switcher + Sync Status Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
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
                                IconButton(onClick = { onShiftMonth(-1) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous Month",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = fullMonth,
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                IconButton(onClick = { onShiftMonth(1) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next Month",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = CircleShape,
                            border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                state.isGuestMode -> Color(0xFFFBBF24)
                                                state.isSynced -> Color(0xFF4ADE80)
                                                else -> Color(0xFF60A5FA)
                                            }
                                        )
                                )
                                Text(
                                    text = when {
                                        state.isGuestMode -> "Offline"
                                        state.isSynced -> "Synced"
                                        else -> "Syncing"
                                    },
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // ── 2. Quick Actions Ribbon (above Calendar) ──
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 6.dp,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.88f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFFFFFFF),
                                            Color(0xFFFDF2F8),
                                            Color(0xFFF0F9FF)
                                        )
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FloatingActionChip(
                                    icon = Icons.Default.CreditCard,
                                    label = "Open Card",
                                    gradient = listOf(DrawerBlueTop, ActionDriveBlue),
                                    onClick = onOpenCard,
                                    modifier = Modifier.weight(1f).testTag("dash_open_card_btn")
                                )
                                FloatingActionChip(
                                    icon = Icons.Default.BarChart,
                                    label = "All Report",
                                    gradient = listOf(Color(0xFF0F766E), ActionReportTeal),
                                    onClick = onOpenReport,
                                    modifier = Modifier.weight(1f).testTag("dash_all_report_btn")
                                )
                                FloatingActionChip(
                                    icon = Icons.Default.PersonAdd,
                                    label = "Add Worker",
                                    gradient = listOf(Color(0xFF15803D), ActionAddGreen),
                                    onClick = onAddWorker,
                                    modifier = Modifier.weight(1f).testTag("dash_add_worker_btn")
                                )
                                FloatingActionChip(
                                    icon = Icons.Default.Print,
                                    label = "Export PDF",
                                    gradient = listOf(BrandRose, Color(0xFF9333EA)),
                                    onClick = onExportPdf,
                                    modifier = Modifier.weight(1f).testTag("dash_export_pdf_btn")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dedicated Daily In / Out Time (IST) Quick Launch Bar (above Calendar)
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.9.dp, Color(0xFF7DD3FC).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0284C7).copy(alpha = 0.42f),
                                        Color(0xFF0D9488).copy(alpha = 0.42f)
                                    )
                                )
                            )
                            .clickable(onClick = onOpenInOut)
                            .testTag("dash_open_inout_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Daily In/Out Time",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Daily In / Out Time",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Indian Standard Time • 12H / 24H",
                                        color = Color(0xFFBAE6FD),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "OPEN →",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.4.sp,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // ── 3. Clean Glassmorphic Calendar (Tap any date to view P/½/A/OT popup!) ──
                    HeroCalendarGlassCard(
                        monthKey = state.selectedMonth,
                        fullMonthLabel = fullMonth,
                        isCurrentMonth = isCurrentMonth,
                        todayDay = todayDay,
                        dayAggregates = dayAggregates,
                        onTapDay = { dayNum -> popupDay = dayNum }
                    )
                }
            }

            // ── 4. Main Gradient Body: Attendance Analytics first, then Yearly Payroll Graph ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Attendance Analytics Donut Card (directly below Calendar)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 4.dp,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color(0xFFE0E7FF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFFFFFF),
                                        Color(0xFFF5F3FF),
                                        Color(0xFFF0FDF4)
                                    )
                                )
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(102.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokePx = 12.dp.toPx()
                                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                    val topLeft = Offset(strokePx / 2f, strokePx / 2f)

                                    drawArc(
                                        color = Color(0xFFE2E8F0),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                    )

                                    if (totalMarked > 0) {
                                        val pSweep = (sumP.toFloat() / totalMarked) * 360f
                                        val hSweep = (sumH.toFloat() / totalMarked) * 360f
                                        val aSweep = (sumA.toFloat() / totalMarked) * 360f
                                        var angle = -90f
                                        if (pSweep > 0f) {
                                            drawArc(
                                                color = StatusPresentGreen,
                                                startAngle = angle,
                                                sweepAngle = pSweep,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                            )
                                            angle += pSweep
                                        }
                                        if (hSweep > 0f) {
                                            drawArc(
                                                color = StatusHalfGold,
                                                startAngle = angle,
                                                sweepAngle = hSweep,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                            )
                                            angle += hSweep
                                        }
                                        if (aSweep > 0f) {
                                            drawArc(
                                                color = StatusAbsentRed,
                                                startAngle = angle,
                                                sweepAngle = aSweep,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                            )
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$attendanceRatePct%",
                                        color = InkDark,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMono
                                    )
                                    Text(
                                        text = "RATE",
                                        color = MutedText,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = "ATTENDANCE ANALYTICS",
                                    color = Color(0xFF7C3AED),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                                DonutLegendRow("Present (P)", sumP, totalMarked, StatusPresentGreen)
                                DonutLegendRow("Half Day (½)", sumH, totalMarked, StatusHalfGold)
                                DonutLegendRow("Absent (A)", sumA, totalMarked, StatusAbsentRed)
                                Text(
                                    text = if (totalMarked > 0) {
                                        "Total Eff. Days: ${AttendanceCalculations.formatNumber(sumEff)}d"
                                    } else {
                                        "Tap a date in calendar to inspect details."
                                    },
                                    color = MutedText,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Yearly Payroll Graph Card (after Attendance Analytics)
                YearlyPayrollGradientCard(
                    yearLabel = selectedYear,
                    selectedMonthKey = state.selectedMonth,
                    yearlyTotal = yearlyTotalNet,
                    selectedMonthNet = sumNet,
                    paidAmount = paidAmount,
                    unpaidAmount = unpaidAmount,
                    paidCount = paidCount,
                    totalWorkers = state.workers.size,
                    otHours = sumOt,
                    months = yearlyPayroll,
                    onSelectMonth = onSelectMonth
                )

                Spacer(modifier = Modifier.height(4.dp))
                DeveloperCreditBadge()
            }
        }
    }
}

@Composable
private fun HeroCalendarGlassCard(
    monthKey: String,
    fullMonthLabel: String,
    isCurrentMonth: Boolean,
    todayDay: Int,
    dayAggregates: Map<Int, DayAggregate>,
    onTapDay: (Int) -> Unit
) {
    val daysCount = remember(monthKey) { AttendanceCalculations.daysInMonth(monthKey) }
    val firstDayOffset = remember(monthKey) {
        val cal = Calendar.getInstance()
        if (AttendanceCalculations.isValidMonthKey(monthKey)) {
            val parts = monthKey.split("-")
            cal.set(Calendar.YEAR, parts[0].toInt())
            cal.set(Calendar.MONTH, parts[1].toInt() - 1)
        }
        cal.set(Calendar.DAY_OF_MONTH, 1)
        (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    }

    val todayShortLabel = remember {
        val cal = Calendar.getInstance()
        val mon = AttendanceCalculations.formatMonthLabel(AttendanceCalculations.currentMonthKey(), full = false)
            .substringBefore(" ")
        "Today: ${cal.get(Calendar.DAY_OF_MONTH)} $mon"
    }

    val totalCells = firstDayOffset + daysCount
    val rowCount = (totalCells + 6) / 7
    val weekdays = remember { listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat") }

    Surface(
        color = Color.White.copy(alpha = 0.11f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("dashboard_calendar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF22C55E), Color(0xFF0D9488))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "ATTENDANCE CALENDAR",
                            color = Color(0xFFFDA4AF),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = fullMonthLabel,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Glowing Today Pill (tapping opens today's detail popup!)
                Surface(
                    color = Color(0xFF16A34A).copy(alpha = 0.28f),
                    shape = CircleShape,
                    border = BorderStroke(0.9.dp, Color(0xFF86EFAC).copy(alpha = 0.65f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            if (isCurrentMonth) onTapDay(todayDay) else onTapDay(1)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.5.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4ADE80))
                        )
                        Text(
                            text = todayShortLabel,
                            color = Color(0xFFDCFCE7),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Weekday Row
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        color = if (idx == 0) Color(0xFFFDA4AF) else Color.White.copy(alpha = 0.66f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(thickness = 0.6.dp, color = Color.White.copy(alpha = 0.14f))

            // Clean Calendar Grid (No permanent P/½/A/OT panel underneath!)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (row in 0 until rowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum < 1 || dayNum > daysCount) {
                                Spacer(modifier = Modifier.weight(1f).height(42.dp))
                            } else {
                                val isToday = isCurrentMonth && dayNum == todayDay
                                val agg = dayAggregates[dayNum]

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onTapDay(dayNum) }
                                        .testTag("calendar_day_$dayNum"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .then(
                                                    if (isToday) {
                                                        Modifier
                                                            .clip(CircleShape)
                                                            .background(
                                                                Brush.linearGradient(
                                                                    listOf(Color(0xFF4ADE80), Color(0xFF16A34A))
                                                                )
                                                            )
                                                            .border(2.dp, Color(0xFFDCFCE7), CircleShape)
                                                    } else {
                                                        Modifier
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                color = when {
                                                    isToday -> Color.White
                                                    col == 0 -> Color(0xFFFDA4AF)
                                                    else -> Color.White.copy(alpha = 0.94f)
                                                },
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                fontFamily = JetBrainsMono
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.height(4.5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (agg != null && agg.hasAnyActivity) {
                                                if (agg.present > 0) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFF4ADE80)))
                                                }
                                                if (agg.half > 0) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFFBBF24)))
                                                }
                                                if (agg.absent > 0) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFFB7185)))
                                                }
                                                if (agg.otHours > 0.0) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFF38BDF8)))
                                                }
                                                if (agg.hasInOut) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFC084FC)))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayDetailDialog(
    dayNum: Int,
    monthLabel: String,
    yearLabel: String,
    isToday: Boolean,
    aggregate: DayAggregate,
    onDismiss: () -> Unit,
    onOpenWorkerCard: (String) -> Unit,
    onOpenAttendanceCard: () -> Unit,
    onOpenInOut: () -> Unit
) {
    var use24Hour by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 14.dp,
            border = BorderStroke(1.dp, Color(0xFFE0E7FF)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp)
                .testTag("calendar_day_detail_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Gradient Dialog Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                if (isToday) {
                                    listOf(Color(0xFF065F46), Color(0xFF059669), Color(0xFF0D9488))
                                } else {
                                    listOf(Color(0xFF0F294A), DrawerBlueTop, Color(0xFF4C1D95))
                                }
                            )
                        )
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isToday) "● TODAY'S ATTENDANCE" else "DAILY ATTENDANCE",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "$dayNum $monthLabel $yearLabel",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (aggregate.totalUpad > 0.0) {
                            Surface(
                                color = Color(0xFFFEE2E2).copy(alpha = 0.22f),
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, Color(0xFFFCA5A5).copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "Adv ${AttendanceCalculations.formatInr(aggregate.totalUpad.toLong())}",
                                    color = Color(0xFFFECACA),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMono,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                        }
                        // 12H / 24H IST Format Toggle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                .clickable { use24Hour = !use24Hour }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("calendar_dialog_time_format_toggle")
                        ) {
                            Text(
                                text = if (use24Hour) "24H" else "12H",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = JetBrainsMono
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("calendar_dialog_close")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Popup Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // P / ½ / A / OT Hrs Stat Row (active = dark solid, zero = light faded)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CalendarDayStatPill(
                            label = "P",
                            value = "${aggregate.present}",
                            activeColor = Color(0xFF047857),
                            isActive = aggregate.present > 0,
                            modifier = Modifier.weight(1f)
                        )
                        CalendarDayStatPill(
                            label = "½",
                            value = "${aggregate.half}",
                            activeColor = Color(0xFFB45309),
                            isActive = aggregate.half > 0,
                            modifier = Modifier.weight(1f)
                        )
                        CalendarDayStatPill(
                            label = "A",
                            value = "${aggregate.absent}",
                            activeColor = Color(0xFFBE123C),
                            isActive = aggregate.absent > 0,
                            modifier = Modifier.weight(1f)
                        )
                        CalendarDayStatPill(
                            label = "OT Hrs",
                            value = "${AttendanceCalculations.formatNumber(aggregate.otHours)}h",
                            activeColor = Color(0xFF1D4ED8),
                            isActive = aggregate.otHours > 0.0,
                            modifier = Modifier.weight(1.25f)
                        )
                    }

                    // Compact IST In/Out Summary Strip (active = deep/dark, none = light/faded)
                    Surface(
                        color = if (aggregate.hasInOut) Color(0xFFEDE9FE) else Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            if (aggregate.hasInOut) 1.dp else 0.75.dp,
                            if (aggregate.hasInOut) Color(0xFF8B5CF6) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = if (aggregate.hasInOut) Color(0xFF4C1D95) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "IST IN/OUT",
                                    color = if (aggregate.hasInOut) Color(0xFF4C1D95) else Color(0xFF94A3B8),
                                    fontSize = 9.5.sp,
                                    fontWeight = if (aggregate.hasInOut) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = if (aggregate.inCount > 0) Color(0xFF047857) else Color(0xFFE2E8F0).copy(alpha = 0.65f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "IN ${aggregate.inCount}",
                                        color = if (aggregate.inCount > 0) Color.White else Color(0xFF94A3B8),
                                        fontSize = 9.5.sp,
                                        fontWeight = if (aggregate.inCount > 0) FontWeight.ExtraBold else FontWeight.Medium,
                                        fontFamily = JetBrainsMono,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    color = if (aggregate.outCount > 0) Color(0xFFBE123C) else Color(0xFFE2E8F0).copy(alpha = 0.65f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "OUT ${aggregate.outCount}",
                                        color = if (aggregate.outCount > 0) Color.White else Color(0xFF94A3B8),
                                        fontSize = 9.5.sp,
                                        fontWeight = if (aggregate.outCount > 0) FontWeight.ExtraBold else FontWeight.Medium,
                                        fontFamily = JetBrainsMono,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                if (aggregate.totalDutyMinutes > 0) {
                                    Surface(
                                        color = Color(0xFF5B21B6),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "Duty ${IstTimeHelper.formatDuration(aggregate.totalDutyMinutes)}",
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = JetBrainsMono,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (aggregate.entries.isEmpty()) {
                        Text(
                            text = "No workers added yet.",
                            color = MutedText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 270.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            aggregate.entries.forEach { row ->
                                val hasStatus = row.status == "P" || row.status == "½" || row.status == "A"
                                val statusBg = when (row.status) {
                                    "P" -> Color(0xFF047857)
                                    "½" -> Color(0xFFB45309)
                                    "A" -> Color(0xFFBE123C)
                                    else -> Color(0xFFF1F5F9)
                                }
                                val statusTextColor = if (hasStatus) Color.White else Color(0xFF94A3B8)
                                val hasOt = row.otHours > 0.0
                                val hasIn = row.inTime.isNotEmpty()
                                val hasOut = row.outTime.isNotEmpty()
                                val hasRowAny = hasStatus || hasOt || hasIn || hasOut || row.upad > 0.0
                                Surface(
                                    color = if (hasRowAny) Color.White else Color(0xFFF8FAFC),
                                    shape = RoundedCornerShape(13.dp),
                                    border = BorderStroke(
                                        if (hasIn || hasOut) 1.dp else 0.75.dp,
                                        when {
                                            hasIn || hasOut -> Color(0xFFA78BFA)
                                            hasRowAny -> Color(0xFFCBD5E1)
                                            else -> Color(0xFFE2E8F0)
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(13.dp))
                                        .clickable { onOpenWorkerCard(row.workerId) }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(statusBg)
                                                    .border(
                                                        1.dp,
                                                        if (hasStatus) statusBg else Color(0xFFE2E8F0),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = row.status.ifBlank { "–" },
                                                    color = statusTextColor,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (hasStatus) FontWeight.ExtraBold else FontWeight.Medium,
                                                    fontFamily = JetBrainsMono
                                                )
                                            }
                                            Text(
                                                text = row.name,
                                                color = if (hasRowAny) InkDark else Color(0xFF64748B),
                                                fontSize = 12.5.sp,
                                                fontWeight = if (hasRowAny) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                color = if (hasOt) Color(0xFF1D4ED8) else Color(0xFFF1F5F9),
                                                shape = CircleShape,
                                                border = if (hasOt) null else BorderStroke(0.6.dp, Color(0xFFE2E8F0))
                                            ) {
                                                Text(
                                                    text = "OT ${AttendanceCalculations.formatNumber(row.otHours)}h",
                                                    color = if (hasOt) Color.White else Color(0xFF94A3B8),
                                                    fontSize = 10.sp,
                                                    fontWeight = if (hasOt) FontWeight.ExtraBold else FontWeight.Medium,
                                                    fontFamily = JetBrainsMono,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                            if (row.upad > 0.0) {
                                                Text(
                                                    text = "₹${AttendanceCalculations.formatNumber(row.upad)}",
                                                    color = Color(0xFFBE123C),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFamily = JetBrainsMono
                                                )
                                            }
                                        }

                                        // Daily IN / OUT Time + Duty Duration Row (present = dark solid, missing = light faded)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 37.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                color = if (hasIn) Color(0xFF047857) else Color(0xFFF1F5F9),
                                                shape = RoundedCornerShape(8.dp),
                                                border = if (hasIn) null else BorderStroke(0.6.dp, Color(0xFFE2E8F0))
                                            ) {
                                                Text(
                                                    text = "IN ${IstTimeHelper.formatTimeDisplay(row.inTime, use24Hour)}",
                                                    color = if (hasIn) Color.White else Color(0xFF94A3B8),
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (hasIn) FontWeight.ExtraBold else FontWeight.Medium,
                                                    fontFamily = JetBrainsMono,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                                )
                                            }
                                            Surface(
                                                color = if (hasOut) Color(0xFFBE123C) else Color(0xFFF1F5F9),
                                                shape = RoundedCornerShape(8.dp),
                                                border = if (hasOut) null else BorderStroke(0.6.dp, Color(0xFFE2E8F0))
                                            ) {
                                                Text(
                                                    text = "OUT ${IstTimeHelper.formatTimeDisplay(row.outTime, use24Hour)}",
                                                    color = if (hasOut) Color.White else Color(0xFF94A3B8),
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (hasOut) FontWeight.ExtraBold else FontWeight.Medium,
                                                    fontFamily = JetBrainsMono,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                                )
                                            }
                                            if (row.dutyMinutes != null) {
                                                Spacer(modifier = Modifier.weight(1f))
                                                Surface(
                                                    color = Color(0xFF4338CA),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = IstTimeHelper.formatDuration(row.dutyMinutes),
                                                        color = Color.White,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontFamily = JetBrainsMono,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Action Row: In / Out Time + Open Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF5F3FF),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFC4B5FD)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenInOut)
                                .testTag("calendar_dialog_open_inout_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = Color(0xFF6D28D9),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "In / Out Time",
                                    color = Color(0xFF5B21B6),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(DrawerBlueTop, ActionDriveBlue, BrandRose)
                                    )
                                )
                                .clickable(onClick = onOpenAttendanceCard)
                                .testTag("calendar_dialog_open_card_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "Open Card",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearlyPayrollGradientCard(
    yearLabel: String,
    selectedMonthKey: String,
    yearlyTotal: Long,
    selectedMonthNet: Long,
    paidAmount: Long,
    unpaidAmount: Long,
    paidCount: Int,
    totalWorkers: Int,
    otHours: Double,
    months: List<YearlyMonthPayroll>,
    onSelectMonth: (String) -> Unit
) {
    val maxNet = remember(months) {
        months.maxOfOrNull { it.netTotal }?.coerceAtLeast(1L) ?: 1L
    }
    val hasAnyData = remember(months) { months.any { it.netTotal > 0L } }
    val selectedMonthData = remember(months, selectedMonthKey) {
        months.firstOrNull { it.monthKey == selectedMonthKey }
    }
    val chartAreaHeight = 96.dp

    Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp,
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("yearly_payroll_graph_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E3A5F),
                            Color(0xFF312E81)
                        )
                    )
                )
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFEC4899).copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                            radius = size.width * 0.55f
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                        radius = size.width * 0.55f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF22D3EE).copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(size.width * 0.08f, size.height * 0.92f),
                            radius = size.width * 0.50f
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.92f),
                        radius = size.width * 0.50f
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$yearLabel YEARLY PAYROLL",
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp
                            )
                            Surface(
                                color = Color(0xFF38BDF8).copy(alpha = 0.24f),
                                shape = CircleShape,
                                border = BorderStroke(0.6.dp, Color(0xFF7DD3FC).copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "JAN–DEC",
                                    color = Color(0xFFBAE6FD),
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AttendanceCalculations.formatInr(yearlyTotal),
                            color = Color.White,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMono,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedMonthData?.shortName ?: "Selected"}: ${AttendanceCalculations.formatInr(selectedMonthNet)}",
                            color = Color(0xFFFDA4AF),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            color = BrandRose.copy(alpha = 0.30f),
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, Color(0xFFFDA4AF).copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "$totalWorkers Staff",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            color = if (totalWorkers > 0 && paidCount == totalWorkers) {
                                Color(0xFF16A34A).copy(alpha = 0.34f)
                            } else {
                                Color(0xFFF59E0B).copy(alpha = 0.28f)
                            },
                            shape = CircleShape,
                            border = BorderStroke(
                                0.7.dp,
                                if (totalWorkers > 0 && paidCount == totalWorkers) {
                                    Color(0xFF86EFAC).copy(alpha = 0.65f)
                                } else {
                                    Color(0xFFFDE68A).copy(alpha = 0.6f)
                                }
                            )
                        ) {
                            Text(
                                text = "Paid $paidCount/$totalWorkers",
                                color = if (totalWorkers > 0 && paidCount == totalWorkers) Color(0xFFBBF7D0) else Color(0xFFFEF3C7),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                }

                // 12-Month Bar + Trend Line Chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chartAreaHeight + 16.dp)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(chartAreaHeight)
                                    .align(Alignment.BottomCenter)
                            ) {
                                val w = size.width
                                val h = size.height
                                val gridColor = Color.White.copy(alpha = 0.11f)
                                drawLine(gridColor, Offset(0f, h * 0.08f), Offset(w, h * 0.08f), strokeWidth = 1f)
                                drawLine(gridColor, Offset(0f, h * 0.50f), Offset(w, h * 0.50f), strokeWidth = 1f)
                                drawLine(Color.White.copy(alpha = 0.24f), Offset(0f, h - 1f), Offset(w, h - 1f), strokeWidth = 1.2f)

                                if (hasAnyData && months.size == 12) {
                                    val stepX = w / 12f
                                    val usableH = h * 0.88f
                                    val path = Path()
                                    val points = months.mapIndexed { idx, m ->
                                        val x = stepX * idx + stepX / 2f
                                        val ratio = (m.netTotal.toFloat() / maxNet.toFloat()).coerceIn(0f, 1f)
                                        val y = h - (ratio * usableH) - if (m.netTotal > 0L) 3.dp.toPx() else 1.dp.toPx()
                                        Offset(x, y)
                                    }
                                    points.forEachIndexed { idx, pt ->
                                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(0xFFFDE68A).copy(alpha = 0.65f),
                                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                    points.forEachIndexed { idx, pt ->
                                        if (months[idx].netTotal > 0L) {
                                            drawCircle(
                                                color = if (months[idx].monthKey == selectedMonthKey) Color.White else Color(0xFFFDE68A),
                                                radius = if (months[idx].monthKey == selectedMonthKey) 3.5.dp.toPx() else 2.3.dp.toPx(),
                                                center = pt
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                months.forEach { m ->
                                    val isSelected = m.monthKey == selectedMonthKey
                                    val ratio = if (m.netTotal > 0L) {
                                        (m.netTotal.toFloat() / maxNet.toFloat()).coerceIn(0.08f, 1f)
                                    } else {
                                        0f
                                    }
                                    val barHeight = if (ratio > 0f) {
                                        chartAreaHeight * (ratio * 0.88f)
                                    } else {
                                        3.5.dp
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(chartAreaHeight + 16.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onSelectMonth(m.monthKey) }
                                            .testTag("payroll_bar_${m.monthKey}"),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        if (m.netTotal > 0L) {
                                            Text(
                                                text = AttendanceCalculations.formatCompactInr(m.netTotal),
                                                color = if (isSelected) Color.White else Color(0xFFE2E8F0),
                                                fontSize = 7.sp,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                fontFamily = JetBrainsMono,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(if (isSelected) 16.dp else 11.dp)
                                                .height(barHeight)
                                                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                                .then(
                                                    when {
                                                        isSelected -> Modifier
                                                            .background(
                                                                Brush.verticalGradient(
                                                                    listOf(Color(0xFFFB7185), BrandRose)
                                                                )
                                                            )
                                                            .border(
                                                                0.9.dp,
                                                                Color.White.copy(alpha = 0.88f),
                                                                RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp)
                                                            )
                                                        m.netTotal > 0L -> Modifier.background(
                                                            Brush.verticalGradient(
                                                                listOf(Color(0xFF4ADE80), Color(0xFF38BDF8))
                                                            )
                                                        )
                                                        else -> Modifier.background(Color.White.copy(alpha = 0.22f))
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        // Tappable Month Labels Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            months.forEach { m ->
                                val isSelected = m.monthKey == selectedMonthKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .clickable { onSelectMonth(m.monthKey) }
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = if (isSelected) BrandRose else Color.Transparent,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = if (isSelected) m.shortName else m.shortLetter,
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.72f),
                                            fontSize = if (isSelected) 7.5.sp else 9.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = if (isSelected) 3.dp else 0.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!hasAnyData) {
                    Text(
                        text = "Tap any month bar to switch. Graph grows with monthly salaries.",
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 9.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(
                    thickness = 0.7.dp,
                    color = Color.White.copy(alpha = 0.16f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DashHeroStat("PAID", AttendanceCalculations.formatInr(paidAmount), Color(0xFF86EFAC), Modifier.weight(1.1f))
                    VerticalDivider(modifier = Modifier.height(26.dp), thickness = 0.7.dp, color = Color.White.copy(alpha = 0.22f))
                    DashHeroStat("UNPAID", AttendanceCalculations.formatInr(unpaidAmount), Color(0xFFFDE68A), Modifier.weight(1.1f))
                    VerticalDivider(modifier = Modifier.height(26.dp), thickness = 0.7.dp, color = Color.White.copy(alpha = 0.22f))
                    DashHeroStat("OT HOURS", "${AttendanceCalculations.formatNumber(otHours)}h", Color(0xFF93C5FD), Modifier.weight(0.9f))
                }
            }
        }
    }
}

@Composable
private fun FloatingActionChip(
    icon: ImageVector,
    label: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }
        Text(
            text = label,
            color = InkDark,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DashHeroStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = JetBrainsMono,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.70f),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val pct = if (total > 0) ((count.toFloat() / total) * 100f).toInt() else 0
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                color = InkDark,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Surface(
            color = color.copy(alpha = 0.12f),
            shape = CircleShape
        ) {
            Text(
                text = "$count ($pct%)",
                color = color,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMono,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun CalendarDayStatPill(
    label: String,
    value: String,
    activeColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isActive) activeColor else Color(0xFFF1F5F9),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (isActive) 1.dp else 0.75.dp,
            color = if (isActive) activeColor else Color(0xFFE2E8F0)
        ),
        shadowElevation = if (isActive) 2.dp else 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = if (isActive) Color.White else Color(0xFF94A3B8),
                fontSize = 13.sp,
                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontFamily = JetBrainsMono,
                maxLines = 1
            )
            Text(
                text = label,
                color = if (isActive) Color.White.copy(alpha = 0.90f) else Color(0xFF94A3B8),
                fontSize = 8.5.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
