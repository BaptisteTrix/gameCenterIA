package fr.gamecenter.reglages

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.webkit.JavascriptInterface

/**
 * Son et vibrations, valables pour tous les jeux du Game Center. Chaque jeu demande ici avant de
 * jouer un son ou de faire vibrer ; le panneau du bord droit ([EdgePanel]) les change à tout moment.
 */
object Reglages {
    private const val FILE = "reglages_communs"
    private val listeners = mutableListOf<() -> Unit>()

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    @JvmStatic fun son(context: Context): Boolean = prefs(context).getBoolean("son", true)

    @JvmStatic fun vibration(context: Context): Boolean = prefs(context).getBoolean("vibration", true)

    @JvmStatic fun setSon(context: Context, on: Boolean) = change(context, "son", on)

    @JvmStatic fun setVibration(context: Context, on: Boolean) = change(context, "vibration", on)

    /** Prévient quand un réglage change (par exemple pour redessiner un bouton 🔊). */
    @JvmStatic fun listen(listener: () -> Unit) { listeners += listener }

    @JvmStatic fun unlisten(listener: () -> Unit) { listeners -= listener }

    private fun change(context: Context, key: String, on: Boolean) {
        prefs(context).edit().putBoolean(key, on).apply()
        listeners.toList().forEach { it() }
    }

    /** Fait vibrer selon [pattern] (pauses et vibrations en millisecondes), sauf si c'est coupé. */
    @JvmStatic fun vibrate(context: Context, pattern: LongArray) {
        if (!vibration(context)) return
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        if (vibrator?.hasVibrator() == true) vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }

    /** Pour les jeux en page web : `window.Reglages.son()` et `window.Reglages.vibration()`. */
    class Js(context: Context) {
        private val app = context.applicationContext

        @JavascriptInterface fun son(): Boolean = son(app)

        @JavascriptInterface fun vibration(): Boolean = vibration(app)
    }
}
