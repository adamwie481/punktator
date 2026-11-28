package pl.adam.punktator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PointsTest {

    @Test
    fun parsePoints_acceptsCommaAndDot() {
        assertEquals(350L, parsePoints("3,5"))
        assertEquals(350L, parsePoints("3.5"))
        assertEquals(25L, parsePoints("0.25"))
    }

    @Test
    fun parsePoints_acceptsSignsAndWhitespace() {
        assertEquals(-200L, parsePoints("-2"))
        assertEquals(100L, parsePoints("+1"))
        assertEquals(-50L, parsePoints("-0,5"))
        assertEquals(200L, parsePoints("  2 "))
    }

    @Test
    fun parsePoints_rejectsInvalidInput() {
        assertNull(parsePoints(""))
        assertNull(parsePoints("   "))
        assertNull(parsePoints("abc"))
        assertNull(parsePoints("NaN"))
        assertNull(parsePoints("Infinity"))
        assertNull(parsePoints("1e5"))
        assertNull(parsePoints("1,234"))   // więcej niż 2 miejsca po przecinku
        assertNull(parsePoints(".5"))
        assertNull(parsePoints("2."))
        assertNull(parsePoints("12345678")) // zbyt duża liczba
    }

    @Test
    fun formatScore_wholeAndFractional() {
        assertEquals("0", formatScore(0))
        assertEquals("1", formatScore(100))
        assertEquals("2", formatScore(200))
        assertEquals("1,5", formatScore(150))
        assertEquals("1,2", formatScore(120))
        assertEquals("0,25", formatScore(25))
        assertEquals("0,05", formatScore(5))
        assertEquals("0,1", formatScore(10))
    }

    @Test
    fun formatScore_negative() {
        assertEquals("-0,5", formatScore(-50))
        assertEquals("-1,5", formatScore(-150))
        assertEquals("-2", formatScore(-200))
    }

    @Test
    fun formatScore_doesNotRoundCustomValues() {
        // Wcześniej 3,3 pokazywało się jako 3,5.
        assertEquals("3,3", formatScore(330))
    }

    @Test
    fun formatDelta_addsPlusOnlyForPositive() {
        assertEquals("+0,5", formatDelta(50))
        assertEquals("+2", formatDelta(200))
        assertEquals("-1", formatDelta(-100))
    }

    @Test
    fun placeOf_tiesShareThePlace() {
        val players = listOf(
            Player(1, "A", 300),
            Player(2, "B", 300),
            Player(3, "C", 100)
        )

        assertEquals(1, placeOf(players[0], players))
        assertEquals(1, placeOf(players[1], players))
        assertEquals(3, placeOf(players[2], players))
    }
}
