package fr.baptiste.gamecenter

import org.junit.Assert.assertEquals
import org.junit.Test

class GamesTest {
    @Test fun chaqueJeuEstUnique() {
        assertEquals(5, GAMES.map { it.activity }.toSet().size)
        assertEquals(5, GAMES.map { it.id }.toSet().size)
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
