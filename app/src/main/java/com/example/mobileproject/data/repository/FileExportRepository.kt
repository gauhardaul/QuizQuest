package com.example.mobileproject.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.example.mobileproject.data.local.QuizResultEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class FileExportRepository(private val contentResolver: ContentResolver) {
    suspend fun export(uri: Uri, rows: List<QuizResultEntity>) = withContext(Dispatchers.IO) {
        val stream = contentResolver.openOutputStream(uri, "wt")
            ?: throw IOException("Could not open the selected document.")

        stream.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(formatQuizHistory(rows))
        }
    }
}
