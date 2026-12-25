package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OverlayPresetEntity
import com.example.data.model.FacecamShape
import com.example.data.model.OverlayStyle
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.parseAccentColor

@Composable
fun StreamOverlayPreviewCanvas(
    @DrawableRes gameThumbnailRes: Int,
    overlay: OverlayPresetEntity?,
    modifier: Modifier = Modifier,
    thumbnailUri: String? = null,
    streamTitle: String = "",
    showOverlay: Boolean = true,
    showLiveIndicator: Boolean = true,
    liveTimerText: String? = null,
    isShieldActive: Boolean = false,
    showFacecamSlot: Boolean = false,
    facecamContent: (@Composable () -> Unit)? = null,
) {
    val accent = parseAccentColor(overlay?.accentHex ?: "#00E5FF", SignalCyan)
    val style = OverlayStyle.entries.firstOrNull { it.id == overlay?.styleId } ?: OverlayStyle.NEON_PULSE
    val camShape = FacecamShape.entries.firstOrNull { it.id == overlay?.facecamShapeId } ?: FacecamShape.ROUNDED

    val outerShape = RoundedCornerShape(18.dp)
    val frameBorderColor = when (style) {
        OverlayStyle.NEON_PULSE -> accent.copy(alpha = 0.85f)
        OverlayStyle.CYBER_EDGE -> accent
        OverlayStyle.MINIMAL_BAR -> Color.White.copy(alpha = 0.16f)
        OverlayStyle.TOURNAMENT_GOLD -> accent.copy(alpha = 0.9f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(outerShape)
            .border(
                width = if (style == OverlayStyle.MINIMAL_BAR) 1.dp else 2.dp,
                color = if (showOverlay) frameBorderColor else MaterialTheme.colorScheme.outline,
                shape = outerShape,
            )
            .background(ObsidianVoid),
    ) {
        // Game / screen feed backdrop or Turnip-style privacy shield
        if (isShieldActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                ObsidianVoid,
                                accent.copy(alpha = 0.18f),
                                ObsidianVoid,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(34.dp),
                    )
                    Text(
                        text = "PRIVACY SHIELD ACTIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Stream paused • Be right back",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.72f),
                    )
                }
            }
        } else {
            StudioAsyncImage(
                fallbackRes = gameThumbnailRes,
                modelUri = thumbnailUri,
                contentDescription = "Stream preview frame",
                modifier = Modifier.fillMaxSize(),
            )
            // Subtle bottom gradient vignette so overlay stays legible
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f),
                            ),
                        ),
                    ),
            )
        }

        // Top HUD row
        if (showOverlay && overlay != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (showLiveIndicator && overlay.showLivePill) {
                        LiveBadgePill(
                            label = liveTimerText ?: "LIVE",
                            color = LiveCrimson,
                        )
                    }
                    if (streamTitle.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianVoid.copy(alpha = 0.72f),
                        ) {
                            Text(
                                text = streamTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .size(width = 128.dp, height = 14.dp),
                            )
                        }
                    }
                }

                if (overlay.showUpiBadge && overlay.upiHandle.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianVoid.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(11.dp),
                            )
                            Text(
                                text = overlay.upiHandle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Facecam PiP window slot
            if (showFacecamSlot) {
                val pipModifier = when (camShape) {
                    FacecamShape.CIRCLE -> Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .border(2.dp, accent, CircleShape)
                    FacecamShape.ROUNDED -> Modifier
                        .size(width = 76.dp, height = 58.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(2.dp, accent, RoundedCornerShape(12.dp))
                    FacecamShape.WIDE -> Modifier
                        .size(width = 88.dp, height = 50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(2.dp, accent, RoundedCornerShape(8.dp))
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp, bottom = 18.dp)
                        .then(pipModifier)
                        .background(ObsidianVoid.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (facecamContent != null) {
                        facecamContent()
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = "Facecam preview slot",
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Bottom social & ticker overlay bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart),
            ) {
                if (overlay.showSocialBar || overlay.showTicker) {
                    val barBg = when (style) {
                        OverlayStyle.NEON_PULSE -> Brush.horizontalGradient(
                            listOf(
                                ObsidianVoid.copy(alpha = 0.92f),
                                accent.copy(alpha = 0.35f),
                                ObsidianVoid.copy(alpha = 0.92f),
                            ),
                        )
                        OverlayStyle.CYBER_EDGE -> Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.85f), ObsidianVoid.copy(alpha = 0.95f)),
                        )
                        OverlayStyle.MINIMAL_BAR -> Brush.horizontalGradient(
                            listOf(ObsidianVoid.copy(alpha = 0.78f), ObsidianVoid.copy(alpha = 0.78f)),
                        )
                        OverlayStyle.TOURNAMENT_GOLD -> Brush.horizontalGradient(
                            listOf(
                                ObsidianVoid.copy(alpha = 0.94f),
                                accent.copy(alpha = 0.55f),
                                ObsidianVoid.copy(alpha = 0.94f),
                            ),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(barBg)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (overlay.showSocialBar) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (overlay.youtubeHandle.isNotBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.PlayCircle,
                                                contentDescription = null,
                                                tint = LiveCrimson,
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = overlay.youtubeHandle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    if (overlay.instagramHandle.isNotBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.CameraAlt,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = overlay.instagramHandle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                            )
                                        }
                                    }
                                }
                            }
                            if (overlay.showTicker && overlay.tickerText.isNotBlank()) {
                                Text(
                                    text = overlay.tickerText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
