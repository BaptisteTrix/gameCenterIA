package fr.baptiste.gamecenter

import org.junit.Assert.assertEquals
import org.junit.Test

class GamesTest {
    @Test fun unTelephoneAUneColonne() = assertEquals(1, columnsFor(411))

    @Test fun uneTabletteAAuMoinsDeuxColonnes() {
        assertEquals(2, columnsFor(600))
        assertEquals(2, columnsFor(800))
        assertEquals(3, columnsFor(1280))
    }

    @Test fun chaqueJeuEstUnique() {
        assertEquals(5, GAMES.map { it.packageName }.toSet().size)
        assertEquals(5, GAMES.map { it.id }.toSet().size)
    }
}
