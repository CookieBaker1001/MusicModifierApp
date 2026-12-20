package se.springer.musicmodifier.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.data.model.PreparedAudioTrack
import se.springer.musicmodifier.playback.AudioPlayerManager

class PlayerViewModel(
    private val audioPlayerManager: AudioPlayerManager
) : ViewModel() {
    val playbackState = audioPlayerManager.playbackState

    init {
        viewModelScope.launch {
            while (isActive) {
                audioPlayerManager.refreshPosition()
                delay(500L)
            }
        }
    }

    fun playTrack(track: PreparedAudioTrack) {
        audioPlayerManager.play(track)
    }

    fun playNormal() {
        audioPlayerManager.playNormal()
    }

    fun playReversed() {
        audioPlayerManager.playReverse()
    }

    fun pause() {
        audioPlayerManager.pause()
    }

    fun seekTo(positionMs: Long) {
        audioPlayerManager.seekTo(positionMs)
    }

    fun setPlayBackSpeed(speed: Float) {
        audioPlayerManager.setPlaybackSpeed(speed)
    }

    fun stopIfPlaying(track: AudioTrack) {
        if (playbackState.value.preparedTrack?.originalTrack?.id == track.id) {
            audioPlayerManager.stop()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayerManager.release()
    }
}