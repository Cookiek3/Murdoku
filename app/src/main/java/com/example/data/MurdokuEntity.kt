package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "puzzles")
data class MurdokuEntity(
    @PrimaryKey val puzzleNumber: Int,
    val titleNl: String,
    val difficultyName: String,
    val gridSize: Int,
    val killerName: String,
    val definitionJson: String,
    val progressJson: String,
    val isSolved: Boolean,
    val hasProgress: Boolean,
    val isBookmarked: Boolean,
    val elapsedSeconds: Int,
    val hintsUsed: Int = 0,
    val attempts: Int = 0,
    val score: Int = 0,
    val solvedAtEpochMs: Long = 0L
)
