package fr.baptiste.gamecenter

private const val RELEASE = "https://github.com/BaptisteTrix/gameCenterIA/releases/download/latest"

/** [id] est aussi le nom de l'image : assets/images/<id>.jpg (ou .png, .webp). */
data class Game(
    val id: String,
    val title: String,
    val tagline: String,
    val packageName: String,
    val apkUrl: String,
    val colors: Pair<Long, Long>,
    val emoji: String,
)

val GAMES = listOf(
    Game("pokertraining", "PokerTraining", "Texas Hold'em à argent fictif",
        "fr.pokertraining.app", "$RELEASE/PokerTraining.apk", 0xFF0F6B46 to 0xFF052A1C, "♠️"),
    Game("lecomplice", "Le Complice", "Trouvez votre complice",
        "fr.famille.complice", "$RELEASE/LeComplice.apk", 0xFFB4541F to 0xFF3D1608, "🤝"),
    Game("nuitdeloups", "Nuit de Loups", "Le maître du jeu du Loup-Garou",
        "com.nuitdeloups",
        "https://github.com/BaptisteTrix/loupGarouGame/releases/download/latest/NuitDeLoups.apk",
        0xFF2C3F8F to 0xFF0A0F2B, "🐺"),
    Game("undercover", "Undercover", "Démasquez l'intrus",
        "fr.undercover.jeu", "$RELEASE/Undercover.apk", 0xFF5B2A86 to 0xFF160826, "🕵️"),
    Game("timesup", "Time's Up", "Faites deviner avant la fin du temps",
        "fr.timesup.game", "$RELEASE/TimesUp.apk", 0xFFC2275A to 0xFF420A1E, "⏳"),
)

/** Un téléphone en portrait a une colonne ; dès la largeur tablette, au moins deux. */
fun columnsFor(widthDp: Int): Int = if (widthDp < 600) 1 else maxOf(2, widthDp / 420)
