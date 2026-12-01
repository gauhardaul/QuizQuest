package com.example.mobileproject

import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.data.repository.FileExportRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException

class FileExportRepositoryTest {
    @Test
    fun writesUtf8AndReplacesExistingFileContents() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("quiz-export", ".csv", context.cacheDir)
        try {
            file.writeText("x".repeat(1000))
            val repository = FileExportRepository(context.contentResolver)
            val rows = listOf(QuizResultEntity(topic = "IT", score = 2, total = 3, note = "Қазақша"))

            repository.export(Uri.fromFile(file), rows)

            assertEquals("Topic,Score,Total,Note\r\n\"IT\",2,3,\"Қазақша\"\r\n",
                file.readText(Charsets.UTF_8))
        } finally {
            file.delete()
        }
        Unit
    }

    @Test
    fun reportsAnUnavailableDestination() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = FileExportRepository(context.contentResolver)
        val file = File.createTempFile("quiz-export-parent", ".tmp", context.cacheDir)
        try {
            val uri = Uri.fromFile(File(file, "history.csv"))
            val failure = runCatching { repository.export(uri, emptyList()) }.exceptionOrNull()
            assertTrue(failure is IOException)
        } finally {
            file.delete()
        }
        Unit
    }
}
