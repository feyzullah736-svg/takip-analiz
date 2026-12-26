package com.takipanaliz.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.takipanaliz.app.data.ThemeMode

val BrandRose = Color(0xFFE1306C)
val BrandCoral = Color(0xFFFF5E62)
val BrandPlum = Color(0xFF833AB4)
val SuccessGreen = Color(0xFF1F9D6B)
val GuardAmber = Color(0xFFD9822B)
val AlertRed = Color(0xFFD64545)

private val LightColors = lightColorScheme(
    primary = BrandRose,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4EC),
    onPrimaryContainer = Color(0xFF5D0024),
    secondary = BrandPlum,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E5FA),
    onSecondaryContainer = Color(0xFF3E105E),
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = Color(0xFFF7F7FA),
    onBackground = Color(0xFF18181D),
    surface = Color.White,
    onSurface = Color(0xFF18181D),
    surfaceVariant = Color(0xFFEFEEF3),
    onSurfaceVariant = Color(0xFF5A5A67),
    outline = Color(0xFFD5D4DC),
    outlineVariant = Color(0xFFE8E7EE),
    error = AlertRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF6B96),
    onPrimary = Color(0xFF3E0017),
    primaryContainer = Color(0xFF5B1830),
    onPrimaryContainer = Color(0xFFFFD8E3),
    secondary = Color(0xFFC993F0),
    onSecondary = Color(0xFF340C52),
    secondaryContainer = Color(0xFF472063),
    onSecondaryContainer = Color(0xFFF0DBFF),
    tertiary = Color(0xFF5FD3A2),
    onTertiary = Color(0xFF003823),
    background = Color(0xFF0F1014),
    onBackground = Color(0xFFF1F1F5),
    surface = Color(0xFF17181F),
    onSurface = Color(0xFFF1F1F5),
    surfaceVariant = Color(0xFF232530),
    onSurfaceVariant = Color(0xFFA7A8B6),
    outline = Color(0xFF393B49),
    outlineVariant = Color(0xFF292B36),
    error = Color(0xFFFF7A7A),
    onError = Color(0xFF4D0000)
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun TakipAnalizTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
