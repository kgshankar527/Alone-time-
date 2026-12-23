package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.theme.ActionDriveBlue
import com.example.ui.theme.BrandRose
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusPresentGreen

@Composable
fun AuthScreen(
    autoOpenAccountPicker: Boolean = false,
    onPickerLaunched: () -> Unit = {},
    onSkipLogin: () -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var checkingAuto by remember { mutableStateOf(!autoOpenAccountPicker) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(autoOpenAccountPicker) {
        if (autoOpenAccountPicker) {
            onPickerLaunched()
            checkingAuto = false
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                },
                scope = scope,
                onAuthCancelled = {
                    isLoading = false
                }
            )
        } else {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    checkingAuto = false
                    onAuthSuccess()
                },
                onUnauthenticated = {
                    checkingAuto = false
                },
                scope = scope
            )
        }
    }

    val isBusy = isLoading || checkingAuto

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE7F0FD), Color(0xFFF3F6FC), Color(0xFFFCEFF4))
                )
            )
            .drawBehind {
                // Soft sky tint glow behind top-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF93C5FD).copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.10f, size.height * 0.08f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.10f, size.height * 0.08f),
                    radius = size.width * 0.65f
                )
                // Soft emerald hint mid-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF86EFAC).copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.34f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.34f),
                    radius = size.width * 0.55f
                )
                // Soft rose hint lower-left above dock
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF9A8D4).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.56f),
                        radius = size.width * 0.52f
                    ),
                    center = Offset(size.width * 0.08f, size.height * 0.56f),
                    radius = size.width * 0.52f
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── 1. Light Pastel Showcase Area (Brand + Framed 3D Hero + Two-Tone Headline) ──
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Sleek Top Brand Lockup
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        shadowElevation = 4.dp,
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_icon_foreground_1797796685566),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(11.dp))
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        color = SlateNavy,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Surface(
                        color = BrandRose,
                        shape = CircleShape
                    ) {
                        Text(
                            text = stringResource(R.string.badge_pro),
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Softly Framed 3D Hero Illustration Showcase Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFFF6F7FB),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                        .aspectRatio(4f / 3f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_login_hero_1798042327523),
                        contentDescription = "Digital attendance card and cloud backup illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Two-Tone Editorial Headline (Navy + Brand Rose)
                Text(
                    text = "Track Attendance.",
                    color = SlateNavy,
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Pay With Confidence.",
                    color = BrandRose,
                    fontSize = 25.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Smart 1–31 attendance cards, auto salary sheets & Drive backup.",
                    color = Color(0xFF475569),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Soft Pastel-Tinted Trust Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TintedTrustChip(
                        icon = Icons.Default.Sync,
                        label = "Cloud Sync",
                        accent = ActionDriveBlue,
                        bgColor = Color(0xFFE0EEFF)
                    )
                    TintedTrustChip(
                        icon = Icons.Default.CloudDone,
                        label = "Drive Backup",
                        accent = StatusPresentGreen,
                        bgColor = Color(0xFFE3F9EC)
                    )
                    TintedTrustChip(
                        icon = Icons.Default.PictureAsPdf,
                        label = "PDF",
                        accent = BrandRose,
                        bgColor = Color(0xFFFDE8F0)
                    )
                }
            }

            // ── 2. Rich Deep Navy Curved Bottom Action Dock ──
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                color = Color.Transparent,
                shadowElevation = 14.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DrawerBlueTop, SlateNavy, DrawerBlueBottom)
                            )
                        )
                        .navigationBarsPadding()
                ) {
                    // Thin top rose-to-sky highlight line on dock
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF60A5FA), Color(0xFFF472B6), BrandRose)
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (errorMessage != null) {
                            Surface(
                                color = Color(0xFF7F1D1D).copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, Color(0xFFFCA5A5).copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFFECACA),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = errorMessage.orEmpty(),
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Crisp White Primary Google Sign-In Button (pops strongly on Deep Navy)
                        Button(
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = InkDark,
                                disabledContainerColor = Color.White.copy(alpha = 0.80f),
                                disabledContentColor = SlateNavy
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 4.dp,
                                pressedElevation = 1.dp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = DrawerBlueTop,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (checkingAuto) "Checking account…" else "Signing in…",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateNavy
                                )
                            } else {
                                GoogleGMark(size = 21.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Continue with Google",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Frosted Secondary Offline Button
                        OutlinedButton(
                            onClick = onSkipLogin,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White.copy(alpha = 0.12f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("skip_login_button")
                        ) {
                            Text(
                                text = "Skip Login (Continue Offline)",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Private data per Gmail account • Sign in anytime",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 10.5.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        DeveloperCreditBadge(
                            darkBackground = true,
                            text = "Developed by Gauri Shankar Katara"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TintedTrustChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    bgColor: Color
) {
    Surface(
        color = bgColor,
        shape = CircleShape,
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                color = accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/**
 * Crisp high-DPI vector Google "G" mark drawn directly on Canvas.
 */
@Composable
private fun GoogleGMark(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val strokeWidth = this.size.minDimension * 0.21f
        val inset = strokeWidth / 2f
        val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
        val topLeft = Offset(inset, inset)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)

        drawArc(Color(0xFFEA4335), startAngle = 205f, sweepAngle = 110f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
        drawArc(Color(0xFFFBBC05), startAngle = 135f, sweepAngle = 72f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
        drawArc(Color(0xFF34A853), startAngle = 35f, sweepAngle = 102f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
        drawArc(Color(0xFF4285F4), startAngle = -15f, sweepAngle = 52f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)

        val barY = this.size.height / 2f
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(this.size.width * 0.50f, barY),
            end = Offset(this.size.width - inset * 0.35f, barY),
            strokeWidth = strokeWidth * 0.95f
        )
    }
}
