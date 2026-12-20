package fr.pokertraining.app.offline

import android.content.Context

/**
 * Prénoms communs à tous les jeux du Game Center : saisis dans un jeu, proposés dans les autres.
 * Même fichier de réglages partout (« joueurs_communs »), puisque tous les jeux vivent dans la même appli.
 */
object Roster {
    private fun prefs(context: Context) = context.getSharedPreferences("joueurs_communs", Context.MODE_PRIVATE)

    fun load(context: Context): List<String> =
        prefs(context).getString("names", null)?.split('\n')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()

    fun save(context: Context, names: List<String>) {
        val clean = names.map { it.trim() }.filter { it.isNotEmpty() }
        if (clean.size >= 2) prefs(context).edit().putString("names", clean.joinToString("\n")).apply()
    }

    /** Texte du bouton : les premiers prénoms, puis « … ». */
    fun preview(names: List<String>): String =
        names.take(4).joinToString(", ") + if (names.size > 4) "…" else ""
}
