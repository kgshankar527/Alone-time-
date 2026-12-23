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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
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
import com.example.data.AttendanceRecord
import com.example.data.DayAttendance
import com.example.data.Worker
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
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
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
    val netShareFraction = if (sumGross > 0L) {
        (sumNet.coerceAtLeast(0L).toFloat() / sumGross.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val fullMonth = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true)
    val companyTitle = state.profile.companyName.ifBlank { stringResource(R.string.app_name) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEEF2F6)),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 26.dp)
        ) {
            // ── 1. Curved Atmospheric Gradient Hero Header ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0F294A), DrawerBlueTop, SlateNavy)
                        )
                    )
                    .drawBehind {
                        // Top-right warm rose orb
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(BrandRose.copy(alpha = 0.36f), Color.Transparent),
                                center = Offset(size.width * 0.94f, size.height * 0.08f),
                                radius = size.width * 0.62f
                            ),
                            center = Offset(size.width * 0.94f, size.height * 0.08f),
                            radius = size.width * 0.62f
                        )
                        // Bottom-left glowing cyan orb
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(size.width * 0.06f, size.height * 0.90f),
                                radius = size.width * 0.56f
                            ),
                            center = Offset(size.width * 0.06f, size.height * 0.90f),
                            radius = size.width * 0.56f
                        )
                        // Subtle mid-right soft violet shimmer
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF818CF8).copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(size.width * 0.68f, size.height * 0.72f),
                                radius = size.width * 0.42f
                            ),
                            center = Offset(size.width * 0.68f, size.height * 0.72f),
                            radius = size.width * 0.42f
                        )
                    }
                    .padding(bottom = 44.dp)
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
                                            listOf(BrandRose, Color(0xFFEC4899))
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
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

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$greeting 👋",
                                color = Color.White.copy(alpha = 0.78f),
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

                        // Circular Google Profile Avatar
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("dashboard_profile_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        1.8.dp,
                                        Brush.linearGradient(listOf(Color(0xFFFDA4AF), Color.White)),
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

                        // Frosted Menu Button
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.testTag("dashboard_menu_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(10.dp)),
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

                    // Month Switcher + Sync Status Pill Row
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
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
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
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f))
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

                    Spacer(modifier = Modifier.height(6.dp))

                    // Executive Payroll Glass Summary Card
                    Surface(
                        color = Color.White.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "MONTHLY NET PAYROLL",
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = AttendanceCalculations.formatInr(sumNet),
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMono
                                    )
                                }
                                Surface(
                                    color = BrandRose.copy(alpha = 0.28f),
                                    shape = CircleShape,
                                    border = BorderStroke(0.8.dp, Color(0xFFFDA4AF).copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Groups,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${metrics.size} Staff",
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Subtle Net vs Advance Visual Spark Bar
                            if (sumGross > 0L) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFCA5A5).copy(alpha = 0.55f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(netShareFraction)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF4ADE80), Color(0xFF38BDF8))
                                                    )
                                                )
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Net ${(netShareFraction * 100).toInt()}% of Gross",
                                            color = Color(0xFF86EFAC),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Advance ${AttendanceCalculations.formatInr(sumUpad)}",
                                            color = Color(0xFFFCA5A5),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                thickness = 0.7.dp,
                                color = Color.White.copy(alpha = 0.16f)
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

            // ── 2. Overlapping Floating Quick Actions Ribbon ──
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .offset(y = (-28).dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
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
                        gradient = listOf(BrandRose, Color(0xFFE11D48)),
                        onClick = onExportPdf,
                        modifier = Modifier.weight(1f).testTag("dash_export_pdf_btn")
                    )
                }
            }

            // ── 3. Main Body Content (shifted cleanly under overlapping bar) ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-14).dp)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Today's Live Snapshot Card
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BrandRose.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Today,
                                        contentDescription = null,
                                        tint = BrandRose,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = if (isCurrentMonth) "TODAY'S SNAPSHOT • DAY $todayDay" else "MONTH SUMMARY",
                                    color = SlateNavy,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp
                                )
                            }
                            if (isCurrentMonth) {
                                Surface(
                                    color = StatusPresentGreen.copy(alpha = 0.12f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "LIVE",
                                        color = StatusPresentGreen,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            if (isCurrentMonth) {
                                SnapshotTile(Icons.Default.CheckCircle, "Present", "${todayCounts[0]}", StatusPresentGreen, Modifier.weight(1f))
                                SnapshotTile(Icons.Default.Schedule, "Half", "${todayCounts[1]}", StatusHalfGold, Modifier.weight(1f))
                                SnapshotTile(Icons.Default.Cancel, "Absent", "${todayCounts[2]}", StatusAbsentRed, Modifier.weight(1f))
                                SnapshotTile(Icons.Default.Groups, "Pending", "${todayCounts[3]}", MutedText, Modifier.weight(1f))
                            } else {
                                SnapshotTile(Icons.Default.CheckCircle, "Present", "$sumP", StatusPresentGreen, Modifier.weight(1f))
                                SnapshotTile(Icons.Default.Schedule, "Half", "$sumH", StatusHalfGold, Modifier.weight(1f))
                                SnapshotTile(Icons.Default.Cancel, "Absent", "$sumA", StatusAbsentRed, Modifier.weight(1f))
                                SnapshotTile(Icons.Default.Today, "Eff. Days", AttendanceCalculations.formatNumber(sumEff), StatusBlue, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Interactive Month Calendar Card (Today highlighted in solid emerald green circle)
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
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 12.dp.toPx()
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                                val trackStroke = Stroke(width = strokePx, cap = StrokeCap.Round)

                                // Soft background track
                                drawArc(
                                    color = Color(0xFFE2E8F0),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = trackStroke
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
                                color = BrandRose,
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
                                    "Mark attendance on a card to see live breakdown."
                                },
                                color = MutedText,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Workers Overview Section Header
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
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        border = BorderStroke(0.75.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenReport)
                    ) {
                        Text(
                            text = "View All →",
                            color = SlateNavy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (metrics.isEmpty()) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(0.9.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp, horizontal = 16.dp),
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
                                text = "Tap 'Add Worker' above to start tracking daily attendance.",
                                color = MutedText,
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        metrics.forEach { w ->
                            DashboardWorkerRowCard(
                                metric = w,
                                maxNet = maxWorkerNet,
                                onClick = { onSelectWorkerAndOpenCard(w.id) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                DeveloperCreditBadge()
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
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.7.dp, color.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                color = color,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMono,
                maxLines = 1
            )
            Text(
                text = label,
                color = color.copy(alpha = 0.88f),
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
            color = color.copy(alpha = 0.10f),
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
private fun DashboardWorkerRowCard(
    metric: DashboardWorkerMetric,
    maxNet: Long,
    onClick: () -> Unit
) {
    val barFraction = (metric.net.coerceAtLeast(0L).toFloat() / maxNet.toFloat()).coerceIn(0f, 1f)
    val initial = metric.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "W"

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                                listOf(DrawerBlueTop, BrandRose)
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = metric.name,
                            color = InkDark,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = "#${metric.card}",
                                color = MutedText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "P:${metric.present}  •  ½:${metric.half}  •  A:${metric.absent}  •  OT:${AttendanceCalculations.formatNumber(metric.otHours)}h",
                        color = MutedText,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = BrandRoseSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.7.dp, BrandRose.copy(alpha = 0.32f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "NET",
                            color = BrandRose.copy(alpha = 0.78f),
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = AttendanceCalculations.formatInr(metric.net),
                            color = StatusNetPurple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMono
                        )
                    }
                }
            }

            // Proportional gradient salary bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = if (barFraction > 0f) barFraction.coerceAtLeast(0.03f) else 0f)
                        .height(5.5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(DrawerBlueTop, ActionDriveBlue, BrandRose)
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
    workers: List<Worker>,
    recordMap: Map<String, AttendanceRecord>,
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
    val weekdays = remember { listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat") }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.5.dp,
        border = BorderStroke(0.85.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_calendar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 13.dp),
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
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF16A34A), StatusPresentGreen)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "MONTHLY CALENDAR",
                            color = BrandRose,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.75.sp
                        )
                        Text(
                            text = fullMonthLabel,
                            color = InkDark,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Glowing Today Pill
                Surface(
                    color = Color(0xFFECFDF5),
                    shape = CircleShape,
                    border = BorderStroke(0.9.dp, Color(0xFF16A34A).copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16A34A))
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

            // Weekday Row
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        color = if (idx == 0) BrandRose else MutedText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(thickness = 0.7.dp, color = Color(0xFFF1F5F9))

            // Calendar Grid
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                for (row in 0 until rowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum < 1 || dayNum > daysCount) {
                                Spacer(modifier = Modifier.weight(1f).height(44.dp))
                            } else {
                                val isToday = isCurrentMonth && dayNum == todayDay
                                val isSelected = dayNum == safeSelected && !isToday
                                val counts = dayStats[dayNum]

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectDay(dayNum) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .then(
                                                    when {
                                                        isToday -> Modifier
                                                            .clip(CircleShape)
                                                            .background(
                                                                Brush.linearGradient(
                                                                    listOf(Color(0xFF22C55E), StatusPresentGreen)
                                                                )
                                                            )
                                                            .border(2.dp, Color(0xFFBBF7D0), CircleShape)
                                                        isSelected -> Modifier
                                                            .clip(CircleShape)
                                                            .background(SlateNavy.copy(alpha = 0.12f))
                                                            .border(1.4.dp, SlateNavy.copy(alpha = 0.6f), CircleShape)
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

            // Selected Day Live Summary Pill
            Surface(
                color = if (isCurrentMonth && safeSelected == todayDay) {
                    Color(0xFFECFDF5)
                } else {
                    Color(0xFFF8FAFC)
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    0.8.dp,
                    if (isCurrentMonth && safeSelected == todayDay) {
                        Color(0xFF22C55E).copy(alpha = 0.40f)
                    } else {
                        Color(0xFFE2E8F0)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isCurrentMonth && safeSelected == todayDay) {
                            "● Today ($safeSelected $shortMonth)"
                        } else {
                            "$safeSelected $shortMonth"
                        },
                        color = if (isCurrentMonth && safeSelected == todayDay) StatusPresentGreen else SlateNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("P:${selectedCounts[0]}", color = StatusPresentGreen, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, fontFamily = JetBrainsMono)
                        Text("½:${selectedCounts[1]}", color = StatusHalfGold, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, fontFamily = JetBrainsMono)
                        Text("A:${selectedCounts[2]}", color = StatusAbsentRed, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, fontFamily = JetBrainsMono)
                    }
                }
            }
        }
    }
}
