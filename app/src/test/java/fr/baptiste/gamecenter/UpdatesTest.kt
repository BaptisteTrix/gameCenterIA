package fr.baptiste.gamecenter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatesTest {
    private val versions = parseVersions("version 7\nabc  PokerTraining.apk\n")
    private fun game(id: String) = GAMES.first { it.id == id }

    @Test fun litLeFichierPublie() {
        assertEquals(7L, versions.launcher)
        assertEquals("abc", versions.hashes["PokerTraining.apk"])
    }

    @Test fun signaleSeulementUnJeuDifferent() {
        assertTrue(isOutdated(game("pokertraining"), "def", versions))
        assertFalse(isOutdated(game("pokertraining"), "abc", versions))
        assertFalse(isOutdated(game("nuitdeloups"), "def", versions))
    }

    @Test(expected = IllegalArgumentException::class)
    fun refuseUnFichierIllisible() {
        parseVersions("<html>erreur</html>")
    }
}
