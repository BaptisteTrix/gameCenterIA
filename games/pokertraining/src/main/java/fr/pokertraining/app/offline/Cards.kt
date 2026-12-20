package fr.pokertraining.app.offline

import kotlin.random.Random

/** rank : 2..14 (as = 14), suit : 0 pique, 1 cœur, 2 carreau, 3 trèfle. */
data class Card(val rank: Int, val suit: Int) {
    val label: String get() = when (rank) { 14 -> "A"; 13 -> tr("R", "K"); 12 -> tr("D", "Q"); 11 -> tr("V", "J"); else -> rank.toString() }
    val symbol: String get() = listOf("\u2660", "\u2665", "\u2666", "\u2663")[suit] + "\uFE0E"
    val red: Boolean get() = suit == 1 || suit == 2
}

fun fullDeck(): List<Card> = (0..3).flatMap { s -> (2..14).map { Card(it, s) } }

fun shuffledDeck(random: Random): MutableList<Card> = fullDeck().shuffled(random).toMutableList()

object Hands {
    private val NAMES = listOf(
        "Carte haute", "Paire", "Double paire", "Brelan", "Suite",
        "Couleur", "Full", "Carré", "Quinte flush",
    )

    private val ENGLISH = listOf(
        "High card", "Pair", "Two pair", "Three of a kind", "Straight",
        "Flush", "Full house", "Four of a kind", "Straight flush",
    )

    fun name(score: Int): String = (if (Lang.english) ENGLISH else NAMES)[score shr 20]

    /** Valeur de la meilleure main de 5 cartes parmi 5 à 7 cartes : plus grand = meilleur. */
    fun score(cards: List<Card>): Int {
        val count = IntArray(15)
        val suits = IntArray(4)
        for (c in cards) { count[c.rank]++; suits[c.suit]++ }
        val flushSuit = suits.indexOfFirst { it >= 5 }
        var suited = 0
        if (flushSuit >= 0) {
            for (c in cards) if (c.suit == flushSuit) suited = suited or (1 shl c.rank)
            val high = straightHigh(suited)
            if (high > 0) return pack(8, high)
        }
        var quad = 0; var trip = 0; var trip2 = 0; var pair = 0; var pair2 = 0; var all = 0
        for (r in 14 downTo 2) {
            if (count[r] > 0) all = all or (1 shl r)
            when (count[r]) {
                4 -> quad = r
                3 -> if (trip == 0) trip = r else if (trip2 == 0) trip2 = r
                2 -> if (pair == 0) pair = r else if (pair2 == 0) pair2 = r
            }
        }
        if (quad > 0) return pack(7, quad, *top(all and (1 shl quad).inv(), 1))
        if (trip > 0 && (trip2 > 0 || pair > 0)) return pack(6, trip, maxOf(trip2, pair))
        if (flushSuit >= 0) return pack(5, *top(suited, 5))
        val straight = straightHigh(all)
        if (straight > 0) return pack(4, straight)
        if (trip > 0) return pack(3, trip, *top(all and (1 shl trip).inv(), 2))
        if (pair2 > 0) return pack(2, pair, pair2, *top(all and (1 shl pair).inv() and (1 shl pair2).inv(), 1))
        if (pair > 0) return pack(1, pair, *top(all and (1 shl pair).inv(), 3))
        return pack(0, *top(all, 5))
    }

    private fun straightHigh(ranks: Int): Int {
        // l'as compte aussi comme 1 pour la suite A-2-3-4-5
        val mask = if (ranks and (1 shl 14) != 0) ranks or (1 shl 1) else ranks
        for (high in 14 downTo 5) {
            val run = 31 shl (high - 4)
            if (mask and run == run) return high
        }
        return 0
    }

    private fun top(mask: Int, n: Int): IntArray {
        val out = IntArray(n)
        var i = 0
        var r = 14
        while (i < n && r >= 2) { if (mask and (1 shl r) != 0) out[i++] = r; r-- }
        return out
    }

    private fun pack(category: Int, vararg ranks: Int): Int {
        var v = category
        for (i in 0 until 5) v = (v shl 4) or (ranks.getOrElse(i) { 0 })
        return v
    }
}
