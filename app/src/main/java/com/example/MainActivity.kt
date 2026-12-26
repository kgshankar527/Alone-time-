package com.example

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLockConfig
import com.example.data.AppLockManager
import com.example.data.AttendanceLocalStore
import com.example.data.AttendanceRepository
import com.example.data.GoogleDriveBackupService
import com.example.data.signOutGoogle
import com.example.export.CardExportHelper
import com.example.ui.AppLockScreen
import com.example.ui.AttendanceCardScreen
import com.example.ui.AttendanceViewModel
import com.example.ui.AuthScreen
import com.example.ui.CompanyEditorDialog
import com.example.ui.ConfirmActionDialog
import com.example.ui.ConflictResolutionDialog
import com.example.ui.DashboardScreen
import com.example.ui.InOutTimeScreen
import com.example.ui.MonthlyReportScreen
import com.example.ui.PendingDriveAction
import com.example.ui.SetAppLockPinDialog
import com.example.ui.SettingsScreen
import com.example.ui.SideDrawerContent
import com.example.ui.SignatureEditorDialog
import com.example.ui.VerifyPinDialog
import com.example.ui.WorkerEditorDialog
import com.example.ui.theme.AttendanceCardTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AttendanceCardTheme {
                AppNavigation()
            }
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private enum class LockVerifyAction {
    NONE, DISABLE_LOCK, CHANGE_PIN
}

@Composable
private fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val credentialManager = remember { CredentialManager.create(context) }
    val appLockManager = remember { AppLockManager(context.applicationContext) }
    val localStore = remember { AttendanceLocalStore(context.applicationContext) }
    val biometricAvailable = remember { appLockManager.isBiometricAvailable() }
    val lockConfig by appLockManager.configFlow.collectAsStateWithLifecycle(initialValue = AppLockConfig())

    var isAppUnlocked by remember { mutableStateOf(false) }
    var lastBackgroundAtMs by remember { mutableLongStateOf(0L) }
    var initializedUnlockState by remember { mutableStateOf(false) }
    var isGuestMode by remember { mutableStateOf(localStore.isGuestModeSelected()) }

    LaunchedEffect(lockConfig.isLoaded, lockConfig.enabled) {
        if (!lockConfig.isLoaded) return@LaunchedEffect
        if (!lockConfig.enabled) {
            isAppUnlocked = true
            initializedUnlockState = true
        } else if (!initializedUnlockState) {
            isAppUnlocked = false
            initializedUnlockState = true
        }
    }

    // Re-lock after returning from background for more than 30 seconds (avoids locking during brief Share/PDF/Drive sheets)
    DisposableEffect(lifecycleOwner, lockConfig.enabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    lastBackgroundAtMs = System.currentTimeMillis()
                }
                Lifecycle.Event.ON_START -> {
                    val elapsed = System.currentTimeMillis() - lastBackgroundAtMs
                    if (lockConfig.enabled && lastBackgroundAtMs > 0L && elapsed > 30_000L) {
                        isAppUnlocked = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var openAccountPickerAfterSignOut by remember { mutableStateOf(false) }
    val user = currentUser

    LaunchedEffect(user?.uid) {
        if (user != null && isGuestMode) {
            isGuestMode = false
            localStore.setGuestModeSelected(false)
        }
    }

    if (!lockConfig.isLoaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (lockConfig.enabled && !isAppUnlocked) {
        AppLockScreen(
            biometricEnabled = lockConfig.biometricEnabled,
            biometricAvailable = biometricAvailable,
            onVerifyPin = { pin -> appLockManager.verifyPin(pin) },
            onUnlocked = { isAppUnlocked = true },
            onForgotPinResetAndLogout = {
                scope.launch {
                    appLockManager.disableLock()
                    isAppUnlocked = true
                    isGuestMode = false
                    localStore.setGuestModeSelected(false)
                    if (user != null) {
                        signOutGoogle(credentialManager, scope)
                    }
                }
            }
        )
        return
    }

    if (user == null && !isGuestMode) {
        AuthScreen(
            autoOpenAccountPicker = openAccountPickerAfterSignOut,
            onPickerLaunched = { openAccountPickerAfterSignOut = false },
            onSkipLogin = {
                localStore.setGuestModeSelected(true)
                isGuestMode = true
            },
            onAuthSuccess = {
                isGuestMode = false
                localStore.setGuestModeSelected(false)
            }
        )
    } else {
        val workspaceKey = user?.uid ?: "guest_local"
        val userEmail = user?.email ?: if (isGuestMode) "Guest (Offline Mode)" else "Google User"
        val userPhotoUrl = user?.photoUrl?.toString()
        val lastSignInLabel = remember(user?.metadata?.lastSignInTimestamp, isGuestMode) {
            if (isGuestMode || user == null) {
                "Local Mode (No Login)"
            } else {
                val ts = user.metadata?.lastSignInTimestamp ?: 0L
                if (ts > 0L) {
                    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN")).format(Date(ts))
                } else {
                    "Active with Google Account"
                }
            }
        }
        key(workspaceKey) {
            AttendanceWorkspace(
                currentUserId = workspaceKey,
                userEmail = userEmail,
                userPhotoUrl = userPhotoUrl,
                lastSignInLabel = lastSignInLabel,
                isGuestMode = user == null && isGuestMode,
                localStore = localStore,
                onRequestLogin = {
                    isGuestMode = false
                    localStore.setGuestModeSelected(false)
                    openAccountPickerAfterSignOut = true
                },
                onRequestSwitchAccount = {
                    isGuestMode = false
                    localStore.setGuestModeSelected(false)
                    openAccountPickerAfterSignOut = true
                },
                onExitGuestMode = {
                    isGuestMode = false
                    localStore.setGuestModeSelected(false)
                },
                appLockManager = appLockManager,
                lockConfig = lockConfig,
                biometricAvailable = biometricAvailable,
                onLockNow = { isAppUnlocked = false }
            )
        }
    }
}

@Composable
private fun AttendanceWorkspace(
    currentUserId: String,
    userEmail: String,
    userPhotoUrl: String?,
    lastSignInLabel: String,
    isGuestMode: Boolean,
    localStore: AttendanceLocalStore,
    onRequestLogin: () -> Unit,
    onRequestSwitchAccount: () -> Unit,
    onExitGuestMode: () -> Unit,
    appLockManager: AppLockManager,
    lockConfig: AppLockConfig,
    biometricAvailable: Boolean,
    onLockNow: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: AttendanceViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (isGuestMode) {
                    null
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    AttendanceRepository(FirebaseFirestore.getInstance(databaseId))
                }
                AttendanceViewModel(
                    repository = repo,
                    localStore = localStore,
                    driveService = GoogleDriveBackupService(app.applicationContext),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    isGuestMode = isGuestMode
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Dialog states
    var showCompanyDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showEditWorkerDialog by remember { mutableStateOf(false) }
    var showDeleteWorkerConfirm by remember { mutableStateOf(false) }
    var showResetMonthConfirm by remember { mutableStateOf(false) }
    var showWorkerSignDialog by remember { mutableStateOf(false) }
    var showAuthSignDialog by remember { mutableStateOf(false) }
    var showSetPinDialog by remember { mutableStateOf(false) }
    var lockVerifyAction by remember { mutableStateOf(LockVerifyAction.NONE) }

    // Google Drive OAuth Consent Launcher
    val driveConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.onDriveConsentResult(
            intent = result.data,
            resultOk = result.resultCode == Activity.RESULT_OK
        )
    }

    LaunchedEffect(state.pendingDriveConsent) {
        val pending = state.pendingDriveConsent ?: return@LaunchedEffect
        try {
            driveConsentLauncher.launch(
                IntentSenderRequest.Builder(pending.intentSender).build()
            )
        } catch (e: Exception) {
            viewModel.onDriveConsentResult(intent = null, resultOk = false)
        }
    }

    // SAF JSON Backup Export Launcher (zero storage permissions!)
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val json = viewModel.exportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                scope.launch { snackbarHostState.showSnackbar("✓ Backup file saved successfully") }
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Backup save error: ${e.localizedMessage}") }
            }
        }
    }

    // SAF JSON Backup Restore Launcher (zero storage permissions!)
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                if (!json.isNullOrBlank()) {
                    viewModel.importBackupJson(json)
                }
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Error reading backup: ${e.localizedMessage}") }
            }
        }
    }

    // Snackbar messages
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearErrorMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !state.showSettingsScreen && !state.showReportScreen && !state.showInOutScreen,
        drawerContent = {
            SideDrawerContent(
                state = state,
                onClose = { scope.launch { drawerState.close() } },
                onToggleHideSection = { viewModel.toggleSectionHidden() },
                onToggleHideCalc = { viewModel.toggleCalcHidden() },
                onPrintPdf = {
                    scope.launch { drawerState.close() }
                    val w = state.activeWorker
                    if (w != null) {
                        CardExportHelper.printAttendanceCardPdf(
                            context = context,
                            profile = state.profile,
                            worker = w,
                            monthKey = state.selectedMonth,
                            record = state.activeRecord
                        )
                    }
                },
                onOpenReport = {
                    scope.launch { drawerState.close() }
                    viewModel.openReportScreen()
                },
                onShareWhatsApp = {
                    scope.launch { drawerState.close() }
                    val w = state.activeWorker
                    if (w != null) {
                        CardExportHelper.shareAttendanceCardToWhatsApp(
                            context = context,
                            profile = state.profile,
                            worker = w,
                            monthKey = state.selectedMonth,
                            record = state.activeRecord
                        )
                    }
                },
                onOpenSettings = {
                    scope.launch { drawerState.close() }
                    viewModel.openSettingsScreen()
                },
                onOpenDashboard = {
                    scope.launch { drawerState.close() }
                    viewModel.openDashboardScreen()
                },
                onOpenInOut = {
                    scope.launch { drawerState.close() }
                    viewModel.openInOutScreen()
                }
            )
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            if (state.isLoading && state.workers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (state.showSettingsScreen) {
                SettingsScreen(
                    state = state,
                    userEmail = userEmail,
                    userPhotoUrl = userPhotoUrl,
                    lastSignInLabel = lastSignInLabel,
                    appLockConfig = lockConfig,
                    biometricAvailable = biometricAvailable,
                    onBack = { viewModel.closeSettingsScreen() },
                    onOpenLogin = {
                        viewModel.closeSettingsScreen()
                        onRequestLogin()
                    },
                    onSwitchAccount = {
                        scope.launch {
                            viewModel.closeSettingsScreen()
                            onRequestSwitchAccount()
                            if (!isGuestMode) {
                                signOutGoogle(credentialManager, scope)
                            }
                        }
                    },
                    onSignOut = {
                        scope.launch {
                            viewModel.closeSettingsScreen()
                            if (isGuestMode) {
                                onExitGuestMode()
                            } else {
                                signOutGoogle(credentialManager, scope)
                            }
                        }
                    },
                    onSelectWorker = { viewModel.selectWorker(it) },
                    onAddWorker = { showAddWorkerDialog = true },
                    onEditWorker = { showEditWorkerDialog = true },
                    onDeleteWorker = { showDeleteWorkerConfirm = true },
                    onShiftMonth = { viewModel.shiftMonth(it) },
                    onUpdateRates = { rateText, otRateText ->
                        viewModel.updateRate(rateText)
                        viewModel.updateOtRate(otRateText)
                    },
                    onCloudSyncNow = { viewModel.triggerCloudSyncNow() },
                    onDrivePrimaryClick = { viewModel.onDriveAutoBackupToggleOrButton() },
                    onDriveRestoreClick = { viewModel.triggerDriveAction(PendingDriveAction.RESTORE) },
                    onDriveDisableClick = { viewModel.disableDriveAutoBackup() },
                    onEnableAppLock = { showSetPinDialog = true },
                    onDisableAppLock = { lockVerifyAction = LockVerifyAction.DISABLE_LOCK },
                    onChangeAppLockPin = { lockVerifyAction = LockVerifyAction.CHANGE_PIN },
                    onToggleAppLockBiometric = {
                        scope.launch {
                            val next = !lockConfig.biometricEnabled
                            appLockManager.setBiometricEnabled(next)
                            snackbarHostState.showSnackbar(
                                if (next) "✓ Fingerprint unlock enabled" else "Fingerprint unlock disabled"
                            )
                        }
                    },
                    onLockAppNow = { onLockNow() },
                    onExportBackupJson = { exportJsonLauncher.launch(viewModel.suggestedBackupFileName()) },
                    onImportBackupJson = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                    onShareApk = {
                        scope.launch {
                            CardExportHelper.shareAppApk(context)
                                .onFailure { e ->
                                    snackbarHostState.showSnackbar("Error sharing APK: ${e.localizedMessage ?: "Please try again"}")
                                }
                        }
                    },
                    onOpenUrl = { url ->
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: Exception) {
                            scope.launch { snackbarHostState.showSnackbar("Unable to open link") }
                        }
                    },
                    onResetMonth = { showResetMonthConfirm = true },
                    modifier = Modifier.padding(innerPadding)
                )
            } else if (state.showDashboardScreen) {
                DashboardScreen(
                    state = state,
                    userPhotoUrl = userPhotoUrl,
                    userEmail = userEmail,
                    isHomeScreen = true,
                    onBack = {},
                    onOpenSettings = { viewModel.openSettingsScreen() },
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    onOpenCard = { viewModel.closeDashboardScreen() },
                    onOpenReport = { viewModel.openReportScreen() },
                    onAddWorker = { showAddWorkerDialog = true },
                    onExportPdf = {
                        CardExportHelper.printMonthlyReportPdf(
                            context = context,
                            profile = state.profile,
                            workers = state.workers,
                            records = state.records,
                            monthKey = state.selectedMonth
                        )
                    },
                    onSelectWorkerAndOpenCard = { workerId ->
                        viewModel.selectWorker(workerId)
                        viewModel.closeDashboardScreen()
                    },
                    onShiftMonth = { viewModel.shiftMonth(it) },
                    onSelectMonth = { viewModel.selectMonth(it) },
                    onToggleSalaryPaid = { viewModel.toggleSalaryPaid(it) },
                    onOpenInOut = { viewModel.openInOutScreen() },
                    onOpenInOutForDay = { day -> viewModel.openInOutScreen(initialDay = day) },
                    modifier = Modifier.padding(innerPadding)
                )
            } else if (state.showInOutScreen) {
                InOutTimeScreen(
                    state = state,
                    onBack = { viewModel.closeInOutScreen() },
                    onSelectDay = { dayNumber, targetMonth ->
                        viewModel.selectInOutDay(dayNumber, targetMonth)
                    },
                    onUpdateInOut = { workerId, monthKey, dayNumber, inTime, outTime, toastMessage ->
                        viewModel.updateDayInOutTime(
                            workerId = workerId,
                            monthKey = monthKey,
                            dayNumber = dayNumber,
                            inTime = inTime,
                            outTime = outTime,
                            toastMessage = toastMessage
                        )
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            } else if (state.showReportScreen) {
                MonthlyReportScreen(
                    state = state,
                    onShiftMonth = { viewModel.shiftMonth(it) },
                    onPrintPdf = {
                        CardExportHelper.printMonthlyReportPdf(
                            context = context,
                            profile = state.profile,
                            workers = state.workers,
                            records = state.records,
                            monthKey = state.selectedMonth
                        )
                    },
                    onBack = { viewModel.closeReportScreen() },
                    onToggleSalaryPaid = { viewModel.toggleSalaryPaid(it) },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                AttendanceCardScreen(
                    state = state,
                    userPhotoUrl = userPhotoUrl,
                    userEmail = userEmail,
                    onOpenSettings = { viewModel.openSettingsScreen() },
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    onOpenDashboard = { viewModel.openDashboardScreen() },
                    onEditCompany = { showCompanyDialog = true },
                    onPrevWorker = { viewModel.stepWorker(-1) },
                    onNextWorker = { viewModel.stepWorker(1) },
                    onFocusCell = { ref, value -> viewModel.updateActiveCell(ref, value) },
                    onUpdateDay = { day, entry, ref, value ->
                        viewModel.updateDayEntry(day, entry, ref, value)
                    },
                    onEditWorkerSign = { showWorkerSignDialog = true },
                    onEditAuthSign = { showAuthSignDialog = true },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    // ==================== DIALOGS ====================

    if (showCompanyDialog) {
        CompanyEditorDialog(
            profile = state.profile,
            onDismiss = { showCompanyDialog = false },
            onSave = { name, addr, authSign, wLabel, aLabel ->
                viewModel.updateCompanyDetails(name, addr, authSign, wLabel, aLabel)
                showCompanyDialog = false
            }
        )
    }

    if (showAddWorkerDialog) {
        WorkerEditorDialog(
            existing = null,
            onDismiss = { showAddWorkerDialog = false },
            onConfirm = { name, card, addr ->
                viewModel.addWorker(name, card, addr)
                showAddWorkerDialog = false
            }
        )
    }

    if (showEditWorkerDialog) {
        val current = state.activeWorker
        if (current != null) {
            WorkerEditorDialog(
                existing = current,
                onDismiss = { showEditWorkerDialog = false },
                onConfirm = { name, card, addr ->
                    viewModel.editWorker(current, name, card, addr)
                    showEditWorkerDialog = false
                }
            )
        } else {
            showEditWorkerDialog = false
        }
    }

    if (showDeleteWorkerConfirm) {
        ConfirmActionDialog(
            title = "Delete Worker?",
            message = "Do you want to remove this worker's record?",
            confirmText = "Delete",
            onDismiss = { showDeleteWorkerConfirm = false },
            onConfirm = {
                viewModel.deleteCurrentWorker()
                showDeleteWorkerConfirm = false
            }
        )
    }

    if (showResetMonthConfirm) {
        ConfirmActionDialog(
            title = "Reset Month Data?",
            message = "Do you want to clear all attendance entries for this worker in the selected month?",
            confirmText = "Reset",
            onDismiss = { showResetMonthConfirm = false },
            onConfirm = {
                viewModel.resetCurrentMonth()
                showResetMonthConfirm = false
            }
        )
    }

    if (showWorkerSignDialog) {
        SignatureEditorDialog(
            title = "Worker Signature",
            initialValue = state.activeRecord?.workerSign.orEmpty(),
            labelHint = "Enter worker signature",
            onDismiss = { showWorkerSignDialog = false },
            onSave = {
                viewModel.updateWorkerSign(it)
                showWorkerSignDialog = false
            }
        )
    }

    if (showAuthSignDialog) {
        SignatureEditorDialog(
            title = "Authorized Signature",
            initialValue = state.profile.authSign,
            labelHint = "Enter authorized signature",
            onDismiss = { showAuthSignDialog = false },
            onSave = { authText ->
                viewModel.updateCompanyDetails(
                    companyName = state.profile.companyName,
                    companyAddr = state.profile.companyAddr,
                    authSign = authText,
                    workerSignLabel = state.profile.workerSignLabel,
                    authSignLabel = state.profile.authSignLabel
                )
                showAuthSignDialog = false
            }
        )
    }

    state.pendingRestore?.let { pending ->
        ConflictResolutionDialog(
            pending = pending,
            onChoiceChange = { key, choice -> viewModel.updateConflictChoice(key, choice) },
            onApply = { viewModel.applyPendingRestore() },
            onDismiss = { viewModel.dismissPendingRestore() }
        )
    }

    if (showSetPinDialog) {
        SetAppLockPinDialog(
            title = if (lockConfig.enabled) "Set New PIN" else "Enable App Lock (Optional)",
            biometricAvailable = biometricAvailable,
            initialBiometric = lockConfig.enabled && lockConfig.biometricEnabled,
            onDismiss = { showSetPinDialog = false },
            onSave = { pin, useBio ->
                showSetPinDialog = false
                scope.launch {
                    appLockManager.enableOrUpdatePin(pin, useBio)
                    snackbarHostState.showSnackbar("✓ App lock enabled")
                }
            }
        )
    }

    if (lockVerifyAction != LockVerifyAction.NONE) {
        val action = lockVerifyAction
        VerifyPinDialog(
            title = if (action == LockVerifyAction.DISABLE_LOCK) "Disable App Lock?" else "Change PIN",
            message = if (action == LockVerifyAction.DISABLE_LOCK) {
                "Confirm with your current PIN or Fingerprint to turn off the lock."
            } else {
                "Confirm with your current PIN or Fingerprint before creating a new PIN."
            },
            confirmLabel = if (action == LockVerifyAction.DISABLE_LOCK) "Disable" else "Continue",
            biometricAllowed = lockConfig.biometricEnabled && biometricAvailable,
            onVerifyPin = { pin -> appLockManager.verifyPin(pin) },
            onDismiss = { lockVerifyAction = LockVerifyAction.NONE },
            onVerified = {
                lockVerifyAction = LockVerifyAction.NONE
                if (action == LockVerifyAction.DISABLE_LOCK) {
                    scope.launch {
                        appLockManager.disableLock()
                        snackbarHostState.showSnackbar("✓ App lock disabled")
                    }
                } else {
                    showSetPinDialog = true
                }
            }
        )
    }
}
