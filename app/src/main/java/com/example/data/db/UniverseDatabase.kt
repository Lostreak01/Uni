package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        GameProgressEntity::class,
        CreatureEntity::class,
        DecorationEntity::class,
        AchievementEntity::class,
        LittleNoteEntity::class,
        BackupSnapshotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UniverseDatabase : RoomDatabase() {
    abstract fun universeDao(): UniverseDao

    companion object {
        @Volatile
        private var INSTANCE: UniverseDatabase? = null

        fun getInstance(context: Context): UniverseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UniverseDatabase::class.java,
                    "little_universe.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
