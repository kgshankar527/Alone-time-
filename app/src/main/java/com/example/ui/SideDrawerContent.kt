package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddToDrive
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AttendanceCalculations
import com.example.ui.theme.ActionAddGreen
import com.example.ui.theme.ActionBackupForest
import com.example.ui.theme.ActionDeleteRed
import com.example.ui.theme.ActionDriveActiveGreen
import com.example.ui.theme.ActionDriveBlue
import com.example.ui.theme.ActionEditBlue
import com.example.ui.theme.ActionGithubDark
import com.example.ui.theme.ActionHidePurple
import com.example.ui.theme.ActionInstaOrange
import com.example.ui.theme.ActionInstaPink
import com.example.ui.theme.ActionReportTeal
import com.example.ui.theme.ActionResetOrange
import com.example.ui.theme.ActionRestoreNavy
import com.example.ui.theme.ActionShareTeal
import com.example.ui.theme.ActionSignOutAmber
import com.example.ui.theme.ActionWhatsAppGreen
import com.example.ui.theme.ActionWhatsAppInk
import com.example.ui.theme.ActionYouTubeRed
import com.example.ui.theme.BrandRose
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.DrawerHeadingBlue
import com.example.ui.theme.DrawerLabelBlue
import com.example.ui.theme.DrawerSectionBg
import com.example.ui.theme.DrawerSectionBorder
import com.example.ui.theme.SheetPaper
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusPresentGreen

@Composable
fun SideDrawerContent(
    state: AttendanceUiState,
    userEmail: String,
    onClose: () -> Unit,
    onSelectWorker: (String) -> Unit,
    onAddWorker: () -> Unit,
    onEditWorker: () -> Unit,
    onDeleteWorker: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onRateChange: (String) -> Unit,
    onOtRateChange: (String) -> Unit,
    onToggleHideSection: () -> Unit,
    onToggleHideCalc: () -> Unit,
    onPrintPdf: () -> Unit,
    onOpenReport: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onSignOut: () -> Unit,
    onDrivePrimaryClick: () -> Unit,
    onDriveRestoreClick: () -> Unit,
    onDriveDisableClick: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
    onResetMonth: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onShareApp: () -> Unit
) {
    var workerDropdownOpen by remember { mutableStateOf(false) }

    val activeRecord = state.activeRecord
    var rateText by remember(state.selectedWorkerId, state.selectedMonth) {
        mutableStateOf(
            if ((activeRecord?.rate ?: 0.0) > 0.0) AttendanceCalculations.formatNumber(activeRecord!!.rate) else ""
        )
    }
    var otText by remember(state.selectedWorkerId, state.selectedMonth) {
        mutableStateOf(
            if (activeRecord?.useCustomOtRate == true) AttendanceCalculations.formatNumber(activeRecord.otRate) else ""
        )
    }
    LaunchedEffect(activeRecord?.rate) {
        val next = if ((activeRecord?.rate ?: 0.0) > 0.0) AttendanceCalculations.formatNumber(activeRecord!!.rate) else ""
        if (next != rateText && rateText.isEmpty()) rateText = next
    }
    LaunchedEffect(activeRecord?.useCustomOtRate, activeRecord?.otRate) {
        val next = if (activeRecord?.useCustomOtRate == true) AttendanceCalculations.formatNumber(activeRecord.otRate) else ""
        if (next != otText && otText.isEmpty()) otText = next
    }

    val linkInstagram = stringResource(R.string.link_instagram)
    val linkYouTube = stringResource(R.string.link_youtube)
    val linkGithub = stringResource(R.string.link_github)

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp)
            .background(
                Brush.verticalGradient(listOf(DrawerBlueTop, DrawerBlueBottom))
            )
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Drawer Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "⚙️ ${stringResource(R.string.menu_title)}",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = Color(0xFF3B82F6),
                shape = RoundedCornerShape(6.dp)
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_close_menu),
                        tint = Color.White
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.5.dp, color = BrandRose)

        // 1. Worker & Month
        DrawerSectionCard(title = "👷 ${stringResource(R.string.sec_worker_month)}") {
            Text("वर्कर चुनें", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DrawerLabelBlue)
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { workerDropdownOpen = true },
                    color = SheetPaper,
                    border = BorderStroke(1.dp, Color(0xFFCED4DA)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val aw = state.activeWorker
                        Text(
                            text = aw?.name?.ifBlank { "Worker ${state.activeWorkerIndex + 1}" } ?: "Worker 1",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SlateNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = SlateNavy)
                    }
                }
                DropdownMenu(
                    expanded = workerDropdownOpen,
                    onDismissRequest = { workerDropdownOpen = false }
                ) {
                    state.workers.forEachIndexed { idx, w ->
                        val title = w.name.ifBlank { "Worker ${idx + 1} (Blank)" } +
                            if (w.card.isNotBlank()) " (ID: ${w.card})" else ""
                        DropdownMenuItem(
                            text = { Text(title) },
                            onClick = {
                                workerDropdownOpen = false
                                onSelectWorker(w.id)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DrawerSmallActionBtn(
                    icon = Icons.Default.PersonAdd,
                    label = stringResource(R.string.btn_add),
                    bgColor = ActionAddGreen,
                    onClick = onAddWorker,
                    modifier = Modifier.weight(1f).testTag("drawer_add_worker")
                )
                DrawerSmallActionBtn(
                    icon = Icons.Default.Edit,
                    label = stringResource(R.string.btn_edit),
                    bgColor = ActionEditBlue,
                    onClick = onEditWorker,
                    modifier = Modifier.weight(1f).testTag("drawer_edit_worker")
                )
                DrawerSmallActionBtn(
                    icon = Icons.Default.Delete,
                    label = stringResource(R.string.btn_delete),
                    bgColor = ActionDeleteRed,
                    onClick = onDeleteWorker,
                    modifier = Modifier.weight(1f).testTag("drawer_delete_worker")
                )
            }

            // Month switcher
            Text("महीना (Month)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DrawerLabelBlue)
            Surface(
                color = SheetPaper,
                border = BorderStroke(1.dp, Color(0xFFCED4DA)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onShiftMonth(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(
                        text = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateNavy
                    )
                    IconButton(onClick = { onShiftMonth(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(8)
                        rateText = cleaned
                        onRateChange(cleaned)
                    },
                    label = { Text(stringResource(R.string.label_rate_day), fontSize = 10.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SheetPaper,
                        unfocusedContainerColor = SheetPaper
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = otText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(8)
                        otText = cleaned
                        onOtRateChange(cleaned)
                    },
                    label = { Text(stringResource(R.string.label_ot_rate), fontSize = 10.sp) },
                    placeholder = { Text("÷8", fontSize = 10.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SheetPaper,
                        unfocusedContainerColor = SheetPaper
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. Card Controls (mirrors Screenshot 1!)
        DrawerSectionCard(title = "📋 ${stringResource(R.string.sec_card_controls)}") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DrawerPillButton(
                    icon = if (state.profile.sectionHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    label = stringResource(if (state.profile.sectionHidden) R.string.btn_show_section else R.string.btn_hide_section),
                    bgColor = ActionHidePurple,
                    onClick = onToggleHideSection,
                    modifier = Modifier.weight(1f)
                )
                DrawerPillButton(
                    icon = if (state.profile.calcHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    label = stringResource(if (state.profile.calcHidden) R.string.btn_show_calc else R.string.btn_hide_calc),
                    bgColor = SlateNavy,
                    onClick = onToggleHideCalc,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DrawerPillButton(
                    icon = Icons.Default.Print,
                    label = stringResource(R.string.btn_print_pdf),
                    bgColor = BrandRose,
                    onClick = onPrintPdf,
                    modifier = Modifier.weight(1f).testTag("drawer_pdf_button")
                )
                DrawerPillButton(
                    icon = Icons.Default.BarChart,
                    label = stringResource(R.string.btn_all_report),
                    bgColor = ActionReportTeal,
                    onClick = onOpenReport,
                    modifier = Modifier.weight(1f).testTag("drawer_all_report_button")
                )
            }
            DrawerPillButton(
                icon = Icons.Default.Chat,
                label = stringResource(R.string.btn_whatsapp_summary),
                bgColor = ActionWhatsAppGreen,
                contentColor = ActionWhatsAppInk,
                onClick = onShareWhatsApp,
                modifier = Modifier.fillMaxWidth().testTag("drawer_whatsapp_button")
            )
        }

        // 3. Gmail Account & Cloud Sync (mirrors Screenshot 1!)
        DrawerSectionCard(title = "☁️ ${stringResource(R.string.sec_cloud_sync)}") {
            Surface(
                color = Color(0xFFEEF2F6),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = if (state.isSynced) StatusPresentGreen else ActionDriveBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.isSynced) "$userEmail — Cloud से synced" else "$userEmail — जुड़ रहा है…",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateNavy
                    )
                }
            }
            DrawerPillButton(
                icon = Icons.AutoMirrored.Filled.Logout,
                label = stringResource(R.string.sign_out_cta),
                bgColor = ActionSignOutAmber,
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().testTag("drawer_sign_out_button")
            )
        }

        // 4. 3-Month Data & Google Drive Auto Backup (mirrors Screenshot 2!)
        DrawerSectionCard(title = "💾 ${stringResource(R.string.sec_drive_backup)}") {
            Surface(
                color = Color(0xFFEEF2F6),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val retentionText = if (state.prunedCount > 0) {
                    "3 महीने का डेटा सुरक्षित (पुराने ${state.prunedCount} हटाए गए, सक्रिय: ${state.records.size})।"
                } else {
                    "3 महीने का डेटा सुरक्षित रखा जाता है (सक्रिय रिकॉर्ड: ${state.records.size})।"
                }
                Text(
                    text = retentionText,
                    fontSize = 10.5.sp,
                    color = Color(0xFF495057),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }

            Surface(
                color = Color(0xFFEEF2F6),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.driveStatusText,
                    fontSize = 10.5.sp,
                    color = if (state.profile.driveAutoBackup) ActionDriveActiveGreen else Color(0xFF495057),
                    fontWeight = if (state.profile.driveAutoBackup) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }

            // Primary Google Drive Auto Backup Button
            Button(
                onClick = onDrivePrimaryClick,
                enabled = !state.driveBackupInProgress,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.profile.driveAutoBackup && state.driveAuthorized) {
                        ActionDriveActiveGreen
                    } else {
                        ActionDriveBlue
                    },
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("drawer_drive_auto_backup_button")
            ) {
                if (state.driveBackupInProgress) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Backup हो रहा है…", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = if (state.profile.driveAutoBackup) Icons.Default.CloudUpload else Icons.Default.AddToDrive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.profile.driveAutoBackup && state.driveAuthorized) {
                            stringResource(R.string.btn_drive_backup_now)
                        } else {
                            stringResource(R.string.btn_drive_enable)
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Drive Restore + optional disable
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DrawerPillButton(
                    icon = Icons.Default.CloudDownload,
                    label = stringResource(R.string.btn_drive_restore),
                    bgColor = ActionDriveBlue,
                    onClick = onDriveRestoreClick,
                    modifier = Modifier.weight(1f).testTag("drawer_drive_restore_button")
                )
                if (state.profile.driveAutoBackup) {
                    DrawerPillButton(
                        icon = Icons.Default.Close,
                        label = "Auto बंद",
                        bgColor = Color(0xFF64748B),
                        onClick = onDriveDisableClick,
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }

            // Local Backup & Restore
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DrawerPillButton(
                    icon = Icons.Default.Download,
                    label = stringResource(R.string.btn_backup_json),
                    bgColor = ActionBackupForest,
                    onClick = onExportBackupJson,
                    modifier = Modifier.weight(1f)
                )
                DrawerPillButton(
                    icon = Icons.Default.FolderOpen,
                    label = stringResource(R.string.btn_restore_json),
                    bgColor = ActionRestoreNavy,
                    onClick = onImportBackupJson,
                    modifier = Modifier.weight(1f)
                )
            }

            DrawerPillButton(
                icon = Icons.Default.Refresh,
                label = stringResource(R.string.btn_reset_month),
                bgColor = ActionResetOrange,
                onClick = onResetMonth,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = state.lastSavedLabel,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = StatusPresentGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 5. Links & Channels
        DrawerSectionCard(title = "🔗 ${stringResource(R.string.sec_links_channels)}") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = { onOpenUrl(linkInstagram) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .background(
                            Brush.linearGradient(listOf(ActionInstaOrange, ActionInstaPink)),
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Text("Instagram", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                DrawerPillButton(
                    icon = Icons.Default.PlayArrow,
                    label = "YouTube",
                    bgColor = ActionYouTubeRed,
                    onClick = { onOpenUrl(linkYouTube) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DrawerPillButton(
                    icon = Icons.Default.Code,
                    label = "GitHub",
                    bgColor = ActionGithubDark,
                    onClick = { onOpenUrl(linkGithub) },
                    modifier = Modifier.weight(1f)
                )
                DrawerPillButton(
                    icon = Icons.Default.Share,
                    label = "Share App",
                    bgColor = ActionShareTeal,
                    onClick = onShareApp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DrawerSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = DrawerSectionBg.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, DrawerSectionBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DrawerHeadingBlue
            )
            content()
        }
    }
}

@Composable
private fun DrawerPillButton(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    contentColor: Color = Color.White,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DrawerSmallActionBtn(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = Color.White),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(16.dp))
            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
