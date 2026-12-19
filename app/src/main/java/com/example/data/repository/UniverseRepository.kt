package com.example.data.repository

import com.example.data.db.AchievementEntity
import com.example.data.db.BackupSnapshotEntity
import com.example.data.db.CreatureEntity
import com.example.data.db.DecorationEntity
import com.example.data.db.GameProgressEntity
import com.example.data.db.LittleNoteEntity
import com.example.data.db.ProfileEntity
import com.example.data.db.UniverseDao
import com.example.data.model.UniverseCatalog
import com.example.data.prefs.AudioVisualSettings
import com.example.data.prefs.UniversePreferences
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

data class SaveResult(
    val success: Boolean,
    val message: String,
    val unlockedCreatureName: String? = null,
    val newlyUnlockedAchievement: String? = null
)

class UniverseRepository(
    private val dao: UniverseDao,
    private val prefs: UniversePreferences
) {
    val profilesFlow: Flow<List<ProfileEntity>> = dao.observeProfiles()
    val settingsFlow: Flow<AudioVisualSettings> = prefs.settingsFlow
    val snapshotsFlow: Flow<List<BackupSnapshotEntity>> = dao.observeSnapshots()

    fun observeProfile(profileId: String): Flow<ProfileEntity?> = dao.observeProfile(profileId)
    fun observeGameProgress(profileId: String): Flow<List<GameProgressEntity>> = dao.observeGameProgress(profileId)
    fun observeCreatures(profileId: String): Flow<List<CreatureEntity>> = dao.observeCreatures(profileId)
    fun observeDecorations(profileId: String): Flow<List<DecorationEntity>> = dao.observeDecorations(profileId)
    fun observeAchievements(profileId: String): Flow<List<AchievementEntity>> = dao.observeAchievements(profileId)
    fun observeNotes(profileId: String): Flow<List<LittleNoteEntity>> = dao.observeNotes(profileId)

    /**
     * Seeds the 3 default independent profiles only if they do not already exist.
     * Never overwrites existing saved player progress.
     */
    suspend fun ensureSeeded() {
        val existing = dao.getAllProfilesOnce().map { it.profileId }.toSet()
        for (seed in UniverseCatalog.defaultProfiles) {
            if (seed.id !in existing) {
                seedSingleProfile(seed.id, seed.displayName, seed.subtitle, seed.themeId, seed.mascotId, seed.welcomeMessage)
            }
        }
    }

    private suspend fun seedSingleProfile(
        id: String,
        displayName: String,
        subtitle: String,
        themeId: String,
        mascotId: String,
        welcomeMessage: String
    ) {
        dao.upsertProfile(
            ProfileEntity(
                profileId = id,
                displayName = displayName,
                subtitle = subtitle,
                themeId = themeId,
                mascotId = mascotId,
                welcomeMessage = welcomeMessage,
                totalStars = 0,
                totalPlaytimeSeconds = 0L,
                visitsCount = 1,
                lastVisitedAt = System.currentTimeMillis()
            )
        )
        dao.upsertGameProgressList(
            UniverseCatalog.miniGames.map { g ->
                GameProgressEntity(profileId = id, gameId = g.id, unlocked = true)
            }
        )
        dao.upsertCreatures(
            UniverseCatalog.creatures.map { c ->
                CreatureEntity(
                    profileId = id,
                    creatureId = c.id,
                    unlocked = c.defaultUnlocked,
                    affection = if (c.defaultUnlocked) 1 else 0,
                    discoveredAt = if (c.defaultUnlocked) System.currentTimeMillis() else 0L
                )
            }
        )
        dao.upsertDecorations(
            UniverseCatalog.decorations.map { d ->
                DecorationEntity(
                    profileId = id,
                    decorationId = d.id,
                    unlocked = d.unlockStars == 0,
                    placedInHub = d.unlockStars == 0
                )
            }
        )
        dao.upsertAchievements(
            UniverseCatalog.achievements.map { a ->
                AchievementEntity(profileId = id, achievementId = a.id, progress = 0, unlocked = false)
            }
        )
        val notes = UniverseCatalog.defaultLittleNotes.mapIndexed { idx, msg ->
            LittleNoteEntity(
                profileId = id,
                message = msg,
                authorLabel = "From The Little Universe",
                colorIndex = idx % 6,
                isFavorite = idx == 0,
                isCustom = false,
                createdAt = System.currentTimeMillis() - (idx * 60_000L)
            )
        }
        dao.insertNotes(notes)
    }

    suspend fun selectProfile(profileId: String) {
        prefs.setActiveProfile(profileId)
        val p = dao.getProfileOnce(profileId)
        if (p != null) {
            dao.upsertProfile(p.copy(visitsCount = p.visitsCount + 1, lastVisitedAt = System.currentTimeMillis()))
        }
    }

    suspend fun setHasSeenWelcome(seen: Boolean) = prefs.setHasSeenWelcome(seen)

    suspend fun updateProfileMeta(
        profileId: String,
        displayName: String,
        welcomeMessage: String,
        themeId: String,
        mascotId: String
    ): SaveResult {
        val current = dao.getProfileOnce(profileId) ?: return SaveResult(false, "Profile not found")
        val updated = current.copy(
            displayName = displayName.trim().ifEmpty { current.displayName },
            welcomeMessage = welcomeMessage.trim().ifEmpty { current.welcomeMessage },
            themeId = themeId,
            mascotId = mascotId,
            lastVisitedAt = System.currentTimeMillis()
        )
        dao.upsertProfile(updated)
        prefs.recordAutoSave()
        return SaveResult(true, "Profile saved")
    }

    suspend fun addPlaytimeSeconds(profileId: String, seconds: Long) {
        if (seconds <= 0) return
        val p = dao.getProfileOnce(profileId) ?: return
        dao.upsertProfile(p.copy(totalPlaytimeSeconds = p.totalPlaytimeSeconds + seconds))
    }

    suspend fun toggleGameFavorite(profileId: String, gameId: String) {
        val current = dao.getGameProgressOnce(profileId, gameId)
            ?: GameProgressEntity(profileId = profileId, gameId = gameId)
        dao.upsertGameProgress(current.copy(isFavorite = !current.isFavorite))
        prefs.recordAutoSave()
    }

    suspend fun recordGameSession(
        profileId: String,
        gameId: String,
        sessionScore: Int,
        bonusStars: Int = 1,
        markCompleted: Boolean = true
    ): SaveResult {
        val now = System.currentTimeMillis()
        val prev = dao.getGameProgressOnce(profileId, gameId)
            ?: GameProgressEntity(profileId = profileId, gameId = gameId, unlocked = true)
        val newStars = bonusStars.coerceIn(0, 5)
        val updated = prev.copy(
            timesPlayed = prev.timesPlayed + 1,
            completed = prev.completed || markCompleted,
            bestScore = maxOf(prev.bestScore, sessionScore),
            starsEarned = prev.starsEarned + newStars,
            lastPlayedAt = now
        )
        dao.upsertGameProgress(updated)

        val profile = dao.getProfileOnce(profileId)
        val newTotalStars = (profile?.totalStars ?: 0) + newStars
        if (profile != null) {
            dao.upsertProfile(profile.copy(totalStars = newTotalStars, lastVisitedAt = now))
        }

        // Check creature discovery linked to this mini-game
        var unlockedCreatureName: String? = null
        val linkedCreature = UniverseCatalog.creatures.firstOrNull { it.unlockGameId == gameId }
        if (linkedCreature != null) {
            val cState = dao.getCreatureOnce(profileId, linkedCreature.id)
                ?: CreatureEntity(profileId = profileId, creatureId = linkedCreature.id)
            if (!cState.unlocked) {
                dao.upsertCreature(cState.copy(unlocked = true, affection = maxOf(cState.affection, 1), discoveredAt = now))
                unlockedCreatureName = linkedCreature.name
            }
        }

        // Check decorations unlocked by star thresholds
        val allDecos = dao.getAllDecorationsOnce().filter { it.profileId == profileId }.associateBy { it.decorationId }
        val decoUpdates = UniverseCatalog.decorations.mapNotNull { def ->
            val current = allDecos[def.id]
            if (current == null || (!current.unlocked && newTotalStars >= def.unlockStars)) {
                DecorationEntity(
                    profileId = profileId,
                    decorationId = def.id,
                    unlocked = newTotalStars >= def.unlockStars,
                    placedInHub = current?.placedInHub ?: (def.unlockStars == 0)
                )
            } else null
        }
        if (decoUpdates.isNotEmpty()) dao.upsertDecorations(decoUpdates)

        val newAch = evaluateAchievements(profileId, newTotalStars)
        prefs.recordAutoSave(now)
        return SaveResult(
            success = true,
            message = "Progress saved",
            unlockedCreatureName = unlockedCreatureName,
            newlyUnlockedAchievement = newAch
        )
    }

    suspend fun customizeCreature(
        profileId: String,
        creatureId: String,
        accessoryId: String,
        nickname: String,
        affectionDelta: Int = 0
    ): SaveResult {
        val prev = dao.getCreatureOnce(profileId, creatureId)
            ?: return SaveResult(false, "Creature not found")
        dao.upsertCreature(
            prev.copy(
                accessoryId = accessoryId,
                nickname = nickname.trim().take(20),
                affection = (prev.affection + affectionDelta).coerceAtLeast(0)
            )
        )
        prefs.recordAutoSave()
        return SaveResult(true, "Creature updated")
    }

    suspend fun toggleDecorationPlaced(profileId: String, decorationId: String) {
        val list = dao.getAllDecorationsOnce().firstOrNull {
            it.profileId == profileId && it.decorationId == decorationId
        } ?: return
        if (!list.unlocked) return
        dao.upsertDecoration(list.copy(placedInHub = !list.placedInHub))
        prefs.recordAutoSave()
    }

    suspend fun addCustomNote(profileId: String, message: String, colorIndex: Int): SaveResult {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return SaveResult(false, "Write a gentle message first.")
        val profile = dao.getProfileOnce(profileId)
        dao.insertNote(
            LittleNoteEntity(
                profileId = profileId,
                message = trimmed.take(260),
                authorLabel = profile?.displayName ?: "Personal Note",
                colorIndex = colorIndex.coerceIn(0, 5),
                isFavorite = true,
                isCustom = true,
                createdAt = System.currentTimeMillis()
            )
        )
        evaluateAchievements(profileId, profile?.totalStars ?: 0)
        prefs.recordAutoSave()
        return SaveResult(true, "Little note saved")
    }

    suspend fun toggleNoteFavorite(noteId: Long, current: Boolean) {
        dao.setNoteFavorite(noteId, !current)
        prefs.recordAutoSave()
    }

    suspend fun deleteNote(noteId: Long) {
        dao.deleteNote(noteId)
        prefs.recordAutoSave()
    }

    // Audio / Visual Preferences
    suspend fun updateMasterVolume(v: Float) = prefs.updateMasterVolume(v)
    suspend fun updateMusicVolume(v: Float) = prefs.updateMusicVolume(v)
    suspend fun updateSfxVolume(v: Float) = prefs.updateSfxVolume(v)
    suspend fun setMuted(muted: Boolean) = prefs.setMuted(muted)
    suspend fun setQuietMode(quiet: Boolean) = prefs.setQuietMode(quiet)
    suspend fun setHapticsEnabled(enabled: Boolean) = prefs.setHapticsEnabled(enabled)
    suspend fun setReducedMotion(reduced: Boolean) = prefs.setReducedMotion(reduced)

    private suspend fun evaluateAchievements(profileId: String, totalStars: Int): String? {
        val playedCount = dao.getAllGameProgressOnce().count { it.profileId == profileId && it.timesPlayed > 0 }
        val creatureCount = dao.getAllCreaturesOnce().count { it.profileId == profileId && it.unlocked }
        val customNoteCount = dao.getAllNotesOnce().count { it.profileId == profileId && it.isCustom }
        val backupCount = 0 // updated explicitly when snapshot created
        val existingMap = dao.getAllAchievementsOnce().filter { it.profileId == profileId }.associateBy { it.achievementId }

        var newlyUnlockedTitle: String? = null
        val updates = mutableListOf<AchievementEntity>()
        val now = System.currentTimeMillis()

        for (def in UniverseCatalog.achievements) {
            val prev = existingMap[def.id]
            val prog = when (def.id) {
                "a_first_play", "a_five_games", "a_ten_games", "a_all_games" -> playedCount
                "a_stars_15", "a_stars_50" -> totalStars
                "a_creatures_8", "a_creatures_15" -> creatureCount
                "a_note_keeper" -> customNoteCount
                "a_backup_safe" -> if (prev?.unlocked == true) 1 else backupCount
                else -> prev?.progress ?: 0
            }
            val shouldUnlock = (prev?.unlocked == true) || prog >= def.targetCount
            if (shouldUnlock && prev?.unlocked != true) {
                newlyUnlockedTitle = def.title
            }
            updates.add(
                AchievementEntity(
                    profileId = profileId,
                    achievementId = def.id,
                    progress = prog.coerceAtMost(def.targetCount),
                    unlocked = shouldUnlock,
                    unlockedAt = if (shouldUnlock) (prev?.unlockedAt?.takeIf { it > 0 } ?: now) else 0L
                )
            )
        }
        dao.upsertAchievements(updates)
        return newlyUnlockedTitle
    }

    // Backup & JSON Export/Import
    suspend fun exportAllAsJson(): String {
        val root = JSONObject()
        root.put("app", "The Little Universe")
        root.put("schemaVersion", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val profilesArr = JSONArray()
        for (p in dao.getAllProfilesOnce()) {
            profilesArr.put(
                JSONObject().apply {
                    put("profileId", p.profileId)
                    put("displayName", p.displayName)
                    put("subtitle", p.subtitle)
                    put("themeId", p.themeId)
                    put("mascotId", p.mascotId)
                    put("welcomeMessage", p.welcomeMessage)
                    put("totalStars", p.totalStars)
                    put("totalPlaytimeSeconds", p.totalPlaytimeSeconds)
                    put("visitsCount", p.visitsCount)
                    put("lastVisitedAt", p.lastVisitedAt)
                }
            )
        }
        root.put("profiles", profilesArr)

        val progressArr = JSONArray()
        for (gp in dao.getAllGameProgressOnce()) {
            progressArr.put(
                JSONObject().apply {
                    put("profileId", gp.profileId)
                    put("gameId", gp.gameId)
                    put("timesPlayed", gp.timesPlayed)
                    put("completed", gp.completed)
                    put("bestScore", gp.bestScore)
                    put("starsEarned", gp.starsEarned)
                    put("isFavorite", gp.isFavorite)
                    put("unlocked", gp.unlocked)
                    put("lastPlayedAt", gp.lastPlayedAt)
                }
            )
        }
        root.put("gameProgress", progressArr)

        val creaturesArr = JSONArray()
        for (c in dao.getAllCreaturesOnce()) {
            creaturesArr.put(
                JSONObject().apply {
                    put("profileId", c.profileId)
                    put("creatureId", c.creatureId)
                    put("unlocked", c.unlocked)
                    put("affection", c.affection)
                    put("accessoryId", c.accessoryId)
                    put("nickname", c.nickname)
                    put("discoveredAt", c.discoveredAt)
                }
            )
        }
        root.put("creatures", creaturesArr)

        val decosArr = JSONArray()
        for (d in dao.getAllDecorationsOnce()) {
            decosArr.put(
                JSONObject().apply {
                    put("profileId", d.profileId)
                    put("decorationId", d.decorationId)
                    put("unlocked", d.unlocked)
                    put("placedInHub", d.placedInHub)
                }
            )
        }
        root.put("decorations", decosArr)

        val achArr = JSONArray()
        for (a in dao.getAllAchievementsOnce()) {
            achArr.put(
                JSONObject().apply {
                    put("profileId", a.profileId)
                    put("achievementId", a.achievementId)
                    put("progress", a.progress)
                    put("unlocked", a.unlocked)
                    put("unlockedAt", a.unlockedAt)
                }
            )
        }
        root.put("achievements", achArr)

        val notesArr = JSONArray()
        for (n in dao.getAllNotesOnce()) {
            notesArr.put(
                JSONObject().apply {
                    put("profileId", n.profileId)
                    put("message", n.message)
                    put("authorLabel", n.authorLabel)
                    put("colorIndex", n.colorIndex)
                    put("isFavorite", n.isFavorite)
                    put("isCustom", n.isCustom)
                    put("createdAt", n.createdAt)
                }
            )
        }
        root.put("notes", notesArr)

        return root.toString(2)
    }

    suspend fun createSnapshotBackup(profileId: String, label: String): SaveResult {
        return try {
            val json = exportAllAsJson()
            dao.insertSnapshot(
                BackupSnapshotEntity(
                    label = label.ifBlank { "Universe Backup" },
                    version = 1,
                    payloadJson = json,
                    createdAt = System.currentTimeMillis()
                )
            )
            // Unlock backup achievement
            val ach = AchievementEntity(
                profileId = profileId,
                achievementId = "a_backup_safe",
                progress = 1,
                unlocked = true,
                unlockedAt = System.currentTimeMillis()
            )
            dao.upsertAchievements(listOf(ach))
            prefs.recordAutoSave()
            SaveResult(true, "Backup snapshot saved")
        } catch (e: Exception) {
            SaveResult(false, "Backup failed: ${e.message ?: "Unknown error"}")
        }
    }

    suspend fun restoreFromSnapshot(snapshotId: Long): SaveResult {
        val snap = dao.getSnapshotOnce(snapshotId) ?: return SaveResult(false, "Backup snapshot not found")
        return importFromJson(snap.payloadJson)
    }

    suspend fun deleteSnapshot(snapshotId: Long) {
        dao.deleteSnapshot(snapshotId)
    }

    suspend fun importFromJson(rawJson: String): SaveResult {
        return try {
            val root = JSONObject(rawJson)
            val app = root.optString("app")
            val version = root.optInt("schemaVersion", 0)
            if (app != "The Little Universe" || version < 1) {
                return SaveResult(false, "Invalid save file format.")
            }

            val profilesArr = root.getJSONArray("profiles")
            if (profilesArr.length() == 0) {
                return SaveResult(false, "Save file has no profiles.")
            }

            val profiles = (0 until profilesArr.length()).map { i ->
                val o = profilesArr.getJSONObject(i)
                ProfileEntity(
                    profileId = o.getString("profileId"),
                    displayName = o.getString("displayName"),
                    subtitle = o.optString("subtitle", ""),
                    themeId = o.optString("themeId", "cotton_candy"),
                    mascotId = o.optString("mascotId", "c_mochi_cloud"),
                    welcomeMessage = o.optString("welcomeMessage", "Welcome home."),
                    totalStars = o.optInt("totalStars", 0).coerceAtLeast(0),
                    totalPlaytimeSeconds = o.optLong("totalPlaytimeSeconds", 0L).coerceAtLeast(0L),
                    visitsCount = o.optInt("visitsCount", 1).coerceAtLeast(1),
                    lastVisitedAt = o.optLong("lastVisitedAt", System.currentTimeMillis())
                )
            }

            val gpArr = root.optJSONArray("gameProgress") ?: JSONArray()
            val progress = (0 until gpArr.length()).map { i ->
                val o = gpArr.getJSONObject(i)
                GameProgressEntity(
                    profileId = o.getString("profileId"),
                    gameId = o.getString("gameId"),
                    timesPlayed = o.optInt("timesPlayed", 0).coerceAtLeast(0),
                    completed = o.optBoolean("completed", false),
                    bestScore = o.optInt("bestScore", 0).coerceAtLeast(0),
                    starsEarned = o.optInt("starsEarned", 0).coerceAtLeast(0),
                    isFavorite = o.optBoolean("isFavorite", false),
                    unlocked = o.optBoolean("unlocked", true),
                    lastPlayedAt = o.optLong("lastPlayedAt", 0L)
                )
            }

            val cArr = root.optJSONArray("creatures") ?: JSONArray()
            val creatures = (0 until cArr.length()).map { i ->
                val o = cArr.getJSONObject(i)
                CreatureEntity(
                    profileId = o.getString("profileId"),
                    creatureId = o.getString("creatureId"),
                    unlocked = o.optBoolean("unlocked", false),
                    affection = o.optInt("affection", 0).coerceAtLeast(0),
                    accessoryId = o.optString("accessoryId", "none"),
                    nickname = o.optString("nickname", ""),
                    discoveredAt = o.optLong("discoveredAt", 0L)
                )
            }

            val dArr = root.optJSONArray("decorations") ?: JSONArray()
            val decos = (0 until dArr.length()).map { i ->
                val o = dArr.getJSONObject(i)
                DecorationEntity(
                    profileId = o.getString("profileId"),
                    decorationId = o.getString("decorationId"),
                    unlocked = o.optBoolean("unlocked", false),
                    placedInHub = o.optBoolean("placedInHub", false)
                )
            }

            val aArr = root.optJSONArray("achievements") ?: JSONArray()
            val achs = (0 until aArr.length()).map { i ->
                val o = aArr.getJSONObject(i)
                AchievementEntity(
                    profileId = o.getString("profileId"),
                    achievementId = o.getString("achievementId"),
                    progress = o.optInt("progress", 0).coerceAtLeast(0),
                    unlocked = o.optBoolean("unlocked", false),
                    unlockedAt = o.optLong("unlockedAt", 0L)
                )
            }

            val nArr = root.optJSONArray("notes") ?: JSONArray()
            val notes = (0 until nArr.length()).map { i ->
                val o = nArr.getJSONObject(i)
                LittleNoteEntity(
                    profileId = o.getString("profileId"),
                    message = o.getString("message"),
                    authorLabel = o.optString("authorLabel", "From The Little Universe"),
                    colorIndex = o.optInt("colorIndex", 0),
                    isFavorite = o.optBoolean("isFavorite", false),
                    isCustom = o.optBoolean("isCustom", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }

            dao.replaceAllData(profiles, progress, creatures, decos, achs, notes)
            ensureSeeded()
            prefs.recordAutoSave()
            SaveResult(true, "Universe restored safely!")
        } catch (e: Exception) {
            SaveResult(false, "Could not read save file: ${e.message ?: "invalid JSON"}")
        }
    }

    suspend fun resetProfile(profileId: String): SaveResult {
        val seed = UniverseCatalog.defaultProfiles.firstOrNull { it.id == profileId }
            ?: return SaveResult(false, "Profile not found")
        dao.deleteGameProgressForProfile(profileId)
        dao.deleteCreaturesForProfile(profileId)
        dao.deleteDecorationsForProfile(profileId)
        dao.deleteAchievementsForProfile(profileId)
        dao.deleteNotesForProfile(profileId)
        seedSingleProfile(seed.id, seed.displayName, seed.subtitle, seed.themeId, seed.mascotId, seed.welcomeMessage)
        prefs.recordAutoSave()
        return SaveResult(true, "${seed.displayName} was gently reset.")
    }

    suspend fun resetAllData(): SaveResult {
        dao.replaceAllData(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        ensureSeeded()
        prefs.setActiveProfile("didi")
        prefs.recordAutoSave()
        return SaveResult(true, "All profiles refreshed.")
    }
}
