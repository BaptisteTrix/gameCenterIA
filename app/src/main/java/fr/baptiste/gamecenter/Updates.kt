package fr.baptiste.gamecenter

const val SELF_APK_URL = "$RELEASE/GameCenterIA.apk"
const val VERSIONS_URL = "$RELEASE/versions.txt"

/** Un envoi sur GitHub : sa date (secondes) et son message. */
data class Change(val time: Long, val text: String)

/** Lit changelog.txt ; les notes de maintenance (CLAUDE.md, README) ne regardent pas le joueur. */
fun parseChangelog(text: String): List<Change> = text.lines().mapNotNull { line ->
    val time = line.substringBefore('|').toLongOrNull() ?: return@mapNotNull null
    val message = line.substringAfter('|').trim()
    if (message.isEmpty() || "CLAUDE.md" in message || "README" in message) null else Change(time, message)
}

/**
 * Nouveautés à montrer depuis la version vue la dernière fois ([seen], 0 : jamais).
 * La première fois, on montre celles des dernières 24 heures de la version installée.
 */
fun newChanges(changes: List<Change>, head: Long, seen: Long, max: Int = 12): List<Change> {
    val since = if (seen > 0) seen else head - 24 * 3600
    return changes.filter { it.time > since }.take(max)
}

/** Numéro publié par GitHub, sur une ligne « version N ». */
fun parseVersion(text: String): Long =
    text.lines().firstNotNullOfOrNull { Regex("version (\\d+)").matchEntire(it.trim()) }
        ?.groupValues?.get(1)?.toLong()
        ?: throw IllegalArgumentException("versions.txt illisible")
