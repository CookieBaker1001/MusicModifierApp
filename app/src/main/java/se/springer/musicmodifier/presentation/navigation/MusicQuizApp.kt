package se.springer.musicmodifier.presentation.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import se.springer.musicmodifier.presentation.library.LibraryScreen
import se.springer.musicmodifier.presentation.library.LibraryViewModel
import se.springer.musicmodifier.presentation.player.PlayerScreen
import se.springer.musicmodifier.presentation.player.PlayerViewModel

private object Routes {
    const val LIBRARY = "library"
    const val PLAYER = "player"
}

@Composable
fun MusicQuizApp (
    libraryViewModel: LibraryViewModel,
    playerViewModel: PlayerViewModel
) {
    val navController = rememberNavController()

    val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(libraryState.preparedTrack) {
        Log.d("Logging", "Starting reversing process")
        val preparedTrack = libraryState.preparedTrack
            ?: return@LaunchedEffect

        Log.d("Logging", "Reversing process (1)")

        playerViewModel.playTrack(preparedTrack)

        Log.d("Logging", "Reversing process (2)")

        libraryViewModel.clearPreparedTrack()

        Log.d("Logging", "Finished reversing process")

        navController.navigate(Routes.PLAYER) {
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LIBRARY
    ) {
        composable(Routes.LIBRARY) {
            LibraryScreen(
                viewModel = libraryViewModel,
                onTrackSelected = { track ->
//                    playerViewModel.playTrack(track)
//
//                    navController.navigate(Routes.PLAYER) {
//                        launchSingleTop = true
//                    }
                    libraryViewModel.prepareTrack(track)
                },
                onPlayerMove = {
                    navController.navigate(Routes.PLAYER) {
                        launchSingleTop = true
                    }
                },
                onDeleteTrack = { track ->
                    playerViewModel.stopIfPlaying(track)
                    libraryViewModel.deleteTrack(track)
                }
            )
        }

        composable(Routes.PLAYER) {
            PlayerScreen(
                viewModel = playerViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}