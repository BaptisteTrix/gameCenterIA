package fr.timesup.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Bips et vibrations du chrono. */
class Feedback(private val context: Context, private val gameSound: () -> Boolean) {
    /** Son du jeu, et réglage commun à tous les jeux (panneau du bord droit). */
    private fun soundEnabled() = gameSound() && fr.gamecenter.reglages.Reglages.son(context)

    private val tone: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 90)
    } catch (e: RuntimeException) {
        null
    }

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }

    private val chime: AudioTrack? = try {
        chimeTrack()
    } catch (e: RuntimeException) {
        null
    }

    /** Cinq dernières secondes : un bip et une petite secousse, pour qui ne regarde pas le chrono. */
    fun tick() {
        play(ToneGenerator.TONE_PROP_BEEP, 100)
        vibrate(longArrayOf(0, 40))
    }

    fun found() {
        playChime()
        vibrate(longArrayOf(0, 30))
    }

    fun skip() = play(ToneGenerator.TONE_PROP_NACK, 120)

    fun buzzer() {
        play(ToneGenerator.TONE_SUP_ERROR, 900)
        vibrate(longArrayOf(0, 350, 120, 350))
    }

    fun release() {
        tone?.release()
        chime?.release()
    }

    private fun playChime() {
        val track = chime ?: return
        if (!soundEnabled()) return
        // Repart du début, même si la carte précédente sonne encore.
        track.stop()
        track.reloadStaticData()
        track.play()
    }

    /** Petit carillon doux : deux notes montantes qui s'éteignent d'elles-mêmes. */
    private fun chimeTrack(): AudioTrack {
        val rate = 44100
        val samples = ShortArray(rate * 32 / 100)
        for ((note, start) in listOf(659.25 to 0.0, 987.77 to 0.08)) {
            for (i in (start * rate).toInt() until samples.size) {
                val t = i.toDouble() / rate - start
                // Attaque progressive (évite le claquement), puis décroissance.
                val volume = (t / 0.012).coerceAtMost(1.0) * exp(-t * 16)
                val value = samples[i] + sin(2 * PI * note * t) * volume * 0.22 * Short.MAX_VALUE
                samples[i] = value.toInt().toShort()
            }
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(rate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
        track.write(samples, 0, samples.size)
        return track
    }

    private fun play(type: Int, durationMs: Int) {
        if (soundEnabled()) tone?.startTone(type, durationMs)
    }

    private fun vibrate(pattern: LongArray) {
        if (fr.gamecenter.reglages.Reglages.vibration(context) && vibrator?.hasVibrator() == true) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }
}
