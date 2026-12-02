package com.example.mobileproject.ui.topics

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobileproject.data.QuizConfig
import com.example.mobileproject.data.QuizDifficulty

@Composable
fun QuizConfigSelector(
    config: QuizConfig,
    onConfigChange: (QuizConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Difficulty", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (difficulty in QuizDifficulty.entries) {
                FilterChip(
                    selected = config.difficulty == difficulty,
                    onClick = { onConfigChange(config.copy(difficulty = difficulty)) },
                    label = { Text(difficulty.label) }
                )
            }
        }

        Text("Questions", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (amount in QuizConfig.supportedAmounts) {
                FilterChip(
                    selected = config.amount == amount,
                    onClick = { onConfigChange(config.copy(amount = amount)) },
                    label = { Text(amount.toString()) }
                )
            }
        }
    }
}
