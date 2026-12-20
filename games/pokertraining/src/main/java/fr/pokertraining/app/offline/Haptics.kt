package fr.pokertraining.app.offline

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Petites vibrations : c'est à toi de jouer, tu as gagné le pot. */
object Haptics {
    val TURN = longArrayOf(0, 70, 90, 70)
    val WIN = longArrayOf(0, 40, 60, 40, 60, 160)

    fun play(context: Context, pattern: LongArray) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        if (vibrator?.hasVibrator() == true) vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }
}
