package com.nuitdeloups.ui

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
 * Cadre de bois sculpté, d'un bord à l'autre de l'écran. Les coins (têtes de loup) gardent leurs
 * proportions ; la moulure entre deux coins est répétée autant de fois qu'il le faut.
 */
@Composable
fun WoodFrame() {
    val frame = ImageBitmap.imageResource(R.drawable.loups_cadre)
    // Arrondi des coins propre à chaque téléphone (connu à partir d'Android 12).
    val view = LocalView.current
    Canvas(Modifier.fillMaxSize()) {
        val source = frame.width
        val cornerSource = 200
        val edgeSource = source - 2 * cornerSource
        val corner = 54.dp.roundToPx()
        val scale = corner.toFloat() / cornerSource

        fun part(x: Int, y: Int, w: Int, h: Int, left: Int, top: Int, width: Int, height: Int) =
            drawImage(frame, IntOffset(x, y), IntSize(w, h), IntOffset(left, top), IntSize(width, height))

        val right = size.width.toInt() - corner
        val bottom = size.height.toInt() - corner
        val far = source - cornerSource

        fun repeats(length: Int) = (length / (edgeSource * scale)).roundToInt().coerceAtLeast(1)
        val across = right - corner
        repeat(repeats(across)) { i ->
            val from = corner + across * i / repeats(across)
            val to = corner + across * (i + 1) / repeats(across)
            part(cornerSource, 0, edgeSource, cornerSource, from, 0, to - from, corner)
            part(cornerSource, far, edgeSource, cornerSource, from, bottom, to - from, corner)
        }
        val down = bottom - corner
        repeat(repeats(down)) { i ->
            val from = corner + down * i / repeats(down)
            val to = corner + down * (i + 1) / repeats(down)
            part(0, cornerSource, cornerSource, edgeSource, 0, from, corner, to - from)
            part(far, cornerSource, cornerSource, edgeSource, right, from, corner, to - from)
        }
        part(0, 0, cornerSource, cornerSource, 0, 0, corner, corner)
        part(far, 0, cornerSource, cornerSource, right, 0, corner, corner)
        part(0, far, cornerSource, cornerSource, 0, bottom, corner, corner)
        part(far, far, cornerSource, cornerSource, right, bottom, corner, corner)

        val radius = if (Build.VERSION.SDK_INT >= 31) {
            view.rootWindowInsets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius?.toFloat() ?: 0f
        } else 0f
        if (radius > 0f) {
            // Le bord extérieur du cadre suit le contour de l'écran.
            val screen = RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius))
            val outside = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(0f, 0f, size.width, size.height))
                addRoundRect(screen)
            }
            drawPath(outside, Ink)
            drawPath(Path().apply { addRoundRect(screen) }, Ink, style = Stroke(5.dp.toPx()))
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
