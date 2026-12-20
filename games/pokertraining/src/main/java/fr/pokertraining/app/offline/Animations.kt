package fr.pokertraining.app.offline

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/** Des jetons (ou une carte) qui vont du milieu vers un siège, ou l'inverse. */
data class Flight(val id: Long, val seat: Int, val toPot: Boolean, val chips: Int, val card: Boolean, val delay: Int)

internal const val POT = -1

// les couleurs des jetons de l'affiche
private val CHIPS = listOf(Color(0xFFB3261E), Color(0xFF1F4E9E), Color(0xFF2E7D43), Color(0xFF1C1C1C), Color(0xFFD8A31A))

/** Note où se trouve le pot ou un joueur, pour savoir d'où partent les jetons. */
internal fun Modifier.anchor(anchors: MutableMap<Int, Offset>, key: Int) =
    onGloballyPositioned { anchors[key] = it.boundsInRoot().center }

/** Un jeton vu de dessus, avec ses encoches blanches. */
private fun DrawScope.chip(center: Offset, radius: Float, color: Color) {
    drawCircle(Color.Black.copy(alpha = .35f), radius, center + Offset(0f, radius * .25f))
    drawCircle(color, radius, center)
    val dash = (2 * PI * radius * .8f / 12).toFloat()
    drawCircle(Color(0xFFF5EBD5), radius * .8f, center, style = Stroke(radius * .3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))))
    drawCircle(Color(0xFFF5EBD5), radius * .45f, center, style = Stroke(radius * .1f))
}

/** Les vols en cours, dessinés par-dessus la table. */
@Composable
internal fun Flights(flights: List<Flight>, anchors: Map<Int, Offset>, onDone: (Flight) -> Unit) {
    flights.forEach { flight ->
        key(flight.id) {
            val progress = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(flight.delay.toLong())
                if (flight.card) Sounds.card() else Sounds.chips()
                progress.animateTo(1f, tween(if (flight.card) 380 else 700, easing = LinearEasing))
                onDone(flight)
            }
            Canvas(Modifier.fillMaxSize()) {
                val seat = anchors[flight.seat] ?: Offset(size.width / 2, size.height)
                val pot = anchors[POT] ?: Offset(size.width / 2, size.height / 4)
                val from = if (flight.toPot) seat else pot
                val to = if (flight.toPot) pot else seat
                // les jetons partent l'un après l'autre
                val gap = .1f
                for (k in 0 until flight.chips) {
                    val t = progress.value * (1 + gap * (flight.chips - 1)) - gap * k
                    if (t <= 0f || t >= 1f) continue
                    val e = FastOutSlowInEasing.transform(t)
                    val arc = sin(e * PI).toFloat() * (if (flight.card) 14 else 46).dp.toPx()
                    val at = from + (to - from) * e + Offset((k - flight.chips / 2f) * 3.dp.toPx(), -arc)
                    if (flight.card) rotate(e * 360f, at) {
                        val card = Size(18.dp.toPx(), 25.dp.toPx())
                        val corner = CornerRadius(3.dp.toPx())
                        val topLeft = at - Offset(card.width / 2, card.height / 2)
                        drawRoundRect(Color(0xFF6E1F2A), topLeft, card, corner)
                        drawRoundRect(Color(0xFFC9A455), topLeft, card, corner, style = Stroke(1.5.dp.toPx()))
                    } else chip(at, 10.dp.toPx(), CHIPS[(flight.seat + k) % CHIPS.size])
                }
            }
        }
    }
}

/** Petites piles de jetons : plus la somme est grosse (comptée en grosses blinds), plus elles montent. */
@Composable
internal fun ChipPile(amount: Int, bigBlind: Int, modifier: Modifier = Modifier) {
    val count = if (amount <= 0) 0 else (1 + amount / bigBlind).coerceAtMost(18)
    Canvas(modifier.size(52.dp, 36.dp)) {
        val radius = 8.dp.toPx()
        for (i in 0 until count) {
            val stack = i / 6
            val x = size.width / 2 + (listOf(0, -1, 1)[stack] * radius * 2.1f)
            val y = size.height - radius - (i % 6) * 3.dp.toPx()
            chip(Offset(x, y), radius, CHIPS[stack])
        }
    }
}

/** Une carte qui vient d'être retournée au milieu : elle grandit en se posant. */
@Composable
internal fun rememberArrival(fresh: Boolean, order: Int): Float {
    val progress = remember { Animatable(if (fresh) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (fresh) {
            delay(order * 160L)
            Sounds.card()
            progress.animateTo(1f, tween(320))
        }
    }
    return progress.value
}
