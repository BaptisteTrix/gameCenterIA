package fr.baptiste.gamecenter

const val SELF_APK_URL = "$RELEASE/GameCenterIA.apk"
const val VERSIONS_URL = "$RELEASE/versions.txt"

/** Un envoi sur GitHub : sa date (secondes), son message et la version qui l'a publié (null en local). */
data class Change(val time: Long, val text: String, val version: Int? = null)

/** Lit changelog.txt (« horodatage|version|message ») ; les notes de maintenance ne regardent pas le joueur. */
fun parseChangelog(text: String): List<Change> = text.lines().mapNotNull { line ->
    val parts = line.split('|', limit = 3)
    if (parts.size < 3) return@mapNotNull null
    val time = parts[0].toLongOrNull() ?: return@mapNotNull null
    val message = parts[2].trim()
    if (message.isEmpty() || "CLAUDE.md" in message || "README" in message) null
    else Change(time, message, parts[1].toIntOrNull())
}

/** Une version publiée et ce qu'elle apporte. */
data class PatchNote(val version: Int?, val time: Long, val changes: List<String>)

/** Les [count] dernières versions, de la plus récente à la plus ancienne. */
fun patchNotes(changes: List<Change>, count: Int = 3): List<PatchNote> =
    changes.groupBy { it.version }.entries
        .map { (version, list) -> PatchNote(version, list.maxOf { it.time }, list.map { it.text }) }
        .sortedByDescending { it.time }
        .take(count)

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
