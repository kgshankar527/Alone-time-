package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val AttendanceLightColorScheme = lightColorScheme(
    primary = SlateNavy,
    onPrimary = Color.White,
    primaryContainer = DrawerSectionBg,
    onPrimaryContainer = DrawerHeadingBlue,
    secondary = BrandRose,
    onSecondary = Color.White,
    secondaryContainer = BrandRoseSoft,
    onSecondaryContainer = BrandRose,
    tertiary = ExcelGreen,
    onTertiary = Color.White,
    background = Color(0xFFF3F6FA),
    onBackground = InkDark,
    surface = SheetPaper,
    onSurface = InkDark,
    surfaceVariant = ExcelToolbarBg,
    onSurfaceVariant = MutedText,
    outline = ExcelGridLine,
    outlineVariant = LedgerSubtleBorder,
    error = StatusAbsentRed,
    onError = Color.White
)

private val AttendanceShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun AttendanceCardTheme(
    content: @Composable () -> Unit
) {
    // Intentionally light ledger-paper palette to faithfully match the printable Attendance Card sheet
    MaterialTheme(
        colorScheme = AttendanceLightColorScheme,
        typography = AttendanceTypography,
        shapes = AttendanceShapes,
        content = content
    )
}
