package fr.pokertraining.app.offline

import kotlin.math.roundToInt
import kotlin.random.Random

/** Ce que voit un joueur au moment de parler : ses cartes et la table, jamais celles des autres. */
data class Spot(
    val hole: List<Card>,
    val board: List<Card>,
    val opponents: Int,
    val pot: Int,
    val toCall: Int,
    val currentBet: Int,
    val bigBlind: Int,
    val canRaise: Boolean,
    val minRaiseTo: Int,
    val maxRaiseTo: Int,
)

fun Game.spot(i: Int): Spot = Spot(
    seats[i].hole.toList(), board.toList(), seats.count { !it.folded } - 1, pot, toCall(i), currentBet,
    bigBlind, canRaise(i), minRaiseTo(i), maxRaiseTo(i),
)

data class Advice(val equity: Double, val action: Action, val text: String)

object Bot {
    /** Chances de gagner (partages comptés au prorata) contre des mains inconnues, par tirages au hasard. */
    fun equity(hole: List<Card>, board: List<Card>, opponents: Int, random: Random, draws: Int = 600): Double {
        val rest = (fullDeck() - hole.toSet() - board.toSet()).toMutableList()
        var won = 0.0
        val needed = 5 - board.size + 2 * opponents
        repeat(draws) {
            for (k in 0 until needed) {
                val j = k + random.nextInt(rest.size - k)
                val t = rest[k]; rest[k] = rest[j]; rest[j] = t
            }
            val full = board + rest.subList(0, 5 - board.size)
            val mine = Hands.score(hole + full)
            var beaten = false
            var ties = 1
            var at = 5 - board.size
            for (o in 0 until opponents) {
                val theirs = Hands.score(full + rest[at] + rest[at + 1])
                at += 2
                if (theirs > mine) { beaten = true; break }
                if (theirs == mine) ties++
            }
            if (!beaten) won += 1.0 / ties
        }
        return won / draws
    }

    fun decide(spot: Spot, level: Level, random: Random): Action {
        val raw = equity(spot.hole, spot.board, spot.opponents, random, if (level == Level.EASY) 200 else 700)
        val noise = when (level) { Level.EASY -> 0.18; Level.MEDIUM -> 0.07; Level.HARD -> 0.02 }
        val bluff = when (level) { Level.EASY -> 0.02; Level.MEDIUM -> 0.05; Level.HARD -> 0.09 }
        val eq = (raw + (random.nextDouble() * 2 - 1) * noise).coerceIn(0.0, 1.0)
        return choose(spot, eq, level, random.nextDouble() < bluff, random.nextDouble())
    }

    private fun choose(spot: Spot, equity: Double, level: Level, bluff: Boolean, mood: Double, limp: Boolean = true): Action {
        // une grosse mise en face annonce en général une bonne main
        val pressure = spot.toCall.toDouble() / (spot.pot + 1)
        val caution = when (level) { Level.EASY -> 0.0; Level.MEDIUM -> 0.12; Level.HARD -> 0.2 }
        val eq = equity * (1 - caution * minOf(1.0, pressure))
        val strength = eq * (spot.opponents + 1) // 1 = une main moyenne
        val value = strength > 1.55 && eq > 0.38 || eq > 0.8
        val aggression = when (level) { Level.EASY -> 0.25; Level.MEDIUM -> 0.6; Level.HARD -> 0.8 }

        fun raise(fraction: Double): Action {
            val base = spot.currentBet + (fraction * (spot.pot + spot.toCall)).roundToInt()
            val to = if (eq > 0.88 && mood < 0.3) spot.maxRaiseTo else base
            return Action.Raise(to.coerceIn(spot.minRaiseTo, spot.maxRaiseTo))
        }

        if (spot.canRaise && (value && mood < aggression || bluff && spot.toCall <= spot.pot / 2)) {
            return raise(if (eq > 0.7) 0.85 else 0.55)
        }
        if (spot.toCall == 0) return Action.Check
        val odds = spot.toCall.toDouble() / (spot.pot + spot.toCall)
        val margin = when (level) { Level.EASY -> 0.6; Level.MEDIUM -> 0.95; Level.HARD -> 1.05 }
        val cheap = limp && spot.toCall <= spot.bigBlind && strength > (if (level == Level.EASY) 0.5 else 0.85)
        return if (eq >= odds * margin && (strength > 0.75 || level == Level.EASY) || cheap || value) Action.Call
        else Action.Fold
    }

    /** Le conseil affiché au joueur : sans hasard dans le choix, avec les chances de gagner. */
    fun advise(spot: Spot, random: Random = Random.Default): Advice {
        val equity = equity(spot.hole, spot.board, spot.opponents, random, 3000)
        val action = choose(spot, equity, Level.HARD, bluff = false, mood = 0.5, limp = false)
        val verb = when (action) {
            Action.Fold -> tr("te coucher", "fold")
            Action.Check -> tr("checker", "check")
            Action.Call -> tr("suivre (${spot.toCall})", "call (${spot.toCall})")
            is Action.Raise -> if (spot.currentBet == 0) tr("miser ${action.to}", "bet ${action.to}") else tr("relancer à ${action.to}", "raise to ${action.to}")
        }
        val odds = if (spot.toCall == 0) "" else
            (100.0 * spot.toCall / (spot.pot + spot.toCall)).roundToInt().let { tr(" Il faut $it % pour suivre.", " You need $it% to call.") }
        return Advice(equity, action, (equity * 100).roundToInt().let { tr("Environ $it % de gagner.$odds Je te conseille de $verb.", "About $it% to win.$odds I suggest you $verb.") })
    }
}
