package fr.pokertraining.app.offline

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

data class Entry(val name: String, val level: Level?)

class OfflineViewModel : ViewModel() {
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
    private var bots: Job? = null
    private val random = Random.Default

    val humans: Int get() = game?.seats?.count { it.bot == null } ?: 0

    /** Vrai paquet : moment où il faut distribuer avant de parler. */
    val dealKey: String get() = game?.let { "${it.handNumber}-${it.street}" } ?: ""

    fun start() {
        val seats = entries.mapIndexed { i, e ->
            Seat(e.name.trim().ifEmpty { "Joueur ${i + 1}" }, stack, if (realCards) null else e.level)
        }
        game = Game(Config(stack, smallBlind, tournament, realCards), seats, random)
        nextHand()
    }

    fun nextHand() {
        val g = game ?: return
        // en partie libre, les bots ruinés recavent tout seuls
        g.seats.indices.filter { g.seats[it].bot != null }.forEach(g::rebuy)
        if (!g.canDeal) { changed(); return }
        revealed = -1
        dealt = ""
        g.startHand()
        changed()
    }

    fun play(action: Action) {
        val g = game ?: return
        if (g.actor < 0 || g.seats[g.actor].bot != null) return
        g.act(action)
        revealed = -1
        changed()
    }

    fun reveal() { revealed = game?.actor ?: -1; version++ }

    fun confirmDealt() { dealt = dealKey; version++ }

    fun settle(winners: List<List<Int>>) { game?.settle(winners); changed() }

    fun rebuy(i: Int) { game?.rebuy(i); version++ }

    fun quit() {
        bots?.cancel()
        game = null
        advice = null
    }

    fun askAdvice() {
        val g = game ?: return
        val i = g.actor
        if (i < 0 || computing) return
        val spot = g.spot(i)
        val at = version
        computing = true
        version++
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { Bot.advise(spot) }
            computing = false
            if (at + 1 == version) {
                advice = result
                version++
            }
        }
    }

    private fun changed() {
        advice = null
        raise = 0
        version++
        bots?.cancel()
        val g = game ?: return
        bots = viewModelScope.launch {
            while (g.actor >= 0 && g.seats[g.actor].bot != null) {
                delay(900)
                val spot = g.spot(g.actor)
                val level = g.seats[g.actor].bot!!
                val action = withContext(Dispatchers.Default) { Bot.decide(spot, level, random) }
                g.act(action)
                version++
            }
        }
    }
}
