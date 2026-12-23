package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddToDrive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLockConfig
import com.example.data.AttendanceCalculations
import com.example.data.Worker
import com.example.ui.theme.ActionDeleteRed
import com.example.ui.theme.ActionDriveActiveGreen
import com.example.ui.theme.ActionDriveBlue
import com.example.ui.theme.ActionInstaPink
import com.example.ui.theme.ActionSignOutAmber
import com.example.ui.theme.ActionYouTubeRed
import com.example.ui.theme.BrandRose
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedText
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusPresentGreen
import com.example.ui.theme.SummaryTint

@Composable
fun SettingsScreen(
    state: AttendanceUiState,
    userEmail: String,
    userPhotoUrl: String?,
    lastSignInLabel: String,
    appLockConfig: AppLockConfig,
    biometricAvailable: Boolean,
    onBack: () -> Unit,
    onOpenLogin: () -> Unit,
    onSwitchAccount: () -> Unit,
    onSignOut: () -> Unit,
    onSelectWorker: (String) -> Unit,
    onAddWorker: () -> Unit,
    onEditWorker: () -> Unit,
    onDeleteWorker: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onUpdateRates: (rate: String, otRate: String) -> Unit,
    onCloudSyncNow: () -> Unit,
    onDrivePrimaryClick: () -> Unit,
    onDriveRestoreClick: () -> Unit,
    onDriveDisableClick: () -> Unit,
    onEnableAppLock: () -> Unit,
    onDisableAppLock: () -> Unit,
    onChangeAppLockPin: () -> Unit,
    onToggleAppLockBiometric: () -> Unit,
    onLockAppNow: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
    onShareApk: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onResetMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showWorkerPicker by remember { mutableStateOf(false) }
    var showMonthDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }

    val linkInstagram = stringResource(R.string.link_instagram)
    val linkYouTube = stringResource(R.string.link_youtube)
    val linkGithub = stringResource(R.string.link_github)

    val activeWorker = state.activeWorker
    val activeRecord = state.activeRecord
    val rateLabel = buildString {
        val r = activeRecord?.rate ?: 0.0
        append("Rate: ₹${if (r > 0.0) AttendanceCalculations.formatNumber(r) else "0"}")
        append(" • OT: ")
        if (activeRecord?.useCustomOtRate == true) {
            append("₹${AttendanceCalculations.formatNumber(activeRecord.otRate)}/hr")
        } else {
            append("Auto (÷8)")
        }
    }
    val shortMonth = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = false)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9)),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Unified Gradient Hero Header (Back Bar + Large Avatar + Status Pills + Quick Stats)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DrawerBlueTop, SlateNavy, DrawerBlueBottom)
                        )
                    )
                    .padding(bottom = 18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top bar row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RaisedIconBoxButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            bgColor = Color.White.copy(alpha = 0.16f),
                            borderColor = Color.White.copy(alpha = 0.25f),
                            visualSize = 32.dp,
                            iconSize = 18.dp,
                            onClick = onBack,
                            modifier = Modifier.testTag("settings_back_button")
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.menu_title),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = CircleShape,
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = "v1.0",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Centered circular avatar with double ring accent
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .border(
                                    width = 2.dp,
                                    brush = Brush.linearGradient(
                                        listOf(BrandRose.copy(alpha = 0.9f), Color.White.copy(alpha = 0.9f))
                                    ),
                                    shape = CircleShape
                                )
                                .padding(3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ProfileAvatarCircle(
                                photoUrl = userPhotoUrl,
                                email = userEmail,
                                isGuest = state.isGuestMode,
                                sizeDp = 64.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (state.isGuestMode) "Guest Mode" else userEmail,
                            color = Color.White,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = when {
                                state.isGuestMode -> "Local Storage • Sign in anytime for Cloud Sync"
                                else -> "Last Login: $lastSignInLabel"
                            },
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Subtle live status chips row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroStatusChip(
                                label = when {
                                    state.isGuestMode -> "Offline Mode"
                                    state.isSynced -> "Cloud Synced"
                                    else -> "Connecting…"
                                },
                                dotColor = when {
                                    state.isGuestMode -> Color(0xFFFBBF24)
                                    state.isSynced -> Color(0xFF4ADE80)
                                    else -> Color(0xFF60A5FA)
                                }
                            )
                            HeroStatusChip(
                                label = if (!state.isGuestMode && state.profile.driveAutoBackup) {
                                    "Drive Backup On"
                                } else {
                                    "Drive Optional"
                                },
                                dotColor = if (!state.isGuestMode && state.profile.driveAutoBackup) {
                                    Color(0xFF4ADE80)
                                } else {
                                    Color(0xFFCBD5E1)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Compact 3-column mini stats glass strip
                        Surface(
                            color = Color.White.copy(alpha = 0.11f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeroStatCell(
                                    label = "WORKERS",
                                    value = state.workers.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.height(26.dp),
                                    thickness = 0.75.dp,
                                    color = Color.White.copy(alpha = 0.24f)
                                )
                                HeroStatCell(
                                    label = "MONTH",
                                    value = shortMonth,
                                    modifier = Modifier.weight(1.2f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.height(26.dp),
                                    thickness = 0.75.dp,
                                    color = Color.White.copy(alpha = 0.24f)
                                )
                                HeroStatCell(
                                    label = "APP LOCK",
                                    value = if (appLockConfig.enabled) "ON" else "OFF",
                                    valueColor = if (appLockConfig.enabled) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom subtle accent strip under hero
            HorizontalDivider(thickness = 2.dp, color = BrandRose)

            // Grouped elevated text-row cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Account & Login Log
                SettingsSectionCard(title = "ACCOUNT & LOGIN LOG") {
                    if (state.isGuestMode) {
                        SettingsTextRow(
                            icon = Icons.AutoMirrored.Filled.Login,
                            title = "Sign in with Google / Gmail",
                            subtitle = "Enable Cloud Sync and Google Drive Backup",
                            iconTint = ActionDriveBlue,
                            badgeText = "Recommended",
                            badgeColor = ActionDriveBlue,
                            onClick = onOpenLogin,
                            testTag = "settings_login_row",
                            showDivider = false
                        )
                    } else {
                        SettingsTextRow(
                            icon = Icons.Default.History,
                            title = "Login Log (Last Login)",
                            subtitle = "$userEmail • $lastSignInLabel",
                            iconTint = SlateNavy,
                            onClick = onSwitchAccount
                        )
                        SettingsTextRow(
                            icon = Icons.Default.SwitchAccount,
                            title = "Switch Gmail Account",
                            subtitle = "Open separate private data for another account",
                            iconTint = ActionDriveBlue,
                            onClick = onSwitchAccount,
                            testTag = "settings_switch_account_row",
                            showDivider = false
                        )
                    }
                }

                // 2. Worker & Month
                SettingsSectionCard(title = "WORKER & MONTH") {
                    SettingsTextRow(
                        icon = Icons.Default.People,
                        title = "Select Worker",
                        subtitle = activeWorker?.name?.ifBlank { "Worker ${state.activeWorkerIndex + 1}" } ?: "Worker 1",
                        iconTint = Color(0xFF0F766E),
                        badgeText = "${state.activeWorkerIndex + 1}/${state.workers.size.coerceAtLeast(1)}",
                        badgeColor = Color(0xFF0F766E),
                        onClick = { showWorkerPicker = true }
                    )
                    SettingsTextRow(
                        icon = Icons.Default.PersonAdd,
                        title = "Add Worker",
                        iconTint = StatusPresentGreen,
                        onClick = onAddWorker,
                        testTag = "settings_add_worker_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.Edit,
                        title = "Edit Worker",
                        subtitle = activeWorker?.name?.ifBlank { "Current Worker" },
                        iconTint = ActionDriveBlue,
                        onClick = onEditWorker,
                        testTag = "settings_edit_worker_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.Delete,
                        title = "Remove Worker",
                        iconTint = ActionDeleteRed,
                        onClick = onDeleteWorker,
                        testTag = "settings_delete_worker_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.CalendarMonth,
                        title = "Change Month",
                        subtitle = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true),
                        iconTint = Color(0xFF6366F1),
                        onClick = { showMonthDialog = true },
                        testTag = "settings_change_month_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.CurrencyRupee,
                        title = "Salary & OT Rate",
                        subtitle = rateLabel,
                        iconTint = Color(0xFFD97706),
                        onClick = { showRateDialog = true },
                        testTag = "settings_salary_rate_row",
                        showDivider = false
                    )
                }

                // 3. Cloud Sync & Google Drive
                SettingsSectionCard(title = "CLOUD SYNC & GOOGLE DRIVE") {
                    SettingsTextRow(
                        icon = Icons.Default.CloudDone,
                        title = "Cloud Sync",
                        subtitle = if (state.isGuestMode) "Off (Local Mode — Sign in to enable)" else if (state.isSynced) "Active — Tap to sync now" else "Connecting…",
                        iconTint = if (state.isSynced && !state.isGuestMode) StatusPresentGreen else ActionDriveBlue,
                        badgeText = if (state.isGuestMode) "Off" else if (state.isSynced) "Active" else null,
                        badgeColor = if (state.isSynced && !state.isGuestMode) StatusPresentGreen else MutedText,
                        onClick = onCloudSyncNow
                    )
                    SettingsTextRow(
                        icon = Icons.Default.AddToDrive,
                        title = if (state.profile.driveAutoBackup && !state.isGuestMode) {
                            "Backup to Google Drive Now"
                        } else {
                            "Enable Google Drive Auto Backup"
                        },
                        subtitle = state.driveStatusText,
                        iconTint = if (state.profile.driveAutoBackup && !state.isGuestMode) ActionDriveActiveGreen else ActionDriveBlue,
                        badgeText = if (state.profile.driveAutoBackup && !state.isGuestMode) "Auto" else null,
                        badgeColor = ActionDriveActiveGreen,
                        onClick = onDrivePrimaryClick,
                        testTag = "settings_drive_backup_row",
                        showDivider = true
                    )
                    SettingsTextRow(
                        icon = Icons.Default.CloudDownload,
                        title = "Restore from Google Drive",
                        iconTint = ActionDriveBlue,
                        onClick = onDriveRestoreClick,
                        showDivider = !state.isGuestMode && state.profile.driveAutoBackup
                    )
                    if (!state.isGuestMode && state.profile.driveAutoBackup) {
                        SettingsTextRow(
                            icon = Icons.Default.LockOpen,
                            title = "Disable Drive Auto Backup",
                            iconTint = MutedText,
                            onClick = onDriveDisableClick,
                            showDivider = false
                        )
                    }
                }

                // 4. App Lock (Optional)
                SettingsSectionCard(title = "APP LOCK (OPTIONAL)") {
                    if (!appLockConfig.enabled) {
                        SettingsTextRow(
                            icon = Icons.Default.Lock,
                            title = "Enable App Lock (PIN / Fingerprint)",
                            subtitle = "Off — you can use the app without a lock",
                            iconTint = SlateNavy,
                            badgeText = "Off",
                            badgeColor = MutedText,
                            onClick = onEnableAppLock,
                            testTag = "settings_enable_lock_row",
                            showDivider = false
                        )
                    } else {
                        SettingsTextRow(
                            icon = Icons.Default.Edit,
                            title = "Change App Lock PIN",
                            subtitle = if (appLockConfig.biometricEnabled && biometricAvailable) "PIN + Fingerprint active" else "4-digit PIN active",
                            iconTint = StatusPresentGreen,
                            badgeText = "Active",
                            badgeColor = StatusPresentGreen,
                            onClick = onChangeAppLockPin
                        )
                        if (biometricAvailable) {
                            SettingsTextRow(
                                icon = Icons.Default.Fingerprint,
                                title = if (appLockConfig.biometricEnabled) "Disable Fingerprint Unlock" else "Enable Fingerprint Unlock",
                                iconTint = ActionDriveBlue,
                                onClick = onToggleAppLockBiometric
                            )
                        }
                        SettingsTextRow(
                            icon = Icons.Default.Lock,
                            title = "Lock App Now",
                            iconTint = SlateNavy,
                            onClick = onLockAppNow
                        )
                        SettingsTextRow(
                            icon = Icons.Default.LockOpen,
                            title = "Disable App Lock",
                            iconTint = ActionDeleteRed,
                            onClick = onDisableAppLock,
                            showDivider = false
                        )
                    }
                }

                // 5. Local Storage Backup / Restore
                SettingsSectionCard(title = "LOCAL BACKUP / RESTORE") {
                    SettingsTextRow(
                        icon = Icons.Default.Download,
                        title = "Save Local Backup (JSON)",
                        subtitle = state.lastSavedLabel,
                        iconTint = Color(0xFF0284C7),
                        onClick = onExportBackupJson
                    )
                    SettingsTextRow(
                        icon = Icons.Default.FolderOpen,
                        title = "Restore Local Backup",
                        iconTint = Color(0xFF0F766E),
                        onClick = onImportBackupJson,
                        showDivider = false
                    )
                }

                // 6. Share, Social Media & GitHub
                SettingsSectionCard(title = "SHARE, SOCIAL MEDIA & GITHUB") {
                    SettingsTextRow(
                        icon = Icons.Default.Share,
                        title = "Share APK",
                        subtitle = "Send the APK file directly to friends",
                        iconTint = Color(0xFF0F766E),
                        onClick = onShareApk,
                        testTag = "settings_share_apk_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.Person,
                        title = "Instagram",
                        iconTint = ActionInstaPink,
                        onClick = { onOpenUrl(linkInstagram) }
                    )
                    SettingsTextRow(
                        icon = Icons.Default.PlayArrow,
                        title = "YouTube",
                        iconTint = ActionYouTubeRed,
                        onClick = { onOpenUrl(linkYouTube) }
                    )
                    SettingsTextRow(
                        icon = Icons.Default.Code,
                        title = "GitHub",
                        iconTint = SlateNavy,
                        onClick = { onOpenUrl(linkGithub) },
                        showDivider = false
                    )
                }

                // 7. Account & Reset (always at the very end)
                SettingsSectionCard(
                    title = "ACCOUNT & RESET",
                    borderColor = Color(0xFFFECACA),
                    titleColor = ActionDeleteRed
                ) {
                    if (state.isGuestMode) {
                        SettingsTextRow(
                            icon = Icons.AutoMirrored.Filled.Login,
                            title = "Log Out / Open Google Sign-In",
                            titleColor = ActionSignOutAmber,
                            iconTint = ActionSignOutAmber,
                            onClick = onOpenLogin,
                            testTag = "settings_logout_row"
                        )
                    } else {
                        SettingsTextRow(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = "Log Out",
                            subtitle = userEmail,
                            titleColor = ActionSignOutAmber,
                            iconTint = ActionSignOutAmber,
                            onClick = onSignOut,
                            testTag = "settings_logout_row"
                        )
                    }
                    SettingsTextRow(
                        icon = Icons.Default.Refresh,
                        title = "Reset Month Data",
                        subtitle = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true),
                        titleColor = ActionDeleteRed,
                        iconTint = ActionDeleteRed,
                        onClick = onResetMonth,
                        testTag = "settings_reset_row",
                        showDivider = false
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                DeveloperCreditBadge()
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }

    if (showWorkerPicker) {
        SelectWorkerDialog(
            workers = state.workers,
            selectedWorkerId = state.selectedWorkerId,
            onSelect = {
                showWorkerPicker = false
                onSelectWorker(it)
            },
            onDismiss = { showWorkerPicker = false }
        )
    }

    if (showMonthDialog) {
        ChangeMonthDialog(
            monthKey = state.selectedMonth,
            onShiftMonth = onShiftMonth,
            onDismiss = { showMonthDialog = false }
        )
    }

    if (showRateDialog) {
        EditSalaryRatesDialog(
            initialRate = if ((activeRecord?.rate ?: 0.0) > 0.0) AttendanceCalculations.formatNumber(activeRecord!!.rate) else "",
            initialOtRate = if (activeRecord?.useCustomOtRate == true) AttendanceCalculations.formatNumber(activeRecord.otRate) else "",
            onDismiss = { showRateDialog = false },
            onSave = { rate, ot ->
                showRateDialog = false
                onUpdateRates(rate, ot)
            }
        )
    }
}

@Composable
private fun HeroStatusChip(
    label: String,
    dotColor: Color
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = CircleShape,
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeroStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.White
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    borderColor: Color = Color(0xFFE2E8F0),
    titleColor: Color = BrandRose,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.7.sp,
            color = titleColor,
            modifier = Modifier.padding(start = 6.dp, bottom = 5.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 2.dp,
            border = BorderStroke(0.9.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

@Composable
private fun SettingsTextRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    titleColor: Color = InkDark,
    iconTint: Color = SlateNavy,
    badgeText: String? = null,
    badgeColor: Color = ActionDriveBlue,
    testTag: String? = null,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(iconTint.copy(alpha = 0.11f), RoundedCornerShape(10.dp)),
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
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = MutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!badgeText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = badgeColor.copy(alpha = 0.11f),
                    shape = CircleShape,
                    border = BorderStroke(0.6.dp, badgeColor.copy(alpha = 0.30f))
                ) {
                    Text(
                        text = badgeText,
                        color = badgeColor,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(18.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.6.dp,
                color = Color(0xFFF1F5F9),
                modifier = Modifier.padding(start = 60.dp, end = 12.dp)
            )
        }
    }
}

/**
 * Reusable circular profile avatar displaying the signed-in Google photo (via Coil)
 * or a crisp initial/guest fallback icon.
 */
@Composable
fun ProfileAvatarCircle(
    photoUrl: String?,
    email: String,
    isGuest: Boolean,
    sizeDp: Dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(sizeDp),
        shape = CircleShape,
        color = if (isGuest) Color(0xFFE2E8F0) else ActionDriveBlue,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.90f)),
        shadowElevation = 3.dp
    ) {
        if (!photoUrl.isNullOrBlank() && !isGuest) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Google Profile Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                if (!isGuest && email.isNotBlank()) {
                    Text(
                        text = email.first().uppercaseChar().toString(),
                        color = Color.White,
                        fontSize = (sizeDp.value * 0.44f).sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Account Settings",
                        tint = SlateNavy,
                        modifier = Modifier.size(sizeDp * 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectWorkerDialog(
    workers: List<Worker>,
    selectedWorkerId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Worker", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                workers.forEachIndexed { idx, w ->
                    val isSelected = w.id == selectedWorkerId
                    val title = w.name.ifBlank { "Worker ${idx + 1}" } +
                        if (w.card.isNotBlank()) " (ID: ${w.card})" else ""
                    Text(
                        text = if (isSelected) "✓ $title" else title,
                        fontSize = 13.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) ActionDriveBlue else InkDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(w.id) }
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                    )
                    HorizontalDivider(thickness = 0.6.dp, color = Color(0xFFE5E7EB))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
private fun ChangeMonthDialog(
    monthKey: String,
    onShiftMonth: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Month", fontWeight = FontWeight.Bold) },
        text = {
            Surface(
                color = SummaryTint,
                border = BorderStroke(1.dp, Color(0xFFCED4DA)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RaisedIconBoxButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        bgColor = SlateNavy,
                        visualSize = 34.dp,
                        onClick = { onShiftMonth(-1) }
                    )
                    Text(
                        text = AttendanceCalculations.formatMonthLabel(monthKey, full = true),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateNavy
                    )
                    RaisedIconBoxButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next month",
                        bgColor = SlateNavy,
                        visualSize = 34.dp,
                        onClick = { onShiftMonth(1) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun EditSalaryRatesDialog(
    initialRate: String,
    initialOtRate: String,
    onDismiss: () -> Unit,
    onSave: (rate: String, otRate: String) -> Unit
) {
    var rateText by remember { mutableStateOf(initialRate) }
    var otText by remember { mutableStateOf(initialOtRate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Salary & OT Rate", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                    label = { Text(stringResource(R.string.label_rate_day)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = otText,
                    onValueChange = { otText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                    label = { Text(stringResource(R.string.label_ot_rate)) },
                    placeholder = { Text("Leave blank for Rate ÷ 8") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(rateText, otText) }) {
                Text(stringResource(R.string.btn_save), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}
