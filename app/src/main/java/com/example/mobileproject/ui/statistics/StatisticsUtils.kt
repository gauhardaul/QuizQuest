package com.example.mobileproject.ui.statistics

import com.example.mobileproject.data.local.QuizResultEntity
import kotlin.math.roundToInt

data class TopicAccuracy(val topic: String, val percent: Int)

data class StatisticsSummary(
    val attemptCount: Int,
    val accuracy: Int?,
    val bestScore: Int?,
    val topics: List<TopicAccuracy>
) {
    val topTopic: String? get() = topics.firstOrNull()?.topic
}

internal fun calculateStatistics(history: List<QuizResultEntity>): StatisticsSummary {
    val scoredAttempts = history.filter { it.total > 0 }

    return StatisticsSummary(
        attemptCount = history.size,
        accuracy = accuracy(scoredAttempts)?.roundToInt(),
        bestScore = scoredAttempts.maxOfOrNull(::attemptPercent)?.roundToInt(),
        topics = scoredAttempts.groupBy { it.topic }
            .mapNotNull { (topic, attempts) -> accuracy(attempts)?.let { topic to it } }
            .sortedWith(compareByDescending<Pair<String, Double>> { it.second }.thenBy { it.first })
            .map { (topic, percent) -> TopicAccuracy(topic, percent.roundToInt()) }
    )
}

private fun accuracy(attempts: List<QuizResultEntity>): Double? {
    val total = attempts.sumOf { it.total.toLong() }
    if (total == 0L) return null

    val correct = attempts.sumOf { it.score.toLong() }
    return 100.0 * correct / total
}

private fun attemptPercent(attempt: QuizResultEntity): Double =
    100.0 * attempt.score / attempt.total
