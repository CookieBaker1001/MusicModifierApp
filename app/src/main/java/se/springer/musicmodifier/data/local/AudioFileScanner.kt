package se.springer.musicmodifier.data.local

import android.content.Context
import android.net.Uri
import android.os.Environment
import se.springer.musicmodifier.data.model.AudioTrack
import java.io.File

class AudioFileScanner(
    private val context: Context
) {
    private val supportedExtensions = setOf(
        "mp3",
        "wav",
        "ogg",
        "m4a",
        "flac",
        "acc"
    );

    fun scan(): List<AudioTrack> {
//        val musicDirectory = context.getExternalFilesDir(
//            Environment.DIRECTORY_MUSIC
//        ) ?: return emptyList()

        val musicDirectory = File(context.filesDir, "music");

        if (!musicDirectory.exists()) {
            musicDirectory.mkdirs()
        }

        return musicDirectory
            .listFiles()
            ?.filter { file ->
                file.isFile &&
                file.extension.lowercase() in supportedExtensions
            }
            ?.map {
                file ->
                AudioTrack(
                    id = file.absolutePath,
                    title = file.nameWithoutExtension,
                    fileUrl = Uri.fromFile(file)
                )
            }
            ?: emptyList();
    }
}