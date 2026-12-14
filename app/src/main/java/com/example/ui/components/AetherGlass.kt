package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAetherTokens

/**
 * Lightweight, allocation-conscious glassmorphism modifier.
 * Combines layered translucent tint, directional specular highlight, crisp border, and elevation shadow
 * without expensive per-frame bitmap blur allocations on scrolling grids.
 */
@Composable
fun Modifier.aetherGlass(
    cornerRadius: Dp = LocalAetherTokens.current.glassCornerRadiusDp.dp,
    alphaOverride: Float? = null,
    tintOverride: Color? = null,
    borderAlphaMultiplier: Float = 1f,
    enableShadow: Boolean = true
): Modifier {
    val tokens = LocalAetherTokens.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val effectiveAlpha = (alphaOverride ?: tokens.transparencyAlpha).coerceIn(0.05f, 0.98f)
    val baseTint = (tintOverride ?: tokens.glassSurface).copy(alpha = effectiveAlpha)

    val shadowMod = if (enableShadow && tokens.glassShadowIntensity > 0.02f && !tokens.glassLowPowerFallback) {
        val elevation = (tokens.glassShadowIntensity * 14f).dp
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = tokens.glassShadow,
            spotColor = tokens.glassShadow,
            clip = false
        )
    } else {
        Modifier
    }

    val bgBrush = if (tokens.glassEnabled && tokens.glassHighlightIntensity > 0.02f && !tokens.glassLowPowerFallback) {
        val topHighlight = tokens.glassHighlight.copy(alpha = (tokens.glassHighlightIntensity * 0.45f).coerceIn(0f, 0.35f))
        Brush.verticalGradient(
            colors = listOf(
                topHighlight.compositeOver(baseTint),
                baseTint
            )
        )
    } else {
        Brush.verticalGradient(colors = listOf(baseTint, baseTint))
    }

    val borderWidth = if (tokens.glowStrength > 0.45f) 1.2.dp else 1.dp
    val borderColor = tokens.glassBorder.copy(
        alpha = (tokens.glassBorderOpacity * borderAlphaMultiplier).coerceIn(0f, 0.9f)
    )

    return this
        .then(shadowMod)
        .clip(shape)
        .background(bgBrush)
        .then(
            if (borderColor.alpha > 0.01f) {
                Modifier.border(borderWidth, borderColor, shape)
            } else {
                Modifier
            }
        )
}

private fun Color.compositeOver(background: Color): Color {
    val a = alpha + background.alpha * (1f - alpha)
    if (a <= 0f) return Color.Transparent
    val r = (red * alpha + background.red * background.alpha * (1f - alpha)) / a
    val g = (green * alpha + background.green * background.alpha * (1f - alpha)) / a
    val b = (blue * alpha + background.blue * background.alpha * (1f - alpha)) / a
    return Color(r, g, b, a)
}
