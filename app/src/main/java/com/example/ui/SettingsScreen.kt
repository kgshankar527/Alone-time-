package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.People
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedText
import com.example.ui.theme.SheetPaper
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            color = SheetPaper
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar with back arrow & title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateNavy)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RaisedIconBoxButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        bgColor = Color(0xFF3E556B),
                        visualSize = 32.dp,
                        iconSize = 18.dp,
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.menu_title),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Scrollable text-row settings list
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp)
                ) {
                    // Profile Summary Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SummaryTint)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileAvatarCircle(
                            photoUrl = userPhotoUrl,
                            email = userEmail,
                            isGuest = state.isGuestMode,
                            sizeDp = 50.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isGuestMode) "बिना लॉगिन (Guest Mode)" else userEmail,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    state.isGuestMode -> "डेटा इस फ़ोन में लोकल सेव है • लॉगिन वैकल्पिक"
                                    state.isSynced -> "Cloud Sync सक्रिय • डेटा केवल इसी Gmail में निजी"
                                    else -> "Cloud से जुड़ रहा है…"
                                },
                                fontSize = 11.sp,
                                color = MutedText
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFDDE3EA))

                    // 1. Login Log / Account
                    SettingsGroupHeading("लॉगिन और खाता (Login Log)")
                    if (state.isGuestMode) {
                        SettingsTextRow(
                            icon = Icons.AutoMirrored.Filled.Login,
                            title = "Google / Gmail से लॉगिन करें",
                            subtitle = "Cloud Sync और Drive Backup के लिए लॉगिन करें",
                            iconTint = ActionDriveBlue,
                            onClick = onOpenLogin,
                            testTag = "settings_login_row"
                        )
                    } else {
                        SettingsTextRow(
                            icon = Icons.Default.History,
                            title = "लॉगिन लॉग (Last Login)",
                            subtitle = "$userEmail • $lastSignInLabel",
                            iconTint = SlateNavy,
                            onClick = onSwitchAccount
                        )
                        SettingsTextRow(
                            icon = Icons.Default.SwitchAccount,
                            title = "Gmail खाता बदलें (Switch Account)",
                            subtitle = "दूसरे दोस्त/Gmail का डेटा अलग खोलें",
                            iconTint = ActionDriveBlue,
                            onClick = onSwitchAccount,
                            testTag = "settings_switch_account_row"
                        )
                    }

                    // 2. Worker & Month
                    SettingsGroupHeading("वर्कर और महीना")
                    SettingsTextRow(
                        icon = Icons.Default.People,
                        title = "वर्कर चुनें",
                        subtitle = activeWorker?.name?.ifBlank { "Worker ${state.activeWorkerIndex + 1}" } ?: "Worker 1",
                        onClick = { showWorkerPicker = true }
                    )
                    SettingsTextRow(
                        icon = Icons.Default.PersonAdd,
                        title = "नया वर्कर जोड़ें (Add Worker)",
                        onClick = onAddWorker,
                        testTag = "settings_add_worker_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.Edit,
                        title = "वर्कर बदलें (Edit Worker)",
                        subtitle = activeWorker?.name?.ifBlank { "वर्तमान वर्कर" },
                        onClick = onEditWorker,
                        testTag = "settings_edit_worker_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.Delete,
                        title = "वर्कर हटाएँ (Remove Worker)",
                        iconTint = ActionDeleteRed,
                        onClick = onDeleteWorker,
                        testTag = "settings_delete_worker_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.CalendarMonth,
                        title = "महीना बदलें (Change Month)",
                        subtitle = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true),
                        onClick = { showMonthDialog = true },
                        testTag = "settings_change_month_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.CurrencyRupee,
                        title = "सैलरी रेट / OT रेट (Salary Rate)",
                        subtitle = rateLabel,
                        onClick = { showRateDialog = true },
                        testTag = "settings_salary_rate_row"
                    )

                    // 3. Cloud Sync & Drive Auto Backup
                    SettingsGroupHeading("Cloud Sync और Google Drive")
                    SettingsTextRow(
                        icon = Icons.Default.CloudDone,
                        title = "Cloud Sync",
                        subtitle = if (state.isGuestMode) "बंद (लोकल मोड — लॉगिन करें)" else if (state.isSynced) "सक्रिय (अभी Sync करने के लिए टैप करें)" else "कनेक्ट हो रहा है…",
                        iconTint = if (state.isSynced) StatusPresentGreen else ActionDriveBlue,
                        onClick = onCloudSyncNow
                    )
                    SettingsTextRow(
                        icon = Icons.Default.AddToDrive,
                        title = if (state.profile.driveAutoBackup && !state.isGuestMode) {
                            "Google Drive Backup अभी करें"
                        } else {
                            "Google Drive Auto Backup चालू करें"
                        },
                        subtitle = state.driveStatusText,
                        iconTint = if (state.profile.driveAutoBackup) ActionDriveActiveGreen else ActionDriveBlue,
                        onClick = onDrivePrimaryClick,
                        testTag = "settings_drive_backup_row"
                    )
                    SettingsTextRow(
                        icon = Icons.Default.CloudDownload,
                        title = "Google Drive से Restore करें",
                        iconTint = ActionDriveBlue,
                        onClick = onDriveRestoreClick
                    )
                    if (!state.isGuestMode && state.profile.driveAutoBackup) {
                        SettingsTextRow(
                            icon = Icons.Default.LockOpen,
                            title = "Drive Auto Backup बंद करें",
                            iconTint = MutedText,
                            onClick = onDriveDisableClick
                        )
                    }

                    // 4. App Lock (Optional)
                    SettingsGroupHeading("ऐप लॉक (वैकल्पिक)")
                    if (!appLockConfig.enabled) {
                        SettingsTextRow(
                            icon = Icons.Default.Lock,
                            title = "ऐप लॉक चालू करें (PIN / Fingerprint)",
                            subtitle = "बंद है — बिना लॉक के भी उपयोग कर सकते हैं",
                            onClick = onEnableAppLock,
                            testTag = "settings_enable_lock_row"
                        )
                    } else {
                        SettingsTextRow(
                            icon = Icons.Default.Edit,
                            title = "ऐप लॉक PIN बदलें",
                            subtitle = if (appLockConfig.biometricEnabled && biometricAvailable) "PIN + Fingerprint चालू है" else "4-अंक PIN चालू है",
                            iconTint = StatusPresentGreen,
                            onClick = onChangeAppLockPin
                        )
                        if (biometricAvailable) {
                            SettingsTextRow(
                                icon = Icons.Default.Fingerprint,
                                title = if (appLockConfig.biometricEnabled) "Fingerprint अनलॉक बंद करें" else "Fingerprint अनलॉक चालू करें",
                                onClick = onToggleAppLockBiometric
                            )
                        }
                        SettingsTextRow(
                            icon = Icons.Default.Lock,
                            title = "ऐप अभी लॉक करें",
                            onClick = onLockAppNow
                        )
                        SettingsTextRow(
                            icon = Icons.Default.LockOpen,
                            title = "ऐप लॉक बंद करें",
                            iconTint = ActionDeleteRed,
                            onClick = onDisableAppLock
                        )
                    }

                    // 5. Local Storage Backup / Restore
                    SettingsGroupHeading("लोकल स्टोरेज Backup / Restore")
                    SettingsTextRow(
                        icon = Icons.Default.Download,
                        title = "लोकल Backup सेव करें (JSON)",
                        subtitle = state.lastSavedLabel,
                        onClick = onExportBackupJson
                    )
                    SettingsTextRow(
                        icon = Icons.Default.FolderOpen,
                        title = "लोकल Backup Restore करें",
                        onClick = onImportBackupJson
                    )

                    // 6. Share, Social Media & GitHub
                    SettingsGroupHeading("शेयर, सोशल मीडिया और GitHub")
                    SettingsTextRow(
                        icon = Icons.Default.Share,
                        title = "APK शेयर करें (Share APK)",
                        subtitle = "दोस्तों को सीधे APK फ़ाइल भेजें",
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
                        onClick = { onOpenUrl(linkGithub) }
                    )

                    // 7. Bottom section: Log Out & Reset (always at the very end)
                    SettingsGroupHeading("खाता और रीसेट")
                    if (state.isGuestMode) {
                        SettingsTextRow(
                            icon = Icons.AutoMirrored.Filled.Login,
                            title = "लॉग आउट / Google लॉगिन स्क्रीन खोलें",
                            titleColor = ActionSignOutAmber,
                            iconTint = ActionSignOutAmber,
                            onClick = onOpenLogin,
                            testTag = "settings_logout_row"
                        )
                    } else {
                        SettingsTextRow(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = "लॉग आउट (Log Out)",
                            subtitle = userEmail,
                            titleColor = ActionSignOutAmber,
                            iconTint = ActionSignOutAmber,
                            onClick = onSignOut,
                            testTag = "settings_logout_row"
                        )
                    }
                    SettingsTextRow(
                        icon = Icons.Default.Refresh,
                        title = "इस महीने का डेटा रीसेट करें (Reset)",
                        subtitle = AttendanceCalculations.formatMonthLabel(state.selectedMonth, full = true),
                        titleColor = ActionDeleteRed,
                        iconTint = ActionDeleteRed,
                        onClick = onResetMonth,
                        testTag = "settings_reset_row"
                    )
                }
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
private fun SettingsGroupHeading(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        color = BrandRose,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF6F8FA))
            .padding(horizontal = 16.dp, vertical = 7.dp)
    )
    HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFE5E7EB))
}

@Composable
private fun SettingsTextRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    titleColor: Color = InkDark,
    iconTint: Color = SlateNavy,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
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
                        color = MutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(
            thickness = 0.6.dp,
            color = Color(0xFFEAECEF),
            modifier = Modifier.padding(start = 50.dp)
        )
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
    sizeDp: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(sizeDp),
        shape = CircleShape,
        color = if (isGuest) Color(0xFFE2E8F0) else ActionDriveBlue,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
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
        title = { Text("वर्कर चुनें", fontWeight = FontWeight.Bold) },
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
        title = { Text("महीना बदलें", fontWeight = FontWeight.Bold) },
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
                Text("ठीक है")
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
        title = { Text("सैलरी रेट और OT रेट", fontWeight = FontWeight.Bold) },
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
                    placeholder = { Text("खाली छोड़ने पर Rate ÷ 8") },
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
