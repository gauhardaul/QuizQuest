package com.example.mobileproject

import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.ui.history.HistoryOptions
import com.example.mobileproject.ui.history.HistorySort
import com.example.mobileproject.ui.history.HistoryTopic
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryOptionsTest {
    private val history = listOf(
        QuizResultEntity(id = 4, topic = "Math", score = 5, total = 10),
        QuizResultEntity(id = 3, topic = "Math", score = 3, total = 3),
        QuizResultEntity(id = 2, topic = "IT", score = 5, total = 5),
        QuizResultEntity(id = 1, topic = "Science", score = 0, total = 0)
    )

    @Test
    fun topicFilterDoesNotModifyTheOriginalHistory() {
        val visible = HistoryOptions(topic = HistoryTopic.Math).applyTo(history)
        assertEquals(listOf(4L, 3L), visible.map { it.id })
        assertEquals(listOf(4L, 3L, 2L, 1L), history.map { it.id })
        assertEquals(emptyList<QuizResultEntity>(), HistoryOptions(topic = HistoryTopic.IT).applyTo(visible))
    }

    @Test
    fun highestScoreUsesPercentAndBreaksTiesByNewest() {
        val sorted = HistoryOptions(sort = HistorySort.HighestScore).applyTo(history)
        assertEquals(listOf(3L, 2L, 4L, 1L), sorted.map { it.id })
    }
}
