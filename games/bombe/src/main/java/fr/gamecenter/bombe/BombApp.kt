package fr.gamecenter.bombe

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gamecenter.reglages.Joueurs
import kotlin.math.sin
import kotlin.random.Random

// Style « manuel de démineur » : papier kraft, encre brune, pochoir rouge brique.
private val Kraft = Color(0xFFE2CAA6)
private val KraftDark = Color(0xFFC4A275)
private val Ink = Color(0xFF3B2E22)
private val Brick = Color(0xFFB8432F)
private val BrickDark = Color(0xFF7A2A1E)
private val Spark = Color(0xFFF08A2C)
private val Muted = Color(0xFF7A6650)
private val Night = Ink
private val Orange = Brick
private val Flame = Brick
private val Red = Brick
private val Cream = Ink
private val Ember = Color(0xFFEFE0C4)
private val Stencil = FontFamily(Font(R.font.stardos_stencil, FontWeight.Bold))
private val Typewriter = FontFamily(Font(R.font.special_elite))

@Composable
fun BombApp(vm: BombViewModel, onExit: () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Brick, onPrimary = Kraft, background = Kraft, surface = Ember, onSurface = Ink, outline = Ink),
        typography = Typography().let { t ->
            Typography(
                bodyLarge = t.bodyLarge.copy(fontFamily = Typewriter), bodyMedium = t.bodyMedium.copy(fontFamily = Typewriter),
                labelLarge = t.labelLarge.copy(fontFamily = Typewriter), titleLarge = t.titleLarge.copy(fontFamily = Typewriter),
                headlineSmall = t.headlineSmall.copy(fontFamily = Typewriter),
            )
        },
    ) {
        val version = vm.version
        BackHandler { if (vm.phase == Phase.SETUP) onExit() else vm.menu() }
        Box(Modifier.fillMaxSize()) {
            KraftPaper()
            Box(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp)) {
                // Sur tablette, le contenu reste à une largeur confortable, centré.
                Box(Modifier.align(Alignment.TopCenter).widthIn(max = 600.dp).fillMaxSize()) {
                key(version) {
                    when (vm.phase) {
                        Phase.SETUP -> Setup(vm, onExit)
                        Phase.READY -> Ready(vm)
                        Phase.BURNING -> Burning(vm)
                        Phase.BOOM -> Boom(vm)
                        Phase.WIN -> Win(vm)
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun Title(text: String, size: Int = 30, color: Color = Brick) =
    Text(text, color = color, fontSize = size.sp, fontFamily = Stencil, textAlign = TextAlign.Center, lineHeight = (size * 1.05).sp)

@Composable
private fun Big(text: String, modifier: Modifier = Modifier, color: Color = Orange, enabled: Boolean = true, onClick: () -> Unit) =
    Button(
        onClick, modifier.fillMaxWidth().heightIn(min = 60.dp).border(3.dp, BrickDark, RoundedCornerShape(10.dp)).padding(3.dp)
            .border(1.dp, Kraft.copy(alpha = .6f), RoundedCornerShape(7.dp)),
        enabled = enabled, shape = RoundedCornerShape(7.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Kraft, disabledContainerColor = KraftDark, disabledContentColor = Muted),
    ) { Text(text, fontSize = 21.sp, fontFamily = Typewriter, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().background(Ember.copy(alpha = .75f), RoundedCornerShape(4.dp))
        .border(1.dp, Ink.copy(alpha = .55f), RoundedCornerShape(4.dp)).padding(3.dp)
        .border(.5.dp, Ink.copy(alpha = .35f), RoundedCornerShape(2.dp)).padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    content = content,
)

@Composable
private fun <T> Choices(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) =
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val on = value == selected
            OutlinedButton(
                { onSelect(value) }, Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (on) Brick else Color.Transparent, contentColor = if (on) Kraft else Ink,
                ),
                border = BorderStroke(1.5.dp, if (on) BrickDark else Ink.copy(alpha = .6f)),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            ) { Text(label, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, softWrap = false) }
        }
    }

@Composable
private fun Hearts(lives: Int, size: Int = 18) = Text(
    if (lives <= 0) "✕" else "♥".repeat(lives), fontSize = (size * 1.2f).sp, color = if (lives <= 0) Muted else Brick,
    letterSpacing = (size / 5).sp,
)

// ---------------------------------------------------------------- préparation

@Composable
private fun Setup(vm: BombViewModel, onExit: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var rules by remember { mutableStateOf(false) }
    val context = LocalContext.current
    fun add() {
        val name = input.trim()
        if (name.isNotEmpty() && vm.names.none { it.equals(name, true) } && vm.names.size < 12) vm.names.add(name)
        input = ""
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onExit) { Text("←", fontSize = 24.sp, color = Cream) }
                Spacer(Modifier.weight(1f))
                TextButton({ rules = true }) { Text("Règles", color = Flame) }
            }
            Box(Modifier.fillMaxWidth().height(170.dp), Alignment.Center) { BombArt(heat = 0f, spark = true) }
            Title("La Bombe", 40)
            Text("Dis un mot avec la syllabe, puis passe le téléphone… avant que ça explose !", color = Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Card {
                Title("Joueurs (${vm.names.size})", 20, Cream)
                Text("Dans l'ordre du cercle, en tournant vers la gauche.", color = Muted, fontSize = 13.sp)
                val usual = remember { Joueurs.load(context) }
                if (usual.isNotEmpty() && usual != vm.names.toList()) TextButton({ vm.names.clear(); vm.names.addAll(usual.take(12)) }) {
                    Text("👥 Joueurs habituels : " + usual.take(4).joinToString(", ") + if (usual.size > 4) "…" else "", color = Flame)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}.", color = Orange, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
                        Text(name, color = Cream, fontSize = 18.sp, modifier = Modifier.weight(1f))
                        TextButton({ vm.names.removeAt(i) }) { Text("✕", color = Red) }
                    }
                }
            }
            Card {
                Title("Vies", 20, Cream)
                Choices(listOf(1 to "1", 2 to "2", 3 to "3"), vm.lives) { vm.lives = it }
                Title("Syllabes", 20, Cream)
                Choices(listOf(false to "Faciles", true to "Difficiles"), vm.hard) { vm.hard = it }
                Title("Mèche", 20, Cream)
                Choices(Length.entries.map { it to it.label }, vm.length) { vm.length = it }
                Text("${vm.length.seconds.first} à ${vm.length.seconds.last} secondes, au hasard. Personne ne sait quand.", color = Muted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        val missing = 2 - vm.names.size
        Big(if (missing > 0) "Encore $missing joueur(s)" else "C'est parti 💣", enabled = missing <= 0) { vm.start() }
    }
    // Fenêtre au style du manuel : papier crème, double filet d'encre, titre au pochoir.
    if (rules) AlertDialog(
        onDismissRequest = { rules = false },
        shape = RoundedCornerShape(4.dp),
        containerColor = Ember,
        modifier = Modifier.border(1.5.dp, Ink.copy(alpha = .7f), RoundedCornerShape(4.dp)).padding(4.dp)
            .border(.75.dp, Ink.copy(alpha = .4f), RoundedCornerShape(2.dp)),
        confirmButton = { TextButton({ rules = false }) { Text("Compris", color = Brick, fontFamily = Typewriter, fontWeight = FontWeight.Bold, fontSize = 18.sp) } },
        title = { Text("Règles de La Bombe", color = Brick, fontFamily = Stencil, fontSize = 26.sp) },
        text = {
            Text(
                "• Asseyez-vous en cercle. Le premier joueur allume la mèche.\n" +
                    "• Une syllabe s'affiche (par exemple «\u00A0TRA\u00A0»). Dis à voix haute un mot qui la contient («\u00A0tracteur\u00A0», «\u00A0extra\u00A0»…), " +
                    "touche «\u00A0Mot trouvé\u00A0» puis passe le téléphone à ton voisin de gauche.\n" +
                    "• Les autres jugent\u00A0: un mot inventé ou déjà dit ne compte pas, il faut en trouver un autre.\n" +
                    "• Bloqué\u00A0? «\u00A0Autre syllabe\u00A0» en donne une nouvelle, mais la mèche continue de brûler.\n" +
                    "• La mèche est cachée et le tic-tac accélère. Celui qui tient le téléphone quand ça explose perd une vie.\n" +
                    "• Le dernier joueur en vie gagne.",
                color = Ink, fontFamily = Typewriter, fontSize = 15.sp, lineHeight = 21.sp,
            )
        },
    )
}

// ---------------------------------------------------------------- partie

@Composable
private fun Ready(vm: BombViewModel) {
    val b = vm.bomb ?: return
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Title("Manche ${b.round}", 26, Cream)
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { BombArt(heat = 0f, spark = false) }
        Text("C'est", color = Muted, fontSize = 18.sp)
        Title(b.players[b.current].name, 38)
        Text("qui allume la mèche", color = Muted, fontSize = 18.sp)
        Scores(b)
        Big("Allumer la mèche 🔥") { vm.light() }
    }
}

@Composable
private fun Scores(b: Bomb) = Card {
    b.players.forEach { p ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(p.name, color = if (p.alive) Cream else Muted, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Hearts(p.lives)
        }
    }
}

@Composable
private fun Burning(vm: BombViewModel) {
    val b = vm.bomb ?: return
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Le téléphone est chez", color = Muted, fontSize = 16.sp)
        Title(b.players[b.current].name, 30, Cream)
        // la syllabe au pochoir, dans un cadre de plan technique
        Box(Modifier.fillMaxWidth().border(1.dp, Ink.copy(alpha = .45f)).padding(vertical = 6.dp), Alignment.Center) {
            Text(b.syllable, color = Brick, fontSize = 96.sp, fontFamily = Stencil, lineHeight = 96.sp, letterSpacing = 4.sp)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { BombArt(heat = vm.heat, spark = true) }
        Text("Un mot qui contient « ${b.syllable} »", color = Muted, fontSize = 16.sp)
        Big("✓ Mot trouvé", Modifier.height(110.dp), onClick = vm::pass)
        TextButton(vm::skip) { Text("↻ Autre syllabe", color = Flame, fontSize = 16.sp) }
    }
}

@Composable
private fun Boom(vm: BombViewModel) {
    val b = vm.bomb ?: return
    val loser = vm.loser ?: return
    Explosion {
        Title("💥 BOUM !", 54, Flame)
        Title(loser.name, 34, Cream)
        Text(if (loser.alive) "perd une vie" else "est éliminé·e", color = Cream, fontSize = 20.sp)
        Hearts(loser.lives, 30)
        Spacer(Modifier.height(8.dp))
        Text("${b.passes} mot(s) trouvé(s) pendant la manche", color = Muted)
        Spacer(Modifier.weight(1f))
        Scores(b)
        Big("Manche suivante") { vm.next() }
    }
}

@Composable
private fun Win(vm: BombViewModel) {
    val b = vm.bomb ?: return
    val champion = b.winner ?: return
    Explosion {
        Title("🏆", 80)
        Title(champion.name, 40, Cream)
        Text("survit à la bombe !", color = Cream, fontSize = 20.sp)
        Text("Dernière explosion : ${vm.loser?.name}", color = Muted)
        Spacer(Modifier.weight(1f))
        Big("Rejouer") { vm.start() }
        OutlinedButton(vm::menu, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(18.dp)) { Text("Changer les joueurs", color = Cream) }
    }
}

/** Fond rouge qui s'éteint, comme un flash d'explosion. */
@Composable
private fun Explosion(content: @Composable ColumnScope.() -> Unit) {
    val flash = remember { Animatable(1f) }
    LaunchedEffect(Unit) { flash.animateTo(0f, tween(900)) }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.matchParentSize().background(Spark.copy(alpha = .5f * flash.value), RoundedCornerShape(8.dp)))
        Column(Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

// ---------------------------------------------------------------- la bombe

/** Fond kraft : papier un peu vieilli, coins assombris, double filet comme une planche de manuel. */
@Composable
private fun KraftPaper() = Canvas(Modifier.fillMaxSize()) {
    drawRect(Kraft)
    drawRect(Brush.radialGradient(listOf(Color.Transparent, KraftDark.copy(alpha = .55f)), center, size.maxDimension * .75f))
    // quelques taches d'humidité
    listOf(Offset(.85f, .2f) to .07f, Offset(.1f, .72f) to .05f, Offset(.9f, .82f) to .04f).forEach { (at, r) ->
        drawCircle(KraftDark.copy(alpha = .22f), size.width * r, Offset(at.x * size.width, at.y * size.height))
    }
    val m = 10.dp.toPx()
    drawRect(Ink.copy(alpha = .5f), Offset(m, m), androidx.compose.ui.geometry.Size(size.width - 2 * m, size.height - 2 * m), style = Stroke(1.dp.toPx()))
    val n = m + 4.dp.toPx()
    drawRect(Ink.copy(alpha = .3f), Offset(n, n), androidx.compose.ui.geometry.Size(size.width - 2 * n, size.height - 2 * n), style = Stroke(.6.dp.toPx()))
}

/**
 * La bombe du manuel (illustration de la maquette), avec une étincelle qui crépite au bout de la mèche ;
 * elle tremble de plus en plus quand [heat] approche de 1.
 */
@Composable
private fun BombArt(heat: Float, spark: Boolean) {
    val time = rememberInfiniteTransition(label = "bombe")
    val flicker by time.animateFloat(0f, 1f, infiniteRepeatable(tween(180), RepeatMode.Reverse), label = "flamme")
    val wobble by time.animateFloat(0f, 6.283f, infiniteRepeatable(tween(140)), label = "tremble")
    val shake = if (heat > .6f) (heat - .6f) * 18f else 0f
    Box(
        Modifier.aspectRatio(800f / 897f).graphicsLayer {
            translationX = sin(wobble) * shake
            rotationZ = sin(wobble * 1.3f) * shake * .4f
        },
    ) {
        Image(painterResource(R.drawable.bombe_schema), null, Modifier.fillMaxSize())
        if (spark) Canvas(Modifier.fillMaxSize()) {
            // bout de la mèche, repéré sur l'illustration
            val tip = Offset(size.width * .73f, size.height * .255f)
            val glow = size.width * (.07f + .035f * flicker)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C4), Spark.copy(alpha = .7f), Color.Transparent), tip, glow * 1.8f), glow * 1.8f, tip)
            val random = Random((flicker * 12).toInt())
            repeat(9) {
                val angle = random.nextFloat() * 6.283f
                val len = size.width * (.04f + random.nextFloat() * .08f)
                drawLine(Spark, tip, tip + Offset(kotlin.math.cos(angle) * len, sin(angle) * len), size.width * .007f, StrokeCap.Round)
            }
        } else Canvas(Modifier.fillMaxSize()) {
            // mèche éteinte : on couvre l'étincelle peinte d'un peu de fumée
            val tip = Offset(size.width * .73f, size.height * .255f)
            drawCircle(Brush.radialGradient(listOf(Kraft, Kraft.copy(alpha = .9f), Color.Transparent), tip, size.width * .17f), size.width * .17f, tip)
        }
    }
}

