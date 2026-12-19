package se.springer.musicmodifier.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.domain.repository.AudioRepository

class AudioFileRepository(
    private val scanner: AudioFileScanner
) : AudioRepository {

    override suspend fun getAudioTracks(): List<AudioTrack> {
        return withContext(Dispatchers.IO) {
            scanner.scan()
        }
    }
}