package pl.adam.punktator

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

/**
 * Trzyma stan gry (przeżywa obrót ekranu) i zapisuje go po każdej zmianie.
 * Cała logika siedzi w funkcjach rozszerzających GameState (GameLogic.kt).
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = GameStorage(application)

    var state by mutableStateOf(storage.load())
        private set

    private fun update(transform: (GameState) -> GameState) {
        val newState = transform(state)
        if (newState != state) {
            state = newState
            storage.save(newState)
        }
    }

    fun addPlayer() = update { it.addPlayer() }
    fun rename(id: Int, name: String) = update { it.rename(id, name) }
    fun removePlayer(id: Int) = update { it.removePlayer(id) }
    fun startGame() = update { if (it.canStart()) it.startGame() else it }
    fun addPoints(playerId: Int, amount: Long) = update { it.addPoints(playerId, amount) }
    fun undo() = update { it.undo() }
    fun finishGame() = update { it.finishGame() }
    fun newGame() = update { it.newGame() }
    fun backToSetup() = update { it.backToSetup() }
}
