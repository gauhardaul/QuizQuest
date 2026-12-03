package com.example.mobileproject.ui.topics

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobileproject.data.QuizConfig
import com.example.mobileproject.ui.components.QuizButton
import com.example.mobileproject.ui.theme.MobileProjectTheme

@Composable
fun TopicsScreen(
    onTopicClick: (String) -> Unit,
    onHistoryClick: () -> Unit,
    viewModel: TopicsViewModel = viewModel(),
    darkTheme: Boolean = false,
    onDarkThemeChange: ((Boolean) -> Unit)? = null,
    config: QuizConfig = QuizConfig(),
    onConfigChange: ((QuizConfig) -> Unit)? = null
) {

    val topics by viewModel.topics.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("QuizQuest", style = MaterialTheme.typography.headlineLarge)
                    if (onDarkThemeChange != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth().toggleable(
                                value = darkTheme,
                                role = Role.Switch,
                                onValueChange = onDarkThemeChange
                            ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dark theme", style = MaterialTheme.typography.bodyLarge)
                            Switch(checked = darkTheme, onCheckedChange = null)
                        }
                    }
                }
            }
        }

        if (onConfigChange != null) {
            item { QuizConfigSelector(config, onConfigChange) }
        }

        item {
            Text("Choose a topic", style = MaterialTheme.typography.titleLarge)
        }

        items(topics, key = { it.name }) { topic ->
            Card(
                onClick = { onTopicClick(topic.name) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp).clearAndSetSemantics {},
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val symbol = when (topic.name) {
                                "Math" -> "∑"
                                "IT" -> "</>"
                                else -> "⚗︎"
                            }
                            Text(symbol, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(topic.name, style = MaterialTheme.typography.titleMedium)
                        Text(topic.description, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${config.amount} questions",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("›", modifier = Modifier.clearAndSetSemantics {},
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        item {
            QuizButton(
                text = "History",
                onClick = onHistoryClick,
                isSecondary = true
            )
        }
    }
}

@Preview(name = "Phone", showBackground = true, showSystemUi = true)
@Preview(
    name = "Compact dark",
    showBackground = true,
    widthDp = 320,
    heightDp = 520,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TopicsScreenPreview() {
    val previewViewModel = remember { TopicsViewModel() }

    MobileProjectTheme {
        TopicsScreen(
            viewModel = previewViewModel,
            onTopicClick = {},
            onHistoryClick = {},
            darkTheme = isSystemInDarkTheme(),
            onDarkThemeChange = {},
            onConfigChange = {}
        )
    }
}
