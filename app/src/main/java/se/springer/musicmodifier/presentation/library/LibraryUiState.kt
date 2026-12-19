package se.springer.musicmodifier.presentation.library

import se.springer.musicmodifier.data.model.AudioTrack

data class LibraryUiState (
    val tracks: List<AudioTrack> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)