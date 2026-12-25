package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PulseCastDarkColorScheme = darkColorScheme(
    primary = SignalCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = SignalCyanContainer,
    onPrimaryContainer = SignalCyan,
    secondary = LiveCrimson,
    onSecondary = TextPrimary,
    secondaryContainer = LiveCrimsonContainer,
    onSecondaryContainer = LiveCrimson,
    tertiary = NeonMint,
    onTertiary = ObsidianVoid,
    tertiaryContainer = NeonMintContainer,
    onTertiaryContainer = NeonMint,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = StudioSlate,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedDeck,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = StudioSlate,
    surfaceContainer = ElevatedDeck,
    surfaceContainerHigh = HighestDeck,
    surfaceContainerHighest = BorderGlass,
    outline = BorderGlass,
    outlineVariant = ElevatedDeck,
    error = LiveCrimson,
    onError = TextPrimary,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = LiveCrimson,
)

private val PulseCastShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PulseCastDarkColorScheme,
        typography = PulseCastTypography,
        shapes = PulseCastShapes,
        content = content,
    )
}
