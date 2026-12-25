package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GamingClubEntity
import com.example.data.local.OverlayPresetEntity
import com.example.data.local.StreamSessionEntity
import com.example.data.model.CreatorPreferences
import com.example.data.model.GameCatalog
import com.example.data.model.GameCatalogItem
import com.example.data.model.formatDuration
import com.example.ui.components.GradientActionButton
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.TelemetryChip
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NeonMint
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.TourneyAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeStudioScreen(
    preferences: CreatorPreferences,
    sessions: List<StreamSessionEntity>,
    clubs: List<GamingClubEntity>,
    activeOverlay: OverlayPresetEntity?,
    isLiveActive: Boolean,
    liveElapsedSeconds: Long,
    onStartStreamSetup: () -> Unit,
    onQuickGameStream: (String) -> Unit,
    onOpenLiveStudio: () -> Unit,
    onOpenClub: (Long) -> Unit,
    onNavigateToClubs: () -> Unit,
    onNavigateToOverlays: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(SignalCyan, LiveCrimson),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LiveTv,
                                contentDescription = null,
                                tint = ObsidianVoid,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = stringResource(R.string.studio_tagline),
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalCyan,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TelemetryChip(
                            label = stringResource(R.string.local_mode_badge),
                            accent = NeonMint,
                        )
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onNavigateToProfile)
                                .testTag("home_profile_button"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            if (preferences.avatarUri != null) {
                                StudioAsyncImage(
                                    fallbackRes = R.drawable.img_studio_hero_1798198216479,
                                    modelUri = preferences.avatarUri,
                                    contentDescription = stringResource(R.string.cd_avatar),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = preferences.creatorName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SignalCyan,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active live banner if stream is running
            if (isLiveActive) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenLiveStudio)
                            .testTag("resume_live_banner"),
                        shape = RoundedCornerShape(18.dp),
                        color = LiveCrimson.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                LiveBadgePill(label = formatDuration(liveElapsedSeconds))
                                Column {
                                    Text(
                                        text = "Session running",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = "Tap to return to live controls",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Open live studio",
                                tint = LiveCrimson,
                            )
                        }
                    }
                }
            }

            // Hero Broadcast Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, SignalCyan.copy(alpha = 0.25f)),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        StudioAsyncImage(
                            fallbackRes = R.drawable.img_studio_hero_1798198216479,
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            ObsidianVoid.copy(alpha = 0.94f),
                                            ObsidianVoid.copy(alpha = 0.72f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            ObsidianVoid.copy(alpha = 0.85f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LiveBadgePill(label = "READY", isPulsing = true, color = SignalCyan)
                                TelemetryChip(
                                    label = "${preferences.defaultResolution.removePrefix("P")}p • ${preferences.defaultFps} FPS",
                                    accent = TourneyAmber,
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.studio_hero_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                )
                                Text(
                                    text = stringResource(R.string.studio_hero_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    GradientActionButton(
                                        text = stringResource(R.string.action_set_up_stream),
                                        icon = Icons.Rounded.Bolt,
                                        onClick = onStartStreamSetup,
                                        gradientColors = listOf(LiveCrimson, Color(0xFFFF6B35)),
                                        contentColor = Color.White,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("home_setup_stream_button"),
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(onClick = onNavigateToOverlays)
                                            .testTag("home_overlays_shortcut"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = ObsidianVoid.copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, SignalCyan.copy(alpha = 0.55f)),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Layers,
                                                contentDescription = "Customize overlay",
                                                tint = SignalCyan,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Studio Quick Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val totalMins = sessions.sumOf { it.durationSeconds } / 60
                    QuickMetricTile(
                        label = "STREAMS",
                        value = "${sessions.size}",
                        icon = Icons.Rounded.LiveTv,
                        accent = LiveCrimson,
                        modifier = Modifier.weight(1f),
                    )
                    QuickMetricTile(
                        label = "MINUTES",
                        value = "$totalMins",
                        icon = Icons.Rounded.Schedule,
                        accent = SignalCyan,
                        modifier = Modifier.weight(1f),
                    )
                    QuickMetricTile(
                        label = "OVERLAY",
                        value = activeOverlay?.name?.split(" ")?.firstOrNull() ?: "Neon",
                        icon = Icons.Rounded.Layers,
                        accent = NeonMint,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onNavigateToOverlays),
                    )
                }
            }

            // Quick Game Launch Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(
                        title = "Quick Start Game",
                        actionText = "Setup",
                        onActionClick = onStartStreamSetup,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(GameCatalog.items.take(4), key = { it.id }) { game ->
                            GameQuickCard(
                                game = game,
                                onClick = { onQuickGameStream(game.id) },
                            )
                        }
                    }
                }
            }

            // Gaming Clubs Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(
                        title = "Your Squad Clubs",
                        actionText = "View All",
                        onActionClick = onNavigateToClubs,
                    )
                    clubs.take(2).forEach { club ->
                        val game = GameCatalog.findById(club.gameId)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenClub(club.id) }
                                .testTag("home_club_card_${club.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (club.isHostRoomOpen) NeonMint.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.outline,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                StudioAsyncImage(
                                    fallbackRes = game.thumbnailRes,
                                    contentDescription = game.name,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = club.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (club.isHostRoomOpen) {
                                            LiveBadgePill(
                                                label = "OPEN",
                                                color = NeonMint,
                                                isPulsing = true,
                                            )
                                        }
                                    }
                                    Text(
                                        text = club.roomTopic,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = club.gameName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SignalCyan,
                                        )
                                        Text(
                                            text = "• ${club.language}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = if (club.isHostRoomOpen) NeonMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Recent Stream History
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(
                        title = "Recent Broadcasts",
                        actionText = if (sessions.isNotEmpty()) "History" else null,
                        onActionClick = if (sessions.isNotEmpty()) onNavigateToProfile else null,
                    )
                    if (sessions.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SignalCyan.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsEsports,
                                        contentDescription = null,
                                        tint = SignalCyan,
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "No streams recorded yet",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = "Tap Set Up Stream to configure your first broadcast & save session logs.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        sessions.take(3).forEach { session ->
                            RecentStreamCard(session = session)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickMetricTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GameQuickCard(
    game: GameCatalogItem,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("quick_game_${game.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
            ) {
                StudioAsyncImage(
                    fallbackRes = game.thumbnailRes,
                    contentDescription = game.name,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.85f)),
                            ),
                        ),
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = ObsidianVoid.copy(alpha = 0.78f),
                ) {
                    Text(
                        text = game.shortTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = game.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Tap to stream",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RecentStreamCard(session: StreamSessionEntity) {
    val game = GameCatalog.findById(session.gameId)
    val dateStr = SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(session.startedAtMillis))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudioAsyncImage(
                fallbackRes = game.thumbnailRes,
                modelUri = session.thumbnailUri,
                contentDescription = session.title,
                modifier = Modifier
                    .size(width = 76.dp, height = 52.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${session.gameName} • ${session.resolution} ${session.fps}fps",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = SignalCyan,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatDuration(session.durationSeconds),
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonMint,
                    fontWeight = FontWeight.Bold,
                )
                if (session.noteCount > 0) {
                    Text(
                        text = "${session.noteCount} notes",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
