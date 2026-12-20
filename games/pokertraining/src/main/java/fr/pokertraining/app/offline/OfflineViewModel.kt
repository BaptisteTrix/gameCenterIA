package fr.pokertraining.app.offline

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

data class Entry(val name: String, val level: Level?)

class OfflineViewModel(app: Application) : AndroidViewModel(app) {
    private val save = Save(app)
    private val stats = Stats(app)
    /** Statistiques des joueurs, relues à chaque fin de main. */
    var records by mutableStateOf(stats.all()); private set
    /** Partie laissée en cours, qu'on peut reprendre depuis l'écran de préparation. */
    var saved by mutableStateOf(save.summary()); private set

    // préparation
    val entries = mutableStateListOf(
        Entry("", null), Entry("Max", Level.EASY), Entry("Nina", Level.MEDIUM), Entry("Hugo", Level.HARD),
    )
    var realCards by mutableStateOf(false)
    var tournament by mutableStateOf(false)
    var stack by mutableIntStateOf(1000)
    var smallBlind by mutableIntStateOf(10)
    var adviceAllowed by mutableStateOf(true)

    // partie
    var game by mutableStateOf<Game?>(null); private set
    /** Change à chaque évènement : la table est un objet mutable, c'est ce qui redessine l'écran. */
    var version by mutableIntStateOf(0); private set
    /** Joueur dont les cartes sont visibles quand on se passe le téléphone (-1 : personne). */
    var revealed by mutableIntStateOf(-1); private set
    var dealt by mutableStateOf(""); private set
    var advice by mutableStateOf<Advice?>(null); private set
    /** Mise choisie pour la relance (0 : le minimum). */
    var raise by mutableIntStateOf(0)
    var computing by mutableStateOf(false); private set
    /** Jetons et cartes en train de voler. */
    val flights = mutableStateListOf<Flight>()
    /** Les cartes du milieu à partir de ce rang viennent d'arriver. */
    var newBoardFrom = 0; private set
    private var flightId = 0L
    private var bots: Job? = null
    private val random = Random.Default
    /** Jetons de chacun avant la main : qui a gagné, pour la fanfare (et les statistiques). */
    private var before = emptyList<Int>()
    private var celebrated = 0

    val humans: Int get() = game?.seats?.count { it.bot == null } ?: 0

    /** Vrai paquet : moment où il faut distribuer avant de parler. */
    val dealKey: String get() = game?.let { "${it.handNumber}-${it.street}" } ?: ""

    /** Prénoms communs aux jeux, mis aux places des joueurs ; les bots gardent les leurs. */
    fun useRoster(names: List<String>) {
        val bots = if (realCards) emptyList() else entries.filter { it.level != null }
        val people = names.take(9).map { Entry(it.take(14), null) }
        entries.clear()
        entries.addAll(people + bots.take(maxOf(0, 9 - people.size)))
        if (entries.size < 2) entries.add(Entry("", Level.MEDIUM))
    }

    fun start() {
        Roster.save(getApplication(), entries.filter { realCards || it.level == null }.map { it.name })
        val seats = entries.mapIndexed { i, e ->
            Seat(e.name.trim().ifEmpty { tr("Joueur ${i + 1}", "Player ${i + 1}") }, stack, if (realCards) null else e.level)
        }
        game = Game(Config(stack, smallBlind, tournament, realCards), seats, random)
        nextHand()
    }

    fun resume() {
        val (restored, advice) = save.load() ?: run { forget(); return }
        adviceAllowed = advice
        game = restored
        nextHand()
    }

    fun clearStats() {
        stats.clear()
        records = emptyMap()
    }

    private fun record(g: Game) {
        val changes = mutableMapOf<String, (Record) -> Record>()
        g.seats.forEachIndexed { i, s ->
            if (s.bot != null || before[i] == 0) return@forEachIndexed
            val gain = s.stack - before[i]
            val champion = g.winner === s
            changes[s.name] = { r -> r.hand(gain).let { if (champion) it.copy(tournaments = it.tournaments + 1) else it } }
        }
        stats.update(changes)
        records = stats.all()
    }

    fun forget() {
        save.clear()
        saved = null
    }

    fun nextHand() {
        val g = game ?: return
        // en partie libre, les bots ruinés recavent tout seuls
        g.seats.indices.filter { g.seats[it].bot != null }.forEach(g::rebuy)
        if (!g.canDeal) { changed(); return }
        save.store(g, adviceAllowed)
        revealed = -1
        dealt = ""
        newBoardFrom = 0
        flights.clear()
        before = g.seats.map { it.stack }
        g.startHand()
        if (!g.config.realCards) {
            // on distribue en commençant à gauche du donneur, une carte chacun puis la seconde
            val order = (1..g.seats.size).map { (g.button + it) % g.seats.size }.filter { g.seats[it].hole.size == 2 }
            repeat(2) { round ->
                order.forEachIndexed { k, seat ->
                    flights.add(Flight(flightId++, seat, false, 1, true, (round * order.size + k) * 70))
                }
            }
        }
        flyChips(g)
        changed()
    }

    fun play(action: Action) {
        val g = game ?: return
        if (g.actor < 0 || g.seats[g.actor].bot != null) return
        step(g) { g.act(action) }
        revealed = -1
        changed()
    }

    fun reveal() { revealed = game?.actor ?: -1; redraw() }

    fun confirmDealt() { dealt = dealKey; redraw() }

    fun settle(winners: List<List<Int>>) {
        val g = game ?: return
        step(g) { g.settle(winners) }
        changed()
    }

    fun rebuy(i: Int) { game?.rebuy(i); redraw() }

    /** Redessine sans rejouer les animations. */
    private fun redraw() {
        newBoardFrom = game?.board?.size ?: 0
        version++
    }

    private inline fun step(g: Game, move: () -> Unit) {
        newBoardFrom = g.board.size
        val i = g.actor
        val wasAllIn = i >= 0 && g.seats[i].allIn
        move()
        if (i >= 0 && !wasAllIn && g.seats[i].allIn) Sounds.allIn()
        flyChips(g)
    }

    /** Les mises partent vers le pot, puis le pot vers les gagnants. */
    private fun flyChips(g: Game) {
        g.moves.forEach {
            val chips = (2 + it.amount / (g.bigBlind * 3)).coerceAtMost(7)
            flights.add(Flight(flightId++, it.seat, it.toPot, chips, false, if (it.toPot) 0 else 650))
        }
        g.moves.clear()
    }

    fun quit() {
        bots?.cancel()
        saved = save.summary()
        game = null
        flights.clear()
        advice = null
    }

    fun askAdvice() {
        val g = game ?: return
        val i = g.actor
        if (i < 0 || computing) return
        val spot = g.spot(i)
        val at = version
        computing = true
        redraw()
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { Bot.advise(spot) }
            computing = false
            if (at + 1 == version) {
                advice = result
                redraw()
            }
        }
    }

    private fun changed() {
        advice = null
        raise = 0
        version++
        bots?.cancel()
        val g = game ?: return
        handOver(g)
        bots = viewModelScope.launch {
            while (g.actor >= 0 && g.seats[g.actor].bot != null) {
                delay(900)
                val spot = g.spot(g.actor)
                val level = g.seats[g.actor].bot!!
                val action = withContext(Dispatchers.Default) { Bot.decide(spot, level, random) }
                step(g) { g.act(action) }
                version++
                handOver(g)
            }
        }
    }

    /** Fin de main : on garde les jetons ; un tournoi gagné ne se reprend pas. */
    private fun handOver(g: Game) {
        if (g.street != Street.DONE || g.handNumber == 0) return
        if (celebrated != g.handNumber && before.size == g.seats.size) {
            celebrated = g.handNumber
            record(g)
            val humanWon = g.seats.indices.any { g.seats[it].bot == null && g.seats[it].stack > before[it] }
            if (humanWon) {
                Sounds.win()
                Haptics.play(getApplication(), Haptics.WIN)
            }
        }
        if (g.winner != null) save.clear() else save.store(g, adviceAllowed)
    }
}
