package fr.gamecenter.bombe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BombTest {
    @Test fun `le telephone passe au voisin et la syllabe change`() {
        val bomb = Bomb(listOf("A", "B", "C"), lives = 2, hard = false, random = Random(1))
        val first = bomb.current
        val before = bomb.syllable
        bomb.pass()
        assertEquals((first + 1) % 3, bomb.current)
        assertNotEquals(before, bomb.syllable)
    }

    @Test fun `on saute les joueurs elimines et le dernier gagne`() {
        val bomb = Bomb(listOf("A", "B", "C"), lives = 1, hard = true, random = Random(2))
        val loser = bomb.explode()
        assertTrue(!loser.alive)
        assertNull(bomb.winner)
        assertEquals(2, bomb.round)
        // le suivant dans le cercle commence, jamais l'éliminé
        assertTrue(bomb.players[bomb.current].alive)
        bomb.explode()
        assertEquals(1, bomb.players.count { it.alive })
        assertEquals(bomb.players.single { it.alive }, bomb.winner)
    }

    @Test fun `la meche reste dans les bornes`() {
        val bomb = Bomb(listOf("A", "B"), 1, false, fuse = 10..20, random = Random(3))
        repeat(50) { assertTrue(bomb.light() in 10_000..20_000) }
    }

    @Test fun `pas deux fois la meme syllabe de suite`() {
        val bomb = Bomb(listOf("A", "B"), 1, false, random = Random(4))
        repeat(100) {
            val before = bomb.syllable
            bomb.skip()
            assertNotEquals(before, bomb.syllable)
        }
    }
}
