package com.example.robobench.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val objectives: String,
    val componentsSummary: String,
    val estimatedCostUsd: Double,
    val pinAssignments: String,
    val linkedCircuitId: Long? = null,
    val codeContent: String,
    val calculationsLog: String,
    val simulationNotes: String,
    val debuggingHistory: String,
    val checklistSerialized: String, // "done|Task title;;todo|Another task"
    val versionNumber: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_circuits")
data class SavedCircuitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val viewMode: String, // SCHEMATIC, BREADBOARD, MODULE
    val componentsJson: String,
    val wiresJson: String,
    val validationSummary: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val subjectId: String,
    val completed: Boolean,
    val bestQuizScorePercent: Int,
    val timeSpentMinutes: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val deckName: String,
    val front: String,
    val back: String,
    val formula: String = "",
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val nextReviewAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "roadmaps")
data class RoadmapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val goalTitle: String,
    val description: String,
    val stepsSerialized: String, // "done|Step title|route;;todo|Step title|route"
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val totalXp: Int = 120,
    val streakDays: Int = 1,
    val dailyGoalMinutes: Int = 20,
    val todayMinutes: Int = 8,
    val weeklyMinutesSerialized: String = "15,22,18,25,12,30,8",
    val quizzesSolved: Int = 0,
    val simulationsRun: Int = 0,
    val lastActiveDayEpoch: Long = System.currentTimeMillis() / 86_400_000L
)

@Entity(tableName = "code_snippets")
data class CodeSnippetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val targetPlatform: String,
    val code: String,
    val updatedAt: Long = System.currentTimeMillis()
)
