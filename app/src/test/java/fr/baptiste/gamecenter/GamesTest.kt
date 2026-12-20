package fr.baptiste.gamecenter

import org.junit.Assert.assertEquals
import org.junit.Test

class GamesTest {
    @Test fun chaqueJeuEstUnique() {
        assertEquals(GAMES.size, GAMES.map { it.activity }.toSet().size)
        assertEquals(GAMES.size, GAMES.map { it.id }.toSet().size)
    }

    @Test
    fun leThemeFixeResteSinonIlChange() {
        assertEquals(2, nextLook(previous = 1, choice = 2))
        assertEquals(3, nextLook(previous = 3, choice = 3))
        repeat(50) { seed ->
            val drawn = nextLook(previous = 2, choice = 0, random = kotlin.random.Random(seed))
            assert(drawn == 1 || drawn == 3)
        }
    }

    @Test
    fun lesAffichesMultiplesTournent() {
        val files = listOf("undercover_2.jpg", "timesup.jpg", "undercover_1.jpg", "undercover_3.jpg")
        assertEquals(
            listOf("undercover_1.jpg", "undercover_2.jpg", "undercover_3.jpg", "undercover_1.jpg"),
            (0..3).map { pickImage(files, "undercover", it) },
        )
        assertEquals("timesup.jpg", pickImage(files, "timesup", 7))
        assertEquals(null, pickImage(files, "lecomplice", 0))
    }
}
