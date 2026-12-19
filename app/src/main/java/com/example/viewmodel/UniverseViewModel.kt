package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundCue
import com.example.audio.UniverseAudioEngine
import com.example.data.db.AchievementEntity
import com.example.data.db.BackupSnapshotEntity
import com.example.data.db.CreatureEntity
import com.example.data.db.DecorationEntity
import com.example.data.db.GameProgressEntity
import com.example.data.db.LittleNoteEntity
import com.example.data.db.ProfileEntity
import com.example.data.db.UniverseDatabase
import com.example.data.model.UniverseCatalog
import com.example.data.prefs.AudioVisualSettings
import com.example.data.prefs.UniversePreferences
import com.example.data.repository.UniverseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class UniverseViewModel(application: Application) : AndroidViewModel(application) {
    private val db = UniverseDatabase.getInstance(application)
    private val prefs = UniversePreferences(application)
    private val repository = UniverseRepository(db.universeDao(), prefs)
    val audio = UniverseAudioEngine(application)

    val settings: StateFlow<AudioVisualSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AudioVisualSettings())

    val profiles: StateFlow<List<ProfileEntity>> = repository.profilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val activeProfileIdFlow = settings.map { it.activeProfileId }.distinctUntilChanged()

    val activeProfile: StateFlow<ProfileEntity?> = activeProfileIdFlow
        .flatMapLatest { repository.observeProfile(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val gameProgress: StateFlow<List<GameProgressEntity>> = activeProfileIdFlow
        .flatMapLatest { repository.observeGameProgress(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val creatures: StateFlow<List<CreatureEntity>> = activeProfileIdFlow
        .flatMapLatest { repository.observeCreatures(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val decorations: StateFlow<List<DecorationEntity>> = activeProfileIdFlow
        .flatMapLatest { repository.observeDecorations(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = activeProfileIdFlow
        .flatMapLatest { repository.observeAchievements(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<LittleNoteEntity>> = activeProfileIdFlow
        .flatMapLatest { repository.observeNotes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val snapshots: StateFlow<List<BackupSnapshotEntity>> = repository.snapshotsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _surpriseMessage = MutableStateFlow(UniverseCatalog.surpriseGreetings.random())
    val surpriseMessage: StateFlow<String> = _surpriseMessage.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private var sessionStartMs: Long = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
        viewModelScope.launch {
            settings.collect { s ->
                audio.applySettings(s)
            }
        }
    }

    fun onAppForeground() {
        sessionStartMs = System.currentTimeMillis()
        audio.setForeground(true)
    }

    fun onAppBackground() {
        audio.setForeground(false)
        val elapsedSec = ((System.currentTimeMillis() - sessionStartMs) / 1000L).coerceIn(0L, 3600L)
        sessionStartMs = System.currentTimeMillis()
        if (elapsedSec > 2L) {
            val pid = settings.value.activeProfileId
            viewModelScope.launch {
                repository.addPlaytimeSeconds(pid, elapsedSec)
            }
        }
    }

    fun refreshSurpriseGreeting() {
        _surpriseMessage.value = UniverseCatalog.surpriseGreetings.random()
    }

    fun selectProfile(profileId: String) {
        viewModelScope.launch {
            repository.selectProfile(profileId)
            audio.play(SoundCue.CHIME)
            refreshSurpriseGreeting()
        }
    }

    fun markWelcomeSeen() {
        viewModelScope.launch { repository.setHasSeenWelcome(true) }
    }

    fun updateProfileMeta(displayName: String, welcomeMessage: String, themeId: String, mascotId: String) {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            val res = repository.updateProfileMeta(pid, displayName, welcomeMessage, themeId, mascotId)
            _toastMessage.tryEmit(res.message)
            if (res.success) audio.play(SoundCue.SPARKLE)
        }
    }

    fun toggleFavoriteGame(gameId: String) {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            repository.toggleGameFavorite(pid, gameId)
            audio.play(SoundCue.TAP)
        }
    }

    fun recordGameReward(gameId: String, score: Int, stars: Int = 1, completed: Boolean = true, showToast: Boolean = true) {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            val res = repository.recordGameSession(pid, gameId, score, stars, completed)
            if (res.success) {
                when {
                    res.unlockedCreatureName != null -> {
                        audio.play(SoundCue.DISCOVERY)
                        _toastMessage.tryEmit("New friend discovered: ${res.unlockedCreatureName}!")
                    }
                    res.newlyUnlockedAchievement != null -> {
                        audio.play(SoundCue.DISCOVERY)
                        _toastMessage.tryEmit("Keepsake earned: ${res.newlyUnlockedAchievement}")
                    }
                    showToast -> {
                        _toastMessage.tryEmit("Saved +$stars star${if (stars == 1) "" else "s"}!")
                    }
                }
            }
        }
    }

    fun customizeCreature(creatureId: String, accessoryId: String, nickname: String, affectionDelta: Int = 0) {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            val res = repository.customizeCreature(pid, creatureId, accessoryId, nickname, affectionDelta)
            if (res.success && affectionDelta == 0) _toastMessage.tryEmit("Friend style saved!")
            audio.play(if (affectionDelta > 0) SoundCue.SPARKLE else SoundCue.TAP)
        }
    }

    fun toggleDecoration(decorationId: String) {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            repository.toggleDecorationPlaced(pid, decorationId)
            audio.play(SoundCue.CHIME)
        }
    }

    fun addNote(message: String, colorIndex: Int) {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            val res = repository.addCustomNote(pid, message, colorIndex)
            _toastMessage.tryEmit(res.message)
            if (res.success) audio.play(SoundCue.SPARKLE)
        }
    }

    fun toggleNoteFavorite(noteId: Long, current: Boolean) {
        viewModelScope.launch {
            repository.toggleNoteFavorite(noteId, current)
            audio.play(SoundCue.TAP)
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
            _toastMessage.tryEmit("Note removed")
        }
    }

    // Audio & Visual settings
    fun setMasterVolume(v: Float) = viewModelScope.launch { repository.updateMasterVolume(v) }
    fun setMusicVolume(v: Float) = viewModelScope.launch { repository.updateMusicVolume(v) }
    fun setSfxVolume(v: Float) = viewModelScope.launch { repository.updateSfxVolume(v) }
    fun setMuted(m: Boolean) = viewModelScope.launch { repository.setMuted(m) }
    fun setQuietMode(q: Boolean) = viewModelScope.launch { repository.setQuietMode(q) }
    fun setHaptics(h: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(h) }
    fun setReducedMotion(r: Boolean) = viewModelScope.launch { repository.setReducedMotion(r) }

    // Backup & Restore
    fun createSnapshot(label: String) {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            val res = repository.createSnapshotBackup(pid, label)
            _toastMessage.tryEmit(res.message)
            if (res.success) audio.play(SoundCue.DISCOVERY)
        }
    }

    fun restoreSnapshot(snapshotId: Long) {
        viewModelScope.launch {
            val res = repository.restoreFromSnapshot(snapshotId)
            _toastMessage.tryEmit(res.message)
            if (res.success) audio.play(SoundCue.CHIME)
        }
    }

    fun deleteSnapshot(snapshotId: Long) {
        viewModelScope.launch {
            repository.deleteSnapshot(snapshotId)
            _toastMessage.tryEmit("Backup removed")
        }
    }

    suspend fun exportSaveJson(): String = repository.exportAllAsJson()

    fun importSaveJson(raw: String) {
        viewModelScope.launch {
            val res = repository.importFromJson(raw)
            _toastMessage.tryEmit(res.message)
            if (res.success) audio.play(SoundCue.DISCOVERY)
        }
    }

    fun resetActiveProfile() {
        val pid = settings.value.activeProfileId
        viewModelScope.launch {
            val res = repository.resetProfile(pid)
            _toastMessage.tryEmit(res.message)
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            val res = repository.resetAllData()
            _toastMessage.tryEmit(res.message)
        }
    }

    override fun onCleared() {
        audio.release()
        super.onCleared()
    }
}
