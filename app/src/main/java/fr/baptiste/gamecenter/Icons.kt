package fr.baptiste.gamecenter

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/** Une icône au choix : chacune a son alias de lancement dans le manifeste, un seul est actif. */
data class AppIcon(val alias: String, val label: String, val picture: Int, val splash: Int)

val ICONS = listOf(
    AppIcon("Icon2", "La table", R.drawable.icone_2, R.style.Splash2),
    AppIcon("Icon4", "La pile", R.drawable.icone_4, R.style.Splash4),
    AppIcon("Icon5", "L'éventail", R.drawable.icone_5, R.style.Splash5),
)

private fun component(context: Context, icon: AppIcon) =
    ComponentName(context, "fr.baptiste.gamecenter.${icon.alias}")

fun currentIcon(context: Context): AppIcon = ICONS.firstOrNull {
    context.packageManager.getComponentEnabledSetting(component(context, it)) ==
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED
} ?: ICONS.first()

/**
 * Fait porter l'icône choisie à l'écran de démarrage : Android le dessine avant que l'appli ne
 * tourne, on lui indique donc à l'avance lequel prendre la prochaine fois (Android 13 et plus).
 */
fun applySplash(context: Context, icon: AppIcon) {
    if (Build.VERSION.SDK_INT >= 33) (context as? Activity)?.splashScreen?.setSplashScreenTheme(icon.splash)
}

fun chooseIcon(context: Context, chosen: AppIcon) {
    applySplash(context, chosen)
    // La nouvelle est activée avant d'éteindre les autres : l'appli reste toujours lançable.
    for (icon in listOf(chosen) + (ICONS - chosen)) {
        context.packageManager.setComponentEnabledSetting(
            component(context, icon),
            if (icon == chosen) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
}
