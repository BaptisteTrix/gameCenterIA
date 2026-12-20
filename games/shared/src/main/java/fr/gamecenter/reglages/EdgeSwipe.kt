package fr.gamecenter.reglages

/**
 * Reconnaît un glissement vers la gauche qui part du bord droit, au milieu de l'écran.
 * Les distances sont en pixels ; [dp] convertit les seuils.
 */
class EdgeSwipe(private val dp: Float) {
    enum class Verdict { PASS, WAIT, OPEN, GIVE_BACK }

    private var startX = 0f
    private var startY = 0f
    private var tracking = false

    /** Bande sensible : [BAND_DP] de haut, centrée verticalement, [EDGE_DP] de large contre le bord. */
    fun inZone(x: Float, y: Float, width: Int, height: Int): Boolean =
        x >= width - EDGE_DP * dp && kotlin.math.abs(y - height / 2f) <= BAND_DP * dp / 2

    fun down(x: Float, y: Float, width: Int, height: Int): Verdict {
        tracking = inZone(x, y, width, height)
        startX = x
        startY = y
        return if (tracking) Verdict.WAIT else Verdict.PASS
    }

    fun move(x: Float, y: Float): Verdict {
        if (!tracking) return Verdict.PASS
        val dx = startX - x
        val dy = kotlin.math.abs(y - startY)
        return when {
            dx >= OPEN_DP * dp && dx > dy -> { tracking = false; Verdict.OPEN }
            dy >= GIVE_UP_DP * dp || x - startX > GIVE_UP_DP * dp -> { tracking = false; Verdict.GIVE_BACK }
            else -> Verdict.WAIT
        }
    }

    /** Doigt levé ou geste annulé sans glissement : le jeu reçoit le toucher tel quel. */
    fun up(): Verdict {
        if (!tracking) return Verdict.PASS
        tracking = false
        return Verdict.GIVE_BACK
    }

    companion object {
        const val EDGE_DP = 28
        const val BAND_DP = 200
        const val OPEN_DP = 40
        const val GIVE_UP_DP = 36
    }
}
