package fr.pokertraining.app.offline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameTest {
    private fun cards(text: String) = text.split(" ").map {
        Card("23456789TJQKA".indexOf(it[0]) + 2, "shdc".indexOf(it[1]))
    }

    private fun score(text: String) = Hands.score(cards(text))

    private fun table(vararg stacks: Int, real: Boolean = false, tournament: Boolean = false) = Game(
        Config(realCards = real, tournament = tournament),
        stacks.mapIndexed { i, s -> Seat("J$i", s, null) },
        Random(1),
    )

    @Test fun `les mains sont classees`() {
        val ordered = listOf(
            "As Kd 9h 7c 4s 3d 2h", "As Ad 9h 7c 4s 3d 2h", "As Ad 9h 9c 4s 3d 2h", "As Ad Ah 7c 4s 3d 2h",
            "As 2d 3h 4c 5s 9d Jh", "As Ks 9s 7s 4s 3d 2h", "As Ad Ah 7c 7s 3d 2h", "As Ad Ah Ac 7s 3d 2h",
            "9s 8s 7s 6s 5s 3d 2h",
        ).map(::score)
        assertEquals(ordered, ordered.sorted())
        assertEquals(9, ordered.map(Hands::name).distinct().size)
        assertEquals("Quinte flush", Hands.name(score("As 2s 3s 4s 5s Kd Kh")))
        assertTrue(score("6s 5d 4h 3c 2s") > score("5d 4h 3c 2s Ad"))
        assertTrue(score("As Ad Kh 7c 4s") > score("Ac Ah Qh 7d 4d"))
        assertTrue(score("As Ad Ah Kc Ks Kd 2h") > score("Ks Kd Kh Ac As"))
    }

    @Test fun `blinds et ordre de parole en tete a tete`() {
        val g = table(1000, 1000)
        g.startHand()
        assertEquals(g.button, g.smallBlindSeat)
        assertEquals(g.button, g.actor)
        g.act(Action.Call)
        assertEquals("la grosse blind garde son option", g.bigBlindSeat, g.actor)
        g.act(Action.Check)
        assertEquals(Street.FLOP, g.street)
        assertEquals(3, g.board.size)
        assertEquals(g.bigBlindSeat, g.actor)
    }

    @Test fun `tout le monde se couche`() {
        val g = table(1000, 1000, 1000)
        g.startHand()
        g.act(Action.Fold); g.act(Action.Fold)
        assertEquals(Street.DONE, g.street)
        assertEquals(listOf(995, 1005), listOf(g.seats[g.smallBlindSeat].stack, g.seats[g.bigBlindSeat].stack))
    }

    @Test fun `pots annexes avec des tapis differents`() {
        val g = table(100, 300, 1000, real = true)
        g.startHand()
        while (g.actor >= 0) {
            val i = g.actor
            if (g.canRaise(i)) g.act(Action.Raise(g.maxRaiseTo(i))) else g.act(Action.Call)
        }
        assertEquals(Street.SHOWDOWN, g.street)
        assertEquals(listOf(300, 400), g.pots().take(2).map { it.amount })
        g.settle(g.pots().map { listOf(it.eligible.first()) })
        assertEquals(1400, g.seats.sumOf { it.stack })
        assertEquals(300, g.seats[0].stack)
    }

    @Test fun `un tapis incomplet ne rouvre pas les relances`() {
        val g = table(1000, 1000, 130)
        g.startHand() // bouton 0, blinds 1 et 2
        g.act(Action.Raise(100))
        g.act(Action.Call)
        g.act(Action.Raise(130))
        assertFalse(g.canRaise(g.actor))
        assertEquals(30, g.toCall(g.actor))
    }

    @Test fun `un pot partage reste entier`() {
        val g = table(1000, 1000, 1000, real = true)
        g.startHand()
        g.act(Action.Call); g.act(Action.Fold); g.act(Action.Check)
        while (g.actor >= 0) g.act(Action.Check)
        g.settle(listOf(g.pots().single().eligible))
        assertEquals(3000, g.seats.sumOf { it.stack })
    }

    @Test fun `les blinds montent en tournoi`() {
        val g = table(100000, 100000, tournament = true)
        repeat(9) { g.startHand(); g.act(Action.Fold) }
        assertEquals(10, g.smallBlind)
    }

    @Test fun `des bots jouent des centaines de mains sans creer ni perdre de jetons`() {
        val random = Random(7)
        for (table in 0 until 12) {
            val n = 2 + table % 6
            val seats = List(n) { Seat("B$it", 500, Level.entries[it % 3]) }
            val g = Game(Config(startStack = 500, tournament = true, handsPerLevel = 3), seats, random)
            var hands = 0
            while (g.canDeal && hands < 40) {
                g.startHand(); hands++
                var turns = 0
                while (g.actor >= 0) {
                    g.act(Bot.decide(g.spot(g.actor), seats[g.actor].bot!!, random))
                    assertTrue(++turns < 200)
                }
                assertEquals(Street.DONE, g.street)
                assertEquals(500 * n, seats.sumOf { it.stack })
                // ce qui est parti vers le pot en ressort en entier : les animations ne mentent pas
                assertEquals(g.moves.filter { it.toPot }.sumOf { it.amount }, g.moves.filter { !it.toPot }.sumOf { it.amount })
                g.moves.clear()
            }
        }
    }

    @Test fun `deux as valent bien plus que sept deux`() {
        val aces = Bot.equity(cards("As Ad"), emptyList(), 1, Random(3), 2000)
        val junk = Bot.equity(cards("7s 2d"), emptyList(), 1, Random(3), 2000)
        assertTrue(aces > 0.8 && junk < 0.42)
    }

    @Test fun `une partie reprise continue apres le dernier donneur`() {
        val g = table(800, 1200, 1000, tournament = true)
        g.resume(hands = 8, dealer = 1)
        g.startHand()
        assertEquals(9, g.handNumber)
        assertEquals(2, g.button)
        // neuvième main d'un tournoi : les blinds ont monté
        assertEquals(Config().smallBlind * 2, g.smallBlind)
    }

    @Test fun `chaque joueur a son propre portrait, toujours le meme`() {
        val names = listOf("Max", "Nina", "Hugo", "Léa", "Max2", "Zoé", "Tom", "Inès", "Paul")
        val faces = portraits(names, 12)
        assertEquals(names.size, faces.toSet().size)
        assertEquals(faces, portraits(names, 12))
        assertEquals(faces[0], portraits(listOf("max"), 12)[0])
    }
}
