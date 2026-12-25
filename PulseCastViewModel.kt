package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ClubMessageEntity
import com.example.data.local.GamingClubEntity
import com.example.data.local.OverlayPresetEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RtmpDestinationEntity
import com.example.data.local.StreamNoteEntity
import com.example.data.local.StreamSessionEntity
import com.example.data.model.CreatorPreferences
import com.example.data.model.GameCatalog
import com.example.data.model.LiveSessionRuntime
import com.example.data.model.StreamDraft
import com.example.data.model.StreamLanguage
import com.example.data.model.StreamMood
import com.example.data.model.StreamResolution
import com.example.data.repository.PulseCastRepository
import com.example.service.AudioLevelMonitor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PulseCastViewModel(
    private val repository: PulseCastRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val sessions: StateFlow<List<StreamSessionEntity>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val overlays: StateFlow<List<OverlayPresetEntity>> = repository.overlays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clubs: StateFlow<List<GamingClubEntity>> = repository.clubs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rtmpDestinations: StateFlow<List<RtmpDestinationEntity>> = repository.rtmpDestinations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<CreatorPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CreatorPreferences())

    private val _streamDraft = MutableStateFlow(StreamDraft())
    val streamDraft: StateFlow<StreamDraft> = _streamDraft.asStateFlow()

    private val _liveRuntime = MutableStateFlow(LiveSessionRuntime())
    val liveRuntime: StateFlow<LiveSessionRuntime> = _liveRuntime.asStateFlow()

    private val _lastCompletedSession = MutableStateFlow<StreamSessionEntity?>(null)
    val lastCompletedSession: StateFlow<StreamSessionEntity?> = _lastCompletedSession.asStateFlow()

    val activeSessionNotes: StateFlow<List<StreamNoteEntity>> = _liveRuntime
        .flatMapLatest { rt ->
            if (rt.sessionId > 0L) repository.observeSessionNotes(rt.sessionId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var timerJob: Job? = null
    private var micJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    // --- Stream Draft Controls ---
    fun selectGame(gameId: String) {
        val game = GameCatalog.findById(gameId)
        _streamDraft.update { it.copy(gameId = game.id, gameName = game.name) }
    }

    fun updateTitle(title: String) {
        _streamDraft.update { it.copy(title = title.take(90)) }
    }

    fun updateDescription(desc: String) {
        _streamDraft.update { it.copy(description = desc.take(280)) }
    }

    fun updateHashtags(tags: String) {
        _streamDraft.update { it.copy(hashtags = tags.take(120)) }
    }

    fun selectMood(mood: StreamMood) {
        _streamDraft.update { it.copy(mood = mood) }
    }

    fun selectLanguage(language: StreamLanguage) {
        _streamDraft.update { it.copy(language = language) }
    }

    fun updateThumbnailUri(uri: String?) {
        _streamDraft.update { it.copy(thumbnailUri = uri) }
    }

    fun selectResolution(resolution: StreamResolution) {
        _streamDraft.update {
            it.copy(resolution = resolution, bitrateKbps = resolution.defaultBitrateKbps)
        }
    }

    fun selectFps(fps: Int) {
        _streamDraft.update { it.copy(fps = fps) }
    }

    fun setOrientation(isLandscape: Boolean) {
        _streamDraft.update { it.copy(isLandscape = isLandscape) }
    }

    fun updateBitrate(kbps: Int) {
        _streamDraft.update { it.copy(bitrateKbps = kbps.coerceIn(1500, 8000)) }
    }

    fun setAdaptiveBitrate(enabled: Boolean) {
        _streamDraft.update { it.copy(adaptiveBitrate = enabled) }
    }

    fun togglePlatform(platformId: String) {
        _streamDraft.update { draft ->
            val next = draft.selectedPlatforms.toMutableSet()
            if (next.contains(platformId)) {
                if (next.size > 1) next.remove(platformId)
            } else {
                next.add(platformId)
            }
            draft.copy(selectedPlatforms = next)
        }
    }

    fun updateCustomRtmp(url: String, key: String) {
        _streamDraft.update { it.copy(customRtmpUrl = url.trim(), customStreamKey = key.trim()) }
    }

    fun selectDraftOverlay(overlayId: Long) {
        _streamDraft.update { it.copy(overlayPresetId = overlayId) }
        viewModelScope.launch {
            preferencesRepository.setActiveOverlay(overlayId)
        }
    }

    fun toggleDraftMic() {
        _streamDraft.update { it.copy(enableMic = !it.enableMic) }
    }

    fun toggleDraftFacecam() {
        _streamDraft.update { it.copy(enableFacecam = !it.enableFacecam) }
    }

    fun toggleDraftOverlay() {
        _streamDraft.update { it.copy(enableOverlay = !it.enableOverlay) }
    }

    fun getActiveOverlay(): OverlayPresetEntity? {
        val list = overlays.value
        val desiredId = _streamDraft.value.overlayPresetId ?: preferences.value.activeOverlayId
        return list.firstOrNull { it.id == desiredId } ?: list.firstOrNull()
    }

    // --- Live Broadcast Session ---
    fun beginLiveSession(screenCaptureGranted: Boolean, hasMicPermission: Boolean) {
        if (_liveRuntime.value.isActive) return
        val draft = _streamDraft.value
        val overlayName = getActiveOverlay()?.name ?: "Neon Pulse"

        viewModelScope.launch {
            val sessionId = repository.startStreamSession(
                draft = draft,
                overlayName = overlayName,
                screenCaptureActive = screenCaptureGranted,
            )
            _liveRuntime.value = LiveSessionRuntime(
                isActive = true,
                sessionId = sessionId,
                elapsedSeconds = 0L,
                isMicMuted = !draft.enableMic,
                isFacecamOn = draft.enableFacecam,
                isFrontCamera = true,
                isShieldActive = false,
                isOverlayVisible = draft.enableOverlay,
                isScreenCaptureGranted = screenCaptureGranted,
                statusNote = if (screenCaptureGranted) {
                    "Screen Capture Active"
                } else {
                    "Studio Monitor Active"
                },
            )
            startSessionTimer()
            if (hasMicPermission && draft.enableMic) {
                startMicMeter()
            }
        }
    }

    fun updateScreenCaptureState(granted: Boolean) {
        _liveRuntime.update {
            it.copy(
                isScreenCaptureGranted = granted,
                statusNote = if (granted) "Screen Capture Active" else "Studio Monitor Active",
            )
        }
    }

    private fun startSessionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive && _liveRuntime.value.isActive) {
                delay(1000L)
                _liveRuntime.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
            }
        }
    }

    fun startMicMeter() {
        if (micJob?.isActive == true) return
        micJob = viewModelScope.launch {
            AudioLevelMonitor.observeMicLevel().collect { reading ->
                if (!_liveRuntime.value.isMicMuted) {
                    _liveRuntime.update {
                        it.copy(micLevel = reading.normalizedLevel, micDb = reading.decibels)
                    }
                } else {
                    _liveRuntime.update { it.copy(micLevel = 0f, micDb = -60f) }
                }
            }
        }
    }

    fun stopMicMeter() {
        micJob?.cancel()
        micJob = null
        _liveRuntime.update { it.copy(micLevel = 0f, micDb = -60f) }
    }

    fun toggleLiveMic(hasMicPermission: Boolean) {
        val nextMuted = !_liveRuntime.value.isMicMuted
        _liveRuntime.update { it.copy(isMicMuted = nextMuted) }
        if (nextMuted) {
            stopMicMeter()
        } else if (hasMicPermission) {
            startMicMeter()
        }
    }

    fun toggleLiveFacecam() {
        _liveRuntime.update { it.copy(isFacecamOn = !it.isFacecamOn) }
    }

    fun flipLiveCamera() {
        _liveRuntime.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun toggleLiveShield() {
        _liveRuntime.update { it.copy(isShieldActive = !it.isShieldActive) }
    }

    fun toggleLiveOverlay() {
        _liveRuntime.update { it.copy(isOverlayVisible = !it.isOverlayVisible) }
    }

    fun addLiveNote(text: String) {
        val rt = _liveRuntime.value
        if (rt.sessionId <= 0L || text.isBlank()) return
        viewModelScope.launch {
            repository.addStreamNote(
                sessionId = rt.sessionId,
                author = preferences.value.creatorName,
                body = text,
                elapsedSeconds = rt.elapsedSeconds,
            )
        }
    }

    fun endLiveSession() {
        val rt = _liveRuntime.value
        timerJob?.cancel()
        timerJob = null
        stopMicMeter()

        val draft = _streamDraft.value
        val summary = StreamSessionEntity(
            id = rt.sessionId,
            title = draft.title.ifBlank { "Untitled Live Stream" },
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
            overlayPresetName = getActiveOverlay()?.name ?: "Neon Pulse",
            durationSeconds = rt.elapsedSeconds,
            screenCaptureActive = rt.isScreenCaptureGranted,
            noteCount = activeSessionNotes.value.size,
        )

        viewModelScope.launch {
            repository.finishStreamSession(
                sessionId = rt.sessionId,
                durationSeconds = rt.elapsedSeconds,
                screenCaptureActive = rt.isScreenCaptureGranted,
            )
        }

        _lastCompletedSession.value = summary
        _liveRuntime.value = LiveSessionRuntime()
    }

    fun dismissSessionSummary() {
        _lastCompletedSession.value = null
    }

    fun deleteSession(session: StreamSessionEntity) {
        viewModelScope.launch { repository.deleteSession(session) }
    }

    // --- Overlays ---
    fun saveOverlayPreset(preset: OverlayPresetEntity, setAsActive: Boolean = true) {
        viewModelScope.launch {
            val savedId = repository.saveOverlay(preset)
            if (setAsActive) {
                preferencesRepository.setActiveOverlay(savedId)
                _streamDraft.update { it.copy(overlayPresetId = savedId) }
            }
        }
    }

    fun deleteOverlayPreset(preset: OverlayPresetEntity) {
        viewModelScope.launch { repository.deleteOverlay(preset) }
    }

    fun setActiveOverlay(overlayId: Long) {
        viewModelScope.launch {
            preferencesRepository.setActiveOverlay(overlayId)
            _streamDraft.update { it.copy(overlayPresetId = overlayId) }
        }
    }

    // --- Clubs ---
    fun observeClub(clubId: Long): Flow<GamingClubEntity?> = repository.observeClub(clubId)
    fun observeClubMessages(clubId: Long): Flow<List<ClubMessageEntity>> =
        repository.observeClubMessages(clubId)

    fun createClub(
        name: String,
        gameId: String,
        language: String,
        topic: String,
        rules: String,
        maxMembers: Int,
    ) {
        if (name.isBlank()) return
        val game = GameCatalog.findById(gameId)
        viewModelScope.launch {
            val id = repository.createClub(
                GamingClubEntity(
                    name = name.trim(),
                    gameId = game.id,
                    gameName = game.name,
                    language = language,
                    roomTopic = topic.trim().ifBlank { "Squad hangout & scrims" },
                    rulesText = rules.trim().ifBlank { "Respect everyone & have fun!" },
                    maxMembers = maxMembers.coerceIn(2, 16),
                    activeMemberCount = 1,
                    isHostRoomOpen = true,
                ),
            )
            repository.addClubMessage(
                clubId = id,
                senderName = preferences.value.creatorName,
                text = "Club created! Pin room codes, match notes, or squad schedules here.",
                isPinned = true,
            )
        }
    }

    fun toggleClubRoomOpen(club: GamingClubEntity) {
        viewModelScope.launch {
            repository.updateClub(club.copy(isHostRoomOpen = !club.isHostRoomOpen))
        }
    }

    fun toggleClubMic(club: GamingClubEntity) {
        viewModelScope.launch {
            repository.updateClub(club.copy(isMicMutedInRoom = !club.isMicMutedInRoom))
        }
    }

    fun deleteClub(club: GamingClubEntity) {
        viewModelScope.launch { repository.deleteClub(club) }
    }

    fun sendClubMessage(clubId: Long, text: String, isPinned: Boolean = false) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addClubMessage(
                clubId = clubId,
                senderName = preferences.value.creatorName,
                text = text,
                isPinned = isPinned,
            )
        }
    }

    fun deleteClubMessage(messageId: Long) {
        viewModelScope.launch { repository.deleteClubMessage(messageId) }
    }

    // --- RTMP & Creator Profile ---
    fun saveRtmpDestination(destination: RtmpDestinationEntity) {
        viewModelScope.launch { repository.saveRtmpDestination(destination) }
    }

    fun deleteRtmpDestination(destination: RtmpDestinationEntity) {
        viewModelScope.launch { repository.deleteRtmpDestination(destination) }
    }

    fun updateProfile(name: String, handle: String, avatarUri: String?) {
        viewModelScope.launch { preferencesRepository.updateProfile(name, handle, avatarUri) }
    }

    fun updateEncoderDefaults(
        resolution: String,
        fps: Int,
        language: String,
        adaptiveBitrate: Boolean,
    ) {
        viewModelScope.launch {
            preferencesRepository.updateEncoderDefaults(resolution, fps, language, adaptiveBitrate)
            StreamResolution.entries.firstOrNull { it.name == resolution }?.let { res ->
                _streamDraft.update {
                    it.copy(
                        resolution = res,
                        fps = fps,
                        bitrateKbps = res.defaultBitrateKbps,
                        adaptiveBitrate = adaptiveBitrate,
                    )
                }
            }
            StreamLanguage.entries.firstOrNull { it.name == language }?.let { lang ->
                _streamDraft.update { it.copy(language = lang) }
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        micJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val repository: PulseCastRepository,
        private val preferencesRepository: PreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PulseCastViewModel(repository, preferencesRepository) as T
        }
    }
}
