package se.springer.musicmodifier.presentation.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import se.springer.musicmodifier.data.model.AudioTrack
import se.springer.musicmodifier.domain.repository.AudioRepository

class LibraryViewModel (
    private val repository: AudioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        loadTracks()
    }

    fun loadTracks() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val tracks = repository.getAudioTracks()

                _uiState.update {
                    it.copy(
                        tracks = tracks,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load music library."
                    )
                }
            }
        }
    }

    fun importAudioFile(uri: Uri) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isImporting = true,
                    error = null,
                    importError = null,
                    message = null
                )
            }

            try {
                val importedTrack = repository.importAudioFile(uri)

                if (importedTrack == null) {
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            importError = "Unsupported file or unable to import file"
                        )
                    }
                    return@launch
                }

                val tracks = repository.getAudioTracks()

                _uiState.update {
                    it.copy(
                        tracks = tracks,
                        isImporting = false,
                        importError = null,
                        message = "Imported ${importedTrack.title}"
                    )
                }
            } catch(e: Exception) {
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        error = e.message ?: "Failed to import audio file"
                    )
                }
            }
        }
    }

    fun deleteTrack(track: AudioTrack) {
        viewModelScope.launch {
            try {
                val deleted = repository.deleteAudioTrack(track)

                if (deleted) {
                    loadTracks()
                } else {
                    _uiState.update {
                        it.copy(
                            error = "Could not delete the audio file."
                        )
                    }
                }
            } catch(e: Exception) {
                _uiState.update {
                    it.copy(error = "Failed to delete track: ${e.message}")
                }
            }
        }
    }

    fun prepareTrack(track: AudioTrack) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isPreparingTrack = true,
                    preparingTrackTitle = track.title,
                    preparedTrack = null,
                    preparationError = null
                )
            }

            try {
                val preparedTrack = repository.prepareTrack(track)

                _uiState.update {
                    it.copy(
                        isPreparingTrack = false,
                        preparingTrackTitle = null,
                        preparedTrack = preparedTrack
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isPreparingTrack = false,
                        preparingTrackTitle = null,
                        preparationError = "Could not prepare track: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearPreparedTrack() {
        _uiState.update {
            it.copy(preparedTrack = null)
        }
    }
}