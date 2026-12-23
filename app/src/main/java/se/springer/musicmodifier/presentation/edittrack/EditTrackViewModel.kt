package se.springer.musicmodifier.presentation.edittrack

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.domain.repository.AudioRepository

class EditTrackViewModel(
    private val audioRepository: AudioRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditTrackUIState())
    val uiState: StateFlow<EditTrackUIState> = _uiState.asStateFlow()

    private var currentTrack: AudioTrack? = null

    fun loadTrack(trackId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val track = audioRepository.getAudioTracks()
                    .find { it.id == trackId }

                if (track == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Could not find the selected track."
                        )
                    }
                    return@launch
                }

                currentTrack = track

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        title = track.title,
                        artist = track.artist.orEmpty(),
                        album = track.album.orEmpty(),
                        lyrics = track.lyrics.orEmpty()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load track: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateTitle(value: String) {
        _uiState.update { it.copy(title = value) }
    }

    fun updateArtist(value: String) {
        _uiState.update { it.copy(artist = value) }
    }

    fun updateAlbum(value: String) {
        _uiState.update { it.copy(album = value) }
    }

    fun updateLyrics(value: String) {
        _uiState.update { it.copy(lyrics = value) }
    }

    fun saveTrack() {
        val track = currentTrack ?: return
        val state = _uiState.value

        if (state.title.isBlank()) {
            _uiState.update {
                it.copy(error = "The title cannot be empty.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, error = null)
            }

            try {
                val updatedTrack = track.copy(
                    title = state.title.trim(),
                    artist = state.artist.trim().takeIf { it.isNotEmpty() },
                    album = state.album.trim().takeIf { it.isNotEmpty() },
                    lyrics = state.lyrics.trim().takeIf { it.isNotEmpty() }
                )

                val success = audioRepository.updateAudioTrack(updatedTrack)

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveCompleted = success,
                        error = if (success) null else "Failed to save track."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = "Failed to save track: ${e.message}"
                    )
                }
            }
        }
    }

    fun onSaveHandled() {
        _uiState.update {
            it.copy(saveCompleted = false)
        }
    }
}