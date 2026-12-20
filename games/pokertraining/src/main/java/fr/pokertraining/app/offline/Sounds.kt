package fr.pokertraining.app.offline

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import fr.gamecenter.reglages.Reglages
import kotlin.random.Random

/**
 * Bruitages de la table, fabriqués à la volée (aucun fichier son) : jetons, carte distribuée,
 * tapis, pot gagné. Le bouton 🔊 de la table les coupe, pour tous les jeux.
 */
object Sounds {
    private const val RATE = 22050
    private var app: Context? = null
    private val refresh: () -> Unit = { app?.let { enabled = Reglages.son(it) } }
    private val tracks = mutableMapOf<String, AudioTrack>()

    var enabled by mutableStateOf(true); private set

    /** Le son suit le réglage commun à tous les jeux (bouton 🔊 ou panneau du bord droit). */
    fun init(context: Context) {
        app = context.applicationContext
        Reglages.unlisten(refresh)
        Reglages.listen(refresh)
        refresh()
    }

    fun toggle() {
        app?.let { Reglages.setSon(it, !enabled) }
    }

    fun chips() = play("chips") { clinks(3, 0.045) }
    fun card() = play("card") { swish() }
    fun allIn() = play("allin") { thud() mix clinks(7, 0.035, start = 0.06) }
    fun win() = play("win") { arpeggio() mix clinks(5, 0.06, start = 0.05, volume = .5) }

    fun release() {
        tracks.values.forEach { runCatching { it.release() } }
        tracks.clear()
    }

    private fun play(name: String, make: () -> DoubleArray) {
        if (!enabled) return
        runCatching {
            val track = tracks.getOrPut(name) { track(make()) }
            // repart du début, même si le son précédent n'est pas fini
            track.stop()
            track.reloadStaticData()
            track.play()
        }
    }

    // ------------------------------------------------------------------ synthèse

    private fun buffer(seconds: Double) = DoubleArray((seconds * RATE).toInt())

    private infix fun DoubleArray.mix(other: DoubleArray): DoubleArray {
        val out = DoubleArray(maxOf(size, other.size))
        for (i in out.indices) out[i] = getOrElse(i) { 0.0 } + other.getOrElse(i) { 0.0 }
        return out
    }

    /** Des jetons qui s'entrechoquent : petits tintements aigus, un peu différents à chaque fois. */
    private fun clinks(count: Int, gap: Double, start: Double = 0.0, volume: Double = 1.0): DoubleArray {
        val random = Random(count * 31 + (gap * 1000).toInt())
        val out = buffer(start + gap * count + 0.12)
        repeat(count) { k ->
            val at = start + k * gap * (0.8 + random.nextDouble() * 0.4)
            val f1 = 2900 + random.nextDouble() * 900
            val f2 = f1 * 1.47
            val loud = volume * (0.75 + random.nextDouble() * 0.25)
            for (i in (at * RATE).toInt() until out.size) {
                val t = i.toDouble() / RATE - at
                if (t > 0.1) break
                val env = exp(-t * 70)
                val click = if (t < 0.003) (random.nextDouble() * 2 - 1) * 0.5 else 0.0
                out[i] += loud * env * (0.5 * sin(2 * PI * f1 * t) + 0.3 * sin(2 * PI * f2 * t) + click)
            }
        }
        return out
    }

    /** Une carte qui glisse sur le tapis : un souffle bref. */
    private fun swish(): DoubleArray {
        val random = Random(7)
        val out = buffer(0.13)
        var low = 0.0
        var lower = 0.0
        for (i in out.indices) {
            val t = i.toDouble() / RATE
            val env = (t / 0.015).coerceAtMost(1.0) * exp(-t * 28)
            val noise = random.nextDouble() * 2 - 1
            // passe-bande grossier : on retire le grave et on adoucit l'aigu
            low += 0.35 * (noise - low)
            lower += 0.05 * (low - lower)
            out[i] = (low - lower) * env * 1.6
        }
        return out
    }

    /** Coup sourd du tapis. */
    private fun thud(): DoubleArray {
        val out = buffer(0.35)
        for (i in out.indices) {
            val t = i.toDouble() / RATE
            val f = 110 - 50 * t
            out[i] = 0.9 * exp(-t * 11) * sin(2 * PI * f * t)
        }
        return out
    }

    /** Petit air montant quand on remporte le pot. */
    private fun arpeggio(): DoubleArray {
        val out = buffer(0.75)
        listOf(523.25, 659.25, 783.99, 1046.5).forEachIndexed { k, f ->
            val at = k * 0.08
            for (i in (at * RATE).toInt() until out.size) {
                val t = i.toDouble() / RATE - at
                val env = (t / 0.01).coerceAtMost(1.0) * exp(-t * 6)
                out[i] += 0.28 * env * (sin(2 * PI * f * t) + 0.25 * sin(4 * PI * f * t))
            }
        }
        return out
    }

    private fun track(samples: DoubleArray): AudioTrack {
        val peak = samples.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1.0)
        val pcm = ShortArray(samples.size) { (samples[it] / peak * 0.8 * Short.MAX_VALUE).toInt().toShort() }
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        track.write(pcm, 0, pcm.size)
        return track
    }
}
