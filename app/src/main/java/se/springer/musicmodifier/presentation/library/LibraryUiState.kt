package se.springer.musicmodifier.presentation.library

import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.data.model.PreparedAudioTrack

data class LibraryUiState (
    val tracks: List<AudioTrack> = emptyList(),
    val isLoading: Boolean = false,
    val isImporting: Boolean = false,
    val error: String? = null,
    val importError: String? = null,
    val message: String? = null,

    val isPreparingTrack: Boolean = false,
    val preparingTrackTitle: String? = null,
    val preparedTrack: PreparedAudioTrack? = null,
    val preparationError: String? = null
)