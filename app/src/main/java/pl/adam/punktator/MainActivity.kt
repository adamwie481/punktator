package pl.adam.punktator

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Ciemna aplikacja = jasne ikony na pasku statusu i nawigacji.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            PunktatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundColor
                ) {
                    PunktatorApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun PunktatorApp(viewModel: GameViewModel) {
    val state = viewModel.state

    when (state.screen) {
        Screen.SETUP -> SetupScreen(
            players = state.players,
            canStart = state.canStart(),
            onAdd = viewModel::addPlayer,
            onNameChange = viewModel::rename,
            onRemove = viewModel::removePlayer,
            onStart = viewModel::startGame
        )

        Screen.GAME -> GameScreen(
            players = state.players,
            hasHistory = state.history.isNotEmpty(),
            undoLabel = state.lastChangeLabel(),
            onAddPoints = viewModel::addPoints,
            onUndo = viewModel::undo,
            onFinish = viewModel::finishGame
        )

        Screen.RESULTS -> ResultsScreen(
            players = state.players,
            onNewGame = viewModel::newGame,
            onSetup = viewModel::backToSetup
        )
    }
}
