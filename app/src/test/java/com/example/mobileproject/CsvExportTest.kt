package com.example.mobileproject

import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.data.repository.formatQuizHistory
import org.junit.Assert.assertEquals
import org.junit.Test

class CsvExportTest {
    @Test
    fun emptyHistoryContainsOnlyColumnHeaders() {
        assertEquals("Topic,Score,Total,Note\r\n", formatQuizHistory(emptyList()))
    }

    @Test
    fun csvEscapesQuotesCommasAndMultilineNotes() {
        val rows = listOf(
            QuizResultEntity(topic = "Math", score = 2, total = 3, note = "Привет, \"мир\"\nReview"),
            QuizResultEntity(topic = "IT", score = 3, total = 3)
        )

        assertEquals(
            "Topic,Score,Total,Note\r\n\"Math\",2,3,\"Привет, \"\"мир\"\"\nReview\"\r\n" +
                "\"IT\",3,3,\"\"\r\n",
            formatQuizHistory(rows)
        )
    }
}
