package com.example

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.AppLockConfig
import com.example.data.AttendanceRecord
import com.example.data.CompanyProfile
import com.example.data.Worker
import com.example.ui.AttendanceCardScreen
import com.example.ui.AttendanceUiState
import com.example.ui.SettingsScreen
import com.example.ui.theme.AttendanceCardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsOpenSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun avatarOpensSettingsAndSettingsRendersGuestAndSignedIn() {
        val state = AttendanceUiState(
            isLoading = false,
            isGuestMode = true,
            profile = CompanyProfile(companyName = "Test Co", companyAddr = "City"),
            workers = listOf(Worker(id = "w1", name = "Ravi", card = "01", address = "A")),
            records = listOf(AttendanceRecord(id = "w1_2026-12", workerId = "w1", month = "2026-12", rate = 500.0)),
            selectedWorkerId = "w1",
            selectedMonth = "2026-12"
        )

        var openedFlag = false
        composeRule.setContent {
            val openedState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            val drawerState = androidx.compose.material3.rememberDrawerState(androidx.compose.material3.DrawerValue.Closed)
            AttendanceCardTheme {
                androidx.compose.material3.ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        com.example.ui.SideDrawerContent(
                            state = state,
                            onClose = {},
                            onToggleHideSection = {},
                            onToggleHideCalc = {},
                            onPrintPdf = {},
                            onOpenReport = {},
                            onShareWhatsApp = {}
                        )
                    }
                ) {
                    androidx.compose.material3.Scaffold { innerPadding ->
                        if (!openedState.value) {
                            AttendanceCardScreen(
                                state = state,
                                userPhotoUrl = null,
                                userEmail = "Guest (Offline Mode)",
                                onOpenSettings = {
                                    openedFlag = true
                                    openedState.value = true
                                },
                                onOpenMenu = {},
                                onEditCompany = {},
                                onPrevWorker = {},
                                onNextWorker = {},
                                onFocusCell = { _, _ -> },
                                onUpdateDay = { _, _, _, _ -> },
                                onEditWorkerSign = {},
                                onEditAuthSign = {},
                                modifier = androidx.compose.ui.Modifier.padding(innerPadding)
                            )
                        } else {
                            SettingsScreen(
                                state = state,
                                userEmail = "Guest (Offline Mode)",
                                userPhotoUrl = null,
                                lastSignInLabel = "Local Mode (No Login)",
                                appLockConfig = AppLockConfig(isLoaded = true, enabled = false),
                                biometricAvailable = false,
                                onBack = { openedState.value = false },
                                onOpenLogin = {},
                                onSwitchAccount = {},
                                onSignOut = {},
                                onSelectWorker = {},
                                onAddWorker = {},
                                onEditWorker = {},
                                onDeleteWorker = {},
                                onShiftMonth = {},
                                onUpdateRates = { _, _ -> },
                                onCloudSyncNow = {},
                                onDrivePrimaryClick = {},
                                onDriveRestoreClick = {},
                                onDriveDisableClick = {},
                                onEnableAppLock = {},
                                onDisableAppLock = {},
                                onChangeAppLockPin = {},
                                onToggleAppLockBiometric = {},
                                onLockAppNow = {},
                                onExportBackupJson = {},
                                onImportBackupJson = {},
                                onShareApk = {},
                                onOpenUrl = {},
                                onResetMonth = {},
                                modifier = androidx.compose.ui.Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("open_profile_settings").performClick()
        assertTrue("Expected open_profile_settings click to trigger onOpenSettings", openedFlag)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_back_button").assertExists()
        composeRule.onNodeWithTag("settings_logout_row").assertExists()
    }

    @Test
    fun signedInSettingsWithAppLockRendersCleanly() {
        val state = AttendanceUiState(
            isLoading = false,
            isGuestMode = false,
            isSynced = true,
            profile = CompanyProfile(companyName = "Test Co", companyAddr = "City", driveAutoBackup = true),
            workers = listOf(Worker(id = "w1", name = "Ravi", card = "01", address = "A")),
            records = listOf(AttendanceRecord(id = "w1_2026-12", workerId = "w1", month = "2026-12", rate = 500.0)),
            selectedWorkerId = "w1",
            selectedMonth = "2026-12"
        )

        composeRule.setContent {
            AttendanceCardTheme {
                SettingsScreen(
                    state = state,
                    userEmail = "gkatara220@gmail.com",
                    userPhotoUrl = "https://lh3.googleusercontent.com/a/example",
                    lastSignInLabel = "23 Dec 2026, 05:00 PM",
                    appLockConfig = AppLockConfig(isLoaded = true, enabled = true, biometricEnabled = true),
                    biometricAvailable = true,
                    onBack = {},
                    onOpenLogin = {},
                    onSwitchAccount = {},
                    onSignOut = {},
                    onSelectWorker = {},
                    onAddWorker = {},
                    onEditWorker = {},
                    onDeleteWorker = {},
                    onShiftMonth = {},
                    onUpdateRates = { _, _ -> },
                    onCloudSyncNow = {},
                    onDrivePrimaryClick = {},
                    onDriveRestoreClick = {},
                    onDriveDisableClick = {},
                    onEnableAppLock = {},
                    onDisableAppLock = {},
                    onChangeAppLockPin = {},
                    onToggleAppLockBiometric = {},
                    onLockAppNow = {},
                    onExportBackupJson = {},
                    onImportBackupJson = {},
                    onShareApk = {},
                    onOpenUrl = {},
                    onResetMonth = {}
                )
            }
        }

        composeRule.onNodeWithTag("settings_back_button").assertExists()
        composeRule.onNodeWithTag("settings_switch_account_row").assertExists()
    }
}
