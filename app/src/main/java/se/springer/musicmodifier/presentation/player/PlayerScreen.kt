package se.springer.musicmodifier.presentation.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import se.springer.musicmodifier.R
import se.springer.musicmodifier.playback.PlaybackMode
import se.springer.musicmodifier.presentation.components.SpeedButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.playbackState.collectAsStateWithLifecycle()

    var sliderPosition by remember {
        mutableFloatStateOf(0f)
    }

    var isSeeking by remember {
        mutableStateOf(false)
    }

    var showLyrics by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(state.positionMs, isSeeking) {
        if (!isSeeking) {
            sliderPosition = state.positionMs.toFloat()
        }
    }

    Scaffold { paddingValues ->

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Music Player",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.padding(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        onBack()
                    }
                ) {
                    Text("Back")
                }
            }

            Column(
                modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Now Playing")

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = state.preparedTrack?.originalTrack?.title ?: "No track selected"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = state.preparedTrack?.originalTrack?.artist ?: "Unknown artist"
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (state.isBuffering) {
                    Text("Loading...")
                } else {
                    Text(
                        text = if (!state.isPlaying) "Paused" else when (state.playbackMode) {
                            PlaybackMode.NORMAL -> "Playing"
                            PlaybackMode.REVERSED -> "Reversing"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Slider(
                    value = sliderPosition.coerceIn(
                        0f,
                        state.durationMs.coerceAtLeast(1L).toFloat()
                    ),
                    onValueChange = {
                        isSeeking = true
                        sliderPosition = it
                    },
                    onValueChangeFinished = {
                        viewModel.seekTo(sliderPosition.toLong())
                        isSeeking = false
                    },
                    valueRange = 0f..state.durationMs.coerceAtLeast(1L).toFloat(),
                    enabled = (state.currentTrack != null || state.preparedTrack != null) &&
                            state.durationMs > 0L,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatTime(state.positionMs))
                    Text(formatTime(state.durationMs))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            viewModel.playReversed()
                        },
                        enabled = state.preparedTrack != null && (state.playbackMode == PlaybackMode.NORMAL || !state.isPlaying)
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(48.dp)
                                .rotate(180f),
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play reversed button"
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.pause()
                        },
                        enabled = state.isPlaying
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(24.dp),
                            painter = painterResource(R.drawable.pauseicon),
                            contentDescription = "Pause button"
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.playNormal()
                        },
                        enabled = state.currentTrack != null && (state.playbackMode == PlaybackMode.REVERSED || !state.isPlaying)
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(48.dp),
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text("Playback speed: ${state.playbackSpeed}")

                Spacer(modifier = Modifier.height(8.dp))

                Column (
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.Start
                    ) {
                        items(
                            items = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f)
                        ) { speed ->
                            SpeedButton(
                                speed,
                                speedChange = {
                                    viewModel.setPlayBackSpeed(speed)
                                }
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.Start
                    ) {
                        items(
                            items = listOf(1.5f, 1.75f, 2f, 3f, 4f)
                        ) { speed ->
                            SpeedButton(
                                speed,
                                speedChange = {
                                    viewModel.setPlayBackSpeed(speed)
                                }
                            )
                        }
                    }
                }

                if (!state.currentTrack?.lyrics.isNullOrBlank()) {


                    Button(
                        onClick = { showLyrics = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lyrics")
                    }
                }

                Row (
                    modifier = Modifier
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.isPreparingReverse) {
                        CircularProgressIndicator()
                        Text("Preparing reversed version...")
                    }
                    Spacer(modifier = Modifier.padding(8.dp))
                    state.reverseError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (showLyrics) {
                val sheetState = rememberModalBottomSheetState(
                    skipPartiallyExpanded = false
                )

                ModalBottomSheet(
                    onDismissRequest = {
                        showLyrics = false
                    },
                    sheetState = sheetState,
                    dragHandle = {
                        BottomSheetDefaults.DragHandle()
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                    ) {
                        Text(
                            text = state.currentTrack?.title ?: "Lyrics",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = state.currentTrack?.lyrics
                                ?: "No lyrics available.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

private fun formatTime(timeMs: Long) : String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return "%d:%02d".format(minutes, seconds)
}