package com.example.engine

import com.example.model.Difficulty

data class ScoreBreakdown(
    val basePoints: Int,
    val speedBonus: Int,
    val attemptAdjustment: Int,
    val hintAdjustment: Int,
    val totalPoints: Int,
    val elapsedSeconds: Int,
    val attempts: Int,
    val hintsUsed: Int
)

data class DetectiveRank(
    val titleNl: String,
    val minPoints: Int,
    val levelNumber: Int
)

object MurdokuScoring {

    const val MAX_HINTS_PER_PUZZLE = 3

    val ranks: List<DetectiveRank> = listOf(
        DetectiveRank("Aspirant-Speurder", 0, 1),
        DetectiveRank("Junior Rechercheur", 1000, 2),
        DetectiveRank("Rechercheur", 3500, 3),
        DetectiveRank("Inspecteur", 8000, 4),
        DetectiveRank("Hoofdinspecteur", 15000, 5),
        DetectiveRank("Commissaris", 30000, 6),
        DetectiveRank("Meesterdetective", 60000, 7)
    )

    fun rankForTotalScore(totalPoints: Int): DetectiveRank {
        return ranks.lastOrNull { totalPoints >= it.minPoints } ?: ranks.first()
    }

    fun nextRankAfter(totalPoints: Int): DetectiveRank? {
        return ranks.firstOrNull { it.minPoints > totalPoints }
    }

    fun calculateScore(
        difficulty: Difficulty,
        elapsedSeconds: Int,
        attempts: Int,
        hintsUsed: Int
    ): ScoreBreakdown {
        val safeSeconds = elapsedSeconds.coerceAtLeast(0)
        val safeAttempts = attempts.coerceAtLeast(1)
        val safeHints = hintsUsed.coerceIn(0, MAX_HINTS_PER_PUZZLE)

        val basePoints = when (difficulty) {
            Difficulty.BEGINNER -> 500
            Difficulty.GEVORDERD -> 750
            Difficulty.UITDAGEND -> 1000
            Difficulty.EXPERT -> 1400
        }

        val (maxSpeedBonus, fullBonusSec, zeroBonusSec) = when (difficulty) {
            Difficulty.BEGINNER -> Triple(400, 45, 360)
            Difficulty.GEVORDERD -> Triple(550, 75, 540)
            Difficulty.UITDAGEND -> Triple(750, 120, 780)
            Difficulty.EXPERT -> Triple(1000, 180, 1080)
        }

        val speedBonus = when {
            safeSeconds <= fullBonusSec -> maxSpeedBonus
            safeSeconds >= zeroBonusSec -> 0
            else -> {
                val fraction = 1f - (safeSeconds - fullBonusSec).toFloat() / (zeroBonusSec - fullBonusSec).toFloat()
                (maxSpeedBonus * fraction).toInt().coerceIn(0, maxSpeedBonus)
            }
        }

        val attemptAdjustment = when (safeAttempts) {
            1 -> 300
            2 -> 100
            3 -> 0
            else -> -100 * (safeAttempts - 3)
        }

        val hintAdjustment = when (safeHints) {
            0 -> 250
            else -> -120 * safeHints
        }

        val total = maxOf(100, basePoints + speedBonus + attemptAdjustment + hintAdjustment)

        return ScoreBreakdown(
            basePoints = basePoints,
            speedBonus = speedBonus,
            attemptAdjustment = attemptAdjustment,
            hintAdjustment = hintAdjustment,
            totalPoints = total,
            elapsedSeconds = safeSeconds,
            attempts = safeAttempts,
            hintsUsed = safeHints
        )
    }
}
