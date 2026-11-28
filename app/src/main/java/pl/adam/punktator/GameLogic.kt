package pl.adam.punktator

/*
 * Czysta logika gry: każda funkcja zwraca nowy stan i nie zależy od Androida,
 * więc da się ją testować zwykłymi testami jednostkowymi.
 */

fun GameState.addPlayer(): GameState = copy(
    players = players + Player(id = nextId, name = "Gracz $nextId"),
    nextId = nextId + 1
)

fun GameState.rename(id: Int, name: String): GameState = copy(
    players = players.map { if (it.id == id) it.copy(name = name) else it }
)

fun GameState.removePlayer(id: Int): GameState = copy(
    players = players.filterNot { it.id == id }
)

fun GameState.canStart(): Boolean =
    players.isNotEmpty() && players.all { it.name.isNotBlank() }

fun GameState.startGame(): GameState = copy(
    screen = Screen.GAME,
    history = emptyList(),
    players = players.map { it.copy(name = it.name.trim(), score = 0L) }
)

fun GameState.addPoints(playerId: Int, amount: Long): GameState {
    if (amount == 0L || players.none { it.id == playerId }) return this

    return copy(
        players = players.map {
            if (it.id == playerId) it.copy(score = it.score + amount) else it
        },
        history = history + Change(playerId, amount)
    )
}

fun GameState.undo(): GameState {
    val last = history.lastOrNull() ?: return this

    return copy(
        players = players.map {
            if (it.id == last.playerId) it.copy(score = it.score - last.amount) else it
        },
        history = history.dropLast(1)
    )
}

fun GameState.finishGame(): GameState = copy(screen = Screen.RESULTS)

/** Ta sama lista graczy, wyniki od zera. */
fun GameState.newGame(): GameState = copy(
    screen = Screen.GAME,
    history = emptyList(),
    players = players.map { it.copy(score = 0L) }
)

/** Powrót do edycji graczy (zachowuje ich listę, zeruje wyniki). */
fun GameState.backToSetup(): GameState = copy(
    screen = Screen.SETUP,
    history = emptyList(),
    players = players.map { it.copy(score = 0L) }
)

/** Opis ostatniej operacji do przycisku cofania, np. "Ala +2". */
fun GameState.lastChangeLabel(): String? {
    val change = history.lastOrNull() ?: return null
    val player = players.firstOrNull { it.id == change.playerId } ?: return null
    return "${player.name} ${formatDelta(change.amount)}"
}
