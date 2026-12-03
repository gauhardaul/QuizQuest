package com.example.mobileproject.data.repository

import com.example.mobileproject.data.local.QuizResultEntity

internal fun formatQuizHistory(rows: List<QuizResultEntity>): String = buildString {
    append("Topic,Score,Total,Note\r\n")
    for (result in rows) {
        append(csvField(result.topic))
        append(',')
        append(result.score)
        append(',')
        append(result.total)
        append(',')
        append(csvField(result.note))
        append("\r\n")
    }
}

private fun csvField(value: String): String =
    "\"" + value.replace("\"", "\"\"") + "\""
