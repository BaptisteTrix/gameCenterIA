package fr.baptiste.gamecenter

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** Une icône au choix : chacune a son alias de lancement dans le manifeste, un seul est actif. */
data class AppIcon(val alias: String, val label: String, val picture: Int)

val ICONS = listOf(
    AppIcon("Icon2", "La table", R.drawable.icone_2),
    AppIcon("Icon4", "La pile", R.drawable.icone_4),
    AppIcon("Icon5", "L'éventail", R.drawable.icone_5),
)

private fun component(context: Context, icon: AppIcon) =
    ComponentName(context, "fr.baptiste.gamecenter.${icon.alias}")

fun currentIcon(context: Context): AppIcon = ICONS.firstOrNull {
    context.packageManager.getComponentEnabledSetting(component(context, it)) ==
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED
} ?: ICONS.first()

fun chooseIcon(context: Context, chosen: AppIcon) {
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
