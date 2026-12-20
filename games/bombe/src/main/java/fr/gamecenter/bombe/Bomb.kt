package fr.gamecenter.bombe

import kotlin.random.Random

class Player(val name: String, var lives: Int) {
    val alive: Boolean get() = lives > 0
}

/**
 * La Bombe : le téléphone passe de main en main ; celui qui le tient doit dire un mot contenant la
 * syllabe affichée avant de le passer. Quand la mèche (cachée) arrive au bout, il perd une vie.
 */
class Bomb(
    names: List<String>,
    lives: Int,
    val hard: Boolean,
    /** Durée de la mèche, en secondes : tirée au hasard entre ces deux bornes à chaque manche. */
    val fuse: IntRange = 20..60,
    private val random: Random = Random.Default,
) {
    val players = names.map { Player(it, lives) }
    var current = random.nextInt(players.size); private set
    var round = 1; private set
    var syllable = ""; private set
    /** Mots trouvés pendant la manche en cours. */
    var passes = 0; private set
    private val recent = ArrayDeque<String>()

    init {
        require(players.size >= 2)
        syllable = draw()
    }

    val winner: Player? get() = players.singleOrNull { it.alive }

    /** Durée de la mèche de la manche qui commence, en millisecondes. */
    fun light(): Long = random.nextLong(fuse.first * 1000L, fuse.last * 1000L + 1)

    /** Le mot est accepté : nouvelle syllabe, et le téléphone passe au voisin. */
    fun pass() {
        passes++
        current = nextAlive(current)
        syllable = draw()
    }

    /** Une autre syllabe pour le même joueur (aucun mot ne vient). */
    fun skip() {
        syllable = draw()
    }

    /** Boum : celui qui tient le téléphone perd une vie ; le suivant commence la manche d'après. */
    fun explode(): Player {
        val loser = players[current]
        loser.lives--
        if (winner == null) {
            current = nextAlive(current)
            round++
            passes = 0
            syllable = draw()
        }
        return loser
    }

    private fun nextAlive(from: Int): Int {
        for (k in 1..players.size) {
            val i = (from + k) % players.size
            if (players[i].alive) return i
        }
        return from
    }

    private fun draw(): String {
        val pool = if (hard) Syllables.HARD else Syllables.EASY
        val choice = pool.filter { it !in recent }.random(random)
        recent.addLast(choice)
        if (recent.size > pool.size / 2) recent.removeFirst()
        return choice
    }
}
