package com.nuitdeloups.ui

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuitdeloups.engine.Camp
import com.nuitdeloups.engine.Role

private val Parchment = Color(0xFFF2EAD3)

private val nightColors = darkColorScheme(
    primary = Color(0xFFF2C48A), onPrimary = Color(0xFF2B1208),
    background = Color(0xFF1A0F0A), onBackground = Parchment,
    surface = Color(0xFF2B1810), onSurface = Parchment, surfaceContainerHigh = Color(0xFF2B1810),
    onSurfaceVariant = Color(0xFFDCC3A8), outline = Color(0xFFB5743F), error = Color(0xFFFF8A7A),
)
private val dayColors = nightColors.copy(
    primary = Color(0xFFFFCB72), background = Color(0xFF3A1D10),
    surface = Color(0xFF43210F), surfaceContainerHigh = Color(0xFF43210F),
)

@Composable
fun NightTheme(day: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (day) dayColors else nightColors, content = content)

fun campColor(camp: Camp) = when (camp) {
    Camp.VILLAGE -> Color(0xFFB5743F)
    Camp.LOUPS -> Color(0xFFC0392B)
    Camp.SOLITAIRE -> Color(0xFF8E5BC0)
}

@Composable
fun Title(text: String, modifier: Modifier = Modifier, size: Int = 30) = Text(
    text, modifier, color = MaterialTheme.colorScheme.primary,
    style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = size.sp, lineHeight = (size * 1.2f).sp),
)

/** Panneau translucide à liseré doré, posé sur le décor. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    edge: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.clip(shape).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
            .border(1.dp, edge, shape).padding(14.dp),
        content = content,
    )
}

@Composable
fun BigButton(text: String, enabled: Boolean = true, secondary: Boolean = false, onClick: () -> Unit) {
    val gold = MaterialTheme.colorScheme.primary
    val shape = SignShape
    val fill = if (secondary) Brush.verticalGradient(listOf(Color(0xFF6E3320), Color(0xFF431D0F)))
    else Brush.verticalGradient(listOf(Color(0xFFC0602F), Color(0xFF80301A)))
    Box(
        Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.45f)
            .shadow(if (secondary) 0.dp else 8.dp, shape).clip(shape).background(fill)
            .border(BorderStroke(2.dp, gold), shape)
            .clickable(enabled, onClick = onClick)
            .heightIn(min = 56.dp).padding(horizontal = 22.dp, vertical = 10.dp),
        Alignment.Center,
    ) {
        OneLine(
            text, color = Parchment,
            style = LocalTextStyle.current.copy(
                textAlign = TextAlign.Center, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp,
            ),
        )
    }
}

/** Texte qui rétrécit au besoin pour tenir sur une seule ligne. */
@Composable
fun OneLine(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    var scale by remember(text) { mutableFloatStateOf(1f) }
    var fits by remember(text) { mutableStateOf(false) }
    Text(
        text,
        modifier.drawWithContent { if (fits) drawContent() },
        color = color,
        maxLines = 1,
        softWrap = false,
        style = style.copy(fontSize = style.fontSize * scale, lineHeight = style.lineHeight * scale),
        onTextLayout = { if (it.didOverflowWidth && scale > 0.55f) scale *= 0.92f else fits = true },
    )
}

/** Médaillon rond : emoji d'un rôle ou numéro d'une place. */
@Composable
fun Medallion(text: String, color: Color, size: Int = 42, image: ImageBitmap? = null) {
    if (image != null) {
        val corners = RoundedCornerShape((size / 7).dp)
        Image(
            image, contentDescription = null,
            Modifier.size(size.dp).clip(corners).border(2.dp, Color(0xFF120A06), corners),
        )
        return
    }
    Box(
        Modifier.size(size.dp).clip(CircleShape)
            .background(Brush.radialGradient(listOf(color.copy(alpha = 0.75f), color.copy(alpha = 0.2f))))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), CircleShape),
        Alignment.Center,
    ) { Text(text, fontSize = (size * 0.48f).sp, color = Parchment) }
}

private val cardShape = RoundedCornerShape(22.dp)

/** Carte à jouer : dos tant que [role] est nul, face après retournement. */
@Composable
fun RoleCard(role: Role?, modifier: Modifier = Modifier) {
    val angle by animateFloatAsState(if (role == null) 0f else 180f, tween(550), label = "retournement")
    // Au retour, la face est retirée aussitôt pour ne pas montrer la carte au joueur suivant.
    val face = role != null && angle > 90f
    Box(
        modifier.graphicsLayer {
            rotationY = if (role == null) 0f else angle
            cameraDistance = 14f * density
        }.shadow(16.dp, cardShape).clip(cardShape),
    ) {
        if (face && role != null) CardFace(role, Modifier.graphicsLayer { rotationY = 180f })
        else CardBack()
    }
}

@Composable
private fun CardBack() {
    val gold = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF8A3520), Color(0xFF2B1208))))) {
        val r = size.width * 0.3f
        val center = Offset(size.width / 2, size.height * 0.45f)
        drawCircle(Brush.radialGradient(listOf(Color(0x66F6E7B0), Color.Transparent), center, r * 1.8f), r * 1.8f, center)
        drawCircle(Color(0xFFEFDC9A), r, center)
        wolf(Offset(center.x - r * 0.72f, center.y - r * 0.68f), r * 1.45f, Color(0xFF241008))
        val inset = 12.dp.toPx()
        drawRoundRect(
            gold.copy(alpha = 0.7f), Offset(inset, inset),
            androidx.compose.ui.geometry.Size(size.width - 2 * inset, size.height - 2 * inset),
            androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
            androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()),
        )
    }
}

@Composable
private fun CardFace(role: Role, modifier: Modifier) {
    val color = campColor(role.camp)
    Column(
        modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.9f), Color(0xFF2B1810), Color(0xFF140A06))))
            .padding(12.dp)
            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally,
    ) {
        val image = LocalCards.current[role]
        if (image != null) {
            val corners = RoundedCornerShape(18.dp)
            Image(
                image, contentDescription = null,
                Modifier.size(210.dp).clip(corners).border(5.dp, Color(0xFF120A06), corners),
            )
        } else {
            Box(
                Modifier.size(150.dp).background(Brush.radialGradient(listOf(Color(0xCCF6E7B0), Color.Transparent)), CircleShape),
                Alignment.Center,
            ) { Text(role.icon, fontSize = 72.sp) }
        }
        Title(role.label, size = 26)
        Text("Camp : ${role.camp.label}", color = Parchment, fontWeight = FontWeight.Bold)
        Text(role.description, color = Parchment, textAlign = TextAlign.Center, fontSize = 16.sp)
    }
}
