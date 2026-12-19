package fr.timesup.game.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot

// Couleurs reprises de l'affiche du jeu.
val Yellow = Color(0xFFFFD21F)
val LightYellow = Color(0xFFFFDF52)
val Red = Color(0xFFD8342A)
val Ink = Color(0xFF1B120C)

val InkBorder = BorderStroke(3.dp, Ink)

/** Fond « cadran » : anneaux concentriques et, si [ticks] n'est pas nul, graduations de chronomètre. */
@Composable
fun Cadran(base: Color = Yellow, ring: Color = LightYellow, ticks: Color? = Red) {
    Canvas(Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, 270.dp.toPx())
        val step = 32.dp.toPx()
        drawRect(base)
        var radius = hypot(size.width, size.height)
        radius -= radius % (2 * step)
        while (radius > 0) {
            drawCircle(ring, radius, center)
            drawCircle(base, radius - step, center)
            radius -= 2 * step
        }
        if (ticks == null) return@Canvas
        val outer = size.width.coerceAtMost(600.dp.toPx()) * 0.66f
        for (i in 0..20) {
            val major = i % 5 == 0
            val length = if (major) 34.dp.toPx() else 18.dp.toPx()
            rotate(-90f + i * 9f, center) {
                drawLine(
                    ticks,
                    Offset(center.x, center.y - outer),
                    Offset(center.x, center.y - outer + length),
                    strokeWidth = if (major) 10.dp.toPx() else 4.dp.toPx(),
                )
            }
        }
    }
}

/** Ombre pleine décalée vers le bas, comme dans une bande dessinée. */
fun Modifier.inkShadow(corner: Dp, depth: Dp = 6.dp): Modifier = drawBehind {
    translate(top = depth.toPx()) {
        drawRoundRect(Ink, cornerRadius = CornerRadius(corner.toPx()))
    }
}

/** Bouton rouge principal. Désactivé, il reste opaque pour que l'ombre ne transparaisse pas. */
@Composable
fun redButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = Red,
    contentColor = Color.White,
    disabledContainerColor = Color(0xFFE9928C),
    disabledContentColor = Color.White,
)

/** Bouton blanc secondaire. */
@Composable
fun whiteButtonColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
    containerColor = Color.White,
    contentColor = Ink,
    disabledContainerColor = Color(0xFFFFF0B8),
    disabledContentColor = Ink.copy(alpha = 0.4f),
)

/** Titre blanc cerné de noir. */
@Composable
fun OutlinedTitle(text: String, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black, fontSize = 48.sp)
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val stroke = style.copy(color = Ink, drawStyle = Stroke(width = 22f))
        Text(text, style = stroke, textAlign = TextAlign.Center)
        Text(text, style = style, color = Color.White, textAlign = TextAlign.Center)
    }
}
