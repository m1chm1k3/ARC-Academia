package com.arc.academia.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import android.app.Activity

@Immutable
class ArcColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val accentSoft: Color,
    val text: Color,
    val textDim: Color,
    val outline: Color,
    val track: Color
)

val DarkArc = ArcColors(
    isDark = true,
    bg = Color(0xFF060E1D),
    surface = Color(0xFF0B1A31),
    surface2 = Color(0xFF10264A),
    primary = Color(0xFF9CCBFF),
    onPrimary = Color(0xFF08203F),
    accent = Color(0xFF5AA7FF),
    accentSoft = Color(0xFF1F4170),
    text = Color(0xFFFFFFFF),
    textDim = Color(0xFFA7BEDD),
    outline = Color(0xFF2A4B7A),
    track = Color(0xFF1C3860)
)

val LightArc = ArcColors(
    isDark = false,
    bg = Color(0xFFF4F8FF),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFE6F0FF),
    primary = Color(0xFF0C2548),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFF4F9BF5),
    accentSoft = Color(0xFFD5E7FF),
    text = Color(0xFF060E1D),
    textDim = Color(0xFF5A6F8F),
    outline = Color(0xFFC3D6F2),
    track = Color(0xFFDCE9FB)
)

val LocalArc = staticCompositionLocalOf { DarkArc }

val A: ArcColors
    @Composable @ReadOnlyComposable get() = LocalArc.current

private val ArcTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 40.sp, letterSpacing = (-1).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.4.sp)
)

@Composable
fun ArcTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) DarkArc else LightArc
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.primary, onPrimary = c.onPrimary,
            primaryContainer = c.accentSoft, onPrimaryContainer = c.text,
            secondary = c.accent, onSecondary = c.onPrimary,
            secondaryContainer = c.accentSoft, onSecondaryContainer = c.text,
            background = c.bg, onBackground = c.text,
            surface = c.surface, onSurface = c.text,
            surfaceVariant = c.surface2, onSurfaceVariant = c.textDim,
            surfaceContainerLowest = c.bg, surfaceContainerLow = c.surface,
            surfaceContainer = c.surface, surfaceContainerHigh = c.surface2,
            surfaceContainerHighest = c.surface2,
            outline = c.outline, outlineVariant = c.outline
        )
    } else {
        lightColorScheme(
            primary = c.primary, onPrimary = c.onPrimary,
            primaryContainer = c.accentSoft, onPrimaryContainer = c.text,
            secondary = c.accent, onSecondary = c.onPrimary,
            secondaryContainer = c.accentSoft, onSecondaryContainer = c.text,
            background = c.bg, onBackground = c.text,
            surface = c.surface, onSurface = c.text,
            surfaceVariant = c.surface2, onSurfaceVariant = c.textDim,
            surfaceContainerLowest = c.surface, surfaceContainerLow = c.surface,
            surfaceContainer = c.surface, surfaceContainerHigh = c.surface,
            surfaceContainerHighest = c.surface2,
            outline = c.outline, outlineVariant = c.outline
        )
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val ctl = WindowCompat.getInsetsController(window, view)
                ctl.isAppearanceLightStatusBars = !dark
                ctl.isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(LocalArc provides c) {
        MaterialTheme(colorScheme = scheme, typography = ArcTypography, content = content)
    }
}
