package fr.pokertraining.app.offline

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** La langue choisie à l'accueil du jeu (français par défaut). */
object Lang {
    var english by mutableStateOf(false)
}

fun tr(french: String, english: String): String = if (Lang.english) english else french
