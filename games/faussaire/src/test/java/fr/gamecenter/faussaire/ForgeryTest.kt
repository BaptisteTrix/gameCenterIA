package fr.gamecenter.faussaire

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ForgeryTest {
    private val names = listOf("Alex", "Sam", "Léa", "Noah")

    @Test fun `chacun dessine une fois par tour et le faussaire ne commence pas`() {
        repeat(30) { seed ->
            val f = Forgery(names, listOf("Animaux"), rounds = 2, random = Random(seed))
            assertNotEquals(f.forger, f.order.first())
            assertEquals(names.indices.toSet(), f.order.toSet())
            assertTrue(f.word in Words.CATEGORIES.getValue("Animaux"))
            val drawers = mutableListOf<Int>()
            while (!f.finished) { drawers += f.drawer; f.nextTurn() }
            assertEquals(f.order + f.order, drawers)
        }
    }

    @Test fun `le faussaire gagne s'il echappe au vote ou s'il devine le mot`() {
        val f = Forgery(names, emptyList(), random = Random(1))
        f.accuse((f.forger + 1) % names.size)
        assertFalse(f.caught)
        assertTrue(f.forgerWins)
        assertEquals(mapOf(f.forger to 2), f.points())

        val g = Forgery(names, emptyList(), random = Random(2))
        g.accuse(g.forger)
        g.guess(false)
        assertFalse(g.forgerWins)
        assertEquals(3, g.points().size)
        g.guess(true)
        assertTrue(g.forgerWins)
    }

    @Test fun `les mots recents sont evites`() {
        val animals = Words.CATEGORIES.getValue("Animaux")
        val f = Forgery(names, listOf("Animaux"), random = Random(5), recent = animals.drop(1).toSet())
        assertEquals(animals.first(), f.word)
    }
}
