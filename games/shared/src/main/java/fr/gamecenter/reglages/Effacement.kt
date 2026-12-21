package fr.gamecenter.reglages

import android.content.Context
import android.webkit.JavascriptInterface
import org.json.JSONArray
import org.json.JSONObject

/**
 * Efface les données des jeux choisis (scores, statistiques, partie en cours, réglages, mots déjà vus),
 * en gardant les prénoms des joueurs. Les identifiants sont ceux de la liste des jeux de l'accueil.
 */
object Effacement {
    private const val FILE = "effacement"

    /** Fichier de réglages de chaque jeu natif, et la clé des prénoms à garder (null : rien à garder). */
    private val natifs = mapOf(
        "pokertraining" to listOf("poker_stats" to null, "poker_save" to null),
        "nuitdeloups" to listOf("nuit" to "names"),
        "timesup" to listOf("timesup" to "teams"),
        "labombe" to listOf("bombe" to "names"),
        "lefaussaire" to listOf("faussaire" to "names"),
    )

    @JvmStatic
    fun effacer(context: Context, ids: Set<String>) {
        val app = context.applicationContext
        for (id in ids) {
            natifs[id]?.forEach { (file, keep) -> garderSeulement(app, file, keep) }
            when (id) {
                "undercover" -> undercover(app)
                // Le Complice garde tout dans la page : elle s'efface elle-même à sa prochaine ouverture.
                "lecomplice" -> app.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(id, true).apply()
            }
        }
    }

    private fun garderSeulement(context: Context, file: String, keep: String?) {
        val prefs = context.getSharedPreferences(file, Context.MODE_PRIVATE)
        val edit = prefs.edit()
        prefs.all.keys.filter { it != keep }.forEach { edit.remove(it) }
        edit.commit()
    }

    /** Undercover : on ne garde que la liste des joueurs, scores remis à zéro. */
    private fun undercover(context: Context) {
        val prefs = context.getSharedPreferences("undercover", Context.MODE_PRIVATE)
        val players = runCatching { JSONObject(prefs.getString("state", null) ?: "").optJSONArray("players") }.getOrNull()
        val edit = prefs.edit().clear()
        if (players != null) {
            val clean = JSONArray()
            for (i in 0 until players.length()) {
                val name = players.optJSONObject(i)?.optString("name")?.takeIf { it.isNotBlank() } ?: continue
                clean.put(JSONObject().put("name", name).put("score", 0))
            }
            edit.putString("state", JSONObject().put("players", clean).toString())
        }
        edit.commit()
    }

    /** Pour les jeux en page web : `window.Donnees.aEffacer()`, puis `window.Donnees.fait()` une fois effacé. */
    class Js(context: Context, private val id: String) {
        private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

        @JavascriptInterface fun aEffacer(): Boolean = prefs.getBoolean(id, false)

        @JavascriptInterface fun fait() { prefs.edit().remove(id).apply() }
    }
}
