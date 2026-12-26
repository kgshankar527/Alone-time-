package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceCalculations
import com.example.ui.theme.ActionHidePurple
import com.example.ui.theme.ActionReportTeal
import com.example.ui.theme.ActionWhatsAppGreen
import com.example.ui.theme.ActionWhatsAppInk
import com.example.ui.theme.BrandRose
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedText
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusPresentGreen

/**
 * Executive Side Drawer focused on Card Controls and quick export actions.
 * Matches the visual language of SettingsScreen with a deep navy gradient shell,
 * ambient radial glow, live active-worker snapshot strip, crisp card rows,
 * and an anchored developer credit footer.
 */
@Composable
fun SideDrawerContent(
    state: AttendanceUiState,
    onClose: () -> Unit,
    onToggleHideSection: () -> Unit,
    onToggleHideCalc: () -> Unit,
    onPrintPdf: () -> Unit,
    onOpenReport: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenDashboard: () -> Unit = {},
    onOpenInOut: () -> Unit = {}
) {
    val activeWorker = state.activeWorker
    val summary = state.activeSummary
    val shortMonth = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = false)
    val drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(292.dp),
        shape = drawerShape,
        color = Color.Transparent,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .clip(drawerShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DrawerBlueTop, SlateNavy, DrawerBlueBottom)
                    )
                )
                .drawBehind {
                    // Ambient top-right rose glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(BrandRose.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * 0.92f, size.height * 0.06f),
                            radius = size.width * 0.72f
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.06f),
                        radius = size.width * 0.72f
                    )
                    // Ambient mid-left cool blue sheen
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.05f, size.height * 0.34f),
                            radius = size.width * 0.65f
                        ),
                        center = Offset(size.width * 0.05f, size.height * 0.34f),
                        radius = size.width * 0.65f
                    )
                }
                .safeDrawingPadding()
        ) {
            // ── 1. Brand Header (Anchored Top) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BrandRose, Color(0xFFD9467A))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FactCheck,
                        contentDescription = stringResource(R.string.cd_app_logo),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = Color.White,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.sec_card_controls).uppercase(),
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp,
                        maxLines = 1
                    )
                }

                IconButton(onClick = onClose) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close_menu),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Signature hairline rose accent divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                BrandRose.copy(alpha = 0.95f),
                                Color.White.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // ── 2. Scrollable Middle Content ──
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Active Worker Snapshot Glass Card
                Surface(
                    color = Color.White.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeWorker?.name?.ifBlank { "Unnamed Worker" }
                                        ?: "No Worker Selected",
                                    color = Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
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
                                            state.isGuestMode -> "Offline • $shortMonth"
                                            state.isSynced -> "Synced • $shortMonth"
                                            else -> "Syncing • $shortMonth"
                                        },
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.7.dp,
                            color = Color.White.copy(alpha = 0.15f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DrawerStatCell(
                                label = "PRESENT",
                                value = summary.present.toString(),
                                valueColor = Color(0xFF86EFAC),
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier.height(26.dp),
                                thickness = 0.7.dp,
                                color = Color.White.copy(alpha = 0.18f)
                            )
                            DrawerStatCell(
                                label = "HALF / ABS",
                                value = "${summary.half}/${summary.absent}",
                                valueColor = Color(0xFFFDE68A),
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier.height(26.dp),
                                thickness = 0.7.dp,
                                color = Color.White.copy(alpha = 0.18f)
                            )
                            DrawerStatCell(
                                label = "NET PAY",
                                value = AttendanceCalculations.formatInr(summary.netSalary),
                                valueColor = Color.White,
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                    }
                }

                // Quick Dashboard Shortcut Card
                Surface(
                    color = Color.White.copy(alpha = 0.97f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.9.dp, BrandRose.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenDashboard)
                        .testTag("drawer_open_dashboard_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(DrawerBlueTop, BrandRose)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Dashboard,
                                contentDescription = "Open Dashboard",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dashboard",
                                color = InkDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "Live stats, charts & quick actions",
                                color = MutedText,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = BrandRose,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Quick Daily In/Out Time (IST) Shortcut Card
                Surface(
                    color = Color.White.copy(alpha = 0.97f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.9.dp, Color(0xFF0891B2).copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenInOut)
                        .testTag("drawer_open_inout_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0284C7), Color(0xFF10B981))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Open In/Out Time",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "In / Out Time (IST)",
                                color = InkDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "Daily punch log • 12H / 24H",
                                color = MutedText,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Section 1: Display Controls Card
                DrawerSectionGroup(title = "DISPLAY OPTIONS") {
                    val sectionShown = !state.profile.sectionHidden
                    DrawerToggleRow(
                        icon = if (sectionShown) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        iconTint = ActionHidePurple,
                        title = stringResource(
                            if (state.profile.sectionHidden) R.string.btn_show_section else R.string.btn_hide_section
                        ),
                        subtitle = if (sectionShown) "Header & info visible" else "Compact grid view",
                        badgeLabel = if (sectionShown) "SHOWN" else "HIDDEN",
                        isActive = sectionShown,
                        activeColor = ActionHidePurple,
                        onClick = onToggleHideSection
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 58.dp, end = 12.dp),
                        thickness = 0.6.dp,
                        color = Color(0xFFE2E8F0)
                    )
                    val calcShown = !state.profile.calcHidden
                    DrawerToggleRow(
                        icon = if (calcShown) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        iconTint = SlateNavy,
                        title = stringResource(
                            if (state.profile.calcHidden) R.string.btn_show_calc else R.string.btn_hide_calc
                        ),
                        subtitle = if (calcShown) "Totals & salary visible" else "Summary hidden",
                        badgeLabel = if (calcShown) "SHOWN" else "HIDDEN",
                        isActive = calcShown,
                        activeColor = SlateNavy,
                        onClick = onToggleHideCalc
                    )
                }

                // Section 2: Reports & Export Card
                DrawerSectionGroup(title = "REPORTS & EXPORT") {
                    DrawerActionRow(
                        icon = Icons.Default.Print,
                        iconTint = BrandRose,
                        title = stringResource(R.string.btn_print_pdf),
                        subtitle = "A4 attendance card PDF",
                        onClick = onPrintPdf,
                        modifier = Modifier.testTag("drawer_pdf_button")
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 58.dp, end = 12.dp),
                        thickness = 0.6.dp,
                        color = Color(0xFFE2E8F0)
                    )
                    DrawerActionRow(
                        icon = Icons.Default.BarChart,
                        iconTint = ActionReportTeal,
                        title = stringResource(R.string.btn_all_report),
                        subtitle = "All workers salary sheet",
                        onClick = onOpenReport,
                        modifier = Modifier.testTag("drawer_all_report_button")
                    )
                }

                // Featured WhatsApp Quick Share Card
                Surface(
                    color = Color(0xFFECFDF5),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ActionWhatsAppGreen.copy(alpha = 0.55f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onShareWhatsApp)
                        .testTag("drawer_whatsapp_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ActionWhatsAppGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.btn_whatsapp_summary),
                                color = ActionWhatsAppInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Send card image summary",
                                color = StatusPresentGreen,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = StatusPresentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Direct clickable Profile & Settings shortcut card
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenSettings)
                        .testTag("drawer_open_settings_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandRose.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Open Profile & Settings",
                                tint = Color(0xFFFDA4AF),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Profile & Settings",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Sync, Backup, Lock & Workers",
                                color = Color.White.copy(alpha = 0.76f),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.80f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // ── 3. Anchored Footer ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Attendance Card • v1.0",
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.4.sp
                )
                DeveloperCreditBadge(darkBackground = true)
            }
        }
    }
}

@Composable
private fun DrawerStatCell(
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.68f),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun DrawerSectionGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
        Surface(
            color = Color.White.copy(alpha = 0.97f),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 2.dp,
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.60f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

@Composable
private fun DrawerToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeLabel: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = InkDark,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = MutedText,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Surface(
            color = if (isActive) activeColor.copy(alpha = 0.12f) else Color(0xFFF1F5F9),
            shape = CircleShape,
            border = BorderStroke(
                0.7.dp,
                if (isActive) activeColor.copy(alpha = 0.35f) else Color(0xFFCBD5E1)
            )
        ) {
            Text(
                text = badgeLabel,
                color = if (isActive) activeColor else MutedText,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
            )
        }
    }
}

@Composable
private fun DrawerActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = InkDark,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = MutedText,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp)
        )
    }
}
