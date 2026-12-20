package fr.gamecenter.bombe

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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

private val Night = Color(0xFF140C0A)
private val Ember = Color(0xFF2A1612)
private val Orange = Color(0xFFFF7A1A)
private val Flame = Color(0xFFFFC23D)
private val Red = Color(0xFFE5322D)
private val Cream = Color(0xFFF5ECD2)
private val Muted = Color(0xFFB59C88)

@Composable
fun BombApp(vm: BombViewModel, onExit: () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(primary = Orange, onPrimary = Night, background = Night, surface = Ember, onSurface = Cream),
    ) {
        val version = vm.version
        BackHandler { if (vm.phase == Phase.SETUP) onExit() else vm.menu() }
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(Color(0xFF3A1A10), Night), radius = 1400f),
            ),
        ) {
            Box(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp)) {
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

@Composable
private fun Title(text: String, size: Int = 30, color: Color = Flame) =
    Text(text, color = color, fontSize = size.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)

@Composable
private fun Big(text: String, modifier: Modifier = Modifier, color: Color = Orange, enabled: Boolean = true, onClick: () -> Unit) =
    Button(
        onClick, modifier.fillMaxWidth().heightIn(min = 60.dp), enabled = enabled, shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Night),
    ) { Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().background(Ember.copy(alpha = .9f), RoundedCornerShape(18.dp))
        .border(1.dp, Orange.copy(alpha = .35f), RoundedCornerShape(18.dp)).padding(16.dp),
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
                    containerColor = if (on) Orange else Color.Transparent, contentColor = if (on) Night else Cream,
                ),
            ) { Text(label, fontWeight = FontWeight.Bold) }
        }
    }

@Composable
private fun Hearts(lives: Int, size: Int = 18) = Text(
    if (lives <= 0) "💀" else "❤️".repeat(lives), fontSize = size.sp,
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
            Box(Modifier.fillMaxWidth().height(170.dp), Alignment.Center) { BombDrawing(heat = 0f, spark = true) }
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
    if (rules) AlertDialog(
        onDismissRequest = { rules = false },
        confirmButton = { TextButton({ rules = false }) { Text("Compris") } },
        title = { Text("Règles de La Bombe") },
        text = {
            Text(
                "• Asseyez-vous en cercle. Le premier joueur allume la mèche.\n" +
                    "• Une syllabe s'affiche (par exemple « TRA »). Dis à voix haute un mot qui la contient (« tracteur », « extra »…), " +
                    "touche « Mot trouvé » puis passe le téléphone à ton voisin de gauche.\n" +
                    "• Les autres jugent : un mot inventé ou déjà dit ne compte pas, il faut en trouver un autre.\n" +
                    "• Bloqué ? « Autre syllabe » en donne une nouvelle, mais la mèche continue de brûler.\n" +
                    "• La mèche est cachée et le tic-tac accélère. Celui qui tient le téléphone quand ça explose perd une vie.\n" +
                    "• Le dernier joueur en vie gagne.",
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
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { BombDrawing(heat = 0f, spark = false) }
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
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
            BombDrawing(heat = vm.heat, spark = true)
            Text(
                b.syllable, color = Cream, fontSize = 64.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(top = 30.dp),
            )
        }
        Text("Un mot qui contient « ${b.syllable} »", color = Muted, fontSize = 16.sp)
        Button(
            vm::pass, Modifier.fillMaxWidth().height(130.dp), shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Night),
        ) { Text("✓ Mot trouvé\npasse le téléphone", fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center) }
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
        Box(Modifier.matchParentSize().background(Red.copy(alpha = .55f * flash.value), RoundedCornerShape(24.dp)))
        Column(Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

// ---------------------------------------------------------------- la bombe

/** Une bombe ronde, mèche et étincelle ; elle tremble de plus en plus quand [heat] approche de 1. */
@Composable
private fun BombDrawing(heat: Float, spark: Boolean) {
    val time = rememberInfiniteTransition(label = "bombe")
    val flicker by time.animateFloat(0f, 1f, infiniteRepeatable(tween(220), RepeatMode.Reverse), label = "flamme")
    val wobble by time.animateFloat(0f, 6.283f, infiniteRepeatable(tween(140)), label = "tremble")
    val shake = if (heat > .6f) (heat - .6f) * 18f else 0f
    Canvas(
        Modifier.size(260.dp).graphicsLayer {
            translationX = sin(wobble) * shake
            rotationZ = sin(wobble * 1.3f) * shake * .4f
        },
    ) {
        val r = size.minDimension * .34f
        val c = Offset(size.width / 2, size.height * .58f)
        drawCircle(Color.Black.copy(alpha = .4f), r, c + Offset(0f, r * .12f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFF4A4A52), Color(0xFF15151A)), c - Offset(r * .35f, r * .35f), r * 1.4f), r, c)
        drawCircle(Color.White.copy(alpha = .18f), r * .22f, c - Offset(r * .42f, r * .45f))
        // le col et la mèche
        val neck = c + Offset(r * .55f, -r * .78f)
        drawCircle(Color(0xFF2B2B31), r * .2f, neck)
        val fuse = Path().apply {
            moveTo(neck.x, neck.y)
            quadraticBezierTo(neck.x + r * .55f, neck.y - r * .35f, neck.x + r * .35f, neck.y - r * .75f)
        }
        drawPath(fuse, Color(0xFFC9A26B), style = Stroke(r * .07f, cap = StrokeCap.Round))
        if (spark) {
            val tip = Offset(neck.x + r * .35f, neck.y - r * .75f)
            val glow = r * (.22f + .1f * flicker)
            drawCircle(Brush.radialGradient(listOf(Flame, Orange.copy(alpha = .6f), Color.Transparent), tip, glow * 1.6f), glow * 1.6f, tip)
            val random = Random((flicker * 10).toInt())
            repeat(7) {
                val angle = random.nextFloat() * 6.283f
                val len = r * (.15f + random.nextFloat() * .25f)
                drawLine(Flame, tip, tip + Offset(kotlin.math.cos(angle) * len, sin(angle) * len), r * .025f, StrokeCap.Round)
            }
        }
    }
}
