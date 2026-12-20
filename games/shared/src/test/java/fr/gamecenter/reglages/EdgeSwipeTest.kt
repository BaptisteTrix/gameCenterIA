package fr.gamecenter.reglages

import fr.gamecenter.reglages.EdgeSwipe.Verdict
import org.junit.Assert.assertEquals
import org.junit.Test

class EdgeSwipeTest {
    // écran de 1000 × 2000 pixels, 1 dp = 1 pixel
    private val swipe = EdgeSwipe(1f)

    @Test fun `un glissement depuis le bord droit ouvre le panneau`() {
        assertEquals(Verdict.WAIT, swipe.down(990f, 1000f, 1000, 2000))
        assertEquals(Verdict.WAIT, swipe.move(975f, 1003f))
        assertEquals(Verdict.OPEN, swipe.move(940f, 1010f))
    }

    @Test fun `un toucher ailleurs va directement au jeu`() {
        assertEquals(Verdict.PASS, swipe.down(500f, 1000f, 1000, 2000))
        assertEquals(Verdict.PASS, swipe.move(400f, 1000f))
        // bord droit mais tout en haut : hors de la bande
        assertEquals(Verdict.PASS, swipe.down(990f, 100f, 1000, 2000))
    }

    @Test fun `un simple appui contre le bord est rendu au jeu`() {
        assertEquals(Verdict.WAIT, swipe.down(990f, 1000f, 1000, 2000))
        assertEquals(Verdict.GIVE_BACK, swipe.up())
        assertEquals(Verdict.WAIT, swipe.down(990f, 1000f, 1000, 2000))
        assertEquals(Verdict.GIVE_BACK, swipe.move(988f, 1050f))
        assertEquals(Verdict.PASS, swipe.move(988f, 1100f))
    }
}
