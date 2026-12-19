package com.nuitdeloups.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.nuitdeloups.engine.Role

/** Illustration de chaque rôle : assets/loups_cartes/<RÔLE>.jpg. Sans image, le jeu montre l'emoji. */
object CardArt {
    fun load(context: Context): Map<Role, ImageBitmap> = Role.entries.mapNotNull { role ->
        runCatching {
            context.assets.open("loups_cartes/${role.name}.jpg").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()?.let { role to it.asImageBitmap() }
    }.toMap()
}

val LocalCards = compositionLocalOf<Map<Role, ImageBitmap>> { emptyMap() }
