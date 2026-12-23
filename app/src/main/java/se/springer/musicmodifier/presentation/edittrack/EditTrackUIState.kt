package se.springer.musicmodifier.presentation.edittrack

data class EditTrackUIState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,

    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val lyrics: String = "",

    val error: String? = null,
    val saveCompleted: Boolean = false
)