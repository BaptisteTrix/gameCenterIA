package fr.baptiste.gamecenter

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdatesTest {
    @Test fun litLeNumeroPublie() = assertEquals(7L, parseVersion("version 7\n"))

    @Test(expected = IllegalArgumentException::class)
    fun refuseUnFichierIllisible() {
        parseVersion("<html>erreur</html>")
    }

    @Test fun montreLesNouveautesDepuisLaDerniereVersionVue() {
        val changes = parseChangelog("300||Sons au poker\n200||Notes de reprise (CLAUDE.md)\n100||Plein écran\nbrouillon\n")
        assertEquals(listOf(Change(300, "Sons au poker"), Change(100, "Plein écran")), changes)
        assertEquals(listOf(Change(300, "Sons au poker")), newChanges(changes, head = 300, seen = 100))
        assertEquals(emptyList<Change>(), newChanges(changes, head = 300, seen = 300))
    }

    @Test fun regroupeLesNotesParVersion() {
        val changes = parseChangelog("500|9|Réglages | son\n400|9|Notes\n300|8|Sons\n200|7|Vibrations\n100|6|Plein écran")
        assertEquals(Change(500, "Réglages | son", 9), changes.first())
        val notes = patchNotes(changes)
        assertEquals(listOf(9, 8, 7), notes.map { it.version })
        assertEquals(listOf("Réglages | son", "Notes"), notes.first().changes)
    }
}
