package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StreamSessionEntity::class,
        StreamNoteEntity::class,
        OverlayPresetEntity::class,
        GamingClubEntity::class,
        ClubMessageEntity::class,
        RtmpDestinationEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PulseCastDatabase : RoomDatabase() {
    abstract fun streamSessionDao(): StreamSessionDao
    abstract fun streamNoteDao(): StreamNoteDao
    abstract fun overlayPresetDao(): OverlayPresetDao
    abstract fun gamingClubDao(): GamingClubDao
    abstract fun clubMessageDao(): ClubMessageDao
    abstract fun rtmpDestinationDao(): RtmpDestinationDao

    companion object {
        @Volatile
        private var INSTANCE: PulseCastDatabase? = null

        fun getInstance(context: Context): PulseCastDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PulseCastDatabase::class.java,
                    "pulsecast_studio.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
