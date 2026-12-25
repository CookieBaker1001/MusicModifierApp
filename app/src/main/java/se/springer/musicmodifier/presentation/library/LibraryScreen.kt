package se.springer.musicmodifier.presentation.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.presentation.components.AudioTrackItem
import se.springer.musicmodifier.presentation.components.TrackSortOption

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onTrackSelected: (AudioTrack) -> Unit,
    onPlayerMove: () -> Unit,
    onDeleteTrack: (AudioTrack) -> Unit,
    onEditTrack: (AudioTrack) -> Unit
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    val tracks = uiState.value.tracks

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            viewModel.importAudioFile(it)
        }
    }

    var sortOption by remember {
        mutableStateOf(TrackSortOption.TITLE)
    }

    val sortedTracks = remember(tracks, sortOption) {
        when (sortOption) {
            TrackSortOption.ID ->
                tracks.sortedBy { it.id }
            TrackSortOption.TITLE ->
                tracks.sortedBy { it.title }
            TrackSortOption.NEWEST_FIRST ->
                tracks.sortedByDescending { it.importedAt }
            TrackSortOption.OLDEST_FIRST ->
                tracks.sortedBy { it.importedAt }

        }
    }

    var trackPendingDeletion by remember {
        mutableStateOf<AudioTrack?>(null)
    }

    Scaffold { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Music Library",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.padding(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackSortDropdown(
                    selectedOption = sortOption,
                    onOptionSelected = { sortOption = it }
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = {
                        onPlayerMove()
                    }
                ) {
                    Text("Player")
                }

                TextButton(
                    onClick = {
                        audioPicker.launch(arrayOf("audio/*"))
                    },
                    enabled = !uiState.value.isImporting
                ) {
                    Text("Import")
                }

                TextButton(
                    onClick = { viewModel.loadTracks() }
                ) {
                    Text("Refresh")
                }
            }

            if (uiState.value.isImporting) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text("Importing audio file...")
                }
            }

            uiState.value.importError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            uiState.value.message?.let { message ->

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    uiState.value.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.value.error != null -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.value.error ?: "Unknown error",
                                color = MaterialTheme.colorScheme.error
                            )

                            Button(
                                onClick = { viewModel.loadTracks() }
                            ) {
                                Text("Try again")
                            }
                        }
                    }

                    tracks.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "No music files found.\nAdd some songs to your music folder!",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                items = sortedTracks,
                                key = { sortedTrack -> sortedTrack.id }
                            ) { track ->
                                AudioTrackItem(
                                    track = track,
                                    onPlay = {
                                        onTrackSelected(track)
                                    },
                                    onDelete = {
                                        trackPendingDeletion = track
                                    },
                                    onEdit = {
                                        onEditTrack(track)
                                    },
                                    isEnabled = !uiState.value.isPreparingTrack
                                )
                            }
                        }

                        trackPendingDeletion?.let { track ->
                            AlertDialog(
                                onDismissRequest = {
                                    trackPendingDeletion = null
                                },
                                title = {
                                    Text("Delete song?")
                                },
                                text = {
                                    Text("Are you sure you want to delete \"${track.title}\"?")
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            onDeleteTrack(track)
                                            trackPendingDeletion = null
                                        }
                                    ) {
                                        Text(
                                            "Delete",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },

                                dismissButton = {
                                    TextButton(
                                        onClick = {
                                            trackPendingDeletion = null
                                        }
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.value.preparationError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (uiState.value.isPreparingTrack) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Preparing ${uiState.value.preparingTrackTitle}..."
                        )
                    }
                }
            }
        }
    }
}