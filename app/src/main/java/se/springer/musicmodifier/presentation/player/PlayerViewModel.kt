package se.springer.musicmodifier.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.domain.repository.AudioRepository
import se.springer.musicmodifier.playback.AudioPlayerManager
import kotlin.coroutines.cancellation.CancellationException

class PlayerViewModel(
    private val audioPlayerManager: AudioPlayerManager,
    private val audioRepository: AudioRepository
) : ViewModel() {
    val playbackState = audioPlayerManager.playbackState

    private var reversePreparationJob: Job? = null

    init {
        viewModelScope.launch {
            while (isActive) {
                audioPlayerManager.refreshPosition()
                delay(500L)
            }
        }
    }

    fun selectTrack(track: AudioTrack) {

        val currentTrack = audioPlayerManager.playbackState.value.currentTrack
        if (currentTrack != null && currentTrack.id == track.id)
            return

        reversePreparationJob?.cancel()

        audioPlayerManager.selectTrack(track)
        audioPlayerManager.setPlaybackSpeed(1f)

        reversePreparationJob = viewModelScope.launch {
            audioPlayerManager.setReversePreparing(true)

            try {
                val preparedTrack = audioRepository.prepareTrack(track)
                audioPlayerManager.setPreparedTrack(preparedTrack)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                audioPlayerManager.setReversePreparationError(
                    e.message ?: "Could not prepare reversed audio."
                )
            }
        }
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