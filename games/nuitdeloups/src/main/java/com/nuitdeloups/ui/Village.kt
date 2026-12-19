package com.nuitdeloups.ui

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import android.os.Build
import android.view.RoundedCorner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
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

/**
 * Cadre de bois sculpté qui suit le contour de l'écran : la moulure est courbée le long des coins
 * arrondis du téléphone, avec une tête de loup dans chacun.
 */
@Composable
fun WoodFrame() {
    val frame = ImageBitmap.imageResource(R.drawable.loups_cadre)
    // Un morceau de moulure droite, répété et déformé le long du contour.
    val strip = remember(frame) { Bitmap.createBitmap(frame.asAndroidBitmap(), 200, 0, frame.width - 400, 98) }
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG) }
    val view = LocalView.current
    Canvas(Modifier.fillMaxSize()) {
        val screenRadius = if (Build.VERSION.SDK_INT >= 31) {
            view.rootWindowInsets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius?.toFloat() ?: 0f
        } else 0f
        val thick = 26.dp.toPx()
        val radius = screenRadius.coerceAtLeast(30.dp.toPx())
        val w = size.width
        val h = size.height
        val flatX = w - 2 * radius
        val flatY = h - 2 * radius
        val arc = radius * PI.toFloat() / 2
        val perimeter = 2 * flatX + 2 * flatY + 4 * arc

        /** Écrit en [out] le point du bord extérieur puis celui du bord intérieur, à la distance [s]. */
        fun edge(s: Float, out: FloatArray, outer: Int, inner: Int) {
            var d = s
            fun put(x: Float, y: Float, nx: Float, ny: Float) {
                out[outer] = x; out[outer + 1] = y
                out[inner] = x + nx * thick; out[inner + 1] = y + ny * thick
            }
            fun turn(cx: Float, cy: Float, start: Float) {
                val angle = start + d / radius
                put(cx + radius * cos(angle), cy + radius * sin(angle), -cos(angle), -sin(angle))
            }
            val half = PI.toFloat() / 2
            if (d <= flatX) return put(radius + d, 0f, 0f, 1f)
            d -= flatX
            if (d <= arc) return turn(w - radius, radius, -half)
            d -= arc
            if (d <= flatY) return put(w, radius + d, -1f, 0f)
            d -= flatY
            if (d <= arc) return turn(w - radius, h - radius, 0f)
            d -= arc
            if (d <= flatX) return put(w - radius - d, h, 0f, -1f)
            d -= flatX
            if (d <= arc) return turn(radius, h - radius, half)
            d -= arc
            if (d <= flatY) return put(0f, h - radius - d, 1f, 0f)
            d -= flatY
            turn(radius, radius, 2 * half)
        }

        // Ce qui dépasse de l'arrondi reste sombre.
        val screen = RoundRect(0f, 0f, w, h, CornerRadius(radius))
        drawPath(
            Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(0f, 0f, w, h))
                addRoundRect(screen)
            },
            Ink,
        )

        val length = strip.width * thick / strip.height
        val tiles = (perimeter / length).roundToInt().coerceAtLeast(1)
        val columns = 48
        val row = (columns + 1) * 2
        val mesh = FloatArray(row * 2)
        drawIntoCanvas { canvas ->
            for (tile in 0 until tiles) {
                for (i in 0..columns) {
                    val s = perimeter * (tile + i.toFloat() / columns) / tiles
                    edge(s.coerceAtMost(perimeter), mesh, 2 * i, row + 2 * i)
                }
                canvas.nativeCanvas.drawBitmapMesh(strip, columns, 1, mesh, 0, null, 0, paint)
            }
        }
        drawPath(Path().apply { addRoundRect(screen) }, Ink, style = Stroke(3.dp.toPx()))

        // Les têtes de loup, découpées dans les coins de l'image, posées sur l'arrondi.
        val head = 21.dp.toPx()
        val inward = radius - (radius - thick) * 0.7071f
        val source = 72
        val near = 80
        val farX = frame.width - 80
        val farY = frame.height - 78
        for ((from, to) in listOf(
            IntOffset(near, 78) to Offset(inward, inward),
            IntOffset(farX, 78) to Offset(w - inward, inward),
            IntOffset(near, farY) to Offset(inward, h - inward),
            IntOffset(farX, farY) to Offset(w - inward, h - inward),
        )) {
            clipPath(Path().apply { addOval(Rect(to, head)) }) {
                drawImage(
                    frame,
                    IntOffset(from.x - source, from.y - source), IntSize(2 * source, 2 * source),
                    IntOffset((to.x - head).roundToInt(), (to.y - head).roundToInt()),
                    IntSize((2 * head).roundToInt(), (2 * head).roundToInt()),
                )
            }
            drawCircle(Ink, head, to, style = Stroke(3.dp.toPx()))
            drawCircle(Color(0xFFD9915A), head - 2.dp.toPx(), to, style = Stroke(1.dp.toPx()))
        }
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
