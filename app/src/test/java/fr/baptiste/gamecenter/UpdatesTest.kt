package fr.baptiste.gamecenter

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdatesTest {
    @Test fun litLeNumeroPublie() = assertEquals(7L, parseVersion("version 7\n"))

    @Test(expected = IllegalArgumentException::class)
    fun refuseUnFichierIllisible() {
        parseVersion("<html>erreur</html>")
    }
}
