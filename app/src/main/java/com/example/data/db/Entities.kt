package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val profileId: String,
    val displayName: String,
    val subtitle: String,
    val themeId: String,
    val mascotId: String,
    val welcomeMessage: String,
    val totalStars: Int = 0,
    val totalPlaytimeSeconds: Long = 0L,
    val visitsCount: Int = 0,
    val lastVisitedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "game_progress",
    primaryKeys = ["profileId", "gameId"]
)
data class GameProgressEntity(
    val profileId: String,
    val gameId: String,
    val timesPlayed: Int = 0,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val starsEarned: Int = 0,
    val isFavorite: Boolean = false,
    val unlocked: Boolean = true,
    val lastPlayedAt: Long = 0L
)

@Entity(
    tableName = "creatures",
    primaryKeys = ["profileId", "creatureId"]
)
data class CreatureEntity(
    val profileId: String,
    val creatureId: String,
    val unlocked: Boolean = false,
    val affection: Int = 0,
    val accessoryId: String = "none",
    val nickname: String = "",
    val discoveredAt: Long = 0L
)

@Entity(
    tableName = "decorations",
    primaryKeys = ["profileId", "decorationId"]
)
data class DecorationEntity(
    val profileId: String,
    val decorationId: String,
    val unlocked: Boolean = false,
    val placedInHub: Boolean = false
)

@Entity(
    tableName = "achievements",
    primaryKeys = ["profileId", "achievementId"]
)
data class AchievementEntity(
    val profileId: String,
    val achievementId: String,
    val progress: Int = 0,
    val unlocked: Boolean = false,
    val unlockedAt: Long = 0L
)

@Entity(tableName = "little_notes")
data class LittleNoteEntity(
    @PrimaryKey(autoGenerate = true) val noteId: Long = 0L,
    val profileId: String,
    val message: String,
    val authorLabel: String = "From the Universe",
    val colorIndex: Int = 0,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "backup_snapshots")
data class BackupSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val snapshotId: Long = 0L,
    val label: String,
    val version: Int = 1,
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis()
)
