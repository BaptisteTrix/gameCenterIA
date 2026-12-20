package fr.gamecenter.reglages

import android.content.Context

/** Prénoms communs à tous les jeux (même réglage que Roster dans Loups-Garous et le poker). */
object Joueurs {
    private fun prefs(context: Context) = context.getSharedPreferences("joueurs_communs", Context.MODE_PRIVATE)

    @JvmStatic
    fun load(context: Context): List<String> =
        prefs(context).getString("names", null)?.split('\n')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()

    @JvmStatic
    fun save(context: Context, names: List<String>) {
        val clean = names.map { it.trim() }.filter { it.isNotEmpty() }
        if (clean.size >= 2) prefs(context).edit().putString("names", clean.joinToString("\n")).apply()
    }
}
