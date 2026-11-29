package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class PuzzleSummaryRow(
    val puzzleNumber: Int,
    val titleNl: String,
    val difficultyName: String,
    val killerName: String,
    val isSolved: Boolean,
    val hasProgress: Boolean,
    val isBookmarked: Boolean,
    val elapsedSeconds: Int,
    val hintsUsed: Int,
    val attempts: Int,
    val score: Int,
    val solvedAtEpochMs: Long
)

@Dao
interface MurdokuDao {
    @Query(
        """
        SELECT puzzleNumber, titleNl, difficultyName, killerName,
               isSolved, hasProgress, isBookmarked, elapsedSeconds,
               hintsUsed, attempts, score, solvedAtEpochMs
        FROM puzzles
        ORDER BY puzzleNumber ASC
        """
    )
    fun observePuzzleSummaries(): Flow<List<PuzzleSummaryRow>>

    @Query("SELECT * FROM puzzles WHERE puzzleNumber = :puzzleNumber LIMIT 1")
    fun observePuzzle(puzzleNumber: Int): Flow<MurdokuEntity?>

    @Query("SELECT * FROM puzzles WHERE puzzleNumber = :puzzleNumber LIMIT 1")
    suspend fun getPuzzle(puzzleNumber: Int): MurdokuEntity?

    @Query("SELECT COUNT(*) FROM puzzles")
    fun observePuzzleCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM puzzles")
    suspend fun getPuzzleCount(): Int

    @Query("SELECT MAX(puzzleNumber) FROM puzzles")
    suspend fun getMaxPuzzleNumber(): Int?

    @Query("SELECT puzzleNumber FROM puzzles")
    suspend fun getExistingPuzzleNumbers(): List<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(entities: List<MurdokuEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MurdokuEntity)

    @Query(
        """
        UPDATE puzzles
        SET progressJson = :progressJson,
            isSolved = :isSolved,
            hasProgress = :hasProgress,
            isBookmarked = :isBookmarked,
            elapsedSeconds = :elapsedSeconds,
            hintsUsed = :hintsUsed,
            attempts = :attempts,
            score = :score,
            solvedAtEpochMs = :solvedAtEpochMs
        WHERE puzzleNumber = :puzzleNumber
        """
    )
    suspend fun updateProgress(
        puzzleNumber: Int,
        progressJson: String,
        isSolved: Boolean,
        hasProgress: Boolean,
        isBookmarked: Boolean,
        elapsedSeconds: Int,
        hintsUsed: Int,
        attempts: Int,
        score: Int,
        solvedAtEpochMs: Long
    )
}
