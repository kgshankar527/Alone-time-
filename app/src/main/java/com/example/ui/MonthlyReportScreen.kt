package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewAgenda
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceCalculations
import com.example.ui.theme.BrandRose
import com.example.ui.theme.BrandRoseSoft
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.ExcelColumnLabel
import com.example.ui.theme.ExcelRowAlt
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerCellBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.SheetPaper
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusHalfGold
import com.example.ui.theme.StatusNetPurple
import com.example.ui.theme.StatusPresentGreen

private enum class ReportViewMode {
    CARDS, TABLE
}

@Composable
fun MonthlyReportScreen(
    state: AttendanceUiState,
    onShiftMonth: (Int) -> Unit,
    onPrintPdf: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleSalaryPaid: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    var viewMode by remember { mutableStateOf(ReportViewMode.CARDS) }

    val recordMap = remember(state.records) { state.records.associateBy { it.id } }

    val rows = remember(state.workers, recordMap, state.selectedMonth) {
        state.workers.mapIndexed { idx, w ->
            val rec = recordMap[AttendanceCalculations.recordId(w.id, state.selectedMonth)]
            val summary = AttendanceCalculations.calculateSummary(rec)
            ReportRowData(
                workerId = w.id,
                index = idx + 1,
                name = w.name.ifBlank { "Worker ${idx + 1}" },
                card = w.card.ifBlank { "-" },
                rate = rec?.rate ?: 0.0,
                present = summary.present,
                half = summary.half,
                absent = summary.absent,
                eff = summary.effectiveDays,
                ot = summary.totalHours,
                gross = summary.grossPay,
                upad = summary.totalUpad,
                net = summary.netSalary,
                sign = rec?.workerSign.orEmpty(),
                salaryPaid = rec?.salaryPaid ?: false,
                salaryPaidDate = rec?.salaryPaidDate.orEmpty()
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
    var paidCount = 0
    rows.forEach { r ->
        sumP += r.present; sumH += r.half; sumA += r.absent
        sumEff += r.eff; sumOt += r.ot
        sumGross += r.gross; sumUpad += r.upad; sumNet += r.net
        if (r.salaryPaid) paidCount++
    }
    val unpaidCount = (rows.size - paidCount).coerceAtLeast(0)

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
                .widthIn(max = 920.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // ── 1. Unified Executive Gradient Hero Header ──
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
                                center = Offset(size.width * 0.90f, size.height * 0.14f),
                                radius = size.width * 0.52f
                            ),
                            center = Offset(size.width * 0.90f, size.height * 0.14f),
                            radius = size.width * 0.52f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.16f), Color.Transparent),
                                center = Offset(size.width * 0.08f, size.height * 0.85f),
                                radius = size.width * 0.45f
                            ),
                            center = Offset(size.width * 0.08f, size.height * 0.85f),
                            radius = size.width * 0.45f
                        )
                    }
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top Bar Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("report_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.15f))
                                    .border(0.75.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(10.dp)),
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
                                text = stringResource(R.string.report_title),
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = companyTitle,
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Sleek PDF Export Pill Button (48.dp touch target)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onPrintPdf)
                                .testTag("report_pdf_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = BrandRose,
                                shape = CircleShape,
                                shadowElevation = 3.dp,
                                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Print,
                                        contentDescription = "Export PDF",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.btn_pdf),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Month Selector Glass Pill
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
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp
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

                    // Executive KPI Glass Summary Card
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
                                        text = "TOTAL NET PAYABLE",
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = AttendanceCalculations.formatInr(sumNet),
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMono
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                    border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.25f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Groups,
                                            contentDescription = null,
                                            tint = Color(0xFFFDA4AF),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${rows.size} ${if (rows.size == 1) "Worker" else "Workers"}",
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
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
                                ReportHeroStatCell(
                                    label = "GROSS PAY",
                                    value = AttendanceCalculations.formatInr(sumGross),
                                    valueColor = Color.White,
                                    modifier = Modifier.weight(1.1f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.height(26.dp),
                                    thickness = 0.7.dp,
                                    color = Color.White.copy(alpha = 0.22f)
                                )
                                ReportHeroStatCell(
                                    label = "ADVANCE",
                                    value = AttendanceCalculations.formatInr(sumUpad),
                                    valueColor = Color(0xFFFCA5A5),
                                    modifier = Modifier.weight(1.1f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.height(26.dp),
                                    thickness = 0.7.dp,
                                    color = Color.White.copy(alpha = 0.22f)
                                )
                                ReportHeroStatCell(
                                    label = "EFF. DAYS",
                                    value = AttendanceCalculations.formatNumber(sumEff),
                                    valueColor = Color(0xFF86EFAC),
                                    modifier = Modifier.weight(0.9f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.height(26.dp),
                                    thickness = 0.7.dp,
                                    color = Color.White.copy(alpha = 0.22f)
                                )
                                ReportHeroStatCell(
                                    label = "PAID / DUE",
                                    value = "$paidCount / $unpaidCount",
                                    valueColor = if (unpaidCount == 0 && rows.isNotEmpty()) Color(0xFF86EFAC) else Color(0xFFFDE68A),
                                    modifier = Modifier.weight(0.95f)
                                )
                            }
                        }
                    }
                }
            }

            // Signature BrandRose Accent Divider
            HorizontalDivider(thickness = 2.dp, color = BrandRose)

            // ── 2. Content Body ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Attendance Breakdown Mini Summary Bar
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 1.5.dp,
                    border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AttendanceMiniStat("Present", "$sumP", StatusPresentGreen)
                        AttendanceMiniStat("Half", "$sumH", StatusHalfGold)
                        AttendanceMiniStat("Absent", "$sumA", StatusAbsentRed)
                        AttendanceMiniStat("OT Hrs", AttendanceCalculations.formatNumber(sumOt), StatusBlue)
                    }
                }

                // View Mode Toggle (Cards vs Excel Table)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "WORKER BREAKDOWN",
                        color = BrandRose,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        color = Color(0xFFE2E8F0),
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ViewToggleChip(
                                icon = Icons.Default.ViewAgenda,
                                label = "Cards",
                                selected = viewMode == ReportViewMode.CARDS,
                                onClick = { viewMode = ReportViewMode.CARDS },
                                modifier = Modifier.testTag("report_mode_cards")
                            )
                            ViewToggleChip(
                                icon = Icons.Default.TableChart,
                                label = "Table",
                                selected = viewMode == ReportViewMode.TABLE,
                                onClick = { viewMode = ReportViewMode.TABLE },
                                modifier = Modifier.testTag("report_mode_table")
                            )
                        }
                    }
                }

                // Animated View Switch
                AnimatedContent(
                    targetState = viewMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ReportViewModeTransition"
                ) { mode ->
                    if (rows.isEmpty()) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.9.dp, Color(0xFFE2E8F0)),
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
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "No workers added yet",
                                    color = SlateNavy,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Add workers from Profile & Settings to see their monthly salary report here.",
                                    color = MutedText,
                                    fontSize = 11.5.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else if (mode == ReportViewMode.CARDS) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { row ->
                                WorkerReportCard(
                                    row = row,
                                    onTogglePaid = { onToggleSalaryPaid(row.workerId) }
                                )
                            }

                            // Grand Total Summary Card
                            Surface(
                                color = BrandRoseSoft,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, BrandRose.copy(alpha = 0.45f)),
                                shadowElevation = 1.5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = stringResource(R.string.report_grand_total),
                                            color = BrandRose,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "Gross ${AttendanceCalculations.formatInr(sumGross)} • Adv ${AttendanceCalculations.formatInr(sumUpad)}",
                                            color = MutedText,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                    Text(
                                        text = AttendanceCalculations.formatInr(sumNet),
                                        color = StatusNetPurple,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMono
                                    )
                                }
                            }
                        }
                    } else {
                        // Horizontally scrollable modern Excel-style table inside rounded card
                        Surface(
                            color = SheetPaper,
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, SlateNavy.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                Column {
                                    // Header row
                                    Row(
                                        modifier = Modifier
                                            .background(SlateNavy)
                                            .height(IntrinsicSize.Min)
                                    ) {
                                        ReportHeaderCell("A", "#", 36.dp)
                                        ReportHeaderCell("B", "Worker Name", 148.dp)
                                        ReportHeaderCell("C", "ID", 58.dp)
                                        ReportHeaderCell("D", "Rate", 66.dp)
                                        ReportHeaderCell("E", "P", 42.dp)
                                        ReportHeaderCell("F", "½", 42.dp)
                                        ReportHeaderCell("G", "A", 42.dp)
                                        ReportHeaderCell("H", "Eff.", 50.dp)
                                        ReportHeaderCell("I", "OT", 50.dp)
                                        ReportHeaderCell("J", "Gross", 80.dp)
                                        ReportHeaderCell("K", "Advance", 78.dp)
                                        ReportHeaderCell("L", "Net Salary", 88.dp)
                                        ReportHeaderCell("M", "Sign", 72.dp)
                                        ReportHeaderCell("N", "Status", 78.dp)
                                    }

                                    // Data rows
                                    rows.forEachIndexed { idx, row ->
                                        val bg = if (idx % 2 == 1) ExcelRowAlt else SheetPaper
                                        Row(
                                            modifier = Modifier
                                                .background(bg)
                                                .height(40.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ReportDataCell(row.index.toString(), 36.dp, InkDark, bold = true)
                                            ReportDataCell(row.name, 148.dp, InkDark, bold = true, alignStart = true)
                                            ReportDataCell(row.card, 58.dp, MutedText)
                                            ReportDataCell("₹${AttendanceCalculations.formatNumber(row.rate)}", 66.dp, InkDark, mono = true)
                                            ReportDataCell("${row.present}", 42.dp, StatusPresentGreen, bold = true, mono = true)
                                            ReportDataCell("${row.half}", 42.dp, StatusHalfGold, bold = true, mono = true)
                                            ReportDataCell("${row.absent}", 42.dp, StatusAbsentRed, bold = true, mono = true)
                                            ReportDataCell(AttendanceCalculations.formatNumber(row.eff), 50.dp, InkDark, bold = true, mono = true)
                                            ReportDataCell(AttendanceCalculations.formatNumber(row.ot), 50.dp, StatusBlue, mono = true)
                                            ReportDataCell(AttendanceCalculations.formatInr(row.gross), 80.dp, InkDark, mono = true)
                                            ReportDataCell(AttendanceCalculations.formatInr(row.upad), 78.dp, StatusAbsentRed, mono = true)
                                            ReportDataCell(AttendanceCalculations.formatInr(row.net), 88.dp, StatusNetPurple, bold = true, mono = true)
                                            ReportDataCell(row.sign, 72.dp, StatusBlue, italic = true)
                                            Box(
                                                modifier = Modifier
                                                    .width(78.dp)
                                                    .fillMaxHeight()
                                                    .border(0.5.dp, LedgerCellBorder.copy(alpha = 0.65f))
                                                    .clickable { onToggleSalaryPaid(row.workerId) }
                                                    .padding(horizontal = 4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    color = if (row.salaryPaid) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                                                    shape = CircleShape,
                                                    border = BorderStroke(
                                                        0.7.dp,
                                                        if (row.salaryPaid) StatusPresentGreen.copy(alpha = 0.5f) else StatusHalfGold.copy(alpha = 0.55f)
                                                    )
                                                ) {
                                                    Text(
                                                        text = if (row.salaryPaid) "Paid" else "Unpaid",
                                                        color = if (row.salaryPaid) StatusPresentGreen else Color(0xFFB45309),
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        HorizontalDivider(thickness = 0.6.dp, color = LedgerCellBorder)
                                    }

                                    // Grand Total row
                                    HorizontalDivider(thickness = 1.5.dp, color = BrandRose.copy(alpha = 0.6f))
                                    Row(
                                        modifier = Modifier
                                            .background(BrandRoseSoft)
                                            .height(40.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ReportDataCell(
                                            stringResource(R.string.report_grand_total),
                                            308.dp,
                                            SlateNavy,
                                            bold = true,
                                            alignEnd = true
                                        )
                                        ReportDataCell("$sumP", 42.dp, StatusPresentGreen, bold = true, mono = true)
                                        ReportDataCell("$sumH", 42.dp, StatusHalfGold, bold = true, mono = true)
                                        ReportDataCell("$sumA", 42.dp, StatusAbsentRed, bold = true, mono = true)
                                        ReportDataCell(AttendanceCalculations.formatNumber(sumEff), 50.dp, InkDark, bold = true, mono = true)
                                        ReportDataCell(AttendanceCalculations.formatNumber(sumOt), 50.dp, StatusBlue, bold = true, mono = true)
                                        ReportDataCell(AttendanceCalculations.formatInr(sumGross), 80.dp, InkDark, bold = true, mono = true)
                                        ReportDataCell(AttendanceCalculations.formatInr(sumUpad), 78.dp, StatusAbsentRed, bold = true, mono = true)
                                        ReportDataCell(AttendanceCalculations.formatInr(sumNet), 88.dp, StatusNetPurple, bold = true, mono = true)
                                        ReportDataCell("-", 72.dp, MutedText, bold = true)
                                        ReportDataCell("$paidCount/${rows.size}", 78.dp, StatusPresentGreen, bold = true, mono = true)
                                    }
                                }
                            }
                        }
                    }
                }

                // Signature Card
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 1.dp,
                    border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = " ",
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp
                            )
                            HorizontalDivider(thickness = 1.dp, color = Color(0xFF475569))
                            Text(
                                text = stringResource(R.string.label_prepared_by),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MutedText,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.profile.authSign.ifBlank { "Sign" },
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = if (state.profile.authSign.isBlank()) Color(0xFF94A3B8) else StatusBlue,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            HorizontalDivider(thickness = 1.dp, color = Color(0xFF475569))
                            Text(
                                text = state.profile.authSignLabel.ifBlank {
                                    stringResource(R.string.label_auth_sign_default)
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp)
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
private fun WorkerReportCard(
    row: ReportRowData,
    onTogglePaid: () -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(
            0.85.dp,
            if (row.salaryPaid) StatusPresentGreen.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Top Row: Index Badge + Name/ID/Rate + Net Salary Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(DrawerBlueTop.copy(alpha = 0.14f), BrandRose.copy(alpha = 0.12f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#${row.index}",
                        color = SlateNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMono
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
                        text = "ID: ${row.card} • ₹${AttendanceCalculations.formatNumber(row.rate)}/day",
                        color = MutedText,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = BrandRoseSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.7.dp, BrandRose.copy(alpha = 0.30f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "NET PAY",
                            color = BrandRose.copy(alpha = 0.8f),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = AttendanceCalculations.formatInr(row.net),
                            color = StatusNetPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMono
                        )
                    }
                }
            }

            // Middle Attendance Stat Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReportMetricPill("P", "${row.present}", StatusPresentGreen, Modifier.weight(1f))
                ReportMetricPill("½", "${row.half}", StatusHalfGold, Modifier.weight(1f))
                ReportMetricPill("A", "${row.absent}", StatusAbsentRed, Modifier.weight(1f))
                ReportMetricPill(
                    "OT",
                    "${AttendanceCalculations.formatNumber(row.ot)}h",
                    StatusBlue,
                    Modifier.weight(1.1f)
                )
            }

            HorizontalDivider(thickness = 0.6.dp, color = Color(0xFFF1F5F9))

            // Bottom Financials Strip + Clickable Paid / Unpaid Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Eff. ${AttendanceCalculations.formatNumber(row.eff)}d",
                            color = SlateNavy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Gross ${AttendanceCalculations.formatInr(row.gross)}",
                            color = InkDark,
                            fontSize = 10.sp,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = buildString {
                            append("Adv -${AttendanceCalculations.formatInr(row.upad)}")
                            if (row.salaryPaid && row.salaryPaidDate.isNotBlank()) {
                                append("  •  Paid ${row.salaryPaidDate}")
                            }
                        },
                        color = if (row.upad > 0) StatusAbsentRed else MutedText,
                        fontSize = 9.5.sp,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePaid),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = if (row.salaryPaid) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                        shape = CircleShape,
                        border = BorderStroke(
                            0.9.dp,
                            if (row.salaryPaid) StatusPresentGreen.copy(alpha = 0.55f) else StatusHalfGold.copy(alpha = 0.65f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (row.salaryPaid) Icons.Default.CheckCircle else Icons.Default.Schedule,
                                contentDescription = if (row.salaryPaid) "Salary Paid" else "Salary Unpaid",
                                tint = if (row.salaryPaid) StatusPresentGreen else Color(0xFFB45309),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (row.salaryPaid) "PAID" else "UNPAID",
                                color = if (row.salaryPaid) StatusPresentGreen else Color(0xFFB45309),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.09f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.6.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label ",
                color = accent.copy(alpha = 0.85f),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMono,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ReportHeroStatCell(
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
private fun AttendanceMiniStat(
    label: String,
    value: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(
                text = value,
                color = InkDark,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMono,
                lineHeight = 13.sp
            )
            Text(
                text = label,
                color = MutedText,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 10.sp
            )
        }
    }
}

@Composable
private fun ViewToggleChip(
    icon: ImageVector,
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
            color = if (selected) SlateNavy else Color.Transparent,
            shape = CircleShape
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) Color.White else MutedText,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    color = if (selected) Color.White else SlateNavy,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private data class ReportRowData(
    val workerId: String,
    val index: Int,
    val name: String,
    val card: String,
    val rate: Double,
    val present: Int,
    val half: Int,
    val absent: Int,
    val eff: Double,
    val ot: Double,
    val gross: Long,
    val upad: Long,
    val net: Long,
    val sign: String,
    val salaryPaid: Boolean,
    val salaryPaidDate: String
)

@Composable
private fun ReportHeaderCell(letter: String, title: String, width: Dp) {
    Column(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, Color(0xFF475B70))
            .padding(vertical = 5.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = letter,
            fontFamily = JetBrainsMono,
            fontSize = 8.sp,
            color = ExcelColumnLabel
        )
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ReportDataCell(
    text: String,
    width: Dp,
    color: Color,
    bold: Boolean = false,
    mono: Boolean = false,
    italic: Boolean = false,
    alignStart: Boolean = false,
    alignEnd: Boolean = false
) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .border(0.5.dp, LedgerCellBorder.copy(alpha = 0.65f))
            .padding(horizontal = 4.dp),
        contentAlignment = when {
            alignStart -> Alignment.CenterStart
            alignEnd -> Alignment.CenterEnd
            else -> Alignment.Center
        }
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.5.sp,
            fontFamily = when {
                italic -> FontFamily.Serif
                mono -> JetBrainsMono
                else -> FontFamily.Default
            },
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = when {
                alignStart -> TextAlign.Start
                alignEnd -> TextAlign.End
                else -> TextAlign.Center
            }
        )
    }
}
