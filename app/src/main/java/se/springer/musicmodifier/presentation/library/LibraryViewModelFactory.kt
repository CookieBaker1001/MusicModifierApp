package se.springer.musicmodifier.presentation.library

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import se.springer.musicmodifier.data.local.AudioFileRepository
import se.springer.musicmodifier.data.local.AudioFileScanner
import se.springer.musicmodifier.data.local.AudioStorageManager
import se.springer.musicmodifier.data.local.TrackMetadataManager
import se.springer.musicmodifier.data.processing.AudioReverser
import se.springer.musicmodifier.domain.repository.AudioRepository

class LibraryViewModelFactory (
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext;

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(LibraryViewModel::class.java)) {
            val scanner = AudioFileScanner(appContext)
            val storageManager = AudioStorageManager(appContext)
            val audioReverser = AudioReverser(appContext)
            val metadataManager = TrackMetadataManager(appContext)
            val repository = AudioFileRepository(
                scanner = scanner,
                storageManager = storageManager,
                audioReverser = audioReverser,
                metadataManager = metadataManager
            )

            return LibraryViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}