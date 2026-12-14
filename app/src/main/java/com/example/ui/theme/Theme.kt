package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.model.AccentPreset
import com.example.core.model.IconShapeOption
import com.example.core.model.ThemeMode

@Immutable
data class AetherDesignTokens(
    val glassSurface: Color,
    val glassBorder: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val spacingXs: Dp = 4.dp,
    val spacingSm: Dp = 8.dp,
    val spacingMd: Dp = 16.dp,
    val spacingLg: Dp = 24.dp,
    val cornerRadiusMd: Dp = 16.dp,
    val cornerRadiusLg: Dp = 24.dp,
    val isDark: Boolean = true,
    val glassEnabled: Boolean = true,
    val transparencyAlpha: Float = 0.72f,
    val reducedMotion: Boolean = false
)

val LocalAetherTokens = staticCompositionLocalOf {
    AetherDesignTokens(
        glassSurface = Color(0xB8181B24),
        glassBorder = AetherBorderDark,
        cardSurface = AetherCardDark,
        cardElevated = AetherCardElevatedDark,
        accent = AetherCyan,
        secondaryAccent = AetherIndigo
    )
}

val AetherShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

fun IconShapeOption.toComposeShape(): Shape = when (this) {
    IconShapeOption.CIRCLE -> CircleShape
    IconShapeOption.SQUIRCLE -> RoundedCornerShape(32)
    IconShapeOption.ROUNDED_SQUARE -> RoundedCornerShape(22)
    IconShapeOption.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomStartPercent = 50,
        bottomEndPercent = 14
    )
    IconShapeOption.SHARP_MODERN -> RoundedCornerShape(12)
}

fun AccentPreset.toColors(): Pair<Color, Color> = when (this) {
    AccentPreset.AETHER_CYAN -> AetherCyan to AetherIndigo
    AccentPreset.NEBULA_VIOLET -> AetherViolet to AetherCyan
    AccentPreset.EMERALD_PULSE -> AetherEmerald to AetherCyan
    AccentPreset.SOLAR_AMBER -> AetherAmber to AetherRose
    AccentPreset.ROSE_QUARTZ -> AetherRose to AetherViolet
    AccentPreset.DYNAMIC_SYSTEM -> AetherCyan to AetherIndigo
}

@Composable
fun AetherLauncherTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.AETHER_CYAN,
    glassEnabled: Boolean = true,
    transparencyAlpha: Float = 0.72f,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val context = LocalContext.current
    val (presetPrimary, presetSecondary) = accentPreset.toColors()

    val colorScheme = if (accentPreset == AccentPreset.DYNAMIC_SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (useDark) {
        darkColorScheme(
            primary = presetPrimary,
            onPrimary = Color(0xFF06101B),
            secondary = presetSecondary,
            onSecondary = Color(0xFF06101B),
            tertiary = AetherEmerald,
            background = AetherObsidian,
            onBackground = TextPrimaryDark,
            surface = AetherSurfaceDark,
            onSurface = TextPrimaryDark,
            surfaceVariant = AetherCardDark,
            onSurfaceVariant = TextSecondaryDark,
            outline = AetherBorderDark,
            error = AetherRose
        )
    } else {
        lightColorScheme(
            primary = presetPrimary,
            onPrimary = Color.White,
            secondary = presetSecondary,
            onSecondary = Color.White,
            tertiary = AetherEmerald,
            background = AetherMistLight,
            onBackground = TextPrimaryLight,
            surface = AetherSurfaceLight,
            onSurface = TextPrimaryLight,
            surfaceVariant = AetherCardLight,
            onSurfaceVariant = TextSecondaryLight,
            outline = AetherBorderLight,
            error = Color(0xFFDC2626)
        )
    }

    val effectiveAlpha = if (glassEnabled) transparencyAlpha.coerceIn(0.25f, 0.96f) else 0.96f
    val tokens = AetherDesignTokens(
        glassSurface = if (useDark) {
            AetherCardDark.copy(alpha = effectiveAlpha)
        } else {
            AetherSurfaceLight.copy(alpha = effectiveAlpha)
        },
        glassBorder = if (useDark) AetherBorderDark else AetherBorderLight,
        cardSurface = if (useDark) AetherCardDark else AetherCardLight,
        cardElevated = if (useDark) AetherCardElevatedDark else AetherCardElevatedLight,
        accent = colorScheme.primary,
        secondaryAccent = colorScheme.secondary,
        isDark = useDark,
        glassEnabled = glassEnabled,
        transparencyAlpha = effectiveAlpha,
        reducedMotion = reducedMotion
    )

    CompositionLocalProvider(LocalAetherTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AetherTypography,
            shapes = AetherShapes,
            content = content
        )
    }
}
