package se.springer.musicmodifier.playback

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.data.model.PreparedAudioTrack

class AudioPlayerManager(
    context: Context
) {
    private val player = ExoPlayer.Builder(
        context.applicationContext
    ).build()

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState = _playbackState.asStateFlow()

    private var loadedMode: PlaybackMode? = null

    init {
        player.addListener(object: Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updateState()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                updateState()
            }

            override fun onPlaybackParametersChanged(
                playbackParameters: PlaybackParameters
            ) {
                _playbackState.update {
                    it.copy(playbackSpeed = playbackParameters.speed)
                }
            }

            override fun onMediaItemTransition(
                mediaItem: MediaItem?,
                reason: Int
            ) {
                updateState()
            }
        })
    }

    fun selectTrack(track: AudioTrack) {
        player.stop()
        player.clearMediaItems()

        loadedMode = null

        _playbackState.value = PlaybackState(
            currentTrack = track
        )

        player.setMediaItem(MediaItem.fromUri(track.fileUri))
        player.prepare()

        loadedMode = PlaybackMode.NORMAL
    }

    fun setPreparedTrack(track: PreparedAudioTrack) {
        if (_playbackState.value.currentTrack?.id != track.originalTrack.id) {
            return
        }

        _playbackState.update {
            it.copy(
                preparedTrack = track,
                isPreparingReverse = false,
                reverseError = null
            )
        }
    }

    fun playNormal() {
        val track = _playbackState.value.currentTrack ?: return
        switchPlaybackMode(PlaybackMode.NORMAL)
    }

    fun playReverse() {
        val track = _playbackState.value.preparedTrack ?: return
        switchPlaybackMode(PlaybackMode.REVERSED)
    }

    fun pause() {
        player.pause()
    }

    fun seekTo(positionMs: Long) {
        val state = _playbackState.value
        val duration = state.durationMs

        val playerPosition = when (state.playbackMode) {
            PlaybackMode.NORMAL -> positionMs
            PlaybackMode.REVERSED -> duration - positionMs
        }.coerceIn(0L, duration)

        player.seekTo(playerPosition)
        updateState()
    }

    fun setPlaybackSpeed(speed: Float) {
        player.playbackParameters = PlaybackParameters(speed)
    }

    fun refreshPosition() {
        updateState()
    }

    fun release() {
        player.release()
    }

    private fun updateState() {
        val playerDuration = player.duration
        val duration = if (
            playerDuration != C.TIME_UNSET && playerDuration >= 0L
        ) {
            playerDuration
        } else {
            _playbackState.value.durationMs
        }

        val playerPosition = player.currentPosition

        val logicalPosition = when (
            _playbackState.value.playbackMode
        ) {
            PlaybackMode.NORMAL -> playerPosition
            PlaybackMode.REVERSED -> duration - playerPosition
        }.coerceIn(0L, duration)

        _playbackState.update {
            it.copy(
                isPlaying = player.isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                durationMs = duration,
                positionMs = logicalPosition
            )
        }
    }

    fun stop() {
        player.stop()
        player.clearMediaItems()
        _playbackState.value = PlaybackState()
    }

    fun setReversePreparing(isPreparing: Boolean) {
        _playbackState.update {
            it.copy(
                isPreparingReverse = isPreparing,
                reverseError = null
            )
        }
    }

    fun setReversePreparationError(message: String) {
        _playbackState.update {
            it.copy(
                isPreparingReverse = false,
                reverseError = message
            )
        }
    }

    private fun switchPlaybackMode(mode: PlaybackMode) {
        val state = _playbackState.value
        val originalTrack = state.currentTrack ?: return

        val uri = when (mode) {
            PlaybackMode.NORMAL -> originalTrack.fileUri
            PlaybackMode.REVERSED ->
                state.preparedTrack?.reversedFileUri ?: return
        }

        if (loadedMode == mode) {
            player.play()
            return
        }

        val duration = player.duration
            .takeIf { it != C.TIME_UNSET && it > 0L }
            ?: _playbackState.value.durationMs

        val currentPosition = if (loadedMode == null) {
            0L
        } else {
            when (loadedMode) {
                PlaybackMode.NORMAL -> player.currentPosition
                PlaybackMode.REVERSED -> duration - player.currentPosition
                null -> 0L
            }
        }.coerceIn(0L, duration)

        val newPosition = when (mode) {
            PlaybackMode.NORMAL -> currentPosition
            PlaybackMode.REVERSED -> duration - currentPosition
        }

        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.seekTo(newPosition)

        loadedMode = mode

        _playbackState.update {
            it.copy(
                playbackMode = mode,
                positionMs = currentPosition
            )
        }

        player.play()
        updateState()
    }
}