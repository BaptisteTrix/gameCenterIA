package fr.baptiste.gamecenter

const val SELF_APK_URL = "$RELEASE/GameCenterIA.apk"
const val VERSIONS_URL = "$RELEASE/versions.txt"

/** Ce que publie GitHub : le numéro du lanceur et l'empreinte SHA-256 de chaque APK de jeu. */
data class Versions(val launcher: Long, val hashes: Map<String, String>)

/** Format : une ligne « version N », puis les lignes de sha256sum. */
fun parseVersions(text: String): Versions {
    val lines = text.lines().map { it.trim().split(Regex("\\s+")) }.filter { it.size == 2 }
    val launcher = lines.firstOrNull { it[0] == "version" }?.get(1)?.toLongOrNull()
        ?: throw IllegalArgumentException("versions.txt illisible")
    return Versions(launcher, lines.filter { it[0] != "version" }.associate { it[1] to it[0] })
}

/** Nuit de Loups n'est pas listé : il a son propre dépôt et sa propre recherche de mise à jour. */
fun isOutdated(game: Game, installedHash: String, versions: Versions): Boolean {
    val published = versions.hashes[game.apkUrl.substringAfterLast('/')] ?: return false
    return published != installedHash
}
