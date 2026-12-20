package fr.baptiste.gamecenter

import android.app.Activity
import kotlin.random.Random

const val RELEASE = "https://github.com/BaptisteTrix/gameCenterIA/releases/download/latest"

/** [id] est aussi le nom de l'image : assets/images/<id>.jpg (ou .png, .webp). */
data class Game(
    val id: String,
    val title: String,
    val activity: Class<out Activity>,
    val colors: Pair<Long, Long>,
    val emoji: String,
)

val GAMES = listOf(
    Game("pokertraining", "PokerTraining", fr.pokertraining.app.MainActivity::class.java, 0xFF0F6B46 to 0xFF052A1C, "♠️"),
    Game("lecomplice", "Le Complice", fr.famille.complice.MainActivity::class.java, 0xFFB4541F to 0xFF3D1608, "🤝"),
    Game("nuitdeloups", "Loups-Garous", com.nuitdeloups.MainActivity::class.java, 0xFF2C3F8F to 0xFF0A0F2B, "🐺"),
    Game("undercover", "Undercover", fr.undercover.jeu.MainActivity::class.java, 0xFF5B2A86 to 0xFF160826, "🕵️"),
    Game("timesup", "Time's Up", fr.timesup.game.MainActivity::class.java, 0xFFC2275A to 0xFF420A1E, "⏳"),
    Game("labombe", "La Bombe", fr.gamecenter.bombe.MainActivity::class.java, 0xFFE0581C to 0xFF2A0D06, "💣"),
    Game("lefaussaire", "Le Faussaire", fr.gamecenter.faussaire.MainActivity::class.java, 0xFF2F5D8A to 0xFF101C2E, "🎨"),
)

/**
 * Affiche à montrer pour le jeu [id] parmi [files]. Un jeu peut en avoir plusieurs, nommées <id>_1,
 * <id>_2… : [turn] fait défiler la suivante.
 */
fun pickImage(files: List<String>, id: String, turn: Int): String? {
    val own = files.filter {
        val name = it.substringBeforeLast('.')
        name == id || name.substringBeforeLast('_') == id
    }.sorted()
    return if (own.isEmpty()) null else own[turn.mod(own.size)]
}

/** Thèmes d'Undercover : 1 bal masqué, 2 dossier secret, 3 train de nuit. */
const val UNDERCOVER_THEMES = 3

/** Thème à montrer : [choice] s'il est fixé (1 à 3), sinon un autre que [previous], au hasard. */
fun nextLook(previous: Int, choice: Int, random: Random = Random.Default): Int =
    if (choice in 1..UNDERCOVER_THEMES) choice
    else (1..UNDERCOVER_THEMES).filter { it != previous }.random(random)
