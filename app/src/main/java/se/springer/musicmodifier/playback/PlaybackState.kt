package se.springer.musicmodifier.playback

import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.data.model.PreparedAudioTrack

data class PlaybackState(
    val preparedTrack: PreparedAudioTrack? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val playbackMode: PlaybackMode = PlaybackMode.NORMAL,

    val currentTrack: AudioTrack? = null,
    val isPreparingReverse: Boolean = false,
    val reverseError: String? = null
)