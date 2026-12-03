package com.example.mobileproject.ui.quiz

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileproject.data.questionsFor
import com.example.mobileproject.ui.components.QuizButton
import com.example.mobileproject.ui.theme.MobileProjectTheme

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    BackHandler(onBack = onBack)

    QuizContent(
        state = state,
        onAnswer = viewModel::selectAnswer,
        onNext = { if (viewModel.nextQuestion()) onFinished() },
        onRetry = viewModel::retry,
        onBack = onBack
    )
}

@Composable
private fun QuizContent(
    state: QuizUiState,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val question = state.currentQuestion

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${state.topic} Quiz",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall
            )
            TextButton(onClick = onBack) { Text("Back") }
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.loadState) {
                QuizLoadState.Loading -> {
                    CircularProgressIndicator()
                    Text("Loading questions…")
                }
                QuizLoadState.Error -> Text("Could not load questions.")
                QuizLoadState.Empty -> Text("No questions available.")
                QuizLoadState.Success -> if (question != null) {
                    Text(
                        "Question ${state.questionIndex + 1} of ${state.questions.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                    LinearProgressIndicator(
                        progress = { state.answerProgress },
                        modifier = Modifier.fillMaxWidth(),
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    Text(question.text, style = MaterialTheme.typography.titleLarge)

                    Column(
                        modifier = Modifier.selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (answer in question.options) {
                            val selected = answer == state.selectedAnswer
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .selectable(
                                            selected = selected,
                                            role = Role.RadioButton,
                                            onClick = { onAnswer(answer) }
                                        )
                                        .heightIn(min = 52.dp)
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selected, onClick = null)
                                    Text(answer, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (question != null) {
            val isLast = state.questionIndex == state.questions.lastIndex
            QuizButton(
                text = if (isLast) "Finish Quiz" else "Next Question",
                onClick = onNext,
                enabled = state.selectedAnswer != null
            )
        } else if (state.loadState == QuizLoadState.Error || state.loadState == QuizLoadState.Empty) {
            QuizButton(text = "Retry", onClick = onRetry)
        }
    }
}

@Preview(name = "Quiz", widthDp = 360, heightDp = 700, showBackground = true)
@Preview(name = "Compact dark quiz", widthDp = 320, heightDp = 520, showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun QuizScreenPreview() {
    MobileProjectTheme {
        QuizContent(
            state = QuizUiState(
                loadState = QuizLoadState.Success,
                topic = "Math",
                questions = questionsFor("Math"),
                questionIndex = 1,
                selectedAnswer = "21"
            ),
            onAnswer = {},
            onNext = {},
            onRetry = {},
            onBack = {}
        )
    }
}
