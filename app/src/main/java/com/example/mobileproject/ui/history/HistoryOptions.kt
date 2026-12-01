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
