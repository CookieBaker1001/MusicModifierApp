package se.springer.musicmodifier

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import se.springer.musicmodifier.presentation.library.LibraryScreen
import se.springer.musicmodifier.presentation.library.LibraryViewModel
import se.springer.musicmodifier.presentation.library.LibraryViewModelFactory
import se.springer.musicmodifier.presentation.navigation.MusicQuizApp
import se.springer.musicmodifier.presentation.player.PlayerViewModel
import se.springer.musicmodifier.presentation.player.PlayerViewModelFactory
import se.springer.musicmodifier.ui.theme.MusicModifierTheme

class MainActivity : ComponentActivity() {

    private val libraryViewModel: LibraryViewModel by viewModels {
        LibraryViewModelFactory(applicationContext)
    }

    private val playerViewModel: PlayerViewModel by viewModels {
        PlayerViewModelFactory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MusicModifierTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }

                MusicQuizApp(
                    libraryViewModel = libraryViewModel,
                    playerViewModel = playerViewModel
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MusicModifierTheme {
        Greeting("Android")
    }
}