package fr.gamecenter.faussaire

import kotlin.random.Random

/**
 * Le Faussaire : tout le monde connaît le mot secret, sauf un. Chacun ajoute un trait au même
 * dessin ; puis on vote pour démasquer celui qui faisait semblant.
 */
class Forgery(
    val names: List<String>,
    categories: Collection<String>,
    val rounds: Int = 2,
    private val random: Random = Random.Default,
    /** Mots déjà joués récemment : on les évite. */
    recent: Set<String> = emptySet(),
) {
    val category: String
    val word: String
    val forger: Int = random.nextInt(names.size)
    /** Ordre de passage : on commence par quelqu'un au hasard, puis on suit le cercle. */
    val order: List<Int>

    init {
        require(names.size >= 3)
        val pool = categories.ifEmpty { Words.CATEGORIES.keys }.flatMap { c -> Words.CATEGORIES.getValue(c).map { c to it } }
        val choice = pool.filter { it.second !in recent }.ifEmpty { pool }.random(random)
        category = choice.first
        word = choice.second
        val first = random.nextInt(names.size)
        // le faussaire ne commence jamais : il aurait trop peu d'indices
        val start = if (first == forger) (first + 1) % names.size else first
        order = names.indices.map { (start + it) % names.size }
    }

    val turns: Int get() = rounds * names.size
    var turn = 0; private set
    val finished: Boolean get() = turn >= turns
    val drawer: Int get() = order[turn % names.size]
    val roundNumber: Int get() = turn / names.size + 1

    fun nextTurn() { if (!finished) turn++ }

    /** Le joueur désigné par le groupe. */
    var accused = -1; private set
    val caught: Boolean get() = accused == forger

    fun accuse(i: Int) { accused = i }

    /** Démasqué, le faussaire tente de deviner le mot : null tant qu'il n'a pas répondu. */
    var guessed: Boolean? = null; private set

    fun guess(found: Boolean) { guessed = found }

    val forgerWins: Boolean get() = !caught || guessed == true

    /** Points de la manche : 2 au faussaire s'il gagne, sinon 1 à chacun des autres. */
    fun points(): Map<Int, Int> =
        if (forgerWins) mapOf(forger to 2) else names.indices.filter { it != forger }.associateWith { 1 }
}
