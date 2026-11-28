package pl.adam.punktator

enum class Screen { SETUP, GAME, RESULTS }

/**
 * Punkty są przechowywane jako liczba całkowita w setnych częściach
 * (150 = 1,5 pkt), dzięki czemu nie ma błędów zaokrągleń Double
 * i cofanie zawsze wraca dokładnie do poprzedniego wyniku.
 */
data class Player(
    val id: Int,
    val name: String,
    val score: Long = 0L
)

data class Change(
    val playerId: Int,
    val amount: Long
)

data class GameState(
    val screen: Screen = Screen.SETUP,
    val players: List<Player> = emptyList(),
    val history: List<Change> = emptyList(),
    val nextId: Int = 1
)
