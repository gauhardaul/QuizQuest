package com.example.mobileproject.ui.history

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.data.repository.FileExportRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface ExportState {
    data object Idle : ExportState
    data object Saving : ExportState
    data object Success : ExportState
    data class Error(val message: String) : ExportState
}

class ExportViewModel(private val repository: FileExportRepository) : ViewModel() {
    private val _state = MutableStateFlow<ExportState>(ExportState.Idle)
    val state: StateFlow<ExportState> = _state.asStateFlow()

    fun export(uri: Uri, rows: List<QuizResultEntity>) {
        _state.value = ExportState.Saving
        viewModelScope.launch {
            try {
                repository.export(uri, rows)
                _state.value = ExportState.Success
            } catch (error: CancellationException) {
                _state.value = ExportState.Idle
                throw error
            } catch (_: IOException) {
                _state.value = ExportState.Error("Could not export history.")
            } catch (_: SecurityException) {
                _state.value = ExportState.Error("Could not access the selected file.")
            }
        }
    }
}
