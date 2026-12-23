package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceCalculations
import com.example.data.AttendanceSummary
import com.example.data.DayAttendance
import com.example.ui.theme.BadgePurpleBg
import com.example.ui.theme.BadgePurpleBorder
import com.example.ui.theme.BadgePurpleText
import com.example.ui.theme.BrandRose
import com.example.ui.theme.BrandRoseSoft
import com.example.ui.theme.ExcelColumnLabel
import com.example.ui.theme.ExcelGreen
import com.example.ui.theme.HeaderCharcoal
import com.example.ui.theme.HeaderRoseText
import com.example.ui.theme.InfoGridTint
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerBorder
import com.example.ui.theme.LedgerCellBorder
import com.example.ui.theme.LedgerSubtleBorder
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
fun AttendanceCardScreen(
    state: AttendanceUiState,
    userPhotoUrl: String?,
    userEmail: String,
    onOpenSettings: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenDashboard: () -> Unit = {},
    onEditCompany: () -> Unit,
    onPrevWorker: () -> Unit,
    onNextWorker: () -> Unit,
    onFocusCell: (cellRef: String, value: String) -> Unit,
    onUpdateDay: (dayNumber: Int, entry: DayAttendance, cellRef: String, value: String) -> Unit,
    onEditWorkerSign: () -> Unit,
    onEditAuthSign: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onOpenDashboard)

    val activeWorker = state.activeWorker
    val activeRecord = state.activeRecord
    val summary = state.activeSummary
    val daysCount = remember(state.selectedMonth) {
        AttendanceCalculations.daysInMonth(state.selectedMonth)
    }
    val dayNumbers = remember(daysCount) { (1..daysCount).toList() }
    val watermarkInitials = remember(state.profile.companyName) {
        AttendanceCalculations.getLogoInitials(state.profile.companyName)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        // Card container bounded for tablet readability
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            color = SheetPaper,
            border = BorderStroke(1.5.dp, SlateNavy),
            shape = RoundedCornerShape(4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Dynamic subtle circular watermark matching the HTML card
                WatermarkBackground(
                    initials = watermarkInitials,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 5.dp, vertical = 3.dp)
                ) {
                    // 1. Compact Header with Profile Avatar, Company Name, PRO badge, Address & raised 3-Dots Menu
                    CardHeaderRow(
                        companyName = state.profile.companyName,
                        companyAddr = state.profile.companyAddr,
                        userPhotoUrl = userPhotoUrl,
                        userEmail = userEmail,
                        isGuestMode = state.isGuestMode,
                        onOpenSettings = onOpenSettings,
                        onOpenDashboard = onOpenDashboard,
                        onEditCompany = onEditCompany,
                        onOpenMenu = onOpenMenu
                    )

                    // 2. Compact Worker Switch Arrows Bar
                    WorkerSwitchBar(
                        currentIndex = state.activeWorkerIndex,
                        totalWorkers = state.workers.size.coerceAtLeast(1),
                        workerName = activeWorker?.name.orEmpty(),
                        workerCard = activeWorker?.card.orEmpty(),
                        onPrev = onPrevWorker,
                        onNext = onNextWorker
                    )

                    // 3. Compact Worker Info Grid (hidden when sectionHidden)
                    AnimatedVisibility(visible = !state.profile.sectionHidden) {
                        Column {
                            WorkerInfoGrid(
                                name = activeWorker?.name.orEmpty(),
                                card = activeWorker?.card.orEmpty(),
                                address = activeWorker?.address.orEmpty(),
                                monthLabel = AttendanceCalculations.formatMonthLabel(state.selectedMonth)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }

                    // 4. Attendance Table Header
                    AttendanceTableHeader()

                    // 5. Scrollable 1-31 Attendance Rows (compact rows show more dates!)
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .border(width = 1.dp, color = LedgerBorder)
                            .testTag("attendance_rows_list")
                    ) {
                        items(
                            items = dayNumbers,
                            key = { "${state.selectedWorkerId}_${state.selectedMonth}_$it" }
                        ) { day ->
                            val entry = DayAttendance.fromMap(activeRecord?.days?.get(day.toString()))
                            AttendanceDayRow(
                                dayNumber = day,
                                entry = entry,
                                activeCellRef = state.activeCellRef,
                                isEven = day % 2 == 0,
                                onFocusCell = onFocusCell,
                                onUpdate = { updated, ref, valText ->
                                    onUpdateDay(day, updated, ref, valText)
                                }
                            )
                        }
                    }

                    // 6. Compact Summary Totals & Salary Calculation Grid (6 cells)
                    AnimatedVisibility(visible = !state.profile.sectionHidden && !state.profile.calcHidden) {
                        Column {
                            Spacer(modifier = Modifier.height(2.dp))
                            SummarySectionGrid(summary = summary)
                        }
                    }

                    Spacer(modifier = Modifier.height(1.dp))

                    // 7. Compact Editable Signature Row
                    SignatureRow(
                        workerSign = activeRecord?.workerSign.orEmpty(),
                        workerSignLabel = state.profile.workerSignLabel.ifBlank {
                            stringResource(R.string.label_worker_sign_default)
                        },
                        authSign = state.profile.authSign,
                        authSignLabel = state.profile.authSignLabel.ifBlank {
                            stringResource(R.string.label_auth_sign_default)
                        },
                        onWorkerSignClick = onEditWorkerSign,
                        onAuthSignClick = onEditAuthSign
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    DeveloperCreditBadge()
                }
            }
        }
    }
}

@Composable
fun WatermarkBackground(
    initials: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.28f
        val center = Offset(size.width / 2f, size.height * 0.50f)
        rotate(degrees = -18f, pivot = center) {
            drawCircle(
                color = Color(0x13B03060),
                radius = radius,
                center = center,
                style = Stroke(width = 12.dp.toPx())
            )
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    color = android.graphics.Color.argb(19, 176, 48, 96)
                    textSize = radius * 0.62f
                    typeface = android.graphics.Typeface.create(
                        android.graphics.Typeface.DEFAULT,
                        android.graphics.Typeface.BOLD
                    )
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                val baseline = center.y - (paint.descent() + paint.ascent()) / 2f
                drawText(initials, center.x, baseline, paint)
            }
        }
    }
}

@Composable
private fun CardHeaderRow(
    companyName: String,
    companyAddr: String,
    userPhotoUrl: String?,
    userEmail: String,
    isGuestMode: Boolean,
    onOpenSettings: () -> Unit,
    onOpenDashboard: () -> Unit,
    onEditCompany: () -> Unit,
    onOpenMenu: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Circular Google profile photo / guest avatar opening SettingsScreen
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("open_profile_settings")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .border(1.5.dp, BrandRose.copy(alpha = 0.75f), CircleShape)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileAvatarCircle(
                        photoUrl = userPhotoUrl,
                        email = userEmail,
                        isGuest = isGuestMode,
                        sizeDp = 32.dp
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onEditCompany)
                    .testTag("edit_company_header"),
                color = HeaderCharcoal,
                shape = RoundedCornerShape(5.dp),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = companyName.ifBlank { stringResource(R.string.company_name_hint) },
                            color = HeaderRoseText,
                            fontSize = 12.5.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Surface(
                            color = BadgePurpleBg,
                            border = BorderStroke(0.8.dp, BadgePurpleBorder),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.badge_pro),
                                color = BadgePurpleText,
                                fontSize = 7.5.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 0.5.dp)
                            )
                        }
                    }
                    Text(
                        text = companyAddr.ifBlank { stringResource(R.string.company_addr_hint) },
                        color = Color(0xFFE5E5E5),
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick Dashboard shortcut button (48.dp touch target)
            RaisedIconBoxButton(
                icon = Icons.Default.Dashboard,
                contentDescription = "Open Dashboard",
                bgColor = Color(0xFFEFF6FF),
                iconTint = SlateNavy,
                borderColor = Color(0xFFBFDBFE),
                visualSize = 32.dp,
                iconSize = 17.dp,
                cornerRadius = 7.dp,
                onClick = onOpenDashboard,
                modifier = Modifier.testTag("open_dashboard_button")
            )

            // Compact raised 3D menu button (48.dp touch target)
            RaisedIconBoxButton(
                icon = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.cd_open_menu),
                bgColor = Color(0xFFF1F3F5),
                iconTint = SlateNavy,
                borderColor = Color(0xFFCED4DA),
                visualSize = 32.dp,
                iconSize = 18.dp,
                cornerRadius = 7.dp,
                onClick = onOpenMenu,
                modifier = Modifier.testTag("open_menu_button")
            )
        }
        HorizontalDivider(thickness = 1.5.dp, color = BrandRose)
    }
}

@Composable
private fun WorkerSwitchBar(
    currentIndex: Int,
    totalWorkers: Int,
    workerName: String,
    workerCard: String,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val label = buildString {
        append("${currentIndex + 1}/$totalWorkers — ")
        append(workerName.ifBlank { "Worker ${currentIndex + 1}" })
        if (workerCard.isNotBlank()) append(" • ID:$workerCard")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        RaisedIconBoxButton(
            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_prev_worker),
            bgColor = SlateNavy,
            visualSize = 30.dp,
            iconSize = 18.dp,
            cornerRadius = 6.dp,
            onClick = onPrev,
            modifier = Modifier.testTag("prev_worker_button")
        )

        Surface(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 30.dp),
            color = SummaryTint,
            border = BorderStroke(1.dp, Color(0xFFCED4DA)),
            shape = RoundedCornerShape(5.dp),
            shadowElevation = 1.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        RaisedIconBoxButton(
            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.cd_next_worker),
            bgColor = SlateNavy,
            visualSize = 30.dp,
            iconSize = 18.dp,
            cornerRadius = 6.dp,
            onClick = onNext,
            modifier = Modifier.testTag("next_worker_button")
        )
    }
}

@Composable
private fun WorkerInfoGrid(
    name: String,
    card: String,
    address: String,
    monthLabel: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InfoGridTint)
            .border(1.dp, LedgerBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            InfoCell(
                label = stringResource(R.string.label_name),
                value = name.ifBlank { "______" },
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(LedgerSubtleBorder)
            )
            InfoCell(
                label = stringResource(R.string.label_id),
                value = card.ifBlank { "____" },
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(thickness = 1.dp, color = LedgerSubtleBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            InfoCell(
                label = stringResource(R.string.label_address),
                value = address.ifBlank { "______" },
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(LedgerSubtleBorder)
            )
            InfoCell(
                label = stringResource(R.string.label_month),
                value = monthLabel,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun InfoCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 8.5.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = MutedText
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = value,
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            fontWeight = FontWeight.Bold,
            color = InkDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AttendanceTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateNavy)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell(letter = "A", title = stringResource(R.string.col_date), modifier = Modifier.weight(0.12f))
        VerticalHeaderDivider()
        HeaderCell(letter = "B", title = stringResource(R.string.col_pa), modifier = Modifier.weight(0.21f))
        VerticalHeaderDivider()
        HeaderCell(letter = "C", title = stringResource(R.string.col_all_time), modifier = Modifier.weight(0.20f))
        VerticalHeaderDivider()
        HeaderCell(letter = "D", title = stringResource(R.string.col_upad), modifier = Modifier.weight(0.24f))
        VerticalHeaderDivider()
        HeaderCell(letter = "E", title = stringResource(R.string.col_sign), modifier = Modifier.weight(0.23f))
    }
}

@Composable
private fun HeaderCell(letter: String, title: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 2.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = letter,
            fontSize = 7.sp,
            color = ExcelColumnLabel,
            lineHeight = 8.sp,
            fontFamily = JetBrainsMono
        )
        Text(
            text = title,
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VerticalHeaderDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(Color(0xFF475B70))
    )
}

@Composable
private fun AttendanceDayRow(
    dayNumber: Int,
    entry: DayAttendance,
    activeCellRef: String,
    isEven: Boolean,
    onFocusCell: (String, String) -> Unit,
    onUpdate: (DayAttendance, String, String) -> Unit
) {
    var statusMenuOpen by remember { mutableStateOf(false) }

    var allTimeText by remember(dayNumber) { mutableStateOf(entry.allTime) }
    var upadText by remember(dayNumber) { mutableStateOf(entry.upad) }
    var signText by remember(dayNumber) { mutableStateOf(entry.sign) }

    LaunchedEffect(entry.allTime) { if (entry.allTime != allTimeText) allTimeText = entry.allTime }
    LaunchedEffect(entry.upad) { if (entry.upad != upadText) upadText = entry.upad }
    LaunchedEffect(entry.sign) { if (entry.sign != signText) signText = entry.sign }

    val rowBg = if (isEven) Color(0xCCFAFAFA) else Color(0xCCFFFFFF)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(rowBg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // A: Date
            Box(
                modifier = Modifier
                    .weight(0.12f)
                    .fillMaxHeight()
                    .background(Color(0xE8F1F3F5))
                    .clickable { onFocusCell("A$dayNumber", dayNumber.toString().padStart(2, '0')) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayNumber.toString().padStart(2, '0'),
                    fontFamily = JetBrainsMono,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            }

            CellDivider()

            // B: P / A / ½ dropdown
            val bRef = "B$dayNumber"
            val statusColor = when (entry.status) {
                "P" -> StatusPresentGreen
                "A" -> StatusAbsentRed
                "½" -> StatusHalfGold
                else -> InkDark
            }
            Box(
                modifier = Modifier
                    .weight(0.21f)
                    .fillMaxHeight()
                    .then(
                        if (activeCellRef == bRef) Modifier.border(1.5.dp, ExcelGreen) else Modifier
                    )
                    .clickable {
                        onFocusCell(bRef, entry.status)
                        statusMenuOpen = true
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = entry.status,
                        color = statusColor,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Select attendance status for day $dayNumber",
                        tint = if (entry.status.isBlank()) MutedText else statusColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }

                DropdownMenu(
                    expanded = statusMenuOpen,
                    onDismissRequest = { statusMenuOpen = false }
                ) {
                    listOf("" to "Blank", "P" to "P — Present", "A" to "A — Absent", "½" to "½ — Half Day")
                        .forEach { (code, label) ->
                            val itemColor = when (code) {
                                "P" -> StatusPresentGreen
                                "A" -> StatusAbsentRed
                                "½" -> StatusHalfGold
                                else -> MutedText
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        color = itemColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                onClick = {
                                    statusMenuOpen = false
                                    val updated = entry.copy(status = code)
                                    onUpdate(updated, bRef, code)
                                }
                            )
                        }
                }
            }

            CellDivider()

            // C: All Time (OT Hours)
            val cRef = "C$dayNumber"
            GridInputCell(
                value = allTimeText,
                placeholder = "-",
                keyboardType = KeyboardType.Decimal,
                isFocused = activeCellRef == cRef,
                modifier = Modifier.weight(0.20f),
                onFocus = { onFocusCell(cRef, allTimeText) },
                onValueChange = { raw ->
                    val cleaned = raw.filter { it.isDigit() || it == '.' }.take(6)
                    allTimeText = cleaned
                    onUpdate(entry.copy(allTime = cleaned), cRef, cleaned)
                }
            )

            CellDivider()

            // D: Advance (₹)
            val dRef = "D$dayNumber"
            GridInputCell(
                value = upadText,
                placeholder = "-",
                keyboardType = KeyboardType.Number,
                isFocused = activeCellRef == dRef,
                modifier = Modifier.weight(0.24f),
                onFocus = { onFocusCell(dRef, upadText) },
                onValueChange = { raw ->
                    val cleaned = raw.filter { it.isDigit() || it == '.' }.take(8)
                    upadText = cleaned
                    onUpdate(entry.copy(upad = cleaned), dRef, cleaned)
                }
            )

            CellDivider()

            // E: Sign
            val eRef = "E$dayNumber"
            GridInputCell(
                value = signText,
                placeholder = "",
                keyboardType = KeyboardType.Text,
                isFocused = activeCellRef == eRef,
                modifier = Modifier.weight(0.23f),
                onFocus = { onFocusCell(eRef, signText) },
                onValueChange = { raw ->
                    val cleaned = raw.take(20)
                    signText = cleaned
                    onUpdate(entry.copy(sign = cleaned), eRef, cleaned)
                }
            )
        }
        HorizontalDivider(thickness = 1.dp, color = LedgerCellBorder)
    }
}

@Composable
private fun GridInputCell(
    value: String,
    placeholder: String,
    keyboardType: KeyboardType,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
    onFocus: () -> Unit,
    onValueChange: (String) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .then(if (isFocused) Modifier.border(1.5.dp, ExcelGreen) else Modifier)
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            cursorBrush = SolidColor(ExcelGreen),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                color = InkDark,
                fontSize = 12.sp,
                fontFamily = if (keyboardType == KeyboardType.Text) FontFamily.Default else JetBrainsMono,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (it.isFocused) onFocus() },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
private fun CellDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(LedgerCellBorder)
    )
}

@Composable
private fun SummarySectionGrid(summary: AttendanceSummary) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LedgerBorder)
    ) {
        // Row 1: Present (P), Half (½), All Time
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SummaryTint)
                .height(IntrinsicSize.Min)
        ) {
            SummaryMetricCell(
                label = stringResource(R.string.sum_present),
                value = summary.present.toString(),
                valueColor = StatusPresentGreen,
                modifier = Modifier.weight(1f)
            )
            CellDivider()
            SummaryMetricCell(
                label = stringResource(R.string.sum_half),
                value = summary.half.toString(),
                valueColor = StatusHalfGold,
                modifier = Modifier.weight(1f)
            )
            CellDivider()
            SummaryMetricCell(
                label = stringResource(R.string.sum_all_time),
                value = AttendanceCalculations.formatNumber(summary.totalHours),
                valueColor = StatusBlue,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(thickness = 1.dp, color = LedgerBorder)
        // Row 2: Gross Pay, Advance (-), Net Salary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandRoseSoft)
                .height(IntrinsicSize.Min)
        ) {
            SummaryMetricCell(
                label = stringResource(R.string.sum_gross_pay),
                value = AttendanceCalculations.formatInr(summary.grossPay),
                valueColor = StatusBlue,
                modifier = Modifier.weight(1f)
            )
            CellDivider()
            SummaryMetricCell(
                label = stringResource(R.string.sum_upad),
                value = AttendanceCalculations.formatInr(summary.totalUpad),
                valueColor = StatusAbsentRed,
                modifier = Modifier.weight(1f)
            )
            CellDivider()
            SummaryMetricCell(
                label = stringResource(R.string.sum_net_salary),
                value = AttendanceCalculations.formatInr(summary.netSalary),
                valueColor = StatusNetPurple,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 2.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 8.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontSize = 10.5.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun SignatureRow(
    workerSign: String,
    workerSignLabel: String,
    authSign: String,
    authSignLabel: String,
    onWorkerSignClick: () -> Unit,
    onAuthSignClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SignatureBlock(
            value = workerSign,
            label = workerSignLabel,
            onClick = onWorkerSignClick,
            modifier = Modifier.weight(1f)
        )
        SignatureBlock(
            value = authSign,
            label = authSignLabel,
            onClick = onAuthSignClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SignatureBlock(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = value.ifBlank { "Sign" },
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontSize = 11.5.sp,
            lineHeight = 13.sp,
            fontWeight = if (value.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
            color = if (value.isBlank()) Color(0xFF9CA3AF) else StatusBlue,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        HorizontalDivider(thickness = 1.dp, color = Color(0xFF333333))
        Text(
            text = label,
            fontSize = 8.5.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF444444),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}
