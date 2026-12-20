package com.nuitdeloups.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.nuitdeloups.engine.Kind
import com.nuitdeloups.engine.Prompt

/** Vibrations aux moments forts : le maître du jeu les sent même sans regarder l'écran. */
object Buzz {
    fun pattern(prompt: Prompt): LongArray? = when {
        prompt.kind == Kind.END -> longArrayOf(0, 120, 80, 120, 80, 400)
        prompt.title.startsWith("Vote") -> longArrayOf(0, 200, 120, 200)
        prompt.title.startsWith("💀") -> longArrayOf(0, 450)
        prompt.title == "Le jour se lève" -> longArrayOf(0, 60, 90, 60)
        else -> null
    }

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
