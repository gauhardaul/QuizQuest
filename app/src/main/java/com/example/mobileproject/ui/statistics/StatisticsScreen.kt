package com.example.mobileproject.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobileproject.ui.components.QuizButton

@Composable
fun StatisticsScreen(state: StatisticsState, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("My Statistics", style = MaterialTheme.typography.headlineLarge)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state) {
                StatisticsState.Loading -> CircularProgressIndicator()
                StatisticsState.Error -> Text("Could not load statistics.")
                is StatisticsState.Ready -> {
                    val summary = state.summary
                    if (summary.attemptCount == 0) {
                        Text("No results yet")
                    } else {
                        StatisticCard("Quizzes", summary.attemptCount.toString())
                        StatisticCard("Accuracy", summary.accuracy?.let { "$it%" } ?: "—")
                        StatisticCard("Best score", summary.bestScore?.let { "$it%" } ?: "—")
                        StatisticCard("Top topic", summary.topTopic ?: "—")
                        if (summary.topics.isNotEmpty()) {
                            Text("Performance by topic", style = MaterialTheme.typography.titleMedium)
                            for (topic in summary.topics) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(topic.topic)
                                    Text("${topic.percent}%")
                                }
                                LinearProgressIndicator(
                                    progress = { topic.percent / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        QuizButton(text = "Back", onClick = onBack, isSecondary = true)
    }
}

@Composable
private fun StatisticCard(label: String, value: String) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
