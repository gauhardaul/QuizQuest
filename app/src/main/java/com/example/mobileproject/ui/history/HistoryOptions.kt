package com.example.mobileproject.ui.history

import com.example.mobileproject.data.local.QuizResultEntity

enum class HistoryTopic(val label: String) {
    All("All"),
    Math("Math"),
    IT("IT"),
    Science("Science")
}

internal fun filterHistory(
    history: List<QuizResultEntity>,
    topic: HistoryTopic
): List<QuizResultEntity> =
    if (topic == HistoryTopic.All) history else history.filter { it.topic == topic.label }

enum class HistorySort(val label: String) {
    Newest("Newest first"),
    HighestScore("Highest score")
}

data class HistoryOptions(
    val topic: HistoryTopic = HistoryTopic.All,
    val sort: HistorySort = HistorySort.Newest
) {
    fun applyTo(history: List<QuizResultEntity>): List<QuizResultEntity> {
        val filtered = filterHistory(history, topic)
        return when (sort) {
            HistorySort.Newest -> filtered.sortedByDescending { it.id }
            HistorySort.HighestScore -> filtered.sortedWith(
                compareByDescending<QuizResultEntity> {
                    if (it.total > 0) it.score.toDouble() / it.total else Double.NEGATIVE_INFINITY
                }.thenByDescending { it.id }
            )
        }
    }
}
