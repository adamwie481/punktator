package pl.adam.punktator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    private fun twoPlayers(): GameState =
        GameState()
            .addPlayer().rename(1, "Ala")
            .addPlayer().rename(2, "Olek")

    private fun running(): GameState = twoPlayers().startGame()

    @Test
    fun addPlayer_createsUniqueIdsAndDefaultNames() {
        val state = GameState().addPlayer().addPlayer()

        assertEquals(listOf(1, 2), state.players.map { it.id })
        assertEquals(listOf("Gracz 1", "Gracz 2"), state.players.map { it.name })
        assertEquals(3, state.nextId)
    }

    @Test
    fun removePlayer_doesNotReuseIds() {
        val state = GameState().addPlayer().addPlayer().removePlayer(2).addPlayer()

        assertEquals(listOf(1, 3), state.players.map { it.id })
    }

    @Test
    fun canStart_requiresPlayersWithNames() {
        assertFalse(GameState().canStart())
        assertFalse(GameState().addPlayer().rename(1, "  ").canStart())
        assertTrue(twoPlayers().canStart())
    }

    @Test
    fun startGame_trimsNamesAndResetsScores() {
        val state = GameState()
            .addPlayer().rename(1, "  Ala  ")
            .startGame()

        assertEquals(Screen.GAME, state.screen)
        assertEquals("Ala", state.players.single().name)
        assertEquals(0L, state.players.single().score)
    }

    @Test
    fun addPoints_updatesScoreAndHistory() {
        val state = running().addPoints(1, 200).addPoints(1, 50).addPoints(2, -100)

        assertEquals(250L, state.players[0].score)
        assertEquals(-100L, state.players[1].score)
        assertEquals(3, state.history.size)
    }

    @Test
    fun addPoints_ignoresZeroAndUnknownPlayer() {
        val state = running()

        assertSame(state, state.addPoints(1, 0))
        assertSame(state, state.addPoints(99, 100))
    }

    @Test
    fun undo_revertsLastChangeOnly() {
        val state = running().addPoints(1, 200).addPoints(2, 100).undo()

        assertEquals(200L, state.players[0].score)
        assertEquals(0L, state.players[1].score)
        assertEquals(1, state.history.size)
    }

    @Test
    fun undo_onEmptyHistoryChangesNothing() {
        val state = running()

        assertSame(state, state.undo())
    }

    @Test
    fun undo_isExactForFractionalValues() {
        // Przy Double 0,1 + 0,1 + 0,1 - 0,1 * 3 potrafiło nie dać dokładnie 0.
        val state = running()
            .addPoints(1, 10).addPoints(1, 10).addPoints(1, 10)
            .undo().undo().undo()

        assertEquals(0L, state.players[0].score)
    }

    @Test
    fun lastChangeLabel_describesLastOperation() {
        val state = running()

        assertNull(state.lastChangeLabel())
        assertEquals("Ala +2", state.addPoints(1, 200).lastChangeLabel())
        assertEquals("Olek -0,5", state.addPoints(2, -50).lastChangeLabel())
    }

    @Test
    fun finishGame_movesToResults() {
        assertEquals(Screen.RESULTS, running().finishGame().screen)
    }

    @Test
    fun newGame_keepsPlayersAndResetsScores() {
        val state = running().addPoints(1, 500).finishGame().newGame()

        assertEquals(Screen.GAME, state.screen)
        assertEquals(listOf("Ala", "Olek"), state.players.map { it.name })
        assertTrue(state.players.all { it.score == 0L })
        assertTrue(state.history.isEmpty())
    }

    @Test
    fun backToSetup_keepsPlayersAndResetsScores() {
        val state = running().addPoints(1, 500).finishGame().backToSetup()

        assertEquals(Screen.SETUP, state.screen)
        assertEquals(2, state.players.size)
        assertTrue(state.players.all { it.score == 0L })
        assertTrue(state.history.isEmpty())
    }
}
