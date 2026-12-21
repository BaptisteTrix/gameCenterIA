package fr.gamecenter.faussaire

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import fr.gamecenter.reglages.Joueurs
import fr.gamecenter.reglages.Reglages
import fr.gamecenter.reglages.Synth

enum class Phase { SETUP, DEAL, DRAW, VOTE, GUESS, RESULT }

/** Un trait du dessin commun : couleur du joueur, points en proportion de la feuille (0 à 1). */
data class Line(val player: Int, val points: List<Offset>)

class ForgeryViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("faussaire", 0)
    private val synth = Synth(app)

    val names = mutableStateListOf<String>().apply {
        addAll(prefs.getString("names", null)?.split('\n')?.filter { it.isNotBlank() } ?: Joueurs.load(app))
    }
    /** Vrai : on dessine sur le téléphone ; faux : sur une vraie feuille, le téléphone mène la partie. */
    var onPhone by mutableStateOf(prefs.getBoolean("onPhone", true))
    var rounds by mutableIntStateOf(prefs.getInt("rounds", 2))
    val categories = mutableStateListOf<String>().apply {
        addAll(prefs.getString("categories", null)?.split('\n')?.filter { it in Words.CATEGORIES } ?: Words.CATEGORIES.keys)
    }
    val scores = mutableStateMapOf<String, Int>()

    var phase by mutableStateOf(Phase.SETUP); private set
    var game by mutableStateOf<Forgery?>(null); private set
    var version by mutableIntStateOf(0); private set
    /** Distribution : joueur qui regarde, et s'il a déjà retourné sa carte. */
    var dealing by mutableIntStateOf(0); private set
    var shown by mutableStateOf(false); private set

    val lines = mutableStateListOf<Line>()
    /** Trait en cours du joueur qui dessine (pas encore validé). */
    var pending by mutableStateOf<Line?>(null); private set

    fun start() {
        val clean = names.map { it.trim() }.filter { it.isNotEmpty() }
        if (clean.size < 3) return
        prefs.edit().putString("names", clean.joinToString("\n")).putBoolean("onPhone", onPhone)
            .putInt("rounds", rounds).putString("categories", categories.joinToString("\n")).apply()
        Joueurs.save(getApplication(), clean)
        clean.forEach { scores.putIfAbsent(it, 0) }
        scores.keys.filter { it !in clean }.forEach { scores.remove(it) }
        val recent = prefs.getString("recent", "")!!.split('\n').toSet()
        val g = Forgery(clean, categories.toList(), rounds, recent = recent)
        prefs.edit().putString("recent", (listOf(g.word) + recent).take(60).joinToString("\n")).apply()
        game = g
        lines.clear()
        pending = null
        dealing = 0
        shown = false
        phase = Phase.DEAL
        version++
    }

    fun show() { shown = true; Reglages.vibrate(getApplication(), longArrayOf(0, 30)); version++ }

    fun hide() {
        val g = game ?: return
        shown = false
        dealing++
        if (dealing >= g.names.size) phase = Phase.DRAW
        version++
    }

    // ---------------------------------------------------------------- dessin sur le téléphone

    // Un seul trait par tour : une fois tracé (2 points ou plus), il faut le valider ou l'effacer avant d'en refaire un.
    fun canDraw(): Boolean = phase == Phase.DRAW && onPhone && (pending?.points?.size ?: 0) <= 1

    fun strokeStart(at: Offset) {
        val g = game ?: return
        if (!canDraw()) return
        pending = Line(g.drawer, listOf(at))
        drawing = true
    }

    /** Vrai seulement pendant le geste qui a commencé le trait : un doigt reposé ensuite ne le prolonge pas. */
    private var drawing = false

    fun strokeMove(at: Offset) {
        if (!drawing) return
        val line = pending ?: return
        if (line.points.isEmpty()) return
        pending = line.copy(points = line.points + at)
    }

    /** Doigt levé : le trait attend d'être validé (ou effacé). */
    fun strokeEnd() { drawing = false; version++ }

    fun erase() { pending = null; drawing = false; version++ }

    /** Trait validé (sur le téléphone) ou fait sur la feuille : au suivant. */
    fun done() {
        val g = game ?: return
        pending?.let { if (it.points.size > 1) lines.add(it) }
        pending = null; drawing = false
        g.nextTurn()
        synth.play("pen") { Synth.noise(0.09, 30.0, 0.5, 0.5, seed = 4) }
        if (g.finished) {
            phase = Phase.VOTE
            Reglages.vibrate(getApplication(), longArrayOf(0, 80, 80, 80))
        }
        version++
    }

    // ---------------------------------------------------------------- vote

    fun accuse(i: Int) {
        val g = game ?: return
        g.accuse(i)
        if (g.caught) {
            phase = Phase.GUESS
            synth.play("caught") { Synth.tone(523.0, .25, 6.0).also { Synth.tone(784.0, .35, 5.0, start = .12, into = it) } }
        } else finish()
        version++
    }

    fun guess(found: Boolean) {
        game?.guess(found)
        finish()
        version++
    }

    private fun finish() {
        val g = game ?: return
        g.points().forEach { (i, p) -> scores[g.names[i]] = (scores[g.names[i]] ?: 0) + p }
        phase = Phase.RESULT
        if (g.forgerWins) synth.play("forger") { Synth.tone(330.0, .4, 4.0).also { Synth.tone(247.0, .6, 3.0, start = .2, into = it) } }
        else synth.play("artists") { DoubleArray(0).let { Synth.buffer(.8) }.also { b -> listOf(523.0, 659.0, 784.0, 1046.0).forEachIndexed { k, f -> Synth.tone(f, .5, 6.0, .4, k * .09, b) } } }
        Reglages.vibrate(getApplication(), longArrayOf(0, 200))
    }

    fun menu() {
        game = null
        phase = Phase.SETUP
        version++
    }

    fun resetScores() { scores.keys.toList().forEach { scores[it] = 0 } }

    override fun onCleared() = synth.release()
}
