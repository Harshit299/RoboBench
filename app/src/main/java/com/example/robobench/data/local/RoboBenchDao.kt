package com.example.robobench.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoboBenchDao {
    // Projects
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    suspend fun getProjectsOnce(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :id")
    fun observeProject(id: Long): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectByIdOnce(id: Long): ProjectEntity?

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun projectCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProject(id: Long)

    // Saved Circuits
    @Query("SELECT * FROM saved_circuits ORDER BY updatedAt DESC")
    fun observeCircuits(): Flow<List<SavedCircuitEntity>>

    @Query("SELECT COUNT(*) FROM saved_circuits")
    suspend fun circuitCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCircuit(circuit: SavedCircuitEntity): Long

    @Query("DELETE FROM saved_circuits WHERE id = :id")
    suspend fun deleteCircuit(id: Long)

    // Lesson Progress
    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    // Flashcards
    @Query("SELECT * FROM flashcards ORDER BY nextReviewAt ASC")
    fun observeFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT COUNT(*) FROM flashcards")
    suspend fun flashcardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcard(card: FlashcardEntity): Long

    @Update
    suspend fun updateFlashcard(card: FlashcardEntity)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteFlashcard(id: Long)

    // Roadmaps
    @Query("SELECT * FROM roadmaps ORDER BY updatedAt DESC")
    fun observeRoadmaps(): Flow<List<RoadmapEntity>>

    @Query("SELECT COUNT(*) FROM roadmaps")
    suspend fun roadmapCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoadmap(roadmap: RoadmapEntity): Long

    @Query("DELETE FROM roadmaps WHERE id = :id")
    suspend fun deleteRoadmap(id: Long)

    // User Stats
    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun observeUserStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStatsOnce(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserStats(stats: UserStatsEntity)

    // Code Snippets
    @Query("SELECT * FROM code_snippets ORDER BY updatedAt DESC")
    fun observeCodeSnippets(): Flow<List<CodeSnippetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCodeSnippet(snippet: CodeSnippetEntity): Long

    @Query("DELETE FROM code_snippets WHERE id = :id")
    suspend fun deleteCodeSnippet(id: Long)
}
