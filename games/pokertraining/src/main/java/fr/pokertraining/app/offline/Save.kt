package fr.pokertraining.app.offline

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Partie en cours, gardée entre deux mains : quitter puis revenir reprend avec les mêmes jetons. */
class Save(context: Context) {
    private val prefs = context.getSharedPreferences("poker_save", Context.MODE_PRIVATE)

    data class Summary(val hand: Int, val players: Int, val tournament: Boolean)

    fun summary(): Summary? = runCatching {
        val json = JSONObject(prefs.getString("game", null) ?: return null)
        Summary(json.getInt("hand"), json.getJSONArray("seats").length(), json.getJSONObject("config").getBoolean("tournament"))
    }.getOrNull()

    /** Photo de la table hors d'une main : jetons, donneur, nombre de mains jouées. */
    fun store(g: Game, advice: Boolean) {
        val c = g.config
        val config = JSONObject().put("stack", c.startStack).put("blind", c.smallBlind)
            .put("tournament", c.tournament).put("real", c.realCards).put("perLevel", c.handsPerLevel)
        val seats = JSONArray(g.seats.map {
            JSONObject().put("name", it.name).put("stack", it.stack + it.total).put("bot", it.bot?.ordinal ?: -1)
        })
        val json = JSONObject().put("config", config).put("seats", seats)
            .put("hand", g.handNumber).put("button", g.button).put("advice", advice)
        prefs.edit().putString("game", json.toString()).apply()
    }

    fun clear() = prefs.edit().remove("game").apply()

    /** La partie sauvegardée et le réglage « Conseil », ou null s'il n'y en a pas. */
    fun load(): Pair<Game, Boolean>? = runCatching {
        val json = JSONObject(prefs.getString("game", null) ?: return null)
        val c = json.getJSONObject("config")
        val config = Config(c.getInt("stack"), c.getInt("blind"), c.getBoolean("tournament"), c.getBoolean("real"), c.getInt("perLevel"))
        val array = json.getJSONArray("seats")
        val seats = List(array.length()) {
            val s = array.getJSONObject(it)
            Seat(s.getString("name"), s.getInt("stack"), Level.entries.getOrNull(s.getInt("bot")))
        }
        val game = Game(config, seats)
        game.resume(json.getInt("hand"), json.getInt("button"))
        game to json.getBoolean("advice")
    }.getOrNull()
}
