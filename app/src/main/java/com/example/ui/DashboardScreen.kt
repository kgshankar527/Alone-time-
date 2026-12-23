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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.ActionAddGreen
import com.example.ui.theme.ActionDriveBlue
import com.example.ui.theme.ActionReportTeal
import com.example.ui.theme.BrandRose
import com.example.ui.theme.BrandRoseSoft
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MutedText
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusHalfGold
import com.example.ui.theme.StatusNetPurple
import com.example.ui.theme.StatusPresentGreen
import java.util.Calendar

private data class DashboardWorkerMetric(
    val id: String,
    val index: Int,
    val name: String,
    val card: String,
    val rate: Double,
    val present: Int,
    val half: Int,
    val absent: Int,
    val effDays: Double,
    val otHours: Double,
    val gross: Long,
    val upad: Long,
    val net: Long
)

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
    isHomeScreen: Boolean = true
) {
    if (!isHomeScreen) {
        BackHandler(onBack = onBack)
    }

    val recordMap = remember(state.records) { state.records.associateBy { it.id } }
    val currentMonthKey = remember { AttendanceCalculations.currentMonthKey() }
    val isCurrentMonth = state.selectedMonth == currentMonthKey
    val todayDay = remember { Calendar.getInstance().get(Calendar.DAY_OF_MONTH) }
    var selectedCalendarDay by remember(state.selectedMonth, isCurrentMonth) {
        mutableIntStateOf(if (isCurrentMonth) todayDay else 1)
    }

    val metrics = remember(state.workers, recordMap, state.selectedMonth) {
        state.workers.mapIndexed { idx, w ->
            val rec = recordMap[AttendanceCalculations.recordId(w.id, state.selectedMonth)]
            val summary = AttendanceCalculations.calculateSummary(rec)
            DashboardWorkerMetric(
                id = w.id,
                index = idx + 1,
                name = w.name.ifBlank { "Worker ${idx + 1}" },
                card = w.card.ifBlank { "-" },
                rate = rec?.rate ?: 0.0,
                present = summary.present,
                half = summary.half,
                absent = summary.absent,
                effDays = summary.effectiveDays,
                otHours = summary.totalHours,
                gross = summary.grossPay,
                upad = summary.totalUpad,
                net = summary.netSalary
            )
        }
    }

    var sumP = 0
    var sumH = 0
    var sumA = 0
    var sumEff = 0.0
    var sumOt = 0.0
    var sumGross = 0L
    var sumUpad = 0L
    var sumNet = 0L
    metrics.forEach { m ->
        sumP += m.present
        sumH += m.half
        sumA += m.absent
        sumEff += m.effDays
        sumOt += m.otHours
        sumGross += m.gross
        sumUpad += m.upad
        sumNet += m.net
    }

    // Today's live status counts across all workers when viewing current month
    val todayCounts = remember(state.workers, recordMap, state.selectedMonth, todayDay, isCurrentMonth) {
        var p = 0
        var h = 0
        var a = 0
        var pending = 0
        if (isCurrentMonth) {
            state.workers.forEach { w ->
                val rec = recordMap[AttendanceCalculations.recordId(w.id, state.selectedMonth)]
                val entry = DayAttendance.fromMap(rec?.days?.get(todayDay.toString()))
                when (entry.status) {
                    "P" -> p++
                    "½" -> h++
                    "A" -> a++
                    else -> pending++
                }
            }
        }
        intArrayOf(p, h, a, pending)
    }

    val totalMarked = sumP + sumH + sumA
    val attendanceRatePct = if (totalMarked > 0) {
        (((sumP + sumH * 0.5) / totalMarked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    } else {
        0
    }
    val maxWorkerNet = remember(metrics) {
        metrics.maxOfOrNull { it.net.coerceAtLeast(0L) }?.coerceAtLeast(1L) ?: 1L
    }

    val fullMonth = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true)
    val companyTitle = state.profile.companyName.ifBlank { stringResource(R.string.app_name) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9)),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // ── 1. Unified Gradient Hero Header ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DrawerBlueTop, SlateNavy, DrawerBlueBottom)
                        )
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(BrandRose.copy(alpha = 0.28f), Color.Transparent),
                                center = Offset(size.width * 0.92f, size.height * 0.12f),
                                radius = size.width * 0.56f
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                            radius = size.width * 0.56f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.18f), Color.Transparent),
                                center = Offset(size.width * 0.08f, size.height * 0.88f),
                                radius = size.width * 0.50f
                            ),
                            center = Offset(size.width * 0.08f, size.height * 0.88f),
                            radius = size.width * 0.50f
                        )
                    }
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isHomeScreen) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(BrandRose, Color(0xFFD9467A))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = "Dashboard",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        } else {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("dashboard_back_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .border(0.75.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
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

                        Spacer(modifier = Modifier.width(6.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dashboard",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = companyTitle,
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Profile Avatar shortcut
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("dashboard_profile_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .border(1.5.dp, Color(0xFFFDA4AF), CircleShape)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ProfileAvatarCircle(
                                    photoUrl = userPhotoUrl,
                                    email = userEmail,
                                    isGuest = state.isGuestMode,
                                    sizeDp = 30.dp
                                )
                            }
                        }

                        // Menu shortcut
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.testTag("dashboard_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(R.string.cd_open_menu),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Month Switcher Glass Pill
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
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
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = fullMonth,
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onShiftMonth(1) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next Month",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Executive Payroll Hero Glass Card
                    Surface(
                        color = Color.White.copy(alpha = 0.11f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "MONTHLY NET PAYROLL",
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = AttendanceCalculations.formatInr(sumNet),
                                        color = Color.White,
                                        fontSize = 25.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMono
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.14f),
                                        shape = CircleShape,
                                        border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.24f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.5.dp)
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
                                                    state.isSynced -> "Cloud Synced"
                                                    else -> "Syncing…"
                                                },
                                                color = Color.White,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${metrics.size} ${if (metrics.size == 1) "Worker" else "Workers"}",
                                        color = Color(0xFFFDA4AF),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            HorizontalDivider(
                                thickness = 0.7.dp,
                                color = Color.White.copy(alpha = 0.18f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DashHeroStat("GROSS PAY", AttendanceCalculations.formatInr(sumGross), Color.White, Modifier.weight(1.1f))
                                VerticalDivider(modifier = Modifier.height(26.dp), thickness = 0.7.dp, color = Color.White.copy(alpha = 0.22f))
                                DashHeroStat("ADVANCE", AttendanceCalculations.formatInr(sumUpad), Color(0xFFFCA5A5), Modifier.weight(1.1f))
                                VerticalDivider(modifier = Modifier.height(26.dp), thickness = 0.7.dp, color = Color.White.copy(alpha = 0.22f))
                                DashHeroStat("OT HOURS", "${AttendanceCalculations.formatNumber(sumOt)}h", Color(0xFF93C5FD), Modifier.weight(0.9f))
                            }
                        }
                    }
                }
            }

            // Signature rose hairline
            HorizontalDivider(thickness = 2.dp, color = BrandRose)

            // ── 2. Body Content ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Today's Snapshot OR Selected Month Overview Strip
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 1.5.dp,
                    border = BorderStroke(0.85.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Today,
                                contentDescription = null,
                                tint = BrandRose,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isCurrentMonth) "TODAY'S ATTENDANCE (DAY $todayDay)" else "MONTH TOTALS",
                                color = SlateNavy,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isCurrentMonth) {
                                SnapshotTile("Present", "${todayCounts[0]}", StatusPresentGreen, Modifier.weight(1f))
                                SnapshotTile("Half", "${todayCounts[1]}", StatusHalfGold, Modifier.weight(1f))
                                SnapshotTile("Absent", "${todayCounts[2]}", StatusAbsentRed, Modifier.weight(1f))
                                SnapshotTile("Unmarked", "${todayCounts[3]}", MutedText, Modifier.weight(1f))
                            } else {
                                SnapshotTile("Present", "$sumP", StatusPresentGreen, Modifier.weight(1f))
                                SnapshotTile("Half", "$sumH", StatusHalfGold, Modifier.weight(1f))
                                SnapshotTile("Absent", "$sumA", StatusAbsentRed, Modifier.weight(1f))
                                SnapshotTile("Eff. Days", AttendanceCalculations.formatNumber(sumEff), StatusBlue, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Interactive Month Calendar Card (Today highlighted in solid green circle)
                DashboardCalendarCard(
                    monthKey = state.selectedMonth,
                    fullMonthLabel = fullMonth,
                    isCurrentMonth = isCurrentMonth,
                    todayDay = todayDay,
                    selectedDay = selectedCalendarDay,
                    workers = state.workers,
                    recordMap = recordMap,
                    onSelectDay = { selectedCalendarDay = it }
                )

                // Attendance Ratio Donut Chart Card
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.85.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(92.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 11.dp.toPx()
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                                val stroke = Stroke(width = strokePx, cap = StrokeCap.Butt)

                                if (totalMarked <= 0) {
                                    drawArc(
                                        color = Color(0xFFE2E8F0),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke
                                    )
                                } else {
                                    val pSweep = (sumP.toFloat() / totalMarked) * 360f
                                    val hSweep = (sumH.toFloat() / totalMarked) * 360f
                                    val aSweep = (sumA.toFloat() / totalMarked) * 360f
                                    var angle = -90f
                                    if (pSweep > 0f) {
                                        drawArc(StatusPresentGreen, angle, pSweep, false, topLeft, arcSize, style = stroke)
                                        angle += pSweep
                                    }
                                    if (hSweep > 0f) {
                                        drawArc(StatusHalfGold, angle, hSweep, false, topLeft, arcSize, style = stroke)
                                        angle += hSweep
                                    }
                                    if (aSweep > 0f) {
                                        drawArc(StatusAbsentRed, angle, aSweep, false, topLeft, arcSize, style = stroke)
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$attendanceRatePct%",
                                    color = InkDark,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = JetBrainsMono
                                )
                                Text(
                                    text = "RATE",
                                    color = MutedText,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ATTENDANCE OVERVIEW",
                                color = BrandRose,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            )
                            DonutLegendRow("Present (P)", "$sumP days", StatusPresentGreen)
                            DonutLegendRow("Half Day (½)", "$sumH days", StatusHalfGold)
                            DonutLegendRow("Absent (A)", "$sumA days", StatusAbsentRed)
                            Text(
                                text = if (totalMarked > 0) {
                                    "Total Eff. Days: ${AttendanceCalculations.formatNumber(sumEff)}"
                                } else {
                                    "Mark attendance on a card to see live analytics."
                                },
                                color = MutedText,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Quick Actions 2x2 Grid
                Text(
                    text = "QUICK ACTIONS",
                    color = BrandRose,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.CreditCard,
                            label = "Open Card",
                            subtitle = "Mark 1–31 sheet",
                            tint = ActionDriveBlue,
                            onClick = onOpenCard,
                            modifier = Modifier.weight(1f).testTag("dash_open_card_btn")
                        )
                        QuickActionCard(
                            icon = Icons.Default.BarChart,
                            label = "All Report",
                            subtitle = "Full salary sheet",
                            tint = ActionReportTeal,
                            onClick = onOpenReport,
                            modifier = Modifier.weight(1f).testTag("dash_all_report_btn")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.PersonAdd,
                            label = "Add Worker",
                            subtitle = "New staff member",
                            tint = ActionAddGreen,
                            onClick = onAddWorker,
                            modifier = Modifier.weight(1f).testTag("dash_add_worker_btn")
                        )
                        QuickActionCard(
                            icon = Icons.Default.Print,
                            label = "Export PDF",
                            subtitle = "Monthly summary",
                            tint = BrandRose,
                            onClick = onExportPdf,
                            modifier = Modifier.weight(1f).testTag("dash_export_pdf_btn")
                        )
                    }
                }

                // Workers Overview List
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WORKERS OVERVIEW",
                        color = BrandRose,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Tap a worker to open card",
                        color = MutedText,
                        fontSize = 10.sp
                    )
                }

                if (metrics.isEmpty()) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.9.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "No workers yet",
                                color = SlateNavy,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap 'Add Worker' above to start tracking attendance.",
                                color = MutedText,
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        metrics.forEach { w ->
                            DashboardWorkerRowCard(
                                metric = w,
                                maxNet = maxWorkerNet,
                                onClick = { onSelectWorkerAndOpenCard(w.id) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                DeveloperCreditBadge()
            }
        }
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
            color = Color.White.copy(alpha = 0.68f),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun SnapshotTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.08f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.65.dp, color.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = color,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMono,
                maxLines = 1
            )
            Text(
                text = label,
                color = color.copy(alpha = 0.85f),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    value: String,
    color: Color
) {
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
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = value,
            color = color,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMono
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 1.5.dp,
        border = BorderStroke(0.85.dp, Color(0xFFE2E8F0)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = InkDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = MutedText,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashboardWorkerRowCard(
    metric: DashboardWorkerMetric,
    maxNet: Long,
    onClick: () -> Unit
) {
    val barFraction = (metric.net.coerceAtLeast(0L).toFloat() / maxNet.toFloat()).coerceIn(0f, 1f)

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 1.5.dp,
        border = BorderStroke(0.85.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(DrawerBlueTop.copy(alpha = 0.14f), BrandRose.copy(alpha = 0.12f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#${metric.index}",
                        color = SlateNavy,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMono
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = metric.name,
                        color = InkDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID: ${metric.card} • P:${metric.present}  ½:${metric.half}  A:${metric.absent}",
                        color = MutedText,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = BrandRoseSoft,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.6.dp, BrandRose.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = AttendanceCalculations.formatInr(metric.net),
                        color = StatusNetPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMono,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                    )
                }
            }

            // Proportional salary bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = if (barFraction > 0f) barFraction.coerceAtLeast(0.03f) else 0f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(DrawerBlueTop, BrandRose)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun DashboardCalendarCard(
    monthKey: String,
    fullMonthLabel: String,
    isCurrentMonth: Boolean,
    todayDay: Int,
    selectedDay: Int,
    workers: List<com.example.data.Worker>,
    recordMap: Map<String, com.example.data.AttendanceRecord>,
    onSelectDay: (Int) -> Unit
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

    // Aggregate P / ½ / A counts per day across all workers for real calendar dots & summary strip
    val dayStats = remember(workers, recordMap, monthKey, daysCount) {
        val map = mutableMapOf<Int, IntArray>()
        for (d in 1..daysCount) {
            var p = 0
            var h = 0
            var a = 0
            workers.forEach { w ->
                val rec = recordMap[AttendanceCalculations.recordId(w.id, monthKey)]
                val entry = DayAttendance.fromMap(rec?.days?.get(d.toString()))
                when (entry.status) {
                    "P" -> p++
                    "½" -> h++
                    "A" -> a++
                }
            }
            if (p > 0 || h > 0 || a > 0) {
                map[d] = intArrayOf(p, h, a)
            }
        }
        map
    }

    val safeSelected = selectedDay.coerceIn(1, daysCount)
    val selectedCounts = dayStats[safeSelected] ?: intArrayOf(0, 0, 0)
    val shortMonth = remember(monthKey) { AttendanceCalculations.formatMonthLabel(monthKey, full = false).substringBefore(" ") }
    val todayShortLabel = remember {
        val cal = Calendar.getInstance()
        val mon = AttendanceCalculations.formatMonthLabel(AttendanceCalculations.currentMonthKey(), full = false)
            .substringBefore(" ")
        "Today: ${cal.get(Calendar.DAY_OF_MONTH)} $mon"
    }

    val totalCells = firstDayOffset + daysCount
    val rowCount = (totalCells + 6) / 7
    val weekdays = remember { listOf("S", "M", "T", "W", "T", "F", "S") }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(0.85.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_calendar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Calendar Header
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
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(StatusPresentGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = StatusPresentGreen,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "CALENDAR",
                            color = BrandRose,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = fullMonthLabel,
                            color = SlateNavy,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Today green badge pill
                Surface(
                    color = StatusPresentGreen.copy(alpha = 0.12f),
                    shape = CircleShape,
                    border = BorderStroke(0.75.dp, StatusPresentGreen.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(StatusPresentGreen)
                        )
                        Text(
                            text = todayShortLabel,
                            color = StatusPresentGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Weekday Labels
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        color = if (idx == 0) BrandRose else MutedText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(thickness = 0.6.dp, color = Color(0xFFF1F5F9))

            // Calendar Grid Rows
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
                                val isSelected = dayNum == safeSelected && !isToday
                                val counts = dayStats[dayNum]

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectDay(dayNum) },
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
                                                    when {
                                                        isToday -> Modifier
                                                            .clip(CircleShape)
                                                            .background(StatusPresentGreen)
                                                            .border(1.5.dp, Color(0xFFBBF7D0), CircleShape)
                                                        isSelected -> Modifier
                                                            .clip(CircleShape)
                                                            .background(SlateNavy.copy(alpha = 0.10f))
                                                            .border(1.2.dp, SlateNavy.copy(alpha = 0.55f), CircleShape)
                                                        else -> Modifier
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                color = when {
                                                    isToday -> Color.White
                                                    isSelected -> SlateNavy
                                                    col == 0 -> BrandRose
                                                    else -> InkDark
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = if (isToday || isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                fontFamily = JetBrainsMono
                                            )
                                        }

                                        // Tiny real attendance status dots
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.height(5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (counts != null) {
                                                if (counts[0] > 0) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(StatusPresentGreen))
                                                }
                                                if (counts[1] > 0) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(StatusHalfGold))
                                                }
                                                if (counts[2] > 0) {
                                                    Box(Modifier.size(4.dp).clip(CircleShape).background(StatusAbsentRed))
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

            // Selected Day Live Summary Bar
            Surface(
                color = if (isCurrentMonth && safeSelected == todayDay) {
                    StatusPresentGreen.copy(alpha = 0.08f)
                } else {
                    Color(0xFFF8FAFC)
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    0.7.dp,
                    if (isCurrentMonth && safeSelected == todayDay) {
                        StatusPresentGreen.copy(alpha = 0.28f)
                    } else {
                        Color(0xFFE2E8F0)
                    }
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
                    Text(
                        text = if (isCurrentMonth && safeSelected == todayDay) {
                            "Today ($safeSelected $shortMonth)"
                        } else {
                            "$safeSelected $shortMonth"
                        },
                        color = if (isCurrentMonth && safeSelected == todayDay) StatusPresentGreen else SlateNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "P:${selectedCounts[0]}",
                            color = StatusPresentGreen,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono
                        )
                        Text(
                            text = "½:${selectedCounts[1]}",
                            color = StatusHalfGold,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono
                        )
                        Text(
                            text = "A:${selectedCounts[2]}",
                            color = StatusAbsentRed,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono
                        )
                    }
                }
            }
        }
    }
}
