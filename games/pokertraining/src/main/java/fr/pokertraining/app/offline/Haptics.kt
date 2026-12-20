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

    fun play(context: Context, pattern: LongArray) = fr.gamecenter.reglages.Reglages.vibrate(context, pattern)
}
