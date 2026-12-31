package fr.gamecenter.reglages

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController

/**
 * Plein écran commun à tous les jeux. La barre du haut est toujours masquée. En navigation par
 * gestes, la barre du bas (une fine ligne) reste affichée : sinon Android demande un premier
 * glissement pour la réveiller avant d'accepter le geste « retour ». Avec les trois boutons,
 * elle est masquée comme avant.
 */
object PleinEcran {
    @JvmStatic
    fun gestures(activity: Activity): Boolean =
        runCatching { Settings.Secure.getInt(activity.contentResolver, "navigation_mode") == 2 }.getOrDefault(false)

    @JvmStatic
    @Suppress("DEPRECATION")
    fun apply(activity: Activity) {
        // Sur tablette (plus petit côté ≥ 600 dp), l'écran peut tourner : on n'impose plus le portrait.
        if (activity.resources.configuration.smallestScreenWidthDp >= 600 &&
            activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        ) activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_USER
        val window = activity.window
        window.decorView // crée le décor s'il n'existe pas encore (appel avant setContent)
        val keepNavigation = gestures(activity)
        if (Build.VERSION.SDK_INT >= 30) {
            val bars = window.insetsController ?: return
            bars.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (keepNavigation) {
                window.navigationBarColor = Color.TRANSPARENT
                if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
                bars.hide(WindowInsets.Type.statusBars())
                bars.show(WindowInsets.Type.navigationBars())
            } else {
                bars.hide(WindowInsets.Type.systemBars())
            }
        } else {
            var flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN
            if (!keepNavigation) flags = flags or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            window.decorView.systemUiVisibility = flags
        }
    }
}
