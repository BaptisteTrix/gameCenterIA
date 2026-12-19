package fr.baptiste.gamecenter

const val SELF_APK_URL = "$RELEASE/GameCenterIA.apk"
const val VERSIONS_URL = "$RELEASE/versions.txt"

/** Numéro publié par GitHub, sur une ligne « version N ». */
fun parseVersion(text: String): Long =
    text.lines().firstNotNullOfOrNull { Regex("version (\\d+)").matchEntire(it.trim()) }
        ?.groupValues?.get(1)?.toLong()
        ?: throw IllegalArgumentException("versions.txt illisible")
