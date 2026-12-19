package se.springer.musicmodifier.domain.repository

import android.net.Uri
import se.springer.musicmodifier.data.model.AudioTrack

interface AudioRepository {
    suspend fun getAudioTracks(): List<AudioTrack>
    suspend fun importAudioFile(uri: Uri): AudioTrack?
    suspend fun deleteAudioTrack(track: AudioTrack): Boolean
}