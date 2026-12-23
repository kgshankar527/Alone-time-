package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Darkens a color by mixing it toward black for tactile 3D bottom bevels.
 */
fun Color.darken(factor: Float = 0.28f): Color {
    val keep = (1f - factor).coerceIn(0f, 1f)
    return Color(
        red = red * keep,
        green = green * keep,
        blue = blue * keep,
        alpha = alpha
    )
}

/**
 * Draws a raised 3D bottom bevel lip and subtle top highlight sheen.
 */
private fun Modifier.raisedLip(
    baseColor: Color,
    lipHeight: Dp,
    cornerRadius: Dp
): Modifier = drawBehind {
    val lipPx = lipHeight.toPx()
    val rPx = cornerRadius.toPx()
    if (lipPx > 0f) {
        drawRoundRect(
            color = baseColor.darken(0.32f),
            topLeft = Offset(0f, size.height - lipPx),
            size = Size(size.width, lipPx),
            cornerRadius = CornerRadius(rPx, rPx)
        )
    }
}

/**
 * Compact, raised 3D pill button with a 48.dp minimum accessible touch target.
 */
@Composable
fun RaisedPillButton(
    label: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = Color.White,
    visualHeight: Dp = 34.dp,
    fontSize: TextUnit = 10.5.sp,
    iconSize: Dp = 14.dp,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String? = null,
    gradientBrush: Brush? = null,
    borderColor: Color? = null,
    cornerRadius: Dp = 7.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val effectiveBg = if (enabled) bgColor else bgColor.copy(alpha = 0.55f)
    val elevation = if (isPressed || !enabled) 1.dp else 5.dp
    val lipHeight = if (isPressed || !enabled) 1.dp else 3.dp
    val resolvedBorder = borderColor ?: Color.White.copy(alpha = if (isPressed) 0.14f else 0.30f)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(visualHeight)
                .padding(top = if (isPressed) 2.dp else 0.dp),
            shape = shape,
            color = if (gradientBrush != null) Color.Transparent else effectiveBg,
            shadowElevation = elevation,
            tonalElevation = if (isPressed) 0.dp else 2.dp,
            border = BorderStroke(1.dp, resolvedBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .then(
                        if (gradientBrush != null) {
                            Modifier.background(gradientBrush, shape)
                        } else {
                            Modifier
                        }
                    )
                    .raisedLip(
                        baseColor = effectiveBg,
                        lipHeight = lipHeight,
                        cornerRadius = cornerRadius
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = contentColor,
                            strokeWidth = 2.dp
                        )
                        if (!loadingText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = loadingText,
                                color = contentColor,
                                fontSize = fontSize,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(iconSize)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = label,
                            color = contentColor,
                            fontSize = fontSize,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            lineHeight = (fontSize.value + 2f).sp,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact raised stacked icon+label button (used for Add / Edit / Delete worker).
 */
@Composable
fun RaisedStackedActionButton(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualHeight: Dp = 38.dp,
    cornerRadius: Dp = 7.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(cornerRadius)
    val elevation = if (isPressed) 1.dp else 5.dp
    val lipHeight = if (isPressed) 1.dp else 3.dp

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(visualHeight)
                .padding(top = if (isPressed) 2.dp else 0.dp),
            shape = shape,
            color = bgColor,
            shadowElevation = elevation,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .raisedLip(
                        baseColor = bgColor,
                        lipHeight = lipHeight,
                        cornerRadius = cornerRadius
                    )
                    .padding(horizontal = 3.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 9.5.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact raised 3D square icon button visual with 48.dp accessible touch target.
 */
@Composable
fun RaisedIconBoxButton(
    icon: ImageVector,
    contentDescription: String,
    bgColor: Color,
    iconTint: Color = Color.White,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualSize: Dp = 32.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 7.dp,
    borderColor: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(cornerRadius)
    val elevation = if (isPressed) 1.dp else 4.dp
    val lipHeight = if (isPressed) 1.dp else 2.5.dp
    val resolvedBorder = borderColor ?: Color.White.copy(alpha = if (isPressed) 0.14f else 0.30f)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(visualSize)
                .padding(top = if (isPressed) 1.5.dp else 0.dp),
            shape = shape,
            color = bgColor,
            shadowElevation = elevation,
            border = BorderStroke(1.dp, resolvedBorder)
        ) {
            Box(
                modifier = Modifier
                    .clip(shape)
                    .raisedLip(
                        baseColor = bgColor,
                        lipHeight = lipHeight,
                        cornerRadius = cornerRadius
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

/**
 * Tiny, subtle pill badge displaying developer credit cleanly at the bottom of screens.
 */
@Composable
fun DeveloperCreditBadge(
    modifier: Modifier = Modifier,
    darkBackground: Boolean = false,
    text: String = "Developed by Gauri Shankar Katara"
) {
    val bgColor = if (darkBackground) Color.White.copy(alpha = 0.12f) else Color(0xFFF1F5F9)
    val borderColor = if (darkBackground) Color.White.copy(alpha = 0.25f) else Color(0xFFCBD5E1)
    val textColor = if (darkBackground) Color.White.copy(alpha = 0.90f) else Color(0xFF475569)
    val accentColor = if (darkBackground) Color(0xFFFDA4AF) else Color(0xFFB03060)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = bgColor,
            shape = CircleShape,
            border = BorderStroke(0.75.dp, borderColor),
            shadowElevation = if (darkBackground) 0.dp else 1.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    text = text,
                    color = textColor,
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

