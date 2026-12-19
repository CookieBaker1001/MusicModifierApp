package se.springer.musicmodifier.presentation.player

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import se.springer.musicmodifier.playback.AudioPlayerManager

class PlayerViewModelFactory (
    context: Context
) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(PlayerViewModel::class.java)) {
            val playerManager = AudioPlayerManager(appContext)

            return PlayerViewModel(playerManager) as T
        }

        throw IllegalArgumentException(
            "Unknown Viewmodel class ${modelClass.name}"
        )
    }
}