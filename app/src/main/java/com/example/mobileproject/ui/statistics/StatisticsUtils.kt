package com.example.mobileproject.ui.statistics

import com.example.mobileproject.data.local.QuizResultEntity
import kotlin.math.roundToInt

data class StatisticsSummary(
    val attemptCount: Int,
    val accuracy: Int?,
    val bestScore: Int?
)

internal fun calculateStatistics(history: List<QuizResultEntity>): StatisticsSummary {
    val scoredAttempts = history.filter { it.total > 0 }

    return StatisticsSummary(
        attemptCount = history.size,
        accuracy = accuracy(scoredAttempts),
        bestScore = scoredAttempts.maxOfOrNull(::attemptPercent)?.roundToInt()
    )
}

private fun accuracy(attempts: List<QuizResultEntity>): Int? {
    val total = attempts.sumOf { it.total.toLong() }
    if (total == 0L) return null

    val correct = attempts.sumOf { it.score.toLong() }
    return (100.0 * correct / total).roundToInt()
}

private fun attemptPercent(attempt: QuizResultEntity): Double =
    100.0 * attempt.score / attempt.total
