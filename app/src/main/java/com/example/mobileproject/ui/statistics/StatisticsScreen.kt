package com.example.mobileproject.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.ui.components.QuizButton
import com.example.mobileproject.ui.theme.MobileProjectTheme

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
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatisticCard("Quizzes", summary.attemptCount.toString(), Modifier.weight(1f))
                            StatisticCard("Accuracy", summary.accuracy?.let { "$it%" } ?: "—", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatisticCard("Best score", summary.bestScore?.let { "$it%" } ?: "—", Modifier.weight(1f))
                            StatisticCard("Top topic", summary.topTopic ?: "—", Modifier.weight(1f))
                        }
                        if (summary.topics.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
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
                                            modifier = Modifier.fillMaxWidth(),
                                            trackColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    }
                                }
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
private fun StatisticCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(name = "Empty history", widthDp = 360, heightDp = 640, showBackground = true)
@Composable
private fun EmptyStatisticsPreview() {
    MobileProjectTheme {
        StatisticsScreen(StatisticsState.Ready(calculateStatistics(emptyList())), onBack = {})
    }
}

@Preview(
    name = "Compact dark statistics",
    showBackground = true,
    widthDp = 320,
    heightDp = 520,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CompactStatisticsPreview() {
    val history = listOf(
        QuizResultEntity(topic = "Math", score = 4, total = 5),
        QuizResultEntity(topic = "Science", score = 2, total = 3)
    )
    MobileProjectTheme {
        StatisticsScreen(StatisticsState.Ready(calculateStatistics(history)), onBack = {})
    }
}
