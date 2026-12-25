package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Obsidian Esports Studio Palette
val ObsidianVoid = Color(0xFF080B12)
val StudioSlate = Color(0xFF101624)
val ElevatedDeck = Color(0xFF161E31)
val HighestDeck = Color(0xFF1F2A42)
val BorderGlass = Color(0xFF283552)

// Signature Broadcast Accents
val SignalCyan = Color(0xFF00E5FF)
val SignalCyanDeep = Color(0xFF0097B2)
val SignalCyanContainer = Color(0xFF0A2E38)

val LiveCrimson = Color(0xFFFF3B5C)
val LiveCrimsonContainer = Color(0xFF3E121D)

val NeonMint = Color(0xFF22E58B)
val NeonMintContainer = Color(0xFF0D3322)

val TourneyAmber = Color(0xFFFFB020)
val ElectricViolet = Color(0xFF8B5CF6)

// Typography Neutrals
val TextPrimary = Color(0xFFF3F6FC)
val TextSecondary = Color(0xFF9AA8C4)
val TextMuted = Color(0xFF667594)

// Overlay Accent Options
val OverlayAccentSwatches = listOf(
    "#00E5FF",
    "#FF3B5C",
    "#22E58B",
    "#FFB020",
    "#8B5CF6",
    "#F472B6",
)

fun parseAccentColor(hex: String, fallback: Color = SignalCyan): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
