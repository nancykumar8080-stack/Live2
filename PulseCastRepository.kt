package com.example.data.repository

import com.example.data.local.ClubMessageDao
import com.example.data.local.ClubMessageEntity
import com.example.data.local.GamingClubDao
import com.example.data.local.GamingClubEntity
import com.example.data.local.OverlayPresetDao
import com.example.data.local.OverlayPresetEntity
import com.example.data.local.RtmpDestinationDao
import com.example.data.local.RtmpDestinationEntity
import com.example.data.local.StreamNoteDao
import com.example.data.local.StreamNoteEntity
import com.example.data.local.StreamSessionDao
import com.example.data.local.StreamSessionEntity
import com.example.data.model.FacecamShape
import com.example.data.model.OverlayStyle
import com.example.data.model.StreamDraft
import com.example.data.model.StreamLanguage
import com.example.data.model.StreamPlatform
import kotlinx.coroutines.flow.Flow

class PulseCastRepository(
    private val sessionDao: StreamSessionDao,
    private val noteDao: StreamNoteDao,
    private val overlayDao: OverlayPresetDao,
    private val clubDao: GamingClubDao,
    private val messageDao: ClubMessageDao,
    private val rtmpDao: RtmpDestinationDao,
) {
    val sessions: Flow<List<StreamSessionEntity>> = sessionDao.observeAll()
    val overlays: Flow<List<OverlayPresetEntity>> = overlayDao.observeAll()
    val clubs: Flow<List<GamingClubEntity>> = clubDao.observeAll()
    val rtmpDestinations: Flow<List<RtmpDestinationEntity>> = rtmpDao.observeAll()

    fun observeClub(clubId: Long): Flow<GamingClubEntity?> = clubDao.observeById(clubId)
    fun observeClubMessages(clubId: Long): Flow<List<ClubMessageEntity>> = messageDao.observeForClub(clubId)
    fun observeSessionNotes(sessionId: Long): Flow<List<StreamNoteEntity>> = noteDao.observeForSession(sessionId)

    suspend fun ensureSeedData() {
        if (overlayDao.count() == 0) {
            overlayDao.insert(
                OverlayPresetEntity(
                    name = "Neon Pulse",
                    styleId = OverlayStyle.NEON_PULSE.id,
                    accentHex = "#00E5FF",
                    youtubeHandle = "@PulseCastGaming",
                    instagramHandle = "@pulsecast.live",
                    upiHandle = "pulsecast@upi",
                    tickerText = "Welcome to the squad • Drop a like & subscribe!",
                    facecamShapeId = FacecamShape.ROUNDED.id,
                    showSocialBar = true,
                    showUpiBadge = true,
                    showLivePill = true,
                    showTicker = true,
                ),
            )
            overlayDao.insert(
                OverlayPresetEntity(
                    name = "Crimson Edge",
                    styleId = OverlayStyle.CYBER_EDGE.id,
                    accentHex = "#FF3B5C",
                    youtubeHandle = "@ClutchZoneYT",
                    instagramHandle = "@clutch.zone",
                    upiHandle = "clutch@upi",
                    tickerText = "Scrims night • Custom room password in club!",
                    facecamShapeId = FacecamShape.CIRCLE.id,
                    showSocialBar = true,
                    showUpiBadge = true,
                    showLivePill = true,
                    showTicker = true,
                ),
            )
            overlayDao.insert(
                OverlayPresetEntity(
                    name = "Tourney Gold",
                    styleId = OverlayStyle.TOURNAMENT_GOLD.id,
                    accentHex = "#FFB020",
                    youtubeHandle = "@ProLobbyLive",
                    instagramHandle = "@prolobby.in",
                    upiHandle = "prolobby@upi",
                    tickerText = "Finals Broadcast • Top 3 squads qualify!",
                    facecamShapeId = FacecamShape.WIDE.id,
                    showSocialBar = true,
                    showUpiBadge = false,
                    showLivePill = true,
                    showTicker = true,
                ),
            )
        }

        if (clubDao.count() == 0) {
            val brId = clubDao.insert(
                GamingClubEntity(
                    name = "Night Owls Squad",
                    gameId = "battle_royale",
                    gameName = "Battle Royale",
                    language = StreamLanguage.HINGLISH.label,
                    roomTopic = "Late night Ace push • Mic on",
                    rulesText = "1. No toxic comms  2. Callouts clear rakho  3. Drop together",
                    maxMembers = 4,
                    activeMemberCount = 1,
                    isHostRoomOpen = false,
                ),
            )
            messageDao.insert(
                ClubMessageEntity(
                    clubId = brId,
                    senderName = "Club Rules",
                    text = "Welcome! Save room IDs, scrim schedules, and callout notes here.",
                    isPinnedAnnouncement = true,
                ),
            )
            val fpsId = clubDao.insert(
                GamingClubEntity(
                    name = "Clutch Lab FPS",
                    gameId = "tactical_fps",
                    gameName = "Tactical FPS",
                    language = StreamLanguage.ENGLISH.label,
                    roomTopic = "Ranked 5-stack warmups",
                    rulesText = "Entry fraggers ready. Share strat notes before queue.",
                    maxMembers = 5,
                    activeMemberCount = 1,
                    isHostRoomOpen = false,
                ),
            )
            messageDao.insert(
                ClubMessageEntity(
                    clubId = fpsId,
                    senderName = "Club Rules",
                    text = "Use this room to track map bans, lineup notes, and MVP clips.",
                    isPinnedAnnouncement = true,
                ),
            )
            clubDao.insert(
                GamingClubEntity(
                    name = "Block Builders SMP",
                    gameId = "block_world",
                    gameName = "Block World",
                    language = StreamLanguage.HINDI.label,
                    roomTopic = "Survival castle build stream",
                    rulesText = "No griefing. Share server coordinates privately.",
                    maxMembers = 8,
                    activeMemberCount = 1,
                    isHostRoomOpen = false,
                ),
            )
        }

        if (rtmpDao.count() == 0) {
            rtmpDao.insert(
                RtmpDestinationEntity(
                    label = "YouTube Live",
                    platformId = StreamPlatform.YOUTUBE.id,
                    serverUrl = StreamPlatform.YOUTUBE.defaultServer,
                    streamKey = "",
                    isEnabled = true,
                ),
            )
            rtmpDao.insert(
                RtmpDestinationEntity(
                    label = "Twitch Ingest",
                    platformId = StreamPlatform.TWITCH.id,
                    serverUrl = StreamPlatform.TWITCH.defaultServer,
                    streamKey = "",
                    isEnabled = false,
                ),
            )
        }
    }

    suspend fun startStreamSession(
        draft: StreamDraft,
        overlayName: String,
        screenCaptureActive: Boolean,
    ): Long {
        val entity = StreamSessionEntity(
            title = draft.title.trim().ifBlank { "Untitled Live Stream" },
            gameId = draft.gameId,
            gameName = draft.gameName,
            mood = draft.mood.label,
            language = draft.language.label,
            resolution = draft.resolution.label,
            fps = draft.fps,
            bitrateKbps = draft.bitrateKbps,
            isLandscape = draft.isLandscape,
            platformsCsv = draft.selectedPlatforms.joinToString(","),
            thumbnailUri = draft.thumbnailUri,
            overlayPresetName = overlayName,
            startedAtMillis = System.currentTimeMillis(),
            durationSeconds = 0L,
            screenCaptureActive = screenCaptureActive,
            noteCount = 0,
        )
        return sessionDao.insert(entity)
    }

    suspend fun finishStreamSession(
        sessionId: Long,
        durationSeconds: Long,
        screenCaptureActive: Boolean,
    ) {
        if (sessionId <= 0L) return
        val noteCount = noteDao.countForSession(sessionId)
        sessionDao.finishSession(sessionId, durationSeconds, noteCount, screenCaptureActive)
    }

    suspend fun addStreamNote(sessionId: Long, author: String, body: String, elapsedSeconds: Long) {
        if (sessionId <= 0L || body.isBlank()) return
        noteDao.insert(
            StreamNoteEntity(
                sessionId = sessionId,
                author = author.ifBlank { "Host" },
                body = body.trim(),
                elapsedSeconds = elapsedSeconds,
            ),
        )
    }

    suspend fun deleteSession(session: StreamSessionEntity) = sessionDao.delete(session)

    suspend fun saveOverlay(preset: OverlayPresetEntity): Long {
        val stamped = preset.copy(updatedAtMillis = System.currentTimeMillis())
        return if (stamped.id == 0L) {
            overlayDao.insert(stamped)
        } else {
            overlayDao.update(stamped)
            stamped.id
        }
    }

    suspend fun deleteOverlay(preset: OverlayPresetEntity) = overlayDao.delete(preset)

    suspend fun createClub(club: GamingClubEntity): Long = clubDao.insert(club)

    suspend fun updateClub(club: GamingClubEntity) = clubDao.update(club)

    suspend fun deleteClub(club: GamingClubEntity) = clubDao.delete(club)

    suspend fun addClubMessage(
        clubId: Long,
        senderName: String,
        text: String,
        isPinned: Boolean = false,
    ) {
        if (text.isBlank()) return
        messageDao.insert(
            ClubMessageEntity(
                clubId = clubId,
                senderName = senderName.ifBlank { "Host" },
                text = text.trim(),
                isPinnedAnnouncement = isPinned,
            ),
        )
    }

    suspend fun deleteClubMessage(messageId: Long) = messageDao.deleteById(messageId)

    suspend fun saveRtmpDestination(destination: RtmpDestinationEntity): Long =
        if (destination.id == 0L) rtmpDao.insert(destination) else {
            rtmpDao.update(destination)
            destination.id
        }

    suspend fun deleteRtmpDestination(destination: RtmpDestinationEntity) = rtmpDao.delete(destination)
}
