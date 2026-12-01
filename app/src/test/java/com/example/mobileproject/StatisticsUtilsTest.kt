package com.example.mobileproject

import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.ui.statistics.StatisticsSummary
import com.example.mobileproject.ui.statistics.TopicAccuracy
import com.example.mobileproject.ui.statistics.calculateStatistics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatisticsUtilsTest {
    @Test
    fun ratesQuizzesByTheirQuestionCounts() {
        val summary = calculateStatistics(listOf(
            QuizResultEntity(topic = "Math", score = 3, total = 3),
            QuizResultEntity(topic = "Math", score = 1, total = 10),
            QuizResultEntity(topic = "IT", score = 4, total = 5)
        ))

        assertEquals(3, summary.attemptCount)
        assertEquals(44, summary.accuracy)
        assertEquals(100, summary.bestScore)
        assertEquals(listOf(TopicAccuracy("IT", 80), TopicAccuracy("Math", 31)), summary.topics)
        assertEquals("IT", summary.topTopic)
    }

    @Test
    fun emptyAndUnscoredHistoriesHaveNoPercentage() {
        assertEquals(StatisticsSummary(0, null, null, emptyList()), calculateStatistics(emptyList()))

        val summary = calculateStatistics(listOf(QuizResultEntity(topic = "Math", score = 0, total = 0)))
        assertEquals(1, summary.attemptCount)
        assertNull(summary.accuracy)
        assertNull(summary.bestScore)
        assertNull(summary.topTopic)
    }
}
