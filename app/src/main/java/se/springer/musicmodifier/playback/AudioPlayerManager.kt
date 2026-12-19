package se.springer.musicmodifier.playback

import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import se.springer.musicmodifier.data.model.AudioTrack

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

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                updateState()
            }
        })
    }

    fun play(track: AudioTrack) {
        _playbackState.update {
            it.copy(
                currentTrack = track,
                positionMs = 0L
            )
        }

        player.setMediaItem(
            MediaItem.fromUri(track.fileUri)
        )

        player.prepare()
        player.play()

        updateState()
    }

    fun pause() {

        player.pause()
    }

    fun resume() {
        player.play()
    }

    fun seekTo(position: Long) {
        player.seekTo(position)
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
        val duration = player.duration
            .takeIf { it != C.TIME_UNSET && it >= 0L }
            ?: 0L

        _playbackState.update {
            it.copy(
                isPlaying = player.isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                durationMs = duration,
                positionMs = player.currentPosition
            )
        }
    }

    fun stop() {
        player.stop()
        player.clearMediaItems()
        _playbackState.value = PlaybackState()
    }
}