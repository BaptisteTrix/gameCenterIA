package fr.baptiste.gamecenter

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import kotlin.random.Random

// Couleurs reprises de l'icône.
val Green = Color(0xFF1C5443)
val DeepGreen = Color(0xFF0C2E2A)
val Navy = Color(0xFF0D1F33)
val Gold = Color(0xFFD8B25A)
val LightGold = Color(0xFFF7E3A1)
val DarkGold = Color(0xFF8F6A28)
val Cream = Color(0xFFF5ECD2)
val Ruby = Color(0xFFC0332F)

val GoldBrush = Brush.linearGradient(listOf(LightGold, Gold, DarkGold, Gold, LightGold))

/** Fond de l'icône : vert étoilé, double filet doré et volutes dans les coins. */
@Composable
fun Background() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(
            Brush.radialGradient(
                listOf(Green, DeepGreen, Navy),
                center = Offset(size.width / 2, size.height * 0.25f),
                radius = size.height * 0.8f,
            )
        )
        // Graine fixe : les étoiles ne bougent pas d'un affichage à l'autre.
        val random = Random(7)
        repeat(45) {
            val at = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
            val radius = (2 + random.nextFloat() * 5).dp.toPx()
            // Tirées même quand on ne les dessine pas, pour que les autres étoiles ne bougent pas.
            val color = LightGold.copy(alpha = 0.25f + random.nextFloat() * 0.45f)
            val corner = at.x > size.width * 0.85f && at.y > size.height * 0.88f
            if (!corner) sparkle(at, radius, color)
        }
    }
}

/** Cadre posé autour de l'écran. */
@Composable
fun Frame() {
    val view = LocalView.current
    Canvas(Modifier.fillMaxSize()) {
        // En plein écran, le cadre suit l'arrondi des coins du téléphone (connu dès Android 12).
        val screen = if (Build.VERSION.SDK_INT >= 31) {
            view.rootWindowInsets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius?.toFloat() ?: 0f
        } else 0f
        fun line(inset: Float, width: Float) = drawRoundRect(
            GoldBrush,
            topLeft = Offset(inset, inset),
            size = Size(size.width - 2 * inset, size.height - 2 * inset),
            cornerRadius = CornerRadius(maxOf(18.dp.toPx(), screen - inset)),
            style = Stroke(width),
        )
        line(4.dp.toPx(), 2.5.dp.toPx())
        line(9.dp.toPx(), 1.dp.toPx())
        for (x in listOf(1f, -1f)) for (y in listOf(1f, -1f)) scale(x, y) { flourish() }
    }
}

/** Volute du coin haut gauche ; les autres coins sont obtenus par symétrie. */
private fun DrawScope.flourish() {
    val u = 1.dp.toPx()
    val path = Path().apply {
        moveTo(12 * u, 58 * u)
        cubicTo(12 * u, 34 * u, 34 * u, 40 * u, 27 * u, 49 * u)
        cubicTo(23 * u, 53 * u, 18 * u, 47 * u, 22 * u, 44 * u)
        moveTo(58 * u, 12 * u)
        cubicTo(34 * u, 12 * u, 40 * u, 34 * u, 49 * u, 27 * u)
        cubicTo(53 * u, 23 * u, 47 * u, 18 * u, 44 * u, 22 * u)
        moveTo(12 * u, 32 * u)
        cubicTo(14 * u, 18 * u, 18 * u, 14 * u, 32 * u, 12 * u)
    }
    drawPath(path, Gold, style = Stroke(1.5f * u, cap = StrokeCap.Round))
}

private fun DrawScope.sparkle(at: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(at.x, at.y - r)
        quadraticTo(at.x, at.y, at.x + r, at.y)
        quadraticTo(at.x, at.y, at.x, at.y + r)
        quadraticTo(at.x, at.y, at.x - r, at.y)
        quadraticTo(at.x, at.y, at.x, at.y - r)
    }
    drawPath(path, color)
}

/** Filet doré avec un rubis au milieu. */
@Composable
fun Divider() {
    Canvas(Modifier.width(220.dp).height(14.dp)) {
        val middle = center
        val gem = 6.dp.toPx()
        drawLine(Brush.horizontalGradient(listOf(Color.Transparent, Gold)), Offset(0f, middle.y), Offset(middle.x - 2 * gem, middle.y), 1.5.dp.toPx())
        drawLine(Brush.horizontalGradient(listOf(Gold, Color.Transparent), startX = middle.x + 2 * gem, endX = size.width), Offset(middle.x + 2 * gem, middle.y), Offset(size.width, middle.y), 1.5.dp.toPx())
        drawCircle(Gold, gem)
        drawCircle(Ruby, gem * 0.65f)
    }
}

/** Cadre d'affiche : or, liseré bleu nuit, puis filet doré. */
fun Modifier.goldFrame(): Modifier {
    val outer = RoundedCornerShape(20.dp)
    return this
        .drawBehind { drawRoundRect(Navy, cornerRadius = CornerRadius(20.dp.toPx())) }
        .border(3.dp, GoldBrush, outer)
        .padding(6.dp)
        .border(1.dp, Gold, RoundedCornerShape(14.dp))
        .padding(1.dp)
        .clip(RoundedCornerShape(13.dp))
}
