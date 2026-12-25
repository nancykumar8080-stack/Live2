package com.example

import android.app.Application
import com.example.data.local.PreferencesRepository
import com.example.data.local.PulseCastDatabase
import com.example.data.repository.PulseCastRepository

class AppContainer(application: Application) {
    private val database: PulseCastDatabase by lazy {
        PulseCastDatabase.getInstance(application)
    }

    val repository: PulseCastRepository by lazy {
        PulseCastRepository(
            sessionDao = database.streamSessionDao(),
            noteDao = database.streamNoteDao(),
            overlayDao = database.overlayPresetDao(),
            clubDao = database.gamingClubDao(),
            messageDao = database.clubMessageDao(),
            rtmpDao = database.rtmpDestinationDao(),
        )
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(application)
    }
}

class PulseCastApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
