package se.springer.musicmodifier.domain.repository

import se.springer.musicmodifier.data.model.AudioTrack

interface AudioRepository {
    suspend fun getAudioTracks(): List<AudioTrack>
}