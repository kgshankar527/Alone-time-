package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.ExcelColumnLabel
import com.example.ui.theme.ExcelRowAlt
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerBorder
import com.example.ui.theme.LedgerCellBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.SheetPaper
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusHalfGold
import com.example.ui.theme.StatusNetPurple
import com.example.ui.theme.StatusPresentGreen
import com.example.ui.theme.SummaryTint

@Composable
fun MonthlyReportScreen(
    state: AttendanceUiState,
    onShiftMonth: (Int) -> Unit,
    onPrintPdf: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val recordMap = remember(state.records) { state.records.associateBy { it.id } }
    val watermarkInitials = remember(state.profile.companyName) {
        AttendanceCalculations.getLogoInitials(state.profile.companyName)
    }

    var sumP = 0
    var sumH = 0
    var sumA = 0
    var sumEff = 0.0
    var sumOt = 0.0
    var sumGross = 0L
    var sumUpad = 0L
    var sumNet = 0L

    val rows = remember(state.workers, recordMap, state.selectedMonth) {
        state.workers.mapIndexed { idx, w ->
            val rec = recordMap[AttendanceCalculations.recordId(w.id, state.selectedMonth)]
            val summary = AttendanceCalculations.calculateSummary(rec)
            ReportRowData(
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
                sign = rec?.workerSign.orEmpty()
            )
        }
    }
    rows.forEach { r ->
        sumP += r.present; sumH += r.half; sumA += r.absent
        sumEff += r.eff; sumOt += r.ot
        sumGross += r.gross; sumUpad += r.upad; sumNet += r.net
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            color = SheetPaper,
            border = BorderStroke(1.5.dp, SlateNavy),
            shape = RoundedCornerShape(4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                WatermarkBackground(
                    initials = watermarkInitials,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp)
                ) {
                    // Header Banner
                    Surface(
                        color = SummaryTint,
                        border = BorderStroke(1.dp, Color(0xFFDEE2E6)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = BrandRose
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.report_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SlateNavy
                                    )
                                    Text(
                                        text = "महीना: ${AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = SheetPaper,
                                    border = BorderStroke(1.dp, Color(0xFFCED4DA)),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        IconButton(onClick = { onShiftMonth(-1) }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                contentDescription = "Previous Month"
                                            )
                                        }
                                        Text(
                                            text = AttendanceCalculations.formatMonthLabel(state.selectedMonth),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = SlateNavy
                                        )
                                        IconButton(onClick = { onShiftMonth(1) }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                contentDescription = "Next Month"
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = onPrintPdf,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandRose),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("report_pdf_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Print,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.btn_pdf))
                                }

                                Button(
                                    onClick = onBack,
                                    colors = ButtonDefaults.buttonColors(containerColor = SlateNavy),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("report_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.btn_back))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    ExcelFormulaToolbar(
                        cellRef = "A1",
                        formulaText = "Monthly Salary Sheet"
                    )

                    // Horizontally scrollable report table
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, LedgerBorder)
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
                                ReportHeaderCell("D", "Rate", 64.dp)
                                ReportHeaderCell("E", "P", 42.dp)
                                ReportHeaderCell("F", "½", 42.dp)
                                ReportHeaderCell("G", "A", 42.dp)
                                ReportHeaderCell("H", "Eff.", 50.dp)
                                ReportHeaderCell("I", "OT", 50.dp)
                                ReportHeaderCell("J", "Gross", 78.dp)
                                ReportHeaderCell("K", "उपादेयता", 76.dp)
                                ReportHeaderCell("L", "Net Salary", 86.dp)
                                ReportHeaderCell("M", "Sign", 72.dp)
                            }

                            // Data rows
                            rows.forEachIndexed { idx, row ->
                                val bg = if (idx % 2 == 1) ExcelRowAlt else SheetPaper
                                Row(
                                    modifier = Modifier
                                        .background(bg)
                                        .height(34.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ReportDataCell(row.index.toString(), 36.dp, InkDark, bold = true)
                                    ReportDataCell(row.name, 148.dp, InkDark, bold = true, alignStart = true)
                                    ReportDataCell(row.card, 58.dp, InkDark)
                                    ReportDataCell("₹${AttendanceCalculations.formatNumber(row.rate)}", 64.dp, InkDark, mono = true)
                                    ReportDataCell("${row.present}", 42.dp, StatusPresentGreen, bold = true, mono = true)
                                    ReportDataCell("${row.half}", 42.dp, StatusHalfGold, bold = true, mono = true)
                                    ReportDataCell("${row.absent}", 42.dp, StatusAbsentRed, bold = true, mono = true)
                                    ReportDataCell(AttendanceCalculations.formatNumber(row.eff), 50.dp, InkDark, bold = true, mono = true)
                                    ReportDataCell(AttendanceCalculations.formatNumber(row.ot), 50.dp, StatusBlue, mono = true)
                                    ReportDataCell(AttendanceCalculations.formatInr(row.gross), 78.dp, InkDark, mono = true)
                                    ReportDataCell(AttendanceCalculations.formatInr(row.upad), 76.dp, StatusAbsentRed, mono = true)
                                    ReportDataCell(AttendanceCalculations.formatInr(row.net), 86.dp, StatusNetPurple, bold = true, mono = true)
                                    ReportDataCell(row.sign, 72.dp, StatusBlue, italic = true)
                                }
                                HorizontalDivider(thickness = 1.dp, color = LedgerCellBorder)
                            }

                            // Grand Total row
                            HorizontalDivider(thickness = 1.5.dp, color = LedgerBorder)
                            Row(
                                modifier = Modifier
                                    .background(BrandRoseSoft)
                                    .height(38.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ReportDataCell(
                                    stringResource(R.string.report_grand_total),
                                    306.dp,
                                    SlateNavy,
                                    bold = true,
                                    alignEnd = true
                                )
                                ReportDataCell("$sumP", 42.dp, StatusPresentGreen, bold = true, mono = true)
                                ReportDataCell("$sumH", 42.dp, StatusHalfGold, bold = true, mono = true)
                                ReportDataCell("$sumA", 42.dp, StatusAbsentRed, bold = true, mono = true)
                                ReportDataCell(AttendanceCalculations.formatNumber(sumEff), 50.dp, InkDark, bold = true, mono = true)
                                ReportDataCell(AttendanceCalculations.formatNumber(sumOt), 50.dp, StatusBlue, bold = true, mono = true)
                                ReportDataCell(AttendanceCalculations.formatInr(sumGross), 78.dp, InkDark, bold = true, mono = true)
                                ReportDataCell(AttendanceCalculations.formatInr(sumUpad), 76.dp, StatusAbsentRed, bold = true, mono = true)
                                ReportDataCell(AttendanceCalculations.formatInr(sumNet), 86.dp, StatusNetPurple, bold = true, mono = true)
                                ReportDataCell("-", 72.dp, MutedText, bold = true)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Prepared By / Authorized Signature
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                fontSize = 13.sp
                            )
                            HorizontalDivider(thickness = 1.dp, color = Color(0xFF333333))
                            Text(
                                text = stringResource(R.string.label_prepared_by),
                                fontSize = 10.sp,
                                color = MutedText,
                                modifier = Modifier.padding(top = 2.dp)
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
                                color = if (state.profile.authSign.isBlank()) Color(0xFF9CA3AF) else StatusBlue,
                                fontSize = 13.sp
                            )
                            HorizontalDivider(thickness = 1.dp, color = Color(0xFF333333))
                            Text(
                                text = state.profile.authSignLabel.ifBlank {
                                    stringResource(R.string.label_auth_sign_default)
                                },
                                fontSize = 10.sp,
                                color = MutedText,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ReportRowData(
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
    val sign: String
)

@Composable
private fun ReportHeaderCell(letter: String, title: String, width: Dp) {
    Column(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, Color(0xFF475B70))
            .padding(vertical = 4.dp, horizontal = 2.dp),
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
            .border(0.5.dp, LedgerCellBorder)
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
