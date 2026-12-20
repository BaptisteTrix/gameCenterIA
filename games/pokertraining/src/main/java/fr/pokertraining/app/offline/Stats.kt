package fr.pokertraining.app.offline

import android.content.Context
import org.json.JSONObject

/** Statistiques de chaque joueur (pas des bots), retrouvées par son prénom d'une partie à l'autre. */
data class Record(
    val hands: Int = 0,
    val won: Int = 0,
    val bestPot: Int = 0,
    val net: Int = 0,
    val tournaments: Int = 0,
) {
    /** Part des mains gagnées, en pour cent. */
    val rate: Int get() = if (hands == 0) 0 else won * 100 / hands

    /** Bilan d'une main : [gain] peut être négatif. */
    fun hand(gain: Int) = copy(
        hands = hands + 1,
        won = won + if (gain > 0) 1 else 0,
        bestPot = maxOf(bestPot, gain),
        net = net + gain,
    )
}

class Stats(context: Context) {
    private val prefs = context.getSharedPreferences("poker_stats", Context.MODE_PRIVATE)

    fun all(): Map<String, Record> = runCatching {
        val json = JSONObject(prefs.getString("players", null) ?: return emptyMap())
        json.keys().asSequence().associateWith { name ->
            val r = json.getJSONObject(name)
            Record(r.optInt("hands"), r.optInt("won"), r.optInt("best"), r.optInt("net"), r.optInt("tournaments"))
        }
    }.getOrDefault(emptyMap())

    fun update(changes: Map<String, (Record) -> Record>) {
        if (changes.isEmpty()) return
        val records = all().toMutableMap()
        changes.forEach { (name, change) -> records[name] = change(records[name] ?: Record()) }
        val json = JSONObject()
        records.forEach { (name, r) ->
            json.put(name, JSONObject().put("hands", r.hands).put("won", r.won).put("best", r.bestPot)
                .put("net", r.net).put("tournaments", r.tournaments))
        }
        prefs.edit().putString("players", json.toString()).apply()
    }

    fun clear() = prefs.edit().remove("players").apply()
}
