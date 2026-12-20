package se.springer.musicmodifier.data.local

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.data.model.PreparedAudioTrack
import se.springer.musicmodifier.data.processing.AudioReverser
import se.springer.musicmodifier.domain.repository.AudioRepository

class AudioFileRepository(
    private val scanner: AudioFileScanner,
    private val storageManager: AudioStorageManager,
    private val audioReverser: AudioReverser
) : AudioRepository {

    override suspend fun getAudioTracks(): List<AudioTrack> {
        return withContext(Dispatchers.IO) {
            scanner.scan()
        }
    }

    override suspend fun importAudioFile(uri: Uri): AudioTrack? {
        val importedFile = storageManager.importAudioFile(uri)
            ?: return null

        return AudioTrack(
            id = importedFile.absolutePath,
            title = importedFile.nameWithoutExtension,
            fileUri = Uri.fromFile(importedFile),
        )
    }

    override suspend fun deleteAudioTrack(
        track: AudioTrack
    ): Boolean {
        return storageManager.deleteAudioFile(track.fileUri)
    }

    override suspend fun prepareTrack(
        track: AudioTrack
    ): PreparedAudioTrack {
        val reversedFile = audioReverser.createReversedVersion(track.fileUri)

        return PreparedAudioTrack(
            originalTrack = track,
            reversedFileUri = Uri.fromFile(reversedFile)
        )
    }
}