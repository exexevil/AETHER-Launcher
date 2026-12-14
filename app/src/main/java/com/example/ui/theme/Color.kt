package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Core AETHER Obsidian & Glass Palette
val AetherObsidian = Color(0xFF0A0C12)
val AetherSurfaceDark = Color(0xFF12141B)
val AetherCardDark = Color(0xFF1B1E28)
val AetherCardElevatedDark = Color(0xFF242836)
val AetherBorderDark = Color(0x28FFFFFF)

val AetherMistLight = Color(0xFFF5F7FB)
val AetherSurfaceLight = Color(0xFFFFFFFF)
val AetherCardLight = Color(0xFFECEFF6)
val AetherCardElevatedLight = Color(0xFFE2E7F2)
val AetherBorderLight = Color(0x1F0F172A)

// Accent Palette
val AetherCyan = Color(0xFF38BDF8)
val AetherIndigo = Color(0xFF818CF8)
val AetherEmerald = Color(0xFF34D399)
val AetherAmber = Color(0xFFFBBF24)
val AetherRose = Color(0xFFFB7185)
val AetherViolet = Color(0xFFA78BFA)

val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)

fun computeContrastTextColor(background: Color): Color {
    return if (background.luminance() > 0.44f) Color(0xFF0F172A) else Color(0xFFF8FAFC)
}

fun computeContrastMutedTextColor(background: Color): Color {
    return if (background.luminance() > 0.44f) Color(0xFF475569) else Color(0xFFCBD5E1)
}
