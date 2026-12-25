package se.springer.musicmodifier.data.local

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.data.model.PreparedAudioTrack
import se.springer.musicmodifier.data.model.TrackMetadata
import se.springer.musicmodifier.data.processing.AudioReverser
import se.springer.musicmodifier.domain.repository.AudioRepository

class AudioFileRepository(
    private val scanner: AudioFileScanner,
    private val storageManager: AudioStorageManager,
    private val audioReverser: AudioReverser,
    private val metadataManager: TrackMetadataManager
) : AudioRepository {

    override suspend fun getAudioTracks(): List<AudioTrack> {
        return withContext(Dispatchers.IO) {
            val metadata = metadataManager.getAllMetadata()
                .associateBy { it.id }

            scanner.scan().map { track ->
                val savedMetadata = metadata[track.id]

                if (savedMetadata != null) {
                    track.copy(
                        title = savedMetadata.title,
                        artist = savedMetadata.artist,
                        album = savedMetadata.album,
                        lyrics = savedMetadata.lyrics,
                        importedAt = savedMetadata.importedAt.takeIf {
                            it > 0L
                        } ?: track.importedAt
                    )
                } else {
                    track
                }
            }
        }
    }

    override suspend fun importAudioFile(uri: Uri): AudioTrack? {
        return withContext(Dispatchers.IO) {
            val importedFile = storageManager.importAudioFile(uri)
                ?: return@withContext null

            val track = AudioTrack(
                id = importedFile.absolutePath,
                title = importedFile.nameWithoutExtension,
                fileUri = Uri.fromFile(importedFile),
                importedAt = importedFile.lastModified()
            )

            try {
                metadataManager.saveMetadata(
                    TrackMetadata(
                        id = importedFile.absolutePath,
                        title = importedFile.nameWithoutExtension,
                        importedAt = track.importedAt
                    )
                )

                track
            } catch (e: Exception) {
                storageManager.deleteAudioFile(track.fileUri)
                null
            }
        }
    }

    override suspend fun deleteAudioTrack(
        track: AudioTrack
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val result = storageManager.deleteAudioFile(track.fileUri)
            if (result) metadataManager.deleteMetadata(track.id)
            result
        }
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

    override suspend fun updateAudioTrack(track: AudioTrack): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                metadataManager.saveMetadata(
                    TrackMetadata(
                        id = track.id,
                        title = track.title,
                        artist = track.artist,
                        album = track.album,
                        lyrics = track.lyrics,
                        importedAt = track.importedAt
                    )
                )

                true
            } catch (e: Exception) {
                false
            }
        }
    }
}