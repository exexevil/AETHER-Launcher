package com.example.ui.theme

import android.os.Build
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
import com.example.core.model.AetherThemeId
import com.example.core.model.GlassVariant
import com.example.core.model.IconShapeOption
import com.example.core.model.LauncherSettings

@Immutable
data class AetherThemeSpec(
    val id: AetherThemeId,
    val isDark: Boolean,
    val background: Color,
    val backgroundGradientEnd: Color,
    val surface: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val glassTint: Color,
    val borderColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val defaultCornerRadiusDp: Int,
    val glowStrength: Float
)

@Immutable
data class AetherDesignTokens(
    val themeId: AetherThemeId = AetherThemeId.OBSIDIAN_GLASS,
    val glassSurface: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val glassShadow: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val backgroundGradientStart: Color,
    val backgroundGradientEnd: Color,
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
    val glassBlurDp: Float = 14f,
    val glassBorderOpacity: Float = 0.28f,
    val glassHighlightIntensity: Float = 0.22f,
    val glassShadowIntensity: Float = 0.30f,
    val glassCornerRadiusDp: Int = 20,
    val glassLowPowerFallback: Boolean = false,
    val glowStrength: Float = 0.25f,
    val reducedMotion: Boolean = false
)

val LocalAetherTokens = staticCompositionLocalOf {
    AetherDesignTokens(
        glassSurface = Color(0xB8181B24),
        glassBorder = AetherBorderDark,
        glassHighlight = Color.White.copy(alpha = 0.16f),
        glassShadow = Color.Black.copy(alpha = 0.35f),
        cardSurface = AetherCardDark,
        cardElevated = AetherCardElevatedDark,
        backgroundGradientStart = AetherObsidian,
        backgroundGradientEnd = Color(0xFF141926),
        accent = AetherCyan,
        secondaryAccent = AetherIndigo
    )
}

fun themeSpecFor(id: AetherThemeId): AetherThemeSpec = when (id) {
    AetherThemeId.OBSIDIAN_GLASS -> AetherThemeSpec(
        id = id,
        isDark = true,
        background = Color(0xFF0A0C12),
        backgroundGradientEnd = Color(0xFF141824),
        surface = Color(0xFF12151E),
        cardSurface = Color(0xFF1B1F2B),
        cardElevated = Color(0xFF252A3A),
        glassTint = Color(0xFF1A1E29),
        borderColor = Color(0xFFFFFFFF),
        highlightColor = Color(0xFFE2E8F0),
        shadowColor = Color(0xFF000000),
        primaryAccent = Color(0xFF94A3B8),
        secondaryAccent = Color(0xFF38BDF8),
        onPrimary = Color(0xFF060A10),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8),
        defaultCornerRadiusDp = 20,
        glowStrength = 0.18f
    )

    AetherThemeId.AURORA_NEON -> AetherThemeSpec(
        id = id,
        isDark = true,
        background = Color(0xFF060B14),
        backgroundGradientEnd = Color(0xFF0D2132),
        surface = Color(0xFF0B1320),
        cardSurface = Color(0xFF121E30),
        cardElevated = Color(0xFF1A2B42),
        glassTint = Color(0xFF0F1D2E),
        borderColor = Color(0xFF34D399),
        highlightColor = Color(0xFF38BDF8),
        shadowColor = Color(0xFF020617),
        primaryAccent = Color(0xFF22D3EE),
        secondaryAccent = Color(0xFF34D399),
        onPrimary = Color(0xFF03141A),
        textPrimary = Color(0xFFF0FDFA),
        textSecondary = Color(0xFF93C5FD),
        defaultCornerRadiusDp = 22,
        glowStrength = 0.55f
    )

    AetherThemeId.MINIMAL_WHITE -> AetherThemeSpec(
        id = id,
        isDark = false,
        background = Color(0xFFF8FAFC),
        backgroundGradientEnd = Color(0xFFEEF2F6),
        surface = Color(0xFFFFFFFF),
        cardSurface = Color(0xFFFFFFFF),
        cardElevated = Color(0xFFF1F5F9),
        glassTint = Color(0xFFFFFFFF),
        borderColor = Color(0xFF0F172A),
        highlightColor = Color(0xFFFFFFFF),
        shadowColor = Color(0xFF64748B),
        primaryAccent = Color(0xFF0F172A),
        secondaryAccent = Color(0xFF0284C7),
        onPrimary = Color.White,
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        defaultCornerRadiusDp = 16,
        glowStrength = 0.06f
    )

    AetherThemeId.MIDNIGHT_AMOLED -> AetherThemeSpec(
        id = id,
        isDark = true,
        background = Color(0xFF000000),
        backgroundGradientEnd = Color(0xFF050507),
        surface = Color(0xFF000000),
        cardSurface = Color(0xFF0A0A0D),
        cardElevated = Color(0xFF14141A),
        glassTint = Color(0xFF08080A),
        borderColor = Color(0xFFE2E8F0),
        highlightColor = Color(0xFFFFFFFF),
        shadowColor = Color(0xFF000000),
        primaryAccent = Color(0xFFE2E8F0),
        secondaryAccent = Color(0xFF38BDF8),
        onPrimary = Color(0xFF000000),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFF9CA3AF),
        defaultCornerRadiusDp = 18,
        glowStrength = 0.12f
    )

    AetherThemeId.ARCTIC_FROST -> AetherThemeSpec(
        id = id,
        isDark = false,
        background = Color(0xFFEAF4FF),
        backgroundGradientEnd = Color(0xFFD6E9FA),
        surface = Color(0xFFF5FAFF),
        cardSurface = Color(0xFFEFF6FF),
        cardElevated = Color(0xFFE0EEFD),
        glassTint = Color(0xFFF0F8FF),
        borderColor = Color(0xFF0284C7),
        highlightColor = Color(0xFFFFFFFF),
        shadowColor = Color(0xFF38BDF8),
        primaryAccent = Color(0xFF0284C7),
        secondaryAccent = Color(0xFF06B6D4),
        onPrimary = Color.White,
        textPrimary = Color(0xFF0C1E33),
        textSecondary = Color(0xFF3B5C7E),
        defaultCornerRadiusDp = 24,
        glowStrength = 0.20f
    )

    AetherThemeId.SUNSET_GRADIENT -> AetherThemeSpec(
        id = id,
        isDark = true,
        background = Color(0xFF1A0E1E),
        backgroundGradientEnd = Color(0xFF3B192B),
        surface = Color(0xFF231328),
        cardSurface = Color(0xFF2E1933),
        cardElevated = Color(0xFF3C223F),
        glassTint = Color(0xFF331936),
        borderColor = Color(0xFFFB923C),
        highlightColor = Color(0xFFFDE68A),
        shadowColor = Color(0xFF110714),
        primaryAccent = Color(0xFFFB923C),
        secondaryAccent = Color(0xFFF43F5E),
        onPrimary = Color(0xFF230A06),
        textPrimary = Color(0xFFFFF7ED),
        textSecondary = Color(0xFFFDBA74),
        defaultCornerRadiusDp = 24,
        glowStrength = 0.42f
    )

    AetherThemeId.CYBERPUNK -> AetherThemeSpec(
        id = id,
        isDark = true,
        background = Color(0xFF090612),
        backgroundGradientEnd = Color(0xFF1E0B36),
        surface = Color(0xFF120B22),
        cardSurface = Color(0xFF1B1033),
        cardElevated = Color(0xFF271747),
        glassTint = Color(0xFF1A0F30),
        borderColor = Color(0xFFFF2A85),
        highlightColor = Color(0xFF00F5D4),
        shadowColor = Color(0xFF05020A),
        primaryAccent = Color(0xFFFF2A85),
        secondaryAccent = Color(0xFF00F5D4),
        onPrimary = Color(0xFF14020B),
        textPrimary = Color(0xFFFDF2F8),
        textSecondary = Color(0xFFC084FC),
        defaultCornerRadiusDp = 12,
        glowStrength = 0.65f
    )

    AetherThemeId.MATERIAL_YOU -> AetherThemeSpec(
        id = id,
        isDark = true,
        background = Color(0xFF111318),
        backgroundGradientEnd = Color(0xFF1C2029),
        surface = Color(0xFF181B22),
        cardSurface = Color(0xFF232732),
        cardElevated = Color(0xFF2D3342),
        glassTint = Color(0xFF212633),
        borderColor = Color(0xFF93C5FD),
        highlightColor = Color(0xFFDBEAFE),
        shadowColor = Color(0xFF090B0F),
        primaryAccent = Color(0xFF93C5FD),
        secondaryAccent = Color(0xFFA5B4FC),
        onPrimary = Color(0xFF0B172A),
        textPrimary = Color(0xFFF1F5F9),
        textSecondary = Color(0xFF94A3B8),
        defaultCornerRadiusDp = 26,
        glowStrength = 0.22f
    )

    AetherThemeId.LAVENDER_DREAM -> AetherThemeSpec(
        id = id,
        isDark = false,
        background = Color(0xFFF3EEFF),
        backgroundGradientEnd = Color(0xFFE6DCFF),
        surface = Color(0xFFFAF7FF),
        cardSurface = Color(0xFFF5EFFF),
        cardElevated = Color(0xFFEBE0FF),
        glassTint = Color(0xFFF4ECFF),
        borderColor = Color(0xFF8B5CF6),
        highlightColor = Color(0xFFFFFFFF),
        shadowColor = Color(0xFF7C3AED),
        primaryAccent = Color(0xFF7C3AED),
        secondaryAccent = Color(0xFFEC4899),
        onPrimary = Color.White,
        textPrimary = Color(0xFF23163B),
        textSecondary = Color(0xFF5B4782),
        defaultCornerRadiusDp = 24,
        glowStrength = 0.24f
    )

    AetherThemeId.CRYSTAL_CLEAR -> AetherThemeSpec(
        id = id,
        isDark = true,
        background = Color(0xFF0C121C),
        backgroundGradientEnd = Color(0xFF172334),
        surface = Color(0xFF141E2E),
        cardSurface = Color(0xFF1E2B40),
        cardElevated = Color(0xFF283952),
        glassTint = Color(0xFF24344D),
        borderColor = Color(0xFFFFFFFF),
        highlightColor = Color(0xFFFFFFFF),
        shadowColor = Color(0xFF04070D),
        primaryAccent = Color(0xFFE0F2FE),
        secondaryAccent = Color(0xFF7DD3FC),
        onPrimary = Color(0xFF091522),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFCBD5E1),
        defaultCornerRadiusDp = 24,
        glowStrength = 0.30f
    )
}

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
    settings: LauncherSettings = LauncherSettings(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val spec = themeSpecFor(settings.selectedTheme)

    val useDark = when (settings.glassVariant) {
        GlassVariant.DARK -> true
        GlassVariant.LIGHT -> false
        GlassVariant.AUTO -> spec.isDark
    }

    val (presetPrimary, presetSecondary) = settings.accentPreset.toColors()
    val effectivePrimary = when {
        settings.useCustomAccent -> Color(settings.customAccentHex)
        settings.selectedTheme == AetherThemeId.MATERIAL_YOU -> presetPrimary
        settings.accentPreset != AccentPreset.AETHER_CYAN -> presetPrimary
        else -> spec.primaryAccent
    }
    val effectiveSecondary = when {
        settings.useCustomAccent -> spec.secondaryAccent
        settings.accentPreset != AccentPreset.AETHER_CYAN -> presetSecondary
        else -> spec.secondaryAccent
    }

    val dynamicScheme = if (settings.selectedTheme == AetherThemeId.MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else null

    val colorScheme = if (dynamicScheme != null) {
        if (settings.useCustomAccent) {
            dynamicScheme.copy(primary = effectivePrimary)
        } else {
            dynamicScheme
        }
    } else if (spec.isDark) {
        darkColorScheme(
            primary = effectivePrimary,
            onPrimary = spec.onPrimary,
            secondary = effectiveSecondary,
            onSecondary = spec.onPrimary,
            tertiary = AetherEmerald,
            background = spec.background,
            onBackground = spec.textPrimary,
            surface = spec.surface,
            onSurface = spec.textPrimary,
            surfaceVariant = spec.cardSurface,
            onSurfaceVariant = spec.textSecondary,
            outline = spec.borderColor.copy(alpha = settings.glassBorderOpacity.coerceIn(0.12f, 0.7f)),
            error = AetherRose
        )
    } else {
        lightColorScheme(
            primary = effectivePrimary,
            onPrimary = spec.onPrimary,
            secondary = effectiveSecondary,
            onSecondary = spec.onPrimary,
            tertiary = AetherEmerald,
            background = spec.background,
            onBackground = spec.textPrimary,
            surface = spec.surface,
            onSurface = spec.textPrimary,
            surfaceVariant = spec.cardSurface,
            onSurfaceVariant = spec.textSecondary,
            outline = spec.borderColor.copy(alpha = settings.glassBorderOpacity.coerceIn(0.12f, 0.6f)),
            error = Color(0xFFDC2626)
        )
    }

    val effectiveAlpha = if (settings.glassEnabled) {
        val base = settings.transparencyAlpha.coerceIn(0.15f, 0.96f)
        if (settings.selectedTheme == AetherThemeId.CRYSTAL_CLEAR) (base * 0.72f).coerceAtLeast(0.18f) else base
    } else {
        0.96f
    }

    val baseGlassTint = if (settings.glassUseThemeTint) {
        if (settings.glassVariant == GlassVariant.LIGHT && spec.isDark) {
            Color(0xFFEFF6FF)
        } else if (settings.glassVariant == GlassVariant.DARK && !spec.isDark) {
            Color(0xFF141824)
        } else {
            spec.glassTint
        }
    } else {
        Color(settings.glassTintHex)
    }

    val radius = settings.glassCornerRadiusDp.coerceIn(6, 36)
    val shapes = Shapes(
        extraSmall = RoundedCornerShape((radius * 0.4f).dp),
        small = RoundedCornerShape((radius * 0.65f).dp),
        medium = RoundedCornerShape(radius.dp),
        large = RoundedCornerShape((radius + 4).dp),
        extraLarge = RoundedCornerShape((radius + 10).dp)
    )

    val tokens = AetherDesignTokens(
        themeId = spec.id,
        glassSurface = baseGlassTint.copy(alpha = effectiveAlpha),
        glassBorder = spec.borderColor.copy(alpha = settings.glassBorderOpacity.coerceIn(0f, 0.85f)),
        glassHighlight = spec.highlightColor.copy(alpha = settings.glassHighlightIntensity.coerceIn(0f, 0.7f)),
        glassShadow = spec.shadowColor.copy(alpha = settings.glassShadowIntensity.coerceIn(0f, 0.8f)),
        cardSurface = spec.cardSurface,
        cardElevated = spec.cardElevated,
        backgroundGradientStart = spec.background,
        backgroundGradientEnd = spec.backgroundGradientEnd,
        accent = colorScheme.primary,
        secondaryAccent = colorScheme.secondary,
        cornerRadiusMd = radius.dp,
        cornerRadiusLg = (radius + 4).dp,
        isDark = useDark,
        glassEnabled = settings.glassEnabled,
        transparencyAlpha = effectiveAlpha,
        glassBlurDp = settings.glassBlurDp,
        glassBorderOpacity = settings.glassBorderOpacity,
        glassHighlightIntensity = settings.glassHighlightIntensity,
        glassShadowIntensity = settings.glassShadowIntensity,
        glassCornerRadiusDp = radius,
        glassLowPowerFallback = settings.glassLowPowerFallback || settings.reducedMotion,
        glowStrength = spec.glowStrength,
        reducedMotion = settings.reducedMotion
    )

    CompositionLocalProvider(LocalAetherTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AetherTypography,
            shapes = shapes,
            content = content
        )
    }
}
