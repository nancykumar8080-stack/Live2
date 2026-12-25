package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class GameCatalogItem(
    val id: String,
    val name: String,
    val shortTag: String,
    val category: String,
    @DrawableRes val thumbnailRes: Int,
)

enum class StreamMood(val label: String) {
    COMPETITIVE("Competitive"),
    CHILL("Chill"),
    FUNNY("Funny"),
    SQUAD_PUSH("Squad Push"),
    TOURNAMENT("Tournament"),
    SOLO_GRIND("Solo Grind"),
}

enum class StreamLanguage(val label: String) {
    HINGLISH("Hinglish"),
    HINDI("Hindi"),
    ENGLISH("English"),
    TAMIL("Tamil"),
    TELUGU("Telugu"),
    MARATHI("Marathi"),
}

enum class StreamResolution(val label: String, val heightPx: Int, val defaultBitrateKbps: Int) {
    P480("480p", 480, 2200),
    P720("720p", 720, 4000),
    P1080("1080p", 1080, 6500),
}

enum class OverlayStyle(val label: String, val id: String) {
    NEON_PULSE("Neon Pulse", "neon_pulse"),
    CYBER_EDGE("Cyber Edge", "cyber_edge"),
    MINIMAL_BAR("Minimal Bar", "minimal_bar"),
    TOURNAMENT_GOLD("Tourney Gold", "tournament_gold"),
}

enum class FacecamShape(val label: String, val id: String) {
    CIRCLE("Circle", "circle"),
    ROUNDED("Rounded", "rounded"),
    WIDE("Wide 16:9", "wide"),
}

enum class StreamPlatform(val label: String, val id: String, val defaultServer: String) {
    YOUTUBE("YouTube", "youtube", "rtmp://a.rtmp.youtube.com/live2"),
    TWITCH("Twitch", "twitch", "rtmp://live.twitch.tv/app"),
    KICK("Kick", "kick", "rtmps://fa723fc1b171.global-contribute.live-video.net/app"),
    FACEBOOK("Facebook", "facebook", "rtmps://live-api-s.facebook.com:443/rtmp"),
    CUSTOM_RTMP("Custom RTMP", "custom_rtmp", ""),
}

data class StreamDraft(
    val gameId: String = "battle_royale",
    val gameName: String = "Battle Royale",
    val title: String = "Rank Push Live • Squad Scrims",
    val description: String = "Playing custom lobbies and ranked grind. Join the club room!",
    val hashtags: String = "#live #gaming #squad #rankpush",
    val mood: StreamMood = StreamMood.SQUAD_PUSH,
    val language: StreamLanguage = StreamLanguage.HINGLISH,
    val thumbnailUri: String? = null,
    val resolution: StreamResolution = StreamResolution.P720,
    val fps: Int = 60,
    val isLandscape: Boolean = true,
    val bitrateKbps: Int = 4000,
    val adaptiveBitrate: Boolean = true,
    val selectedPlatforms: Set<String> = setOf("youtube"),
    val customRtmpUrl: String = "",
    val customStreamKey: String = "",
    val overlayPresetId: Long? = null,
    val enableFacecam: Boolean = false,
    val enableMic: Boolean = true,
    val enableOverlay: Boolean = true,
)

object GameCatalog {
    val items: List<GameCatalogItem> = listOf(
        GameCatalogItem(
            id = "battle_royale",
            name = "Battle Royale",
            shortTag = "BR",
            category = "Survival",
            thumbnailRes = R.drawable.img_game_battle_1798198215584,
        ),
        GameCatalogItem(
            id = "tactical_fps",
            name = "Tactical FPS",
            shortTag = "FPS",
            category = "Shooter",
            thumbnailRes = R.drawable.img_game_fps_1798198216708,
        ),
        GameCatalogItem(
            id = "block_world",
            name = "Block World",
            shortTag = "SBX",
            category = "Sandbox",
            thumbnailRes = R.drawable.img_game_sandbox_1798198217380,
        ),
        GameCatalogItem(
            id = "arena_moba",
            name = "Arena Clash",
            shortTag = "MOBA",
            category = "Strategy",
            thumbnailRes = R.drawable.img_studio_hero_1798198216479,
        ),
        GameCatalogItem(
            id = "just_chatting",
            name = "Just Chatting",
            shortTag = "IRL",
            category = "Talk Show",
            thumbnailRes = R.drawable.img_studio_hero_1798198216479,
        ),
        GameCatalogItem(
            id = "custom_game",
            name = "Custom Game",
            shortTag = "ANY",
            category = "Other",
            thumbnailRes = R.drawable.img_game_battle_1798198215584,
        ),
    )

    fun findById(id: String): GameCatalogItem =
        items.firstOrNull { it.id == id } ?: items.first()
}

data class CreatorPreferences(
    val creatorName: String = "ProStreamer",
    val creatorHandle: String = "@pulsecast.gg",
    val avatarUri: String? = null,
    val defaultResolution: String = StreamResolution.P720.name,
    val defaultFps: Int = 60,
    val defaultLanguage: String = StreamLanguage.HINGLISH.name,
    val adaptiveBitrate: Boolean = true,
    val activeOverlayId: Long = 1L,
)

data class LiveSessionRuntime(
    val isActive: Boolean = false,
    val sessionId: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val isMicMuted: Boolean = false,
    val isFacecamOn: Boolean = false,
    val isFrontCamera: Boolean = true,
    val isShieldActive: Boolean = false,
    val isOverlayVisible: Boolean = true,
    val isScreenCaptureGranted: Boolean = false,
    val micLevel: Float = 0f,
    val micDb: Float = -60f,
    val statusNote: String = "Studio Ready",
)

fun formatDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hrs = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return if (hrs > 0) {
        String.format(java.util.Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
    }
}

fun isValidRtmpUrl(url: String): Boolean {
    val trimmed = url.trim()
    return trimmed.startsWith("rtmp://", ignoreCase = true) ||
        trimmed.startsWith("rtmps://", ignoreCase = true)
}
