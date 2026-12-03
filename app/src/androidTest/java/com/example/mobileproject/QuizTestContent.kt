package com.example.mobileproject

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import com.example.mobileproject.data.Question
import com.example.mobileproject.data.QuizConfig
import com.example.mobileproject.data.local.QuizResultDao
import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.data.questionsFor
import com.example.mobileproject.data.repository.FileExportRepository
import com.example.mobileproject.data.repository.HistoryRepository
import com.example.mobileproject.ui.history.ExportViewModel
import com.example.mobileproject.ui.history.HistoryViewModel
import com.example.mobileproject.ui.navigation.QuizNavHost
import com.example.mobileproject.ui.quiz.QuizViewModel
import com.example.mobileproject.ui.statistics.StatisticsViewModel
import com.example.mobileproject.ui.theme.MobileProjectTheme
import kotlinx.coroutines.flow.MutableStateFlow

internal fun ComposeContentTestRule.setQuizTestContent(
    loadQuestions: suspend (String, QuizConfig) -> List<Question> = { topic, _ -> questionsFor(topic) }
) {
    setContent {
        val resolver = LocalContext.current.contentResolver
        val exportViewModel = remember { ExportViewModel(FileExportRepository(resolver)) }
        val repository = remember { HistoryRepository(TestHistoryDao()) }
        val quizViewModel = remember {
            QuizViewModel(loadQuestions = loadQuestions, saveResult = repository::save)
        }
        val historyViewModel = remember { HistoryViewModel(repository) }
        val statisticsViewModel = remember { StatisticsViewModel(repository) }

        MobileProjectTheme {
            QuizNavHost(
                quizViewModel = quizViewModel,
                historyViewModel = historyViewModel,
                statisticsViewModel = statisticsViewModel,
                exportViewModel = exportViewModel
            )
        }
    }
}

private class TestHistoryDao : QuizResultDao {
    private val results = MutableStateFlow<List<QuizResultEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(result: QuizResultEntity) {
        results.value = listOf(result.copy(id = nextId++)) + results.value
    }

    override fun observeResults() = results

    override suspend fun updateNote(id: Long, note: String) {
        results.value = results.value.map { if (it.id == id) it.copy(note = note) else it }
    }

    override suspend fun delete(id: Long) {
        results.value = results.value.filterNot { it.id == id }
    }
}
