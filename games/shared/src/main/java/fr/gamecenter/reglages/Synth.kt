package fr.gamecenter.reglages

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Petits sons fabriqués à la volée (aucun fichier) pour les jeux. Chaque son est calculé une fois,
 * puis rejoué ; rien ne sonne si le son est coupé dans les réglages communs.
 */
class Synth(context: Context) {
    private val app = context.applicationContext
    private val tracks = mutableMapOf<String, AudioTrack>()

    /** Joue le son [name], calculé par [make] la première fois (échantillons entre -1 et 1). */
    fun play(name: String, make: () -> DoubleArray) {
        if (!Reglages.son(app)) return
        runCatching {
            val track = tracks.getOrPut(name) { track(make()) }
            track.stop()
            track.reloadStaticData()
            track.play()
        }
    }

    fun release() {
        tracks.values.forEach { runCatching { it.release() } }
        tracks.clear()
    }

    companion object {
        const val RATE = 22050

        fun buffer(seconds: Double) = DoubleArray((seconds * RATE).toInt())

        /** Note pure qui s'éteint ([decay] : vitesse d'extinction). */
        fun tone(freq: Double, seconds: Double, decay: Double = 8.0, volume: Double = 0.6, start: Double = 0.0, into: DoubleArray? = null): DoubleArray {
            val out = into ?: buffer(start + seconds)
            for (i in (start * RATE).toInt() until minOf(out.size, ((start + seconds) * RATE).toInt())) {
                val t = i.toDouble() / RATE - start
                val env = (t / 0.005).coerceAtMost(1.0) * exp(-t * decay)
                out[i] += volume * env * sin(2 * PI * freq * t)
            }
            return out
        }

        /** Bruit filtré : [smooth] proche de 0 = grave et sourd, proche de 1 = aigu. */
        fun noise(seconds: Double, decay: Double, smooth: Double, volume: Double = 0.8, seed: Int = 1, into: DoubleArray? = null): DoubleArray {
            val out = into ?: buffer(seconds)
            val random = Random(seed)
            var low = 0.0
            for (i in 0 until minOf(out.size, (seconds * RATE).toInt())) {
                val t = i.toDouble() / RATE
                low += smooth * ((random.nextDouble() * 2 - 1) - low)
                out[i] += volume * low * exp(-t * decay) * (t / 0.004).coerceAtMost(1.0)
            }
            return out
        }
    }

    private fun track(samples: DoubleArray): AudioTrack {
        val peak = samples.maxOfOrNull { abs(it) }?.coerceAtLeast(1.0) ?: 1.0
        val pcm = ShortArray(samples.size) { (samples[it] / peak * 0.85 * Short.MAX_VALUE).toInt().toShort() }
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
            .setBufferSizeInBytes(maxOf(pcm.size * 2, 64))
            .build()
        track.write(pcm, 0, pcm.size)
        return track
    }
}
