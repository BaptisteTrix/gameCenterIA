package fr.gamecenter.faussaire

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gamecenter.reglages.Joueurs

// Atelier d'artiste : papier crème, encre, touches de vermillon.
// Style « carnet de croquis » : page quadrillée, spirale, scotch, feutres de couleur.
private val Paper = Color(0xFFFBF8F1)
private val Grid = Color(0xFFDCE2EA)
private val Sheet = Color(0xFFFFFEFA)
private val Ink = Color(0xFF23252B)
private val Soft = Color(0xFF6E6A62)
private val Vermilion = Color(0xFFE25A55)
private val Leaf = Color(0xFF5BB04A)
private val Sky = Color(0xFF4A86D0)
private val Peach = Color(0xFFF6D9B4)
private val Rule = Ink.copy(alpha = .75f)
private val Hand = FontFamily(Font(R.font.patrick_hand))

/** Une couleur d'encre par joueur. */
val INKS = listOf(
    Color(0xFFD2463C), Color(0xFF2F5D8A), Color(0xFF3C8D4F), Color(0xFFE09A1E), Color(0xFF8A3FA0),
    Color(0xFF1F9E9A), Color(0xFFB0537A), Color(0xFF6B4E2E), Color(0xFF4A4A4A), Color(0xFF5B6CD6),
)

private fun inkOf(i: Int) = INKS[i % INKS.size]

@Composable
fun ForgeryApp(vm: ForgeryViewModel, onExit: () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Sky, onPrimary = Sheet, background = Paper, surface = Sheet, onSurface = Ink, secondary = Vermilion),
        typography = Typography().let { t ->
            Typography(
                bodyLarge = t.bodyLarge.copy(fontFamily = Hand, fontSize = 18.sp), bodyMedium = t.bodyMedium.copy(fontFamily = Hand, fontSize = 17.sp),
                labelLarge = t.labelLarge.copy(fontFamily = Hand, fontSize = 17.sp), titleLarge = t.titleLarge.copy(fontFamily = Hand),
                headlineSmall = t.headlineSmall.copy(fontFamily = Hand), bodySmall = t.bodySmall.copy(fontFamily = Hand),
            )
        },
    ) {
        val version = vm.version
        BackHandler { if (vm.phase == Phase.SETUP) onExit() else vm.menu() }
        Box(Modifier.fillMaxSize()) {
            Notebook()
            Box(Modifier.fillMaxSize().safeDrawingPadding().padding(start = 40.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)) {
                // Sur tablette, le contenu reste à une largeur confortable, centré sur la feuille.
                Box(Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxSize()) {
                key(version) {
                    when (vm.phase) {
                        Phase.SETUP -> Setup(vm, onExit)
                        Phase.DEAL -> Deal(vm)
                        Phase.DRAW -> if (vm.onPhone) PhoneDrawing(vm) else PaperDrawing(vm)
                        Phase.VOTE -> Vote(vm)
                        Phase.GUESS -> Guess(vm)
                        Phase.RESULT -> Result(vm)
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun Title(text: String, size: Int = 30, color: Color = Ink) =
    Text(text, color = color, fontSize = (size * 1.1f).sp, fontFamily = Hand, textAlign = TextAlign.Center, lineHeight = (size * 1.2f).sp)

@Composable
private fun Big(text: String, modifier: Modifier = Modifier, color: Color = Sky, enabled: Boolean = true, onClick: () -> Unit) =
    Marker(text, modifier.fillMaxWidth(), if (enabled) color else Color(0xFFBDB8AE), enabled, onClick)

/** Bouton colorié au feutre : hachures, contour d'encre, petite ombre décalée. */
@Composable
private fun Marker(text: String, modifier: Modifier, color: Color, enabled: Boolean, onClick: () -> Unit) {
    val dark = Color(color.red * .62f, color.green * .62f, color.blue * .62f)
    Box(
        modifier.heightIn(min = 60.dp).clickable(enabled = enabled, onClick = onClick).drawBehind {
            val r = CornerRadius(14.dp.toPx())
            val off = 4.dp.toPx()
            drawRoundRect(dark.copy(alpha = .5f), Offset(off, off), Size(size.width - off, size.height - off), r)
            val body = Size(size.width - off, size.height - off)
            drawRoundRect(color, Offset.Zero, body, r)
            // hachures plus claires, comme un coloriage rapide
            clipRect(right = body.width, bottom = body.height) {
                var x = -body.height
                while (x < body.width) {
                    drawLine(Color.White.copy(alpha = .16f), Offset(x, body.height), Offset(x + body.height, 0f), 2.dp.toPx())
                    x += 9.dp.toPx()
                }
            }
            drawRoundRect(dark, Offset.Zero, body, r, style = Stroke(2.5.dp.toPx()))
        }.padding(end = 4.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, color = Color.White, fontSize = 25.sp, fontFamily = Hand, textAlign = TextAlign.Center,
            style = LocalTextStyle.current.copy(shadow = Shadow(dark, Offset(2f, 2f), 2f)),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun Outline(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    OutlinedButton(
        onClick, modifier.fillMaxWidth().heightIn(min = 50.dp), shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, Rule), colors = ButtonDefaults.outlinedButtonColors(containerColor = Sheet.copy(alpha = .8f)),
    ) {
        Text(text, color = Ink, fontSize = 20.sp, fontFamily = Hand, textAlign = TextAlign.Center)
    }

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().background(Sheet.copy(alpha = .88f), RoundedCornerShape(16.dp)).border(2.dp, Rule, RoundedCornerShape(16.dp)).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    content = content,
)

@Composable
private fun <T> Choices(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) =
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val on = value == selected
            OutlinedButton(
                { onSelect(value) }, Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = if (on) Sky else Color.Transparent, contentColor = if (on) Sheet else Ink),
                border = BorderStroke(2.dp, if (on) Sky else Rule),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) { Text(label, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
        }
    }

/** Le haut et le bas d'une liste qui défile s'estompent au lieu d'être coupés net sous le décor. */
private fun Modifier.fadeEdges(edge: Dp = 22.dp) = graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
    drawContent()
    val f = (edge.toPx() / size.height).coerceIn(0f, .5f)
    drawRect(Brush.verticalGradient(0f to Color.Transparent, f to Color.Black, 1f - f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
}

@Composable
private fun Dot(i: Int, size: Int = 14) = Box(Modifier.size(size.dp).background(inkOf(i), CircleShape))

// ---------------------------------------------------------------- préparation

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Setup(vm: ForgeryViewModel, onExit: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var rules by remember { mutableStateOf(false) }
    val context = LocalContext.current
    fun add() {
        val name = input.trim()
        if (name.isNotEmpty() && vm.names.none { it.equals(name, true) } && vm.names.size < 10) vm.names.add(name)
        input = ""
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).fadeEdges().verticalScroll(rememberScrollState()).padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onExit) { Text("←", fontSize = 24.sp, color = Ink) }
                Spacer(Modifier.weight(1f))
                TextButton({ rules = true }) { Text("Règles", color = Vermilion) }
            }
            Title("Le Faussaire", 40)
            Text("Tout le monde dessine le mot secret… sauf un imposteur qui ne le connaît pas.",
                color = Soft, textAlign = TextAlign.Center, fontStyle = FontStyle.Italic, modifier = Modifier.fillMaxWidth())
            Card {
                Title("On dessine…", 20)
                Choices(listOf(true to "📱 Sur le téléphone", false to "✏️ Sur papier"), vm.onPhone) { vm.onPhone = it }
                Text(
                    if (vm.onPhone) "Chacun trace son trait sur l'écran, à son tour, chacun avec sa couleur."
                    else "Sortez une feuille et un crayon : le téléphone distribue le mot et donne le tour de chacun.",
                    color = Soft, fontSize = 13.sp,
                )
                Title("Tours de dessin", 20)
                Choices(listOf(1 to "1 trait", 2 to "2 traits", 3 to "3 traits"), vm.rounds) { vm.rounds = it }
                Text("Nombre de traits par joueur.", color = Soft, fontSize = 13.sp)
            }
            Card {
                Title("Joueurs (${vm.names.size})", 20)
                val usual = remember { Joueurs.load(context) }
                if (usual.isNotEmpty() && usual != vm.names.toList()) TextButton({ vm.names.clear(); vm.names.addAll(usual.take(10)) }) {
                    Text("👥 Joueurs habituels : " + usual.take(4).joinToString(", ") + if (usual.size > 4) "…" else "", color = Vermilion)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        input, { input = it.take(16) }, Modifier.weight(1f), singleLine = true, placeholder = { Text("Prénom") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { add() }),
                    )
                    Button(::add, shape = RoundedCornerShape(12.dp)) { Text("+", fontSize = 22.sp) }
                }
                vm.names.forEachIndexed { i, name ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Dot(i)
                        Text(name, fontSize = 18.sp, modifier = Modifier.weight(1f))
                        val score = vm.scores[name]
                        if (score != null && score > 0) Text("$score pt", color = Soft)
                        TextButton({ vm.names.removeAt(i) }) { Text("✕", color = Vermilion) }
                    }
                }
                if (vm.scores.values.any { it > 0 }) TextButton(vm::resetScores) { Text("Remettre les points à zéro", color = Soft) }
            }
            Card {
                Title("Catégories", 20)
                Text("Touche une catégorie pour la cocher (bleue ✓) ou la retirer.", color = Soft, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Words.CATEGORIES.keys.forEach { c ->
                        val on = c in vm.categories
                        // Cochée : pleine, couleur encre, avec ✓. Décochée : juste contour pointillé gris.
                        FilterChip(
                            on, { if (on) vm.categories.remove(c) else vm.categories.add(c) },
                            label = { Text(if (on) "✓ $c" else c, fontSize = 17.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent, labelColor = Soft,
                                selectedContainerColor = Sky, selectedLabelColor = Sheet,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = on, borderColor = Soft.copy(alpha = .55f), selectedBorderColor = Ink, borderWidth = 1.5.dp, selectedBorderWidth = 2.dp,
                            ),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val missing = 3 - vm.names.size
        Big(
            when {
                missing > 0 -> "Encore $missing joueur(s)"
                vm.categories.isEmpty() -> "Choisissez une catégorie"
                else -> "Distribuer le mot 🎨"
            },
            enabled = missing <= 0 && vm.categories.isNotEmpty(),
        ) { vm.start() }
    }
    if (rules) AlertDialog(
        onDismissRequest = { rules = false },
        confirmButton = { TextButton({ rules = false }) { Text("Compris") } },
        title = { Text("Règles du Faussaire") },
        text = {
            Text(
                "• Le téléphone passe de main en main : chacun découvre en secret le mot à dessiner. Un joueur, le Faussaire, " +
                    "ne voit que la catégorie.\n" +
                    "• À tour de rôle, chacun ajoute UN seul trait au même dessin, sans lever le doigt (ou le crayon).\n" +
                    "• Le but : montrer qu'on connaît le mot, sans trop aider le Faussaire. Lui doit faire semblant !\n" +
                    "• À la fin, discutez puis désignez ensemble le suspect.\n" +
                    "• Démasqué, le Faussaire peut encore gagner en devinant le mot.\n" +
                    "• Points : 2 au Faussaire s'il gagne, sinon 1 à chacun des autres.",
            )
        },
    )
}

// ---------------------------------------------------------------- distribution

@Composable
private fun Deal(vm: ForgeryViewModel) {
    val g = vm.game ?: return
    val i = vm.dealing
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Joueur ${i + 1} / ${g.names.size}", color = Soft)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Dot(i, 20); Title(g.names[i], 36)
        }
        Box(
            Modifier.weight(1f).fillMaxWidth().background(Sheet, RoundedCornerShape(22.dp))
                .border(2.dp, if (vm.shown) inkOf(i) else Rule, RoundedCornerShape(22.dp)).padding(24.dp),
            Alignment.Center,
        ) {
            if (!vm.shown) Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🎨", fontSize = 70.sp)
                Text("Prends le téléphone, à l'abri des regards.", color = Soft, textAlign = TextAlign.Center, fontSize = 18.sp)
            } else Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Catégorie : ${g.category}", color = Soft, fontSize = 18.sp)
                if (i == g.forger) {
                    Text("🕵️", fontSize = 70.sp)
                    Title("Tu es le Faussaire !", 32, Vermilion)
                    Text("Tu ne connais pas le mot. Observe les autres et fais semblant.", color = Ink, textAlign = TextAlign.Center, fontSize = 17.sp)
                } else {
                    Text("Le mot à dessiner", color = Soft)
                    Title(g.word, 44, inkOf(i))
                    Text("Ne le dis à personne !", color = Ink, fontSize = 16.sp)
                }
            }
        }
        if (!vm.shown) Big("Voir mon mot") { vm.show() }
        else Big(if (i + 1 < g.names.size) "Cacher et passer à ${g.names[i + 1]}" else "Cacher et commencer") { vm.hide() }
    }
}

// ---------------------------------------------------------------- dessin

@Composable
private fun TurnHeader(g: Forgery) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("☆ Tour ${g.roundNumber} / ${g.rounds} · ${g.category} ☆", color = Soft)
        Bubble {
            Dot(g.drawer, 18)
            Text("À ${g.names[g.drawer]} de dessiner !", fontSize = 30.sp, fontFamily = Hand, color = Ink)
        }
    }
}

/** Bulle de BD dessinée à la main, avec une ombre pêche et une petite queue à gauche. */
@Composable
private fun Bubble(content: @Composable RowScope.() -> Unit) = Row(
    Modifier.padding(top = 4.dp, bottom = 14.dp).drawBehind {
        val r = CornerRadius(26.dp.toPx())
        val off = 5.dp.toPx()
        val w = 2.5.dp.toPx()
        drawRoundRect(Peach, Offset(off, off), size, r)
        val tail = Path().apply {
            moveTo(size.width * .12f, size.height - w)
            lineTo(size.width * .08f, size.height + 12.dp.toPx())
            lineTo(size.width * .22f, size.height - w)
            close()
        }
        drawRoundRect(Sheet, Offset.Zero, size, r)
        drawPath(tail, Sheet)
        drawRoundRect(Ink, Offset.Zero, size, r, style = Stroke(w))
        drawPath(tail, Ink, style = Stroke(w, join = StrokeJoin.Round))
        drawLine(Sheet, Offset(size.width * .12f + w, size.height - w / 2), Offset(size.width * .22f - w, size.height - w / 2), w * 1.6f)
    }.padding(horizontal = 22.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), content = content,
)

/** Page de carnet : quadrillage, spirale à gauche, deux bouts de scotch. */
@Composable
private fun Notebook() = Canvas(Modifier.fillMaxSize()) {
    drawRect(Paper)
    val step = 22.dp.toPx()
    var x = 0f
    while (x < size.width) { drawLine(Grid, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
    var y = 0f
    while (y < size.height) { drawLine(Grid, Offset(0f, y), Offset(size.width, y), 1f); y += step }
    // spirale
    val ring = 34.dp.toPx()
    y = ring / 2
    while (y < size.height) {
        drawCircle(Color(0xFFCFC8BA), 4.dp.toPx(), Offset(22.dp.toPx(), y))
        drawRoundRect(Color(0xFF3A3A40), Offset(2.dp.toPx(), y - 4.dp.toPx()), Size(22.dp.toPx(), 7.dp.toPx()), CornerRadius(4.dp.toPx()))
        drawRoundRect(Color(0xFF8C8C94), Offset(4.dp.toPx(), y - 3.dp.toPx()), Size(16.dp.toPx(), 2.dp.toPx()), CornerRadius(1.dp.toPx()))
        y += ring
    }
    // scotch
    fun tape(at: Offset, angle: Float) = rotate(angle, at) {
        drawRect(Color(0x99E9DDBE), at - Offset(45.dp.toPx(), 13.dp.toPx()), Size(90.dp.toPx(), 26.dp.toPx()))
    }
    tape(Offset(size.width * .2f, 30.dp.toPx()), -18f)
    tape(Offset(size.width - 40.dp.toPx(), 40.dp.toPx()), 28f)
    tape(Offset(size.width - 50.dp.toPx(), size.height - 26.dp.toPx()), -22f)
}

@Composable
private fun PhoneDrawing(vm: ForgeryViewModel) {
    val g = vm.game ?: return
    val pending = vm.pending
    val traced = pending != null && pending.points.size > 1
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TurnHeader(g)
        Text(if (traced) "Un seul trait par tour : valide-le ou recommence." else "Trace un seul trait, sans lever le doigt.",
            color = Soft, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        // La feuille reste à l'écoute pendant tout le geste : la couper dès le 2e point arrêtait le trait.
        // C'est le modèle qui refuse un second trait (voir strokeStart).
        DrawingSheet(vm.lines, pending, Modifier.weight(1f).fillMaxWidth(), editable = true, vm = vm)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Big("Effacer", Modifier.weight(1f), color = Vermilion, onClick = vm::erase)
            Big("Valider ✓", Modifier.weight(1.4f), color = Leaf, enabled = traced) { vm.done() }
        }
    }
}

/** La feuille commune. Les points sont gardés en proportion de la feuille. */
@Composable
private fun DrawingSheet(lines: List<Line>, pending: Line?, modifier: Modifier, editable: Boolean = false, vm: ForgeryViewModel? = null) {
    var size by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
    fun norm(o: Offset) = if (size.width == 0f) Offset.Zero else Offset((o.x / size.width).coerceIn(0f, 1f), (o.y / size.height).coerceIn(0f, 1f))
    val input = if (editable && vm != null) Modifier.pointerInput(Unit) {
        detectDragGestures(
            onDragStart = { vm.strokeStart(norm(it)) },
            onDragEnd = { vm.strokeEnd() },
            onDragCancel = { vm.strokeEnd() },
        ) { change, _ -> vm.strokeMove(norm(change.position)) }
    } else Modifier
    // Proportions fixes (7:10) : un dessin garde sa forme quel que soit l'écran, même en tournant la tablette.
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(
            Modifier.aspectRatio(0.7f).drawBehind { rainbowDashes() }.clipToBounds().then(input),
        ) {
            size = this.size
            lines.forEach { line(it) }
            pending?.let { line(it) }
        }
    }
}

private fun DrawScope.line(l: Line) {
    if (l.points.isEmpty()) return
    val pts = l.points.map { Offset(it.x * size.width, it.y * size.height) }
    if (pts.size == 1) { drawCircle(inkOf(l.player), 5.dp.toPx(), pts[0]); return }
    val path = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        // courbe lissée entre les points du doigt
        for (k in 1 until pts.size) {
            val mid = (pts[k - 1] + pts[k]) / 2f
            quadraticBezierTo(pts[k - 1].x, pts[k - 1].y, mid.x, mid.y)
        }
        lineTo(pts.last().x, pts.last().y)
    }
    drawPath(path, inkOf(l.player), style = Stroke(6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
private fun PaperDrawing(vm: ForgeryViewModel) {
    val g = vm.game ?: return
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TurnHeader(g)
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("✏️", fontSize = 80.sp)
                Text("Trace UN trait sur la feuille,\nsans lever le crayon.", textAlign = TextAlign.Center, fontSize = 20.sp)
                Text("Trait ${g.turn + 1} sur ${g.turns}", color = Soft)
                val next = g.order[(g.turn + 1) % g.names.size]
                if (g.turn + 1 < g.turns) Text("Ensuite : ${g.names[next]}", color = Soft)
            }
        }
        Big("Trait fait ✓", color = inkOf(g.drawer)) { vm.done() }
    }
}

// ---------------------------------------------------------------- vote et fin

@Composable
private fun Vote(vm: ForgeryViewModel) {
    val g = vm.game ?: return
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("Qui est le Faussaire ?", 28)
        Text("Discutez, puis touchez ensemble le nom du suspect.", color = Soft, textAlign = TextAlign.Center)
        if (vm.onPhone) DrawingSheet(vm.lines, null, Modifier.fillMaxWidth().weight(1f))
        Column(Modifier.then(if (vm.onPhone) Modifier else Modifier.weight(1f)).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            g.names.forEachIndexed { i, name ->
                Row(
                    Modifier.fillMaxWidth().background(Sheet, RoundedCornerShape(14.dp)).border(1.5.dp, inkOf(i), RoundedCornerShape(14.dp))
                        .clickable { vm.accuse(i) }.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) { Dot(i, 18); Text(name, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun Guess(vm: ForgeryViewModel) {
    val g = vm.game ?: return
    var reveal by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.weight(1f))
        Text("🕵️", fontSize = 80.sp)
        Title("Démasqué !", 36, Vermilion)
        Title(g.names[g.forger], 30)
        Text("était bien le Faussaire. Dernière chance : qu'il ou elle dise le mot à voix haute !", textAlign = TextAlign.Center, fontSize = 18.sp)
        if (!reveal) Outline("Montrer le mot") { reveal = true }
        else Title(g.word, 40, INKS[1])
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Big("Trouvé !", Modifier.weight(1f), color = Vermilion) { vm.guess(true) }
            Big("Raté", Modifier.weight(1f)) { vm.guess(false) }
        }
    }
}

@Composable
private fun Result(vm: ForgeryViewModel) {
    val g = vm.game ?: return
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (g.forgerWins) "🕵️" else "🎨", fontSize = 64.sp)
        Title(if (g.forgerWins) "Le Faussaire gagne !" else "Les artistes gagnent !", 30, if (g.forgerWins) Vermilion else Ink)
        Text(
            when {
                !g.caught -> "Vous avez accusé ${g.names[g.accused]}… c'était ${g.names[g.forger]} !"
                g.guessed == true -> "${g.names[g.forger]} a été démasqué·e, mais a deviné le mot."
                else -> "${g.names[g.forger]} a été démasqué·e et n'a pas trouvé le mot."
            },
            textAlign = TextAlign.Center, fontSize = 17.sp,
        )
        Text("Le mot était « ${g.word} »", color = Soft, fontSize = 17.sp)
        if (vm.onPhone) DrawingSheet(vm.lines, null, Modifier.fillMaxWidth().weight(1f))
        else Spacer(Modifier.weight(1f))
        Card {
            vm.scores.entries.sortedByDescending { it.value }.forEach { (name, score) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Dot(g.names.indexOf(name).coerceAtLeast(0))
                    Text(name, Modifier.weight(1f), fontSize = 17.sp)
                    Text("$score pt", fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Outline("Menu", Modifier.weight(1f), vm::menu)
            Big("Manche suivante", Modifier.weight(2f), color = Vermilion) { vm.start() }
        }
    }
}

/** Cadre en pointillés de toutes les couleurs, comme tracé au feutre. */
private fun DrawScope.rainbowDashes() {
    val dash = 14.dp.toPx()
    val gap = 9.dp.toPx()
    val r = 22.dp.toPx()
    val outline = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, CornerRadius(r))) }
    val measure = androidx.compose.ui.graphics.PathMeasure().apply { setPath(outline, false) }
    var d = 0f
    var k = 0
    while (d < measure.length) {
        val piece = Path()
        measure.getSegment(d, minOf(d + dash, measure.length), piece, true)
        drawPath(piece, INKS[listOf(0, 3, 2, 1, 6)[k % 5]].copy(alpha = .85f), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        d += dash + gap
        k++
    }
}
