package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface UniverseDao {
    // Profiles
    @Query("SELECT * FROM profiles ORDER BY profileId ASC")
    fun observeProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE profileId = :profileId LIMIT 1")
    fun observeProfile(profileId: String): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE profileId = :profileId LIMIT 1")
    suspend fun getProfileOnce(profileId: String): ProfileEntity?

    @Query("SELECT * FROM profiles")
    suspend fun getAllProfilesOnce(): List<ProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfiles(profiles: List<ProfileEntity>)

    // Game Progress
    @Query("SELECT * FROM game_progress WHERE profileId = :profileId")
    fun observeGameProgress(profileId: String): Flow<List<GameProgressEntity>>

    @Query("SELECT * FROM game_progress WHERE profileId = :profileId AND gameId = :gameId LIMIT 1")
    suspend fun getGameProgressOnce(profileId: String, gameId: String): GameProgressEntity?

    @Query("SELECT * FROM game_progress")
    suspend fun getAllGameProgressOnce(): List<GameProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameProgress(item: GameProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameProgressList(items: List<GameProgressEntity>)

    // Creatures
    @Query("SELECT * FROM creatures WHERE profileId = :profileId")
    fun observeCreatures(profileId: String): Flow<List<CreatureEntity>>

    @Query("SELECT * FROM creatures WHERE profileId = :profileId AND creatureId = :creatureId LIMIT 1")
    suspend fun getCreatureOnce(profileId: String, creatureId: String): CreatureEntity?

    @Query("SELECT * FROM creatures")
    suspend fun getAllCreaturesOnce(): List<CreatureEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCreature(item: CreatureEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCreatures(items: List<CreatureEntity>)

    // Decorations
    @Query("SELECT * FROM decorations WHERE profileId = :profileId")
    fun observeDecorations(profileId: String): Flow<List<DecorationEntity>>

    @Query("SELECT * FROM decorations")
    suspend fun getAllDecorationsOnce(): List<DecorationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDecorations(items: List<DecorationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDecoration(item: DecorationEntity)

    // Achievements
    @Query("SELECT * FROM achievements WHERE profileId = :profileId")
    fun observeAchievements(profileId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(items: List<AchievementEntity>)

    // Little Notes
    @Query("SELECT * FROM little_notes WHERE profileId = :profileId ORDER BY isFavorite DESC, createdAt DESC")
    fun observeNotes(profileId: String): Flow<List<LittleNoteEntity>>

    @Query("SELECT * FROM little_notes")
    suspend fun getAllNotesOnce(): List<LittleNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: LittleNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<LittleNoteEntity>)

    @Query("UPDATE little_notes SET isFavorite = :isFavorite WHERE noteId = :noteId")
    suspend fun setNoteFavorite(noteId: Long, isFavorite: Boolean)

    @Query("DELETE FROM little_notes WHERE noteId = :noteId")
    suspend fun deleteNote(noteId: Long)

    // Backups
    @Query("SELECT * FROM backup_snapshots ORDER BY createdAt DESC LIMIT 20")
    fun observeSnapshots(): Flow<List<BackupSnapshotEntity>>

    @Query("SELECT * FROM backup_snapshots WHERE snapshotId = :snapshotId LIMIT 1")
    suspend fun getSnapshotOnce(snapshotId: Long): BackupSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: BackupSnapshotEntity): Long

    @Query("DELETE FROM backup_snapshots WHERE snapshotId = :snapshotId")
    suspend fun deleteSnapshot(snapshotId: Long)

    // Deletes for reset / restore
    @Query("DELETE FROM game_progress WHERE profileId = :profileId")
    suspend fun deleteGameProgressForProfile(profileId: String)

    @Query("DELETE FROM creatures WHERE profileId = :profileId")
    suspend fun deleteCreaturesForProfile(profileId: String)

    @Query("DELETE FROM decorations WHERE profileId = :profileId")
    suspend fun deleteDecorationsForProfile(profileId: String)

    @Query("DELETE FROM achievements WHERE profileId = :profileId")
    suspend fun deleteAchievementsForProfile(profileId: String)

    @Query("DELETE FROM little_notes WHERE profileId = :profileId")
    suspend fun deleteNotesForProfile(profileId: String)

    @Query("DELETE FROM profiles")
    suspend fun clearProfiles()

    @Query("DELETE FROM game_progress")
    suspend fun clearGameProgress()

    @Query("DELETE FROM creatures")
    suspend fun clearCreatures()

    @Query("DELETE FROM decorations")
    suspend fun clearDecorations()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM little_notes")
    suspend fun clearNotes()

    @Transaction
    suspend fun replaceAllData(
        profiles: List<ProfileEntity>,
        progress: List<GameProgressEntity>,
        creatures: List<CreatureEntity>,
        decorations: List<DecorationEntity>,
        achievements: List<AchievementEntity>,
        notes: List<LittleNoteEntity>
    ) {
        clearProfiles()
        clearGameProgress()
        clearCreatures()
        clearDecorations()
        clearAchievements()
        clearNotes()
        upsertProfiles(profiles)
        upsertGameProgressList(progress)
        upsertCreatures(creatures)
        upsertDecorations(decorations)
        upsertAchievements(achievements)
        insertNotes(notes)
    }
}
