package fr.pokertraining.app.offline

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val Bg = Color(0xFF170E0A)
private val PanelColor = Color(0xFF2B1A12)
private val PanelDark = Color(0xFF120A06)
private val Brass = Color(0xFFD9B55A)
private val BrassHi = Color(0xFFECD58F)
private val BrassLo = Color(0xFF7D5C1F)
private val OnBrass = Color(0xFF261700)
private val Ink = Color(0xFFF2E8D0)
private val Muted = Color(0xFFB5A283)
private val Felt = Color(0xFF14432F)
private val Danger = Color(0xFFE0705F)

/** Texas Hold'em sans serveur : contre des bots, à plusieurs sur le même téléphone, ou avec de vraies cartes. */
class OfflineActivity : ComponentActivity() {
    private val vm: OfflineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Brass, onPrimary = OnBrass, background = Bg, onBackground = Ink,
                    surface = PanelColor, onSurface = Ink, surfaceVariant = PanelDark, onSurfaceVariant = Muted,
                    outline = BrassLo,
                ),
            ) {
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    Box(Modifier.safeDrawingPadding()) {
                        if (vm.game == null) SetupScreen(vm, ::finish) else TableScreen(vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun Title(text: String, size: Int = 24) =
    Text(text, color = BrassHi, fontSize = size.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)

@Composable
private fun Block(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().background(PanelColor, RoundedCornerShape(14.dp))
        .border(1.dp, BrassLo, RoundedCornerShape(14.dp)).padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    content = content,
)

@Composable
private fun Brassy(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) =
    Button(onClick, modifier.heightIn(min = 48.dp), enabled = enabled, shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)) {
        Text(text, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
    }

@Composable
private fun Ghost(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    OutlinedButton(onClick, modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)) {
        Text(text, color = BrassHi, textAlign = TextAlign.Center)
    }

@Composable
private fun <T> Choices(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) =
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val modifier = Modifier.weight(1f)
            if (value == selected) Brassy(label, modifier) { onSelect(value) } else Ghost(label, modifier) { onSelect(value) }
        }
    }

@Composable
private fun Hint(text: String) = Text(text, color = Muted, fontSize = 13.sp)

// ---------------------------------------------------------------- préparation

@Composable
private fun SetupScreen(vm: OfflineViewModel, onBack: () -> Unit) {
    val humans = vm.realCards || vm.entries.any { it.level == null }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onBack) { Text("\u2190", fontSize = 24.sp) }
                Title("Partie hors ligne")
            }
            Block {
                Title("Les cartes", 18)
                Choices(listOf(false to "Dans l'appli", true to "Vrai paquet"), vm.realCards) { vm.realCards = it }
                Hint(
                    if (vm.realCards) "Vous distribuez vos cartes ; le téléphone tient les jetons, les blinds, le pot et le tour de parole."
                    else "L'appli distribue. À plusieurs, on se passe le téléphone ; les bots complètent la table.",
                )
            }
            Block {
                Title("La partie", 18)
                Choices(listOf(false to "Partie libre", true to "Tournoi"), vm.tournament) { vm.tournament = it }
                Hint(
                    if (vm.tournament) "Les blinds montent toutes les 8 mains. Le dernier avec des jetons gagne."
                    else "Blinds fixes. On peut recaver et s'arrêter quand on veut.",
                )
                Hint("Jetons de départ")
                Choices(listOf(1000, 2000, 5000).map { it to "$it" }, vm.stack) { vm.stack = it }
                Hint("Blinds")
                Choices(listOf(5, 10, 25).map { it to "$it / ${it * 2}" }, vm.smallBlind) { vm.smallBlind = it }
            }
            Block {
                Title("La table (${vm.entries.size})", 18)
                vm.entries.forEachIndexed { i, entry ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            entry.name, { vm.entries[i] = entry.copy(name = it.take(14)) },
                            Modifier.weight(1f), singleLine = true,
                            placeholder = { Text("Joueur ${i + 1}") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        )
                        if (!vm.realCards) Ghost(entry.level?.label ?: "Joueur", Modifier.width(112.dp)) {
                            val next = if (entry.level == null) 0 else entry.level.ordinal + 1
                            vm.entries[i] = entry.copy(level = Level.entries.getOrNull(next))
                        }
                        if (vm.entries.size > 2) TextButton(
                            { vm.entries.removeAt(i) }, Modifier.width(36.dp), contentPadding = PaddingValues(0.dp),
                        ) { Text("\u2715", color = Danger) }
                    }
                }
                if (vm.entries.size < 9) Ghost("+ Ajouter une place", Modifier.fillMaxWidth()) {
                    vm.entries.add(Entry("", null))
                }
                if (!vm.realCards) Hint("Touche « Joueur » ou « Bot » à côté d'un nom pour changer.")
            }
            if (!vm.realCards) Block {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Title("Aide à l'entraînement", 18)
                        Hint("Bouton « Conseil » : chances de gagner et action suggérée.")
                    }
                    Switch(vm.adviceAllowed, { vm.adviceAllowed = it })
                }
            }
        }
        Brassy(
            if (humans) "Commencer" else "Il faut au moins un joueur",
            Modifier.fillMaxWidth().padding(16.dp), enabled = humans,
        ) { vm.start() }
    }
}

// ---------------------------------------------------------------- table

@Composable
private fun TableScreen(vm: OfflineViewModel) {
    var leaving by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    BackHandler { leaving = true }
    val version = vm.version
    val g = vm.game ?: return

    key(version) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton({ leaving = true }) { Text("\u2715", fontSize = 20.sp) }
                Column(Modifier.weight(1f)) {
                    Title("Main ${g.handNumber} · ${g.street.label}", 18)
                    Hint("Blinds ${g.smallBlind} / ${g.bigBlind}")
                }
            }
            Board(g)
            // à l'abattage, le choix des gagnants prend la place de la liste des joueurs
            val showdown = g.street == Street.SHOWDOWN
            if (!showdown) Column(
                Modifier.weight(1f).verticalScroll(scroll).padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) { g.seats.indices.forEach { SeatRow(g, it) } }
            Column(
                (if (showdown) Modifier.weight(1f).padding(top = 8.dp) else Modifier.heightIn(max = 380.dp))
                    .fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) { Controls(vm, g) }
        }
    }

    if (leaving) AlertDialog(
        onDismissRequest = { leaving = false },
        title = { Text("Quitter la partie ?") },
        text = { Text("Les jetons ne sont pas conservés.") },
        confirmButton = { TextButton({ leaving = false; vm.quit() }) { Text("Quitter") } },
        dismissButton = { TextButton({ leaving = false }) { Text("Continuer à jouer") } },
    )
}

@Composable
private fun Board(g: Game) = Column(
    Modifier.fillMaxWidth().background(Felt, RoundedCornerShape(36.dp))
        .border(3.dp, BrassLo, RoundedCornerShape(36.dp)).padding(vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    // à la fin de la main, les mises ont été distribuées : le pot est vide
    Title(if (g.pot > 0) "Pot : ${g.pot}" else "Main terminée", 20)
    if (g.config.realCards) Hint("Les cartes du milieu sont sur la vraie table")
    else Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(5) { PlayingCard(g.board.getOrNull(it), 46) }
    }
}

/** Une carte ; [card] nulle = emplacement vide, ou carte cachée si [back]. */
@Composable
private fun PlayingCard(card: Card?, width: Int, back: Boolean = false) {
    val shape = RoundedCornerShape(6.dp)
    val fill = if (card != null) Color(0xFFFFFBF0) else if (back) Color(0xFF7A1F1A) else PanelDark.copy(alpha = .35f)
    Box(
        Modifier.size(width.dp, (width * 1.4f).dp).background(fill, shape).border(1.dp, BrassLo, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (card != null) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val ink = if (card.red) Color(0xFFB3261E) else Color(0xFF1A1208)
            val size = (width * .42f).sp
            Text(card.label, color = ink, fontSize = size, fontWeight = FontWeight.Bold, lineHeight = size)
            Text(card.symbol, color = ink, fontSize = size, lineHeight = size)
        }
    }
}

@Composable
private fun SeatRow(g: Game, i: Int) {
    val s = g.seats[i]
    val playing = g.actor == i
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier.fillMaxWidth().background(if (playing) Color(0xFF4A3113) else PanelColor, shape)
            .border(if (playing) 2.dp else 1.dp, if (playing) BrassHi else BrassLo.copy(alpha = .5f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            val role = listOfNotNull(
                "D".takeIf { i == g.button }, "PB".takeIf { i == g.smallBlindSeat }, "GB".takeIf { i == g.bigBlindSeat },
            ).joinToString(" ")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.name, color = if (s.folded) Muted else Ink, fontWeight = FontWeight.Bold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                Text(role, color = Brass, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Text(
                listOfNotNull("${s.stack} jetons", s.last.ifEmpty { null }, "mise ${s.bet}".takeIf { s.bet > 0 }).joinToString(" · "),
                color = Muted, fontSize = 12.sp, maxLines = 1,
            )
        }
        // ses propres cartes sont en bas ; ici on ne montre que l'abattage
        if (!s.folded && s.hole.size == 2) s.hole.forEach { PlayingCard(it.takeIf { g.showCards }, 28, back = true) }
    }
}

@Composable
private fun Controls(vm: OfflineViewModel, g: Game) {
    val actor = g.actor
    when {
        g.street == Street.SHOWDOWN -> Showdown(vm, g)
        g.street == Street.DONE -> HandOver(vm, g)
        g.config.realCards && vm.dealt != vm.dealKey -> Block {
            Title(
                when (g.street) {
                    Street.PREFLOP -> "${g.seats[g.button].name} distribue 2 cartes à chacun"
                    Street.FLOP -> "Distribuez le flop : 3 cartes"
                    Street.TURN -> "Distribuez le turn : 1 carte"
                    else -> "Distribuez la river : 1 carte"
                }, 18,
            )
            Brassy("C'est distribué", Modifier.fillMaxWidth()) { vm.confirmDealt() }
        }
        g.seats[actor].bot != null -> Block {
            Hint("${g.seats[actor].name} réfléchit…")
            MyCards(vm, g)
        }
        !g.config.realCards && vm.humans > 1 && vm.revealed != actor -> Block {
            Title("Passe le téléphone à ${g.seats[actor].name}", 20)
            Hint("Les autres ne regardent pas.")
            Brassy("Je suis ${g.seats[actor].name} : voir mes cartes", Modifier.fillMaxWidth()) { vm.reveal() }
        }
        else -> Turn(vm, g, actor)
    }
}

/** Seul contre des bots, on garde ses cartes sous les yeux pendant qu'ils jouent. */
@Composable
private fun MyCards(vm: OfflineViewModel, g: Game) {
    if (g.config.realCards || vm.humans != 1) return
    val me = g.seats.first { it.bot == null }
    if (me.hole.size < 2) return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        me.hole.forEach { PlayingCard(it, 44) }
        if (me.folded) Text("Tu t'es couché", color = Muted)
        else if (g.board.isNotEmpty()) Text(Hands.name(Hands.score(me.hole + g.board)), color = BrassHi)
    }
}

@Composable
private fun Turn(vm: OfflineViewModel, g: Game, i: Int) {
    val s = g.seats[i]
    val toCall = g.toCall(i)
    val min = g.minRaiseTo(i)
    val max = g.maxRaiseTo(i)
    // gardée dans le ViewModel pour survivre au redessin de la table (« Conseil »)
    val amount = if (vm.raise == 0) min else vm.raise.coerceIn(min, max)

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!g.config.realCards) s.hole.forEach { PlayingCard(it, 52) }
        Column(Modifier.weight(1f)) {
            Title(if (vm.humans == 1) "À toi de jouer" else "À toi, ${s.name}", 18)
            if (!g.config.realCards && g.board.isNotEmpty()) {
                Text(Hands.name(Hands.score(s.hole + g.board)), color = BrassHi, fontSize = 13.sp)
            }
            Hint(if (toCall > 0) "$toCall pour suivre" else "Rien à suivre")
        }
        if (!g.config.realCards && vm.adviceAllowed) Ghost(if (vm.computing) "Calcul…" else "Conseil") { vm.askAdvice() }
    }
    vm.advice?.let { Block { Text(it.text) } }

    if (g.canRaise(i) && max > min) {
        fun preset(fraction: Double) {
            vm.raise = (g.currentBet + ((g.pot + toCall) * fraction).roundToInt()).coerceIn(min, max)
        }
        Slider(
            amount.toFloat(),
            {
                // on avance par petites blinds, sauf tout au bout : le tapis exact
                val step = g.smallBlind
                val v = it.roundToInt()
                vm.raise = if (v >= max - step / 2) max else (v / step * step).coerceIn(min, max)
            },
            valueRange = min.toFloat()..max.toFloat(),
            colors = SliderDefaults.colors(inactiveTrackColor = BrassLo.copy(alpha = .4f)),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Ghost("Min", Modifier.weight(1f)) { vm.raise = min }
            Ghost("½ pot", Modifier.weight(1f)) { preset(0.5) }
            Ghost("Pot", Modifier.weight(1f)) { preset(1.0) }
            Ghost("Tapis", Modifier.weight(1f)) { vm.raise = max }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Ghost("Se coucher", Modifier.weight(1f)) { vm.play(Action.Fold) }
        Brassy(
            if (toCall == 0) "Parole" else if (toCall >= s.stack) "Tapis $toCall" else "Suivre $toCall",
            Modifier.weight(1f),
        ) { vm.play(if (toCall == 0) Action.Check else Action.Call) }
        if (g.canRaise(i)) {
            val label = if (amount >= max) "Tapis $max" else if (g.currentBet == 0) "Miser $amount" else "Relancer $amount"
            Brassy(label, Modifier.weight(1f)) { vm.play(Action.Raise(amount)) }
        }
    }
}

/** Vrai paquet : on désigne le ou les gagnants de chaque pot. */
@Composable
private fun Showdown(vm: OfflineViewModel, g: Game) {
    val pots = g.pots()
    val chosen = remember { pots.map { p -> mutableStateOf(if (p.eligible.size == 1) p.eligible.toSet() else emptySet()) } }
    Title("Abattage", 20)
    Hint("Finissez de distribuer les cartes du milieu si besoin, montrez vos mains, puis touchez le gagnant (plusieurs en cas d'égalité).")
    pots.forEachIndexed { k, p ->
        Block {
            val name = if (p.eligible.size == 1) "Mise non suivie" else if (k == 0) "Pot principal" else "Pot annexe $k"
            Title("$name : ${p.amount}", 16)
            p.eligible.forEach { i ->
                val on = i in chosen[k].value
                Text(
                    (if (on) "\u2713  " else "") + g.seats[i].name,
                    color = if (on) OnBrass else Ink, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().background(if (on) Brass else PanelDark, RoundedCornerShape(10.dp))
                        .clickable { chosen[k].value = if (on) chosen[k].value - i else chosen[k].value + i }
                        .padding(12.dp),
                )
            }
        }
    }
    Brassy("Distribuer les jetons", Modifier.fillMaxWidth(), enabled = chosen.all { it.value.isNotEmpty() }) {
        vm.settle(chosen.map { it.value.toList() })
    }
}

@Composable
private fun HandOver(vm: OfflineViewModel, g: Game) {
    MyCards(vm, g)
    Block { g.results.forEach { Text(it, fontWeight = FontWeight.Bold) } }
    val champion = g.winner
    if (champion != null) {
        Title("${champion.name} gagne le tournoi !", 22)
        Brassy("Nouvelle partie", Modifier.fillMaxWidth()) { vm.quit() }
        return
    }
    if (!g.config.tournament) g.seats.forEachIndexed { i, s ->
        if (s.stack == 0 && s.bot == null) Ghost("${s.name} recave ${g.config.startStack}", Modifier.fillMaxWidth()) { vm.rebuy(i) }
    }
    val ready = g.canDeal || !g.config.tournament && g.seats.any { it.bot != null && it.stack == 0 }
    Brassy("Main suivante", Modifier.fillMaxWidth(), enabled = ready) { vm.nextHand() }
}
