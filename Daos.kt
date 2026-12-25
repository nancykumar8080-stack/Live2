package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StreamSessionDao {
    @Query("SELECT * FROM stream_sessions ORDER BY startedAtMillis DESC")
    fun observeAll(): Flow<List<StreamSessionEntity>>

    @Query("SELECT COUNT(*) FROM stream_sessions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: StreamSessionEntity): Long

    @Query("UPDATE stream_sessions SET durationSeconds = :durationSeconds, noteCount = :noteCount, screenCaptureActive = :screenCaptureActive WHERE id = :id")
    suspend fun finishSession(id: Long, durationSeconds: Long, noteCount: Int, screenCaptureActive: Boolean)

    @Delete
    suspend fun delete(session: StreamSessionEntity)
}

@Dao
interface StreamNoteDao {
    @Query("SELECT * FROM stream_notes WHERE sessionId = :sessionId ORDER BY createdAtMillis ASC")
    fun observeForSession(sessionId: Long): Flow<List<StreamNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: StreamNoteEntity): Long

    @Query("SELECT COUNT(*) FROM stream_notes WHERE sessionId = :sessionId")
    suspend fun countForSession(sessionId: Long): Int
}

@Dao
interface OverlayPresetDao {
    @Query("SELECT * FROM overlay_presets ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<OverlayPresetEntity>>

    @Query("SELECT COUNT(*) FROM overlay_presets")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preset: OverlayPresetEntity): Long

    @Update
    suspend fun update(preset: OverlayPresetEntity)

    @Delete
    suspend fun delete(preset: OverlayPresetEntity)
}

@Dao
interface GamingClubDao {
    @Query("SELECT * FROM gaming_clubs ORDER BY isHostRoomOpen DESC, createdAtMillis DESC")
    fun observeAll(): Flow<List<GamingClubEntity>>

    @Query("SELECT * FROM gaming_clubs WHERE id = :clubId LIMIT 1")
    fun observeById(clubId: Long): Flow<GamingClubEntity?>

    @Query("SELECT COUNT(*) FROM gaming_clubs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(club: GamingClubEntity): Long

    @Update
    suspend fun update(club: GamingClubEntity)

    @Delete
    suspend fun delete(club: GamingClubEntity)
}

@Dao
interface ClubMessageDao {
    @Query("SELECT * FROM club_messages WHERE clubId = :clubId ORDER BY isPinnedAnnouncement DESC, createdAtMillis ASC")
    fun observeForClub(clubId: Long): Flow<List<ClubMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ClubMessageEntity): Long

    @Query("DELETE FROM club_messages WHERE id = :messageId")
    suspend fun deleteById(messageId: Long)
}

@Dao
interface RtmpDestinationDao {
    @Query("SELECT * FROM rtmp_destinations ORDER BY id ASC")
    fun observeAll(): Flow<List<RtmpDestinationEntity>>

    @Query("SELECT COUNT(*) FROM rtmp_destinations")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(destination: RtmpDestinationEntity): Long

    @Update
    suspend fun update(destination: RtmpDestinationEntity)

    @Delete
    suspend fun delete(destination: RtmpDestinationEntity)
}
