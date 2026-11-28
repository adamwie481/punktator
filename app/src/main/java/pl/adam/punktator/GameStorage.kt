package pl.adam.punktator

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Zapis i odczyt stanu gry w SharedPreferences (JSON), żeby gra przetrwała zamknięcie aplikacji. */
class GameStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(state: GameState) {
        val json = JSONObject()
            .put("screen", state.screen.name)
            .put("nextId", state.nextId)
            .put(
                "players",
                JSONArray().also { array ->
                    state.players.forEach { player ->
                        array.put(
                            JSONObject()
                                .put("id", player.id)
                                .put("name", player.name)
                                .put("score", player.score)
                        )
                    }
                }
            )
            .put(
                "history",
                JSONArray().also { array ->
                    state.history.forEach { change ->
                        array.put(
                            JSONObject()
                                .put("playerId", change.playerId)
                                .put("amount", change.amount)
                        )
                    }
                }
            )

        prefs.edit().putString(KEY_STATE, json.toString()).apply()
    }

    fun load(): GameState {
        val raw = prefs.getString(KEY_STATE, null) ?: return GameState()

        return try {
            val json = JSONObject(raw)
            val players = json.getJSONArray("players")
            val history = json.getJSONArray("history")

            GameState(
                screen = Screen.valueOf(json.getString("screen")),
                nextId = json.getInt("nextId"),
                players = List(players.length()) { index ->
                    val item = players.getJSONObject(index)
                    Player(
                        id = item.getInt("id"),
                        name = item.getString("name"),
                        score = item.getLong("score")
                    )
                },
                history = List(history.length()) { index ->
                    val item = history.getJSONObject(index)
                    Change(
                        playerId = item.getInt("playerId"),
                        amount = item.getLong("amount")
                    )
                }
            )
        } catch (e: Exception) {
            // Uszkodzony zapis nie może blokować uruchomienia aplikacji.
            GameState()
        }
    }

    private companion object {
        const val PREFS_NAME = "punktator"
        const val KEY_STATE = "game_state"
    }
}
