package pl.adam.punktator

import java.math.BigDecimal
import kotlin.math.abs

/** Liczba jednostek przechowywanych na 1 punkt (setne części). */
const val POINT_SCALE = 100L

private val NUMBER_REGEX = Regex("[+-]?\\d{1,7}([.]\\d{1,2})?")

/**
 * Zamienia tekst wpisany przez użytkownika (np. "3,5", "-2", "0.25")
 * na punkty w setnych częściach. Zwraca null dla niepoprawnych danych:
 * pustego tekstu, NaN, Infinity, zapisu naukowego, więcej niż 2 miejsc
 * po przecinku albo zbyt dużych liczb.
 */
fun parsePoints(input: String): Long? {
    val text = input.trim().replace(',', '.')
    if (!NUMBER_REGEX.matches(text)) return null
    return BigDecimal(text).movePointRight(2).toLong()
}

/** Formatuje wynik: 150 -> "1,5", 200 -> "2", -50 -> "-0,5", 25 -> "0,25". */
fun formatScore(value: Long): String {
    val sign = if (value < 0) "-" else ""
    val absValue = abs(value)
    val whole = absValue / POINT_SCALE
    val fraction = absValue % POINT_SCALE

    if (fraction == 0L) return "$sign$whole"

    val fractionText = fraction.toString().padStart(2, '0').trimEnd('0')
    return "$sign$whole,$fractionText"
}

/** Jak [formatScore], ale z jawnym plusem dla wartości dodatnich: "+1,5". */
fun formatDelta(value: Long): String =
    if (value > 0) "+${formatScore(value)}" else formatScore(value)

/** Miejsce w rankingu; remisy dzielą miejsce (1, 1, 1, 4...). */
fun placeOf(player: Player, players: List<Player>): Int =
    players.count { it.score > player.score } + 1
