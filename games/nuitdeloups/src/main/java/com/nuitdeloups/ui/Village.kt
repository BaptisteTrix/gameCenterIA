package com.nuitdeloups.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuitdeloups.R

private val Ink = Color(0xFF1E0E07)

/** Bouton aux bouts en pointe, comme une enseigne de bois. */
val SignShape = GenericShape { size, _ ->
    val tip = size.height * 0.28f
    moveTo(tip, 0f)
    lineTo(size.width - tip, 0f)
    lineTo(size.width, size.height / 2)
    lineTo(size.width - tip, size.height)
    lineTo(tip, size.height)
    lineTo(0f, size.height / 2)
    close()
}

/** La place du village. Assombrie hors de l'accueil pour que le texte reste lisible. */
@Composable
fun Village(day: Boolean, hero: Boolean) {
    Box(Modifier.fillMaxSize().background(Ink)) {
        Image(
            painterResource(R.drawable.loups_village),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        val shade = when {
            hero -> Brush.verticalGradient(0f to Color(0x55000000), 0.3f to Color.Transparent, 0.65f to Color.Transparent, 1f to Color(0x99000000))
            day -> Brush.verticalGradient(listOf(Color(0x995A2410), Color(0xB32A1208)))
            else -> Brush.verticalGradient(listOf(Color(0xC20C0A1C), Color(0xD9100806)))
        }
        Box(Modifier.fillMaxSize().background(shade))
    }
}

/** Grand titre de l'accueil : lettres cuivrées cernées de brun. */
@Composable
fun HeroTitle(text: String) {
    val style = MaterialTheme.typography.displayLarge.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Black,
        fontSize = 58.sp,
        lineHeight = 56.sp,
        textAlign = TextAlign.Center,
    )
    Box(contentAlignment = Alignment.Center) {
        Text(text, style = style.copy(color = Ink, drawStyle = Stroke(width = 26f)))
        Text(
            text,
            style = style.copy(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE9C4), Color(0xFFD9915A))),
                shadow = Shadow(Color(0xAA000000), Offset(0f, 8f), 12f),
            ),
        )
    }
}
