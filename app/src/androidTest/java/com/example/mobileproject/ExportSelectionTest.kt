package com.example.mobileproject

import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.data.repository.FileExportRepository
import com.example.mobileproject.ui.history.ExportState
import com.example.mobileproject.ui.history.ExportViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExportSelectionTest {
    @Test
    fun cancellingIsSilentAndAChosenFileReceivesTheOriginalSnapshot() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val model = ExportViewModel(FileExportRepository(context.contentResolver))
        val attempts = mutableListOf(
            QuizResultEntity(topic = "Math", score = 3, total = 3),
            QuizResultEntity(topic = "IT", score = 2, total = 5)
        )
        val file = File.createTempFile("quiz-history", ".csv", context.cacheDir)

        try {
            withContext(Dispatchers.Main) {
                assertFalse(model.beginExport(emptyList()))
                assertTrue(model.beginExport(attempts))
                assertFalse(model.beginExport(attempts))
                model.onDocumentSelected(null)
                assertEquals(ExportState.Idle, model.state.value)

                assertTrue(model.beginExport(attempts))
                attempts.clear()
                model.onDocumentSelected(Uri.fromFile(file))
            }

            val result = withTimeout(10_000) {
                model.state.first { it == ExportState.Success || it is ExportState.Error }
            }
            assertEquals(ExportState.Success, result)
            assertEquals(
                "Topic,Score,Total,Note\r\n\"Math\",3,3,\"\"\r\n\"IT\",2,5,\"\"\r\n",
                file.readText()
            )
        } finally {
            file.delete()
        }
        Unit
    }
}
