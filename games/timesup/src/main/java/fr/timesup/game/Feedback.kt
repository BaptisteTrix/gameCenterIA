package fr.timesup.game

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Bips et vibrations du chrono. */
class Feedback(context: Context, private val soundEnabled: () -> Boolean) {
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

    fun tick() = play(ToneGenerator.TONE_PROP_BEEP, 100)

    fun found() {
        play(ToneGenerator.TONE_PROP_ACK, 120)
        vibrate(longArrayOf(0, 30))
    }

    fun skip() = play(ToneGenerator.TONE_PROP_NACK, 120)

    fun buzzer() {
        play(ToneGenerator.TONE_SUP_ERROR, 900)
        vibrate(longArrayOf(0, 350, 120, 350))
    }

    fun release() {
        tone?.release()
    }

    private fun play(type: Int, durationMs: Int) {
        if (soundEnabled()) tone?.startTone(type, durationMs)
    }

    private fun vibrate(pattern: LongArray) {
        if (vibrator?.hasVibrator() == true) vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }
}
