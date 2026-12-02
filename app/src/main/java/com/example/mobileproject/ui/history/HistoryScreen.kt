package com.example.mobileproject.ui.history

import android.content.res.Configuration
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.ui.components.QuizButton
import com.example.mobileproject.ui.theme.MobileProjectTheme

@Composable
fun HistoryScreen(
    history: List<QuizResultEntity>?,
    onBack: () -> Unit,
    onSaveNote: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    onStatistics: () -> Unit,
    options: HistoryOptions,
    onTopicSelected: (HistoryTopic) -> Unit,
    onSortSelected: (HistorySort) -> Unit,
    exportState: ExportState,
    onExport: () -> Unit
) {
    val visibleHistory = remember(history, options) { history?.let(options::applyTo) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("History", style = MaterialTheme.typography.headlineLarge)
            TextButton(onClick = onStatistics) { Text("Statistics") }
        }
        if (error != null) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (topic in HistoryTopic.entries) {
                        FilterChip(
                            selected = options.topic == topic,
                            onClick = { onTopicSelected(topic) },
                            label = { Text(topic.label) }
                        )
                    }
                }
            }

            item {
                Box {
                    TextButton(onClick = { sortMenuOpen = true }) {
                        Text(options.sort.label)
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false }
                    ) {
                        for (sort in HistorySort.entries) {
                            DropdownMenuItem(
                                text = { Text(sort.label) },
                                onClick = {
                                    onSortSelected(sort)
                                    sortMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            if (visibleHistory == null) {
                item { CircularProgressIndicator() }
            } else if (visibleHistory.isEmpty() && error == null) {
                item {
                    Text(if (history.isNullOrEmpty()) "No results yet" else "No attempts for this topic.")
                }
            }

            items(visibleHistory.orEmpty(), key = { it.id }) { result ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(result.topic, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${result.score}/${result.total}",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (result.note.isNotBlank()) {
                            Text(result.note, modifier = Modifier.padding(top = 4.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { editingId = result.id }) { Text("Edit note") }
                            TextButton(onClick = { deletingId = result.id }) {
                                Text("Delete", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Exports all saved attempts, including those hidden by filters.",
                style = MaterialTheme.typography.bodySmall
            )
            when (exportState) {
                ExportState.Saving -> Text("Exporting history…")
                ExportState.Success -> Text("History exported.")
                is ExportState.Error -> Text(exportState.message, color = MaterialTheme.colorScheme.error)
                ExportState.Idle, ExportState.ChoosingFile -> Unit
            }
            QuizButton(
                text = "Export History",
                onClick = onExport,
                enabled = !history.isNullOrEmpty() && exportState != ExportState.Saving &&
                    exportState != ExportState.ChoosingFile
            )
        }

        QuizButton(text = "Back", onClick = onBack, isSecondary = true)
    }

    history?.find { it.id == editingId }?.let { result ->
        EditNoteDialog(
            initialNote = result.note,
            onSave = { note ->
                onSaveNote(result.id, note)
                editingId = null
            },
            onDismiss = { editingId = null }
        )
    }

    history?.find { it.id == deletingId }?.let { result ->
        DeleteAttemptDialog(
            topic = result.topic,
            onDelete = {
                onDelete(result.id)
                deletingId = null
            },
            onDismiss = { deletingId = null }
        )
    }
}

@Preview(
    name = "Compact dark history",
    widthDp = 320,
    heightDp = 520,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
private fun HistoryScreenPreview() {
    MobileProjectTheme {
        HistoryScreen(
            history = listOf(
                QuizResultEntity(id = 2, topic = "Math", score = 4, total = 5, note = "Review geometry"),
                QuizResultEntity(id = 1, topic = "IT", score = 3, total = 5)
            ),
            onBack = {},
            onSaveNote = { _, _ -> },
            onDelete = {},
            onStatistics = {},
            options = HistoryOptions(),
            onTopicSelected = {},
            onSortSelected = {},
            exportState = ExportState.Idle,
            onExport = {}
        )
    }
}
