package se.springer.musicmodifier.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AudioStorageManager(
    private val context: Context
) {
    private val musicDirectory: File
        get() = File(context.filesDir, "music")

    init {
        musicDirectory.mkdirs()
    }

    suspend fun importAudioFile(uri: Uri): File? {
        return withContext(Dispatchers.IO) {
            val resolver = context.contentResolver

            val fileName = resolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)
                } else {
                    null
                }
            } ?: return@withContext null

            val extension = fileName.substringAfterLast(
                '.',
                ""
            ).lowercase()

            val supportedExtensions = setOf(
                "mp3", "wav", "ogg",
                "m4a", "flac", "acc"
            )

            if (extension !in supportedExtensions) {
                return@withContext null
            }

            val destination = createUniqueFile(fileName)

            try {
                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destination).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                destination
            } catch (e: Exception) {
                destination.delete()
                throw e
            }
        }
    }

    private fun createUniqueFile(fileName: String): File {
        val name = fileName.substringBeforeLast('.')
        val extension = fileName.substringAfterLast('.')

        var destination = File(musicDirectory, fileName)

        var counter = 1

        while(destination.exists()) {
            destination = File(
                musicDirectory,
                "$name ($counter).$extension"
            )

            counter++
        }

        return destination
    }

    suspend fun deleteAudioFile(uri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            val path = uri.path ?: return@withContext false
            val file = File(path).canonicalFile

            val musicDirectory = File(
                context.filesDir,
                "music"
            ).canonicalFile

            if (file.parentFile != musicDirectory || !file.isFile) {
                return@withContext false
            }

            file.delete()
        }
}