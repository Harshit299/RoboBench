package com.example.robobench.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        SavedCircuitEntity::class,
        LessonProgressEntity::class,
        FlashcardEntity::class,
        RoadmapEntity::class,
        UserStatsEntity::class,
        CodeSnippetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RoboBenchDatabase : RoomDatabase() {
    abstract fun dao(): RoboBenchDao

    companion object {
        @Volatile
        private var INSTANCE: RoboBenchDatabase? = null

        fun getInstance(context: Context): RoboBenchDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoboBenchDatabase::class.java,
                    "robobench_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
