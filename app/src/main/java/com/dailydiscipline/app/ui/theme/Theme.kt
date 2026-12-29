package com.dailydiscipline.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.dailydiscipline.app.domain.model.ThemeMode

@Immutable
data class DisciplineExtendedColors(
    val accentGreen: Color,
    val accentGreenSoft: Color,
    val accentPurple: Color,
    val accentPurpleSoft: Color,
    val accentAmber: Color,
    val accentRed: Color,
    val accentCyan: Color,
    val cardBorder: Color,
    val navyGradientStart: Color,
    val navyGradientEnd: Color,
    val mutedText: Color,
    val isDark: Boolean
)

val LocalDisciplineColors = staticCompositionLocalOf {
    DisciplineExtendedColors(
        accentGreen = Color(0xFF10B981),
        accentGreenSoft = Color(0xFF10B981).copy(alpha = 0.16f),
        accentPurple = Color(0xFF8B5CF6),
        accentPurpleSoft = Color(0xFF8B5CF6).copy(alpha = 0.16f),
        accentAmber = Color(0xFFF59E0B),
        accentRed = Color(0xFFEF4444),
        accentCyan = Color(0xFF38BDF8),
        cardBorder = Color(0xFF282F47),
        navyGradientStart = Color(0xFF0E1528),
        navyGradientEnd = Color(0xFF1B1638),
        mutedText = Color(0xFF94A3B8),
        isDark = true
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8B5CF6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2A1E52),
    onPrimaryContainer = Color(0xFFE5DCFF),
    secondary = Color(0xFF10B981),
    onSecondary = Color(0xFF052E1F),
    secondaryContainer = Color(0xFF0F352B),
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = Color(0xFFF59E0B),
    background = Color(0xFF0C0E14),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF141824),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1C2233),
    onSurfaceVariant = Color(0xFFA8B3C7),
    outline = Color(0xFF2C344D),
    outlineVariant = Color(0xFF23293E),
    error = Color(0xFFEF4444),
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFF4F6FB),
    onBackground = Color(0xFF0B1020),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1020),
    surfaceVariant = Color(0xFFECEFF7),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFD8DFEC),
    outlineVariant = Color(0xFFE6EAF4),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkExtended = DisciplineExtendedColors(
    accentGreen = Color(0xFF10B981),
    accentGreenSoft = Color(0xFF10B981).copy(alpha = 0.16f),
    accentPurple = Color(0xFF8B5CF6),
    accentPurpleSoft = Color(0xFF8B5CF6).copy(alpha = 0.18f),
    accentAmber = Color(0xFFF59E0B),
    accentRed = Color(0xFFEF4444),
    accentCyan = Color(0xFF38BDF8),
    cardBorder = Color(0xFF262D45),
    navyGradientStart = Color(0xFF0D1426),
    navyGradientEnd = Color(0xFF1E1740),
    mutedText = Color(0xFF94A3B8),
    isDark = true
)

private val LightExtended = DisciplineExtendedColors(
    accentGreen = Color(0xFF059669),
    accentGreenSoft = Color(0xFF10B981).copy(alpha = 0.14f),
    accentPurple = Color(0xFF7C3AED),
    accentPurpleSoft = Color(0xFF7C3AED).copy(alpha = 0.12f),
    accentAmber = Color(0xFFD97706),
    accentRed = Color(0xFFDC2626),
    accentCyan = Color(0xFF0284C7),
    cardBorder = Color(0xFFE2E7F2),
    navyGradientStart = Color(0xFF0B1020),
    navyGradientEnd = Color(0xFF261D52),
    mutedText = Color(0xFF64748B),
    isDark = false
)

private val DisciplineTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun DailyDisciplineTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (isDark) DarkExtended else LightExtended

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalDisciplineColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DisciplineTypography,
            content = content
        )
    }
}

object DisciplineTheme {
    val colors: DisciplineExtendedColors
        @Composable get() = LocalDisciplineColors.current
}
