package fr.gamecenter.bombe

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.gamecenter.reglages.Joueurs
import fr.gamecenter.reglages.Reglages
import fr.gamecenter.reglages.Synth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Phase { SETUP, READY, BURNING, BOOM, WIN }

enum class Length(val label: String, val seconds: IntRange) {
    SHORT("Courte", 10..30), NORMAL("Normale", 20..60), LONG("Longue", 40..90)
}

class BombViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("bombe", 0)
    private val synth = Synth(app)

    val names = mutableStateListOf<String>().apply {
        addAll(prefs.getString("names", null)?.split('\n')?.filter { it.isNotBlank() } ?: Joueurs.load(app))
    }
    var lives by mutableIntStateOf(prefs.getInt("lives", 2))
    var hard by mutableStateOf(prefs.getBoolean("hard", false))
    var length by mutableStateOf(Length.entries.getOrElse(prefs.getInt("length", 1)) { Length.NORMAL })

    var phase by mutableStateOf(Phase.SETUP); private set
    var bomb by mutableStateOf<Bomb?>(null); private set
    /** Change à chaque évènement : la partie est un objet mutable. */
    var version by mutableIntStateOf(0); private set
    var loser by mutableStateOf<Player?>(null); private set
    /** Avancée de la mèche (0 à 1), pour faire trembler la bombe à la fin ; jamais affichée en chiffres. */
    var heat by mutableFloatStateOf(0f); private set
    private var timer: Job? = null

    fun start() {
        val clean = names.map { it.trim() }.filter { it.isNotEmpty() }
        if (clean.size < 2) return
        prefs.edit().putString("names", clean.joinToString("\n")).putInt("lives", lives)
            .putBoolean("hard", hard).putInt("length", length.ordinal).apply()
        Joueurs.save(getApplication(), clean)
        bomb = Bomb(clean, lives, hard, length.seconds)
        loser = null
        phase = Phase.READY
        version++
    }

    fun light() {
        val b = bomb ?: return
        val total = b.light()
        phase = Phase.BURNING
        heat = 0f
        version++
        timer?.cancel()
        timer = viewModelScope.launch {
            val begin = System.currentTimeMillis()
            while (true) {
                val elapsed = System.currentTimeMillis() - begin
                if (elapsed >= total) break
                heat = elapsed.toFloat() / total
                tick()
                // le tic-tac accélère : de 900 ms à 180 ms entre deux coups
                delay((900 - 720 * heat).toLong().coerceAtMost(total - elapsed).coerceAtLeast(1))
            }
            boom()
        }
    }

    fun pass() {
        if (phase != Phase.BURNING) return
        bomb?.pass()
        synth.play("pass") { Synth.tone(880.0, 0.08, 30.0, 0.5).also { Synth.tone(1320.0, 0.1, 25.0, 0.5, 0.06, it) } }
        Reglages.vibrate(getApplication(), longArrayOf(0, 25))
        version++
    }

    fun skip() {
        if (phase != Phase.BURNING) return
        bomb?.skip()
        version++
    }

    private fun tick() = synth.play("tick") {
        Synth.noise(0.03, 120.0, 0.9, 0.6, seed = 3).also { Synth.tone(1900.0, 0.03, 90.0, 0.4, into = it) }
    }

    private fun boom() {
        val b = bomb ?: return
        loser = b.explode()
        synth.play("boom") {
            Synth.noise(1.4, 3.2, 0.06, 1.0, seed = 9).also { Synth.tone(55.0, 0.9, 4.0, 0.9, into = it) }
        }
        Reglages.vibrate(getApplication(), longArrayOf(0, 600, 100, 300))
        phase = if (b.winner != null) Phase.WIN else Phase.BOOM
        version++
    }

    fun next() {
        if (phase == Phase.BOOM) { phase = Phase.READY; version++ }
    }

    /** L'appli passe en arrière-plan : la manche s'arrête sans explosion. */
    fun pause() {
        if (phase == Phase.BURNING) {
            timer?.cancel()
            phase = Phase.READY
            version++
        }
    }

    fun menu() {
        timer?.cancel()
        bomb = null
        phase = Phase.SETUP
        version++
    }

    override fun onCleared() {
        timer?.cancel()
        synth.release()
    }
}
