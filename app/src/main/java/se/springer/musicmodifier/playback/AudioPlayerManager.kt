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

//            override fun onPositionDiscontinuity(
//                oldPosition: Player.PositionInfo,
//                newPosition: Player.PositionInfo,
//                reason: Int
//            ) {
//                updateState()
//            }

            override fun onMediaItemTransition(
                mediaItem: MediaItem?,
                reason: Int
            ) {
                updateState()
            }
        })
    }

    fun play(track: PreparedAudioTrack) {
        _playbackState.update {
            it.copy(
                preparedTrack = track,
                playbackMode = PlaybackMode.NORMAL,
                positionMs = 0L
            )
        }

        player.setMediaItem(
            MediaItem.fromUri(track.originalTrack.fileUri)
        )

        player.prepare()
        player.play()
        updateState()
    }

    fun playNormal() {
        switchPlaybackMode(PlaybackMode.NORMAL)
    }

    fun playReverse() {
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
//        val duration = player.duration
//            .takeIf { it != C.TIME_UNSET && it >= 0L }
//            ?: 0L

//        _playbackState.update {
//            it.copy(
//                isPlaying = player.isPlaying,
//                isBuffering = player.playbackState == Player.STATE_BUFFERING,
//                durationMs = duration,
//                positionMs = player.currentPosition
//            )
//        }
    }

    fun stop() {
        player.stop()
        player.clearMediaItems()
        _playbackState.value = PlaybackState()
    }

    private fun switchPlaybackMode(mode: PlaybackMode) {
        val track = _playbackState.value.preparedTrack ?: return

        if (_playbackState.value.playbackMode == mode) {
            player.play()
            return
        }

        val duration = player.duration
            .takeIf { it != C.TIME_UNSET && it > 0L }
            ?: _playbackState.value.durationMs

        val currentOriginalPosition = when (
            _playbackState.value.playbackMode
        ) {
            PlaybackMode.NORMAL -> player.currentPosition
            PlaybackMode.REVERSED -> duration - player.currentPosition
        }

        val newPosition = when (mode) {
            PlaybackMode.NORMAL -> currentOriginalPosition
            PlaybackMode.REVERSED -> duration - currentOriginalPosition
        }

        val uri = when (
            mode
        ) {
            PlaybackMode.NORMAL -> track.originalTrack.fileUri
            PlaybackMode.REVERSED -> track.reversedFileUri
        }

        _playbackState.update {
            it.copy(
                playbackMode = mode,
                positionMs = currentOriginalPosition
            )
        }

        player.setMediaItem(MediaItem.fromUri(uri))
        player.seekTo(newPosition)
        player.prepare()
        player.play()
        updateState()
    }
}