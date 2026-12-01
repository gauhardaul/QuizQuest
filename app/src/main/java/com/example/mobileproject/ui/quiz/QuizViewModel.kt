package com.example.mobileproject.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileproject.data.Question
import com.example.mobileproject.data.QuizConfig
import com.example.mobileproject.data.QuizResult
import com.example.mobileproject.data.repository.QuizRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class QuizLoadState {
    Loading,
    Success,
    Error,
    Empty
}

data class QuizUiState(
    val loadState: QuizLoadState = QuizLoadState.Loading,
    val topic: String = "",
    val config: QuizConfig = QuizConfig(),
    val questions: List<Question> = emptyList(),
    val questionIndex: Int = 0,
    val selectedAnswer: String? = null,
    val score: Int = 0,
    val isFinished: Boolean = false
) {
    val answerProgress: Float
        get() = if (questions.isEmpty()) 0f else questionIndex.toFloat() / questions.size

    val currentQuestion: Question?
        get() = questions.getOrNull(questionIndex)
}

class QuizViewModel(
    private val loadQuestions: suspend (String, QuizConfig) -> List<Question> = QuizRepository()::getQuestions,
    private val saveResult: suspend (QuizResult) -> Unit
) : ViewModel() {
    private var loadJob: Job? = null
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private val _completedResult = MutableStateFlow<QuizResult?>(null)
    val completedResult: StateFlow<QuizResult?> = _completedResult.asStateFlow()

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    fun startQuiz(topic: String, config: QuizConfig = QuizConfig()) {
        loadJob?.cancel()
        _completedResult.value = null
        _saveFailed.value = false
        _uiState.value = QuizUiState(topic = topic, config = config)
        loadJob = viewModelScope.launch {
            try {
                val questions = loadQuestions(topic, config)
                ensureActive()
                val loadState = if (questions.isEmpty()) QuizLoadState.Empty else QuizLoadState.Success
                _uiState.value = QuizUiState(loadState = loadState, topic = topic, config = config, questions = questions)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive()
                _uiState.value = QuizUiState(loadState = QuizLoadState.Error, topic = topic, config = config)
            }
        }
    }

    fun cancelLoading() {
        loadJob?.cancel()
    }

    fun retry() {
        val state = _uiState.value
        if (state.loadState == QuizLoadState.Error || state.loadState == QuizLoadState.Empty) {
            startQuiz(state.topic, state.config)
        }
    }

    fun selectAnswer(answer: String) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (!state.isFinished && answer in question.options) {
            _uiState.value = state.copy(selectedAnswer = answer)
        }
    }

    fun nextQuestion(): Boolean {
        val state = _uiState.value
        val question = state.currentQuestion ?: return false
        val answer = state.selectedAnswer ?: return false
        if (state.isFinished) return false

        val score = if (answer == question.correctAnswer) state.score + 1 else state.score
        val nextIndex = state.questionIndex + 1
        val isFinished = nextIndex == state.questions.size

        _uiState.value = state.copy(
            questionIndex = nextIndex,
            selectedAnswer = null,
            score = score,
            isFinished = isFinished
        )
        if (isFinished) {
            val result = QuizResult(state.topic, score, state.questions.size)
            _completedResult.value = result
            viewModelScope.launch {
                try {
                    saveResult(result)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    if (_completedResult.value === result) _saveFailed.value = true
                }
            }
        }

        return isFinished
    }
}
