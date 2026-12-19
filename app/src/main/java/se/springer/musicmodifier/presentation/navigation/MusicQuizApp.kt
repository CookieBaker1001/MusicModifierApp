package se.springer.musicmodifier.presentation.navigation

import androidx.compose.runtime.Composable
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

    NavHost(
        navController = navController,
        startDestination = Routes.LIBRARY
    ) {
        composable(Routes.LIBRARY) {
            LibraryScreen(
                viewModel = libraryViewModel,
                onTrackSelected = { track ->
                    playerViewModel.playTrack(track)

                    navController.navigate(Routes.PLAYER) {
                        launchSingleTop = true
                    }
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