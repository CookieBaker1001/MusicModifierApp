package se.springer.musicmodifier.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import se.springer.musicmodifier.presentation.edittrack.EditTrackScreen
import se.springer.musicmodifier.presentation.edittrack.EditTrackViewModel
import se.springer.musicmodifier.presentation.library.LibraryScreen
import se.springer.musicmodifier.presentation.library.LibraryViewModel
import se.springer.musicmodifier.presentation.player.PlayerScreen
import se.springer.musicmodifier.presentation.player.PlayerViewModel

private object Routes {
    const val LIBRARY = "library"
    const val PLAYER = "player"
    const val EDIT_TRACK = "edittrack?trackId={trackId}"
}

@Composable
fun MusicQuizApp (
    libraryViewModel: LibraryViewModel,
    playerViewModel: PlayerViewModel,
    editTrackViewModel: EditTrackViewModel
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
                    playerViewModel.selectTrack(track)
                    navController.navigate(Routes.PLAYER)
                },
                onPlayerMove = {
                    navController.navigate(Routes.PLAYER) {
                        launchSingleTop = true
                    }
                },
                onEditTrack = { track ->
                    navController.navigate(
                        "edittrack?trackId=${Uri.encode(track.id)}"
                    )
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

        composable(
            route = Routes.EDIT_TRACK,
            arguments = listOf(
                navArgument("trackId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val trackId = backStackEntry.arguments
                ?.getString("trackId")
                .orEmpty()

            EditTrackScreen(
                viewModel = editTrackViewModel,
                trackId = trackId,
                onBack = {
                    navController.popBackStack()
                },
                onSaveCompleted = {
                    libraryViewModel.loadTracks()
                    navController.popBackStack()
                }
            )
        }
    }
}