package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "stream_sessions")
data class StreamSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val gameId: String,
    val gameName: String,
    val mood: String,
    val language: String,
    val resolution: String,
    val fps: Int,
    val bitrateKbps: Int,
    val isLandscape: Boolean,
    val platformsCsv: String,
    val thumbnailUri: String? = null,
    val overlayPresetName: String = "Neon Pulse",
    val startedAtMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0L,
    val screenCaptureActive: Boolean = false,
    val noteCount: Int = 0,
)

@Entity(
    tableName = "stream_notes",
    foreignKeys = [
        ForeignKey(
            entity = StreamSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId")],
)
data class StreamNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionId: Long,
    val author: String,
    val body: String,
    val elapsedSeconds: Long,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "overlay_presets")
data class OverlayPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val styleId: String,
    val accentHex: String,
    val youtubeHandle: String,
    val instagramHandle: String,
    val upiHandle: String,
    val tickerText: String,
    val facecamShapeId: String,
    val showSocialBar: Boolean = true,
    val showUpiBadge: Boolean = true,
    val showLivePill: Boolean = true,
    val showTicker: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "gaming_clubs")
data class GamingClubEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val gameId: String,
    val gameName: String,
    val language: String,
    val roomTopic: String,
    val rulesText: String,
    val maxMembers: Int = 4,
    val activeMemberCount: Int = 1,
    val isHostRoomOpen: Boolean = false,
    val isMicMutedInRoom: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "club_messages",
    foreignKeys = [
        ForeignKey(
            entity = GamingClubEntity::class,
            parentColumns = ["id"],
            childColumns = ["clubId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("clubId")],
)
data class ClubMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val clubId: Long,
    val senderName: String,
    val text: String,
    val isPinnedAnnouncement: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "rtmp_destinations")
data class RtmpDestinationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val platformId: String,
    val serverUrl: String,
    val streamKey: String,
    val isEnabled: Boolean = true,
)
