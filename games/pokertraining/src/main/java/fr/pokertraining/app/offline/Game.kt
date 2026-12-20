package fr.pokertraining.app.offline

import kotlin.random.Random

enum class Level(private val french: String, private val english: String) {
    EASY("Bot facile", "Easy bot"), MEDIUM("Bot moyen", "Medium bot"), HARD("Bot fort", "Hard bot");

    val label: String get() = tr(french, english)
}

enum class Street(private val french: String, private val english: String) {
    PREFLOP("Avant le flop", "Pre-flop"), FLOP("Flop", "Flop"), TURN("Turn", "Turn"), RIVER("River", "River"),
    /** Vrai paquet : on attend qu'on désigne les gagnants. */
    SHOWDOWN("Abattage", "Showdown"),
    DONE("Fin de la main", "Hand over");

    val label: String get() = tr(french, english)
}

sealed interface Action {
    data object Fold : Action
    data object Check : Action
    data object Call : Action
    /** Mise totale du tour après la relance. */
    data class Raise(val to: Int) : Action
}

class Seat(val name: String, var stack: Int, val bot: Level?) {
    val hole = mutableListOf<Card>()
    var bet = 0
    var total = 0
    var folded = true
    var allIn = false
    internal var acted = false
    internal var seenBet = 0
    var last = ""
}

data class Config(
    val startStack: Int = 1000,
    val smallBlind: Int = 5,
    val tournament: Boolean = false,
    val realCards: Boolean = false,
    val handsPerLevel: Int = 8,
)

data class Pot(val amount: Int, val eligible: List<Int>)

/** Des jetons qui quittent un siège pour le pot, ou l'inverse. */
data class ChipMove(val seat: Int, val amount: Int, val toPot: Boolean)

/** Une table de Texas Hold'em sans limite. */
class Game(val config: Config, val seats: List<Seat>, private val random: Random = Random.Default) {
    var handNumber = 0; private set
    var button = -1; private set
    var smallBlindSeat = -1; private set
    var bigBlindSeat = -1; private set
    var smallBlind = config.smallBlind; private set
    val bigBlind: Int get() = smallBlind * 2
    var street = Street.DONE; private set
    var actor = -1; private set
    var currentBet = 0; private set
    private var minRaise = 0
    private var deck = mutableListOf<Card>()
    val board = mutableListOf<Card>()
    /** Résumé de la main terminée. */
    val results = mutableListOf<String>()
    var showCards = false; private set
    /** Les mouvements de jetons pas encore montrés à l'écran. */
    val moves = mutableListOf<ChipMove>()

    val pot: Int get() = seats.sumOf { it.total }
    val canDeal: Boolean get() = street == Street.DONE && seats.count { it.stack > 0 } >= 2
    val winner: Seat? get() = if (config.tournament && street == Street.DONE && handNumber > 0)
        seats.singleOrNull { it.stack > 0 } else null

    /** Reprise d'une partie sauvegardée entre deux mains. */
    fun resume(hands: Int, dealer: Int) {
        check(street == Street.DONE && handNumber == 0)
        handNumber = hands
        button = dealer
    }

    fun startHand() {
        check(canDeal) { "Il faut au moins deux joueurs avec des jetons." }
        handNumber++
        if (config.tournament) {
            val level = (handNumber - 1) / config.handsPerLevel
            val factors = intArrayOf(1, 2, 3, 4, 6, 8, 10, 15, 20, 30, 40, 60, 80, 100)
            smallBlind = config.smallBlind * factors[minOf(level, factors.lastIndex)]
        }
        board.clear(); results.clear(); showCards = false
        deck = shuffledDeck(random)
        for (s in seats) {
            s.hole.clear(); s.bet = 0; s.total = 0; s.allIn = false; s.acted = false; s.seenBet = 0; s.last = ""
            s.folded = s.stack == 0
        }
        button = nextSeated(button)
        val headsUp = seats.count { !it.folded } == 2
        smallBlindSeat = if (headsUp) button else nextSeated(button)
        bigBlindSeat = nextSeated(smallBlindSeat)
        if (!config.realCards) seats.filter { !it.folded }.forEach { it.hole += deck.removeAt(0); it.hole += deck.removeAt(0) }
        street = Street.PREFLOP
        put(smallBlindSeat, smallBlind); put(bigBlindSeat, bigBlind)
        currentBet = bigBlind
        minRaise = bigBlind
        moveFrom(bigBlindSeat)
    }

    private fun nextSeated(from: Int): Int {
        for (k in 1..seats.size) {
            val i = Math.floorMod(from + k, seats.size)
            if (seats[i].stack > 0 || seats[i].total > 0) return i
        }
        return from
    }

    private fun put(i: Int, chips: Int) {
        val s = seats[i]
        val paid = minOf(chips, s.stack)
        s.stack -= paid; s.bet += paid; s.total += paid
        if (s.stack == 0) s.allIn = true
        if (paid > 0) moves += ChipMove(i, paid, toPot = true)
    }

    fun toCall(i: Int): Int = maxOf(0, minOf(currentBet - seats[i].bet, seats[i].stack))

    fun maxRaiseTo(i: Int): Int = seats[i].bet + seats[i].stack

    /** Plus petite relance permise (le tapis s'il ne suffit pas pour une relance complète). */
    fun minRaiseTo(i: Int): Int = minOf(currentBet + minRaise, maxRaiseTo(i))

    fun canRaise(i: Int): Boolean {
        val s = seats[i]
        // après un tapis incomplet, qui a déjà parlé ne peut que suivre ou passer
        val reopened = !s.acted || currentBet - s.seenBet >= minRaise
        val opponents = seats.indices.any { it != i && !seats[it].folded && !seats[it].allIn }
        return reopened && opponents && maxRaiseTo(i) > currentBet
    }

    fun act(action: Action) {
        val i = actor
        check(i >= 0) { "Personne n'a la parole." }
        val s = seats[i]
        when (action) {
            Action.Fold -> { s.folded = true; s.last = tr("Se couche", "Folds") }
            Action.Check -> { require(toCall(i) == 0) { "Impossible de checker." }; s.last = tr("Parole", "Check") }
            Action.Call -> { put(i, toCall(i)); s.last = if (s.allIn) tr("Tapis", "All-in") else tr("Suit", "Calls") }
            is Action.Raise -> {
                require(canRaise(i)) { "Relance impossible." }
                val to = action.to.coerceIn(minRaiseTo(i), maxRaiseTo(i))
                val increase = to - currentBet
                val opening = currentBet == 0
                put(i, to - s.bet)
                if (increase >= minRaise) minRaise = increase
                currentBet = to
                s.last = if (s.allIn) tr("Tapis", "All-in") else if (opening) tr("Mise", "Bet") else tr("Relance", "Raise")
            }
        }
        s.acted = true
        s.seenBet = currentBet
        moveFrom(i)
    }

    private fun needsAction(i: Int): Boolean {
        val s = seats[i]
        if (s.folded || s.allIn) return false
        if (s.bet < currentBet) return true
        return !s.acted && seats.count { !it.folded && !it.allIn } > 1
    }

    private fun moveFrom(from: Int) {
        if (seats.count { !it.folded } == 1) { finishUncontested(); return }
        for (k in 1..seats.size) {
            val i = (from + k) % seats.size
            if (needsAction(i)) { actor = i; return }
        }
        nextStreet()
    }

    private fun nextStreet() {
        actor = -1
        val bettingClosed = seats.count { !it.folded && !it.allIn } <= 1
        if (street == Street.RIVER || bettingClosed) { showdown(); return }
        for (s in seats) { s.bet = 0; s.acted = false; s.seenBet = 0; if (!s.folded && !s.allIn) s.last = "" }
        currentBet = 0
        minRaise = bigBlind
        street = Street.entries[street.ordinal + 1]
        dealBoard(if (street == Street.FLOP) 3 else if (street == Street.TURN) 4 else 5)
        moveFrom(button)
    }

    private fun dealBoard(size: Int) {
        if (!config.realCards) while (board.size < size) board += deck.removeAt(0)
    }

    private fun finishUncontested() {
        val w = seats.indexOfFirst { !it.folded }
        val amount = pot
        seats[w].stack += amount
        moves += ChipMove(w, amount, toPot = false)
        results += tr("${seats[w].name} remporte $amount (tout le monde s'est couché)", "${seats[w].name} takes $amount (everyone folded)")
        end()
    }

    private fun showdown() {
        showCards = true
        if (config.realCards) {
            street = Street.SHOWDOWN
            return
        }
        dealBoard(5)
        val scores = seats.map { if (it.folded) -1 else Hands.score(it.hole + board) }
        award(pots().map { p ->
            val best = p.eligible.maxOf { scores[it] }
            p.eligible.filter { scores[it] == best }
        }) { Hands.name(scores[it]) }
    }

    /** Pot principal puis pots annexes. */
    fun pots(): List<Pot> {
        val levels = seats.filter { !it.folded }.map { it.total }.distinct().sorted()
        val pots = mutableListOf<Pot>()
        var previous = 0
        for (level in levels) {
            val amount = seats.sumOf { minOf(it.total, level) - minOf(it.total, previous) }
            val eligible = seats.indices.filter { !seats[it].folded && seats[it].total >= level }
            if (amount > 0) pots += Pot(amount, eligible)
            previous = level
        }
        val dead = pot - pots.sumOf { it.amount }
        if (dead > 0 && pots.isNotEmpty()) pots[pots.lastIndex] = pots.last().copy(amount = pots.last().amount + dead)
        return pots
    }

    /** Vrai paquet : [winners] donne les gagnants de chaque pot de [pots]. */
    fun settle(winners: List<List<Int>>) {
        check(street == Street.SHOWDOWN)
        val pots = pots()
        require(winners.size == pots.size && winners.indices.all { k ->
            winners[k].isNotEmpty() && pots[k].eligible.containsAll(winners[k])
        })
        award(winners) { "" }
    }

    private fun award(winners: List<List<Int>>, handName: (Int) -> String) {
        pots().forEachIndexed { k, p ->
            // les jetons indivisibles vont aux premiers gagnants à gauche du donneur
            val order = winners[k].sortedBy { Math.floorMod(it - button - 1, seats.size) }
            val share = p.amount / order.size
            var odd = p.amount % order.size
            for (i in order) {
                val gain = share + if (odd-- > 0) 1 else 0
                seats[i].stack += gain
                moves += ChipMove(i, gain, toPot = false)
                val how = handName(i).let { if (it.isEmpty()) "" else " ($it)" }
                results += if (p.eligible.size == 1) tr("${seats[i].name} récupère $gain (mise non suivie)", "${seats[i].name} gets $gain back (uncalled bet)")
                else tr("${seats[i].name} gagne $gain$how", "${seats[i].name} wins $gain$how")
            }
        }
        end()
    }

    private fun end() {
        actor = -1
        street = Street.DONE
        for (s in seats) { s.bet = 0; s.total = 0 }
    }

    /** Partie libre : un joueur sans jetons rachète une cave entre deux mains. */
    fun rebuy(i: Int) {
        if (!config.tournament && street == Street.DONE && seats[i].stack == 0) seats[i].stack = config.startStack
    }
}
