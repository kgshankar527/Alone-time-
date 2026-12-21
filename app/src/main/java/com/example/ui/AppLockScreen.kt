package com.example.ui

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.data.findActivity
import com.example.ui.theme.ActionDriveBlue
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedText
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusAbsentRed
import kotlinx.coroutines.launch

/**
 * Triggers AndroidX BiometricPrompt on a FragmentActivity.
 */
fun launchBiometricUnlock(
    activity: FragmentActivity,
    title: String = "ऐप अनलॉक करें",
    subtitle: String = "Fingerprint या Face से खोलें",
    onSuccess: () -> Unit,
    onError: (String?) -> Unit = {}
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                    errorCode != BiometricPrompt.ERROR_CANCELED
                ) {
                    onError(errString.toString())
                }
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText("PIN उपयोग करें")
        .setAllowedAuthenticators(BIOMETRIC_STRONG or BIOMETRIC_WEAK)
        .build()
    prompt.authenticate(info)
}

@Composable
fun AppLockScreen(
    biometricEnabled: Boolean,
    biometricAvailable: Boolean,
    onVerifyPin: suspend (String) -> Boolean,
    onUnlocked: () -> Unit,
    onForgotPinResetAndLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fragmentActivity = remember(context) { context.findActivity() as? FragmentActivity }
    val showBio = biometricEnabled && biometricAvailable && fragmentActivity != null

    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showForgotConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(showBio) {
        if (showBio && fragmentActivity != null) {
            launchBiometricUnlock(
                activity = fragmentActivity,
                onSuccess = onUnlocked,
                onError = { msg -> errorMsg = msg }
            )
        }
    }

    fun submitDigit(d: String) {
        if (entered.length >= 4) return
        errorMsg = null
        val next = entered + d
        entered = next
        if (next.length == 4) {
            scope.launch {
                val ok = onVerifyPin(next)
                if (ok) {
                    onUnlocked()
                } else {
                    errorMsg = "गलत PIN — कृपया दोबारा प्रयास करें"
                    entered = ""
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DrawerBlueTop, DrawerBlueBottom)))
            .safeDrawingPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = SlateNavy.copy(alpha = 0.1f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = SlateNavy,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = SlateNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ऐप खोलने के लिए 4-अंक PIN दर्ज करें",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 4 PIN Dots
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(4) { index ->
                        val filled = index < entered.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(if (filled) ActionDriveBlue else Color.Transparent)
                                .border(
                                    width = 2.dp,
                                    color = if (errorMsg != null) StatusAbsentRed else SlateNavy,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMsg.orEmpty(),
                    color = StatusAbsentRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.height(18.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            row.forEach { digit ->
                                PinKeyButton(label = digit, onClick = { submitDigit(digit) })
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (showBio && fragmentActivity != null) {
                            RaisedIconBoxButton(
                                icon = Icons.Default.Fingerprint,
                                contentDescription = "Fingerprint से अनलॉक करें",
                                bgColor = ActionDriveBlue,
                                visualSize = 54.dp,
                                iconSize = 26.dp,
                                cornerRadius = 14.dp,
                                onClick = {
                                    launchBiometricUnlock(
                                        activity = fragmentActivity,
                                        onSuccess = onUnlocked,
                                        onError = { msg -> errorMsg = msg }
                                    )
                                }
                            )
                        } else {
                            Spacer(modifier = Modifier.size(54.dp))
                        }
                        PinKeyButton(label = "0", onClick = { submitDigit("0") })
                        RaisedIconBoxButton(
                            icon = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "हटाएँ",
                            bgColor = Color(0xFFE2E8F0),
                            iconTint = SlateNavy,
                            borderColor = Color(0xFFCBD5E1),
                            visualSize = 54.dp,
                            iconSize = 22.dp,
                            cornerRadius = 14.dp,
                            onClick = {
                                errorMsg = null
                                if (entered.isNotEmpty()) entered = entered.dropLast(1)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = { showForgotConfirm = true },
                    modifier = Modifier.testTag("lock_forgot_pin_button")
                ) {
                    Text(
                        text = "PIN भूल गए? लॉक हटाकर लॉग आउट करें",
                        fontSize = 11.sp,
                        color = MutedText
                    )
                }
            }
        }
    }

    if (showForgotConfirm) {
        AlertDialog(
            onDismissRequest = { showForgotConfirm = false },
            title = { Text("ऐप लॉक हटाएँ और लॉग आउट करें?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "इससे इस फ़ोन का स्थानीय PIN हट जाएगा और आपका Google खाता लॉग आउट हो जाएगा। आपका क्लाउड डेटा सुरक्षित रहेगा — दोबारा Gmail लॉगिन करके वापस पा सकते हैं।",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                RaisedPillButton(
                    label = "लॉग आउट करें",
                    bgColor = StatusAbsentRed,
                    visualHeight = 34.dp,
                    fontSize = 11.sp,
                    onClick = {
                        showForgotConfirm = false
                        onForgotPinResetAndLogout()
                    },
                    modifier = Modifier.width(110.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { showForgotConfirm = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 30.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(54.dp)
                .padding(top = if (isPressed) 2.dp else 0.dp),
            shape = shape,
            color = Color(0xFFF1F5F9),
            shadowElevation = if (isPressed) 1.dp else 4.dp,
            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            }
        }
    }
}

@Composable
fun SetAppLockPinDialog(
    title: String,
    biometricAvailable: Boolean,
    initialBiometric: Boolean,
    onDismiss: () -> Unit,
    onSave: (pin: String, biometricEnabled: Boolean) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var useBio by remember { mutableStateOf(initialBiometric && biometricAvailable) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "यह लॉक पूरी तरह वैकल्पिक है — जब चाहें मेनू से बंद कर सकते हैं।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { raw ->
                        pin = raw.filter { it.isDigit() }.take(4)
                        error = null
                    },
                    label = { Text("4-अंक नया PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth().testTag("lock_new_pin_input")
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { raw ->
                        confirmPin = raw.filter { it.isDigit() }.take(4)
                        error = null
                    },
                    label = { Text("PIN दोबारा लिखें") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth().testTag("lock_confirm_pin_input")
                )
                if (biometricAvailable) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { useBio = !useBio },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = useBio, onCheckedChange = { useBio = it })
                        Text(
                            text = "Fingerprint / Face अनलॉक भी चालू रखें",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkDark
                        )
                    }
                }
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        color = StatusAbsentRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            RaisedPillButton(
                label = stringResource(R.string.btn_save),
                bgColor = MaterialTheme.colorScheme.primary,
                visualHeight = 34.dp,
                fontSize = 11.sp,
                onClick = {
                    when {
                        pin.length != 4 -> error = "कृपया पूरे 4 अंकों का PIN दर्ज करें।"
                        pin != confirmPin -> error = "दोनों PIN मेल नहीं खाते।"
                        else -> onSave(pin, useBio)
                    }
                },
                modifier = Modifier.width(96.dp).testTag("lock_save_pin_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
fun VerifyPinDialog(
    title: String,
    message: String,
    confirmLabel: String,
    biometricAllowed: Boolean,
    onVerifyPin: suspend (String) -> Boolean,
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fragmentActivity = remember(context) { context.findActivity() as? FragmentActivity }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(message, style = MaterialTheme.typography.bodySmall, color = MutedText)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { raw ->
                        pin = raw.filter { it.isDigit() }.take(4)
                        error = null
                    },
                    label = { Text("वर्तमान 4-अंक PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth().testTag("lock_verify_pin_input")
                )
                if (biometricAllowed && fragmentActivity != null) {
                    RaisedPillButton(
                        icon = Icons.Default.Fingerprint,
                        label = "Fingerprint से जाँचें",
                        bgColor = ActionDriveBlue,
                        visualHeight = 32.dp,
                        fontSize = 10.5.sp,
                        onClick = {
                            launchBiometricUnlock(
                                activity = fragmentActivity,
                                title = title,
                                subtitle = "पुष्टि करने के लिए Fingerprint लगाएँ",
                                onSuccess = onVerified,
                                onError = { error = it }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        color = StatusAbsentRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            RaisedPillButton(
                label = confirmLabel,
                bgColor = SlateNavy,
                visualHeight = 34.dp,
                fontSize = 11.sp,
                onClick = {
                    if (pin.length != 4) {
                        error = "4 अंकों का वर्तमान PIN लिखें।"
                    } else {
                        scope.launch {
                            if (onVerifyPin(pin)) {
                                onVerified()
                            } else {
                                error = "गलत PIN।"
                            }
                        }
                    }
                },
                modifier = Modifier.width(106.dp).testTag("lock_verify_confirm_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}
