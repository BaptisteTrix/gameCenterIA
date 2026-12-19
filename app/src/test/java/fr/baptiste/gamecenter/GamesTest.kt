package fr.baptiste.gamecenter

import org.junit.Assert.assertEquals
import org.junit.Test

class GamesTest {
    @Test fun chaqueJeuEstUnique() {
        assertEquals(5, GAMES.map { it.packageName }.toSet().size)
        assertEquals(5, GAMES.map { it.id }.toSet().size)
    }
}
