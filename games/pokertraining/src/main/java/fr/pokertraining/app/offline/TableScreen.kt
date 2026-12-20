package fr.pokertraining.app.offline

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.pokertraining.app.R
import kotlin.math.roundToInt

// La table « salon de jeu » : décor en fond, plaques vert sombre à filets dorés.
private val Plaque = Color(0xEB10291F)
private val Gold = Color(0xFFC9A455)
private val Wine = Color(0xFF6E1F2A)
private val Amber = Color(0xFFA8691A)
private val Green = Color(0xFF1E5B3A)

@Composable
internal fun TableScreen(vm: OfflineViewModel) {
    var leaving by remember { mutableStateOf(false) }
    BackHandler { leaving = true }
    val version = vm.version
    val g = vm.game ?: return
    // en dehors de key(version) : les positions et les vols durent d'un coup à l'autre
    val anchors = remember { mutableMapOf<Int, Offset>() }
    // le téléphone vibre quand la parole arrive à un joueur (pas à un bot)
    val context = LocalContext.current
    var lastActor by remember { mutableIntStateOf(-1) }
    LaunchedEffect(version) {
        val actor = g.actor
        if (actor >= 0 && actor != lastActor && g.seats[actor].bot == null) Haptics.play(context, Haptics.TURN)
        lastActor = actor
    }

    Box(Modifier.fillMaxSize()) {
        Backdrop()
        key(version) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton({ leaving = true }) { Text("\u2715", color = BrassHi, fontSize = 20.sp) }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Title(tr("Main", "Hand") + " ${g.handNumber} · ${g.street.label}", 16)
                        Text("Blinds ${g.smallBlind} / ${g.bigBlind}", color = Muted, fontSize = 12.sp)
                    }
                    TextButton(Sounds::toggle) {
                        Text(if (Sounds.enabled) "\uD83D\uDD0A" else "\uD83D\uDD07", fontSize = 20.sp)
                    }
                }
                PotAndBoard(vm, g, anchors)
                if (g.street == Street.SHOWDOWN) {
                    // le choix des gagnants prend toute la place
                    Column(
                        Modifier.weight(1f).padding(vertical = 8.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) { Showdown(vm, g) }
                } else {
                    Around(vm, g, anchors, Modifier.weight(1f).fillMaxWidth())
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = 300.dp).verticalScroll(rememberScrollState()).padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) { Controls(vm, g) }
                }
            }
        }
        Flights(vm.flights, anchors) { vm.flights.remove(it) }
    }

    if (leaving) AlertDialog(
        onDismissRequest = { leaving = false },
        title = { Text(tr("Quitter la partie ?", "Leave the game?")) },
        text = { Text(tr("Tu pourras reprendre la partie plus tard. La main en cours sera rejouée.", "You can resume the game later. The current hand will be replayed.")) },
        confirmButton = { TextButton({ leaving = false; vm.quit() }) { Text(tr("Quitter", "Leave")) } },
        dismissButton = { TextButton({ leaving = false }) { Text(tr("Continuer à jouer", "Keep playing")) } },
    )
}

/** Le décor, calé en bas pour que la table ne soit pas rognée ; le haut se fond dans le noir. */
@Composable
internal fun Backdrop(dim: Float = 0f) = Box(Modifier.fillMaxSize().background(Bg)) {
    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
        Image(painterResource(R.drawable.poker_table), null, Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth)
        Box(Modifier.fillMaxWidth().height(60.dp).background(Brush.verticalGradient(listOf(Bg, Color.Transparent))))
    }
    if (dim > 0f) Box(Modifier.fillMaxSize().background(Bg.copy(alpha = dim)))
}

@Composable
private fun PlaqueBox(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = CutCornerShape(10.dp)
    Column(
        modifier.background(Plaque, shape).border(1.5.dp, Gold, shape).padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun Action3(text: String, color: Color, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) =
    Button(
        onClick, modifier.heightIn(min = 50.dp).border(1.5.dp, Gold, RoundedCornerShape(8.dp)), enabled = enabled,
        shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(horizontal = 6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Ink),
    ) { Text(text, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, fontSize = 16.sp, textAlign = TextAlign.Center) }

@Composable
private fun PotAndBoard(vm: OfflineViewModel, g: Game, anchors: MutableMap<Int, Offset>) = Column(
    Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    // à la fin de la main, les mises ont été distribuées : le pot est vide
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChipPile(g.pot, g.bigBlind)
        PlaqueBox(Modifier.anchor(anchors, POT)) { Title(if (g.pot > 0) tr("POT : ${g.pot}", "POT: ${g.pot}") else tr("Main terminée", "Hand over"), 18) }
        ChipPile(g.pot - g.bigBlind * 6, g.bigBlind)
    }
    if (!g.config.realCards) Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(5) {
            val card = g.board.getOrNull(it)
            val fresh = card != null && it >= vm.newBoardFrom
            val arrival = rememberArrival(fresh, it - vm.newBoardFrom)
            Box {
                PlayingCard(null, 46)
                if (card != null) Box(Modifier.graphicsLayer {
                    scaleX = arrival; scaleY = 1.3f - .3f * arrival; alpha = arrival
                    translationY = -(1 - arrival) * 24.dp.toPx()
                }) { PlayingCard(card, 46) }
            }
        }
    } else PlaqueBox { Text(tr("Les cartes du milieu sont sur la vraie table", "The community cards are on the real table"), color = Muted, fontSize = 12.sp) }
}

/** Les joueurs de part et d'autre de la table, dans le sens du jeu ; nos cartes au milieu. */
@Composable
private fun Around(vm: OfflineViewModel, g: Game, anchors: MutableMap<Int, Offset>, modifier: Modifier) {
    val alone = !g.config.realCards && vm.humans == 1
    // seul contre des bots, on est en bas : les autres partent de notre gauche
    val me = if (alone) g.seats.indexOfFirst { it.bot == null } else -1
    val others = if (alone) (1 until g.seats.size).map { (me + it) % g.seats.size } else g.seats.indices.toList()
    val left = others.take((others.size + 1) / 2).reversed()
    val right = others.drop((others.size + 1) / 2)

    Row(modifier.padding(vertical = 4.dp)) {
        listOf(left, null, right).forEach { side ->
            if (side == null) Column(
                Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) { Hero(vm, g, me, anchors) }
            else Column(
                Modifier.width(96.dp).fillMaxHeight().padding(top = if (side.size <= 3) 70.dp else 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
            ) { side.forEach { Player(g, it, small = g.seats.size > 6, Modifier.anchor(anchors, it)) } }
        }
    }
}

/** Nos cartes, posées sur le feutre. */
@Composable
private fun Hero(vm: OfflineViewModel, g: Game, me: Int, anchors: MutableMap<Int, Offset>) {
    if (g.config.realCards) return
    val i = when {
        me >= 0 -> me
        g.actor >= 0 && vm.revealed == g.actor -> g.actor
        else -> return
    }
    val s = g.seats[i]
    if (s.hole.size < 2) return
    Column(
        if (me >= 0) Modifier.anchor(anchors, me) else Modifier,
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        PlaqueBox {
            val detail = if (s.folded) tr("COUCHÉ", "FOLDED") else if (g.board.isNotEmpty()) Hands.name(Hands.score(s.hole + g.board)) else tr("VOS CARTES", "YOUR CARDS")
            Text(detail, color = BrassHi, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.alpha(if (s.folded) .45f else 1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            s.hole.forEach { PlayingCard(it, 62) }
        }
        if (me >= 0) Text(
            listOfNotNull(tr("${s.stack} jetons", "${s.stack} chips"), roles(g, i).ifEmpty { null }, tr("mise ${s.bet}", "bet ${s.bet}").takeIf { s.bet > 0 }).joinToString(" · "),
            color = Ink, fontSize = 12.sp,
        )
    }
}

private fun roles(g: Game, i: Int) = listOfNotNull(
    "D".takeIf { i == g.button }, tr("PB", "SB").takeIf { i == g.smallBlindSeat }, tr("GB", "BB").takeIf { i == g.bigBlindSeat },
).joinToString(" ")

private val AVATARS = listOf(
    R.drawable.avatar_0, R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3, R.drawable.avatar_4, R.drawable.avatar_5,
    R.drawable.avatar_6, R.drawable.avatar_7, R.drawable.avatar_8, R.drawable.avatar_9, R.drawable.avatar_10, R.drawable.avatar_11,
)

/** Portrait du siège [i] : choisi d'après le prénom, sans que deux joueurs de la table aient le même. */
internal fun avatarOf(g: Game, i: Int): Int = portraits(g.seats.map { it.name }, AVATARS.size)[i]

internal fun portraits(names: List<String>, count: Int): List<Int> {
    val taken = mutableSetOf<Int>()
    return names.map { name ->
        var k = Math.floorMod(name.lowercase().trim().hashCode(), count)
        while (k in taken && taken.size < count) k = (k + 1) % count
        taken += k
        k
    }
}

@Composable
private fun Player(g: Game, i: Int, small: Boolean, modifier: Modifier) {
    val s = g.seats[i]
    val playing = g.actor == i
    val size = if (small) 36.dp else 52.dp
    val shape = CutCornerShape(7.dp)
    Column(modifier.alpha(if (s.folded) .5f else 1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(
                Modifier.size(size).background(if (playing) Gold else Color(0xFF3A1D14), CircleShape)
                    .border(if (playing) 3.dp else 1.5.dp, if (playing) BrassHi else Gold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                // portrait peint, le même pour un prénom donné d'une main à l'autre
                Image(
                    painterResource(AVATARS[avatarOf(g, i)]), null,
                    Modifier.fillMaxSize().padding(if (playing) 3.dp else 1.5.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            }
            // cartes cachées, montrées à l'abattage
            if (!s.folded && s.hole.size == 2) s.hole.forEach { PlayingCard(it.takeIf { g.showCards }, if (small) 18 else 22, back = true) }
        }
        Column(
            Modifier.width(94.dp).background(Plaque, shape).border(1.dp, if (playing) BrassHi else Gold, shape).padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("${s.name} ${roles(g, i)}".trim(), color = Ink, fontSize = 12.sp, lineHeight = 14.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp))
            Text("${s.stack}", color = BrassHi, fontSize = 12.sp, lineHeight = 14.sp)
        }
        if (s.bet > 0) ChipPile(s.bet, g.bigBlind, Modifier.size(52.dp, 24.dp))
        val action = listOfNotNull(s.last.ifEmpty { null }, "${s.bet}".takeIf { s.bet > 0 }).joinToString(" ")
        if (action.isNotEmpty()) Text(action, color = Ink, fontSize = 11.sp, lineHeight = 13.sp, maxLines = 1,
            modifier = Modifier.background(Bg.copy(alpha = .7f), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp))
    }
}

@Composable
private fun Controls(vm: OfflineViewModel, g: Game) {
    val actor = g.actor
    val full = Modifier.fillMaxWidth()
    when {
        g.street == Street.DONE -> HandOver(vm, g)
        g.config.realCards && vm.dealt != vm.dealKey -> PlaqueBox(full) {
            Title(
                when (g.street) {
                    Street.PREFLOP -> tr("${g.seats[g.button].name} distribue 2 cartes à chacun", "${g.seats[g.button].name} deals 2 cards to everyone")
                    Street.FLOP -> tr("Distribuez le flop : 3 cartes", "Deal the flop: 3 cards")
                    Street.TURN -> tr("Distribuez le turn : 1 carte", "Deal the turn: 1 card")
                    else -> tr("Distribuez la river : 1 carte", "Deal the river: 1 card")
                }, 17,
            )
            Action3(tr("C'est distribué", "Cards dealt"), Green, full) { vm.confirmDealt() }
        }
        g.seats[actor].bot != null -> PlaqueBox(full) { Text(tr("${g.seats[actor].name} réfléchit…", "${g.seats[actor].name} is thinking…"), color = Muted) }
        !g.config.realCards && vm.humans > 1 && vm.revealed != actor -> PlaqueBox(full) {
            Title(tr("Passe le téléphone à ${g.seats[actor].name}", "Pass the phone to ${g.seats[actor].name}"), 18)
            Text(tr("Les autres ne regardent pas.", "Everyone else, look away."), color = Muted, fontSize = 13.sp)
            Action3(tr("Je suis ${g.seats[actor].name} : voir mes cartes", "I'm ${g.seats[actor].name}: show my cards"), Green, full) { vm.reveal() }
        }
        else -> Turn(vm, g, actor)
    }
}

@Composable
private fun Turn(vm: OfflineViewModel, g: Game, i: Int) {
    val s = g.seats[i]
    val toCall = g.toCall(i)
    val min = g.minRaiseTo(i)
    val max = g.maxRaiseTo(i)
    // « Relancer » ouvre le choix de la mise (vm.raise > 0) ; gardé dans le ViewModel pour survivre au redessin
    val choosing = vm.raise > 0
    val amount = vm.raise.coerceIn(min, max)
    val verb = if (g.currentBet == 0) tr("Miser", "Bet") else tr("Relancer", "Raise")

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Title(if (vm.humans == 1) tr("À toi de jouer", "Your turn") else tr("À toi, ${s.name}", "Your turn, ${s.name}"), 16)
        if (!g.config.realCards && vm.adviceAllowed) {
            Spacer(Modifier.width(10.dp))
            Text(
                if (vm.computing) tr("Calcul…", "Thinking…") else tr("Conseil", "Hint"), color = BrassHi, fontSize = 13.sp,
                modifier = Modifier.background(Plaque, CircleShape).border(1.dp, Gold, CircleShape)
                    .clickable { vm.askAdvice() }.padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
    vm.advice?.let { PlaqueBox(Modifier.fillMaxWidth()) { Text(it.text, color = Ink, fontSize = 14.sp) } }

    if (choosing) PlaqueBox(Modifier.fillMaxWidth()) {
        fun preset(fraction: Double) {
            vm.raise = (g.currentBet + ((g.pot + toCall) * fraction).roundToInt()).coerceIn(min, max)
        }
        if (max > min) {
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
                listOf("Min" to { vm.raise = min }, tr("½ pot", "½ pot") to { preset(0.5) }, "Pot" to { preset(1.0) }, tr("Tapis", "All-in") to { vm.raise = max })
                    .forEach { (label, choose) -> Ghost(label, Modifier.weight(1f)) { choose() } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Action3(tr("Annuler", "Cancel"), Wine, Modifier.weight(1f)) { vm.raise = 0 }
            Action3(if (amount >= max) tr("Tapis $max", "All-in $max") else "$verb $amount", Green, Modifier.weight(2f)) { vm.play(Action.Raise(amount)) }
        }
    } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Action3(tr("Se coucher", "Fold"), Wine, Modifier.weight(1f)) { vm.play(Action.Fold) }
        Action3(
            if (toCall == 0) tr("Parole", "Check") else if (toCall >= s.stack) tr("Tapis $toCall", "All-in $toCall") else tr("Suivre $toCall", "Call $toCall"),
            Amber, Modifier.weight(1f),
        ) { vm.play(if (toCall == 0) Action.Check else Action.Call) }
        if (g.canRaise(i)) Action3(verb, Green, Modifier.weight(1f)) { vm.raise = min }
    }
}

/** Vrai paquet : on désigne le ou les gagnants de chaque pot. */
@Composable
private fun Showdown(vm: OfflineViewModel, g: Game) {
    val pots = g.pots()
    val chosen = remember { pots.map { p -> mutableStateOf(if (p.eligible.size == 1) p.eligible.toSet() else emptySet()) } }
    PlaqueBox(Modifier.fillMaxWidth()) {
        Title(tr("Abattage", "Showdown"), 18)
        Text(tr("Finissez de distribuer les cartes du milieu si besoin, montrez vos mains, puis touchez le gagnant (plusieurs en cas d'égalité).", "Finish dealing the community cards if needed, show your hands, then tap the winner (several if tied)."),
            color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
    pots.forEachIndexed { k, p ->
        PlaqueBox(Modifier.fillMaxWidth()) {
            val name = if (p.eligible.size == 1) tr("Mise non suivie", "Uncalled bet") else if (k == 0) tr("Pot principal", "Main pot") else tr("Pot annexe $k", "Side pot $k")
            Title("$name : ${p.amount}", 16)
            p.eligible.forEach { i ->
                val on = i in chosen[k].value
                Text(
                    (if (on) "\u2713  " else "") + g.seats[i].name,
                    color = if (on) OnBrass else Ink, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().background(if (on) Gold else Color(0xFF0A1B14), RoundedCornerShape(8.dp))
                        .clickable { chosen[k].value = if (on) chosen[k].value - i else chosen[k].value + i }
                        .padding(12.dp),
                )
            }
        }
    }
    Action3(tr("Distribuer les jetons", "Award the chips"), Green, Modifier.fillMaxWidth(), enabled = chosen.all { it.value.isNotEmpty() }) {
        vm.settle(chosen.map { it.value.toList() })
    }
}

@Composable
private fun HandOver(vm: OfflineViewModel, g: Game) {
    val full = Modifier.fillMaxWidth()
    PlaqueBox(full) { g.results.forEach { Text(it, color = Ink, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) } }
    val champion = g.winner
    if (champion != null) {
        PlaqueBox(full) { Title(tr("${champion.name} gagne le tournoi !", "${champion.name} wins the tournament!"), 20) }
        Action3(tr("Nouvelle partie", "New game"), Green, full) { vm.quit() }
        return
    }
    if (!g.config.tournament) g.seats.forEachIndexed { i, s ->
        if (s.stack == 0 && s.bot == null) Action3(tr("${s.name} recave ${g.config.startStack}", "${s.name} rebuys ${g.config.startStack}"), Amber, full) { vm.rebuy(i) }
    }
    val ready = g.canDeal || !g.config.tournament && g.seats.any { it.bot != null && it.stack == 0 }
    Action3(tr("Main suivante", "Next hand"), Green, full, enabled = ready) { vm.nextHand() }
}

/** Une carte ; [card] nulle = emplacement vide, ou carte cachée si [back]. */
@Composable
private fun PlayingCard(card: Card?, width: Int, back: Boolean = false) {
    val shape = RoundedCornerShape((width / 9).dp)
    val fill = if (card != null) Color(0xFFFFFBF0) else if (back) Wine else Color(0x66000000)
    Box(
        Modifier.size(width.dp, (width * 1.4f).dp).background(fill, shape).border(1.dp, Gold, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (card != null) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val ink = if (card.red) Color(0xFFB3261E) else Color(0xFF1A1208)
            val size = (width * .42f).sp
            Text(card.label, color = ink, fontSize = size, fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif, lineHeight = size)
            Text(card.symbol, color = ink, fontSize = size, lineHeight = size)
        }
    }
}
