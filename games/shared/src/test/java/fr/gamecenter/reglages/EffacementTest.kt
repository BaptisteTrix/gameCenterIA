package fr.gamecenter.reglages

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EffacementTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private fun prefs(name: String) = ctx.getSharedPreferences(name, Context.MODE_PRIVATE)

    @Test
    fun garde_les_prenoms_et_efface_le_reste_des_jeux_choisis() {
        prefs("joueurs_communs").edit().putString("names", "Sarah\nLéo").commit()
        prefs("bombe").edit().putString("names", "Sarah\nLéo").putInt("lives", 3).commit()
        prefs("faussaire").edit().putString("names", "A\nB").putString("recent", "chat").commit()
        prefs("poker_stats").edit().putString("players", "{}").commit()
        prefs("undercover").edit().putString("state", """{"players":[{"name":"Sarah","score":12}],"game":{"round":2},"recent":["x"]}""").commit()

        Effacement.effacer(ctx, setOf("labombe", "pokertraining", "undercover", "lecomplice"))

        assertEquals("Sarah\nLéo", prefs("joueurs_communs").getString("names", null))
        assertEquals("Sarah\nLéo", prefs("bombe").getString("names", null))
        assertFalse(prefs("bombe").contains("lives"))
        assertNull(prefs("poker_stats").getString("players", null))
        // Le Faussaire n'était pas coché : intact
        assertEquals("chat", prefs("faussaire").getString("recent", null))
        val state = JSONObject(prefs("undercover").getString("state", null)!!)
        assertFalse(state.has("game"))
        assertEquals("Sarah", state.getJSONArray("players").getJSONObject(0).getString("name"))
        assertEquals(0, state.getJSONArray("players").getJSONObject(0).getInt("score"))
        // Le Complice s'efface lui-même à sa prochaine ouverture
        val js = Effacement.Js(ctx, "lecomplice")
        assertTrue(js.aEffacer())
        js.fait()
        assertFalse(js.aEffacer())
    }
}
