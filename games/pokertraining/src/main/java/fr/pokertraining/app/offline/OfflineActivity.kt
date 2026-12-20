package fr.pokertraining.app.offline

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val Bg = Color(0xFF170E0A)
private val PanelColor = Color(0xFF2B1A12)
private val PanelDark = Color(0xFF120A06)
private val Brass = Color(0xFFD9B55A)
internal val BrassHi = Color(0xFFECD58F)
internal val BrassLo = Color(0xFF7D5C1F)
internal val OnBrass = Color(0xFF261700)
internal val Ink = Color(0xFFF2E8D0)
internal val Muted = Color(0xFFB5A283)
private val Danger = Color(0xFFE0705F)

/** Texas Hold'em sans serveur : contre des bots, à plusieurs sur le même téléphone, ou avec de vraies cartes. */
class OfflineActivity : ComponentActivity() {
    private val vm: OfflineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Lang.english = getSharedPreferences("poker", MODE_PRIVATE).getString("lang", "fr") == "en"
        Sounds.init(this)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        fullScreen()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Brass, onPrimary = OnBrass, background = Bg, onBackground = Ink,
                    surface = PanelColor, onSurface = Ink, surfaceVariant = PanelDark, onSurfaceVariant = Muted,
                    outline = BrassLo,
                ),
            ) {
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    // le décor va jusqu'aux bords ; chaque écran garde ses marges
                    if (vm.game != null) TableScreen(vm) else Box {
                        Backdrop(dim = .55f)
                        Box(Modifier.safeDrawingPadding()) { SetupScreen(vm, ::finish) }
                    }
                }
            }
        }
        fr.gamecenter.reglages.EdgePanel.attach(this)
    }

    override fun onDestroy() {
        if (isFinishing) Sounds.release()
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) fullScreen()
    }

    /** Masque les informations du haut et les boutons du bas ; un balayage les fait revenir un instant. */
    private fun fullScreen() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
internal fun Title(text: String, size: Int = 24) =
    Text(text, color = BrassHi, fontSize = size.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)

@Composable
private fun Block(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().background(PanelColor.copy(alpha = .93f), RoundedCornerShape(14.dp))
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
internal fun Ghost(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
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
    var showStats by remember { mutableStateOf(false) }
    if (showStats) StatsDialog(vm) { showStats = false }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onBack) { Text("\u2190", fontSize = 24.sp) }
                Title(tr("Partie hors ligne", "Offline game"))
            }
            vm.saved?.let { saved ->
                Block {
                    Title(tr("Partie en cours", "Game in progress"), 18)
                    val kind = if (saved.tournament) tr("Tournoi", "Tournament") else tr("Partie libre", "Cash game")
                    Hint(tr("$kind · ${saved.players} joueurs · ${saved.hand} mains jouées", "$kind · ${saved.players} players · ${saved.hand} hands played"))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Brassy(tr("Reprendre", "Resume"), Modifier.weight(1f)) { vm.resume() }
                        Ghost(tr("Abandonner", "Discard"), Modifier.weight(1f)) { vm.forget() }
                    }
                }
            }
            if (vm.records.isNotEmpty()) Block {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Title(tr("Statistiques", "Statistics"), 18)
                        Hint(tr("${vm.records.size} joueur(s) suivis", "${vm.records.size} player(s) tracked"))
                    }
                    Ghost(tr("Voir", "Show"), Modifier.width(96.dp)) { showStats = true }
                }
            }
            Block {
                Title(tr("Les cartes", "Cards"), 18)
                Choices(listOf(false to tr("Dans l'appli", "In the app"), true to tr("Vrai paquet", "Real deck")), vm.realCards) { vm.realCards = it }
                Hint(
                    if (vm.realCards) tr("Vous distribuez vos cartes ; le téléphone tient les jetons, les blinds, le pot et le tour de parole.", "You deal your own cards; the phone keeps track of chips, blinds, pot and turns.")
                    else tr("L'appli distribue. À plusieurs, on se passe le téléphone ; les bots complètent la table.", "The app deals. Pass the phone around with friends; bots fill the other seats."),
                )
            }
            Block {
                Title(tr("La partie", "Game"), 18)
                Choices(listOf(false to tr("Partie libre", "Cash game"), true to tr("Tournoi", "Tournament")), vm.tournament) { vm.tournament = it }
                Hint(
                    if (vm.tournament) tr("Les blinds montent toutes les 8 mains. Le dernier avec des jetons gagne.", "Blinds go up every 8 hands. Last player with chips wins.")
                    else tr("Blinds fixes. On peut recaver et s'arrêter quand on veut.", "Fixed blinds. You can rebuy and stop whenever you like."),
                )
                Hint(tr("Jetons de départ", "Starting chips"))
                Choices(listOf(1000, 2000, 5000).map { it to "$it" }, vm.stack) { vm.stack = it }
                Hint("Blinds")
                Choices(listOf(5, 10, 25).map { it to "$it / ${it * 2}" }, vm.smallBlind) { vm.smallBlind = it }
            }
            Block {
                Title(tr("La table (${vm.entries.size})", "Table (${vm.entries.size})"), 18)
                val context = LocalContext.current
                val roster = remember { Roster.load(context) }
                val people = vm.entries.filter { vm.realCards || it.level == null }.map { it.name.trim() }
                if (roster.isNotEmpty() && roster != people) TextButton({ vm.useRoster(roster) }) {
                    Text(tr("\uD83D\uDC65 Joueurs habituels : ", "\uD83D\uDC65 Usual players: ") + Roster.preview(roster), color = BrassHi)
                }
                vm.entries.forEachIndexed { i, entry ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            entry.name, { vm.entries[i] = entry.copy(name = it.take(14)) },
                            Modifier.weight(1f), singleLine = true,
                            placeholder = { Text(tr("Joueur ${i + 1}", "Player ${i + 1}")) },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        )
                        if (!vm.realCards) Ghost(entry.level?.label ?: tr("Joueur", "Player"), Modifier.width(112.dp)) {
                            val next = if (entry.level == null) 0 else entry.level.ordinal + 1
                            vm.entries[i] = entry.copy(level = Level.entries.getOrNull(next))
                        }
                        if (vm.entries.size > 2) TextButton(
                            { vm.entries.removeAt(i) }, Modifier.width(36.dp), contentPadding = PaddingValues(0.dp),
                        ) { Text("\u2715", color = Danger) }
                    }
                }
                if (vm.entries.size < 9) Ghost(tr("+ Ajouter une place", "+ Add a seat"), Modifier.fillMaxWidth()) {
                    vm.entries.add(Entry("", null))
                }
                if (!vm.realCards) Hint(tr("Touche « Joueur » ou « Bot » à côté d'un nom pour changer.", "Tap “Player” or “Bot” next to a name to change it."))
            }
            if (!vm.realCards) Block {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Title(tr("Aide à l'entraînement", "Training help"), 18)
                        Hint(tr("Bouton « Conseil » : chances de gagner et action suggérée.", "“Hint” button: odds of winning and suggested action."))
                    }
                    Switch(vm.adviceAllowed, { vm.adviceAllowed = it })
                }
            }
        }
        Brassy(
            if (humans) tr("Commencer", "Start") else tr("Il faut au moins un joueur", "At least one player is needed"),
            Modifier.fillMaxWidth().padding(16.dp), enabled = humans,
        ) { vm.start() }
    }
}

/** Tableau des joueurs, du meilleur bilan au moins bon. */
@Composable
private fun StatsDialog(vm: OfflineViewModel, onClose: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Title(tr("Statistiques", "Statistics"), 20) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                vm.records.entries.sortedByDescending { it.value.net }.forEach { (name, r) ->
                    Column {
                        Text(name, color = BrassHi, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, fontSize = 17.sp)
                        Text(
                            tr("${r.hands} mains · ${r.rate} % gagnées", "${r.hands} hands · ${r.rate}% won"),
                            color = Ink, fontSize = 14.sp,
                        )
                        Text(
                            tr("Plus gros pot : ${r.bestPot} · Bilan : ", "Biggest pot: ${r.bestPot} · Balance: ") +
                                (if (r.net > 0) "+" else "") + r.net,
                            color = if (r.net >= 0) Ink else Danger, fontSize = 14.sp,
                        )
                        if (r.tournaments > 0) Text(
                            tr("\uD83C\uDFC6 ${r.tournaments} tournoi(s) gagné(s)", "\uD83C\uDFC6 ${r.tournaments} tournament(s) won"),
                            color = BrassHi, fontSize = 14.sp,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClose) { Text(tr("Fermer", "Close")) } },
        dismissButton = {
            TextButton({ if (confirm) { vm.clearStats(); onClose() } else confirm = true }) {
                Text(if (confirm) tr("Confirmer l'effacement", "Confirm reset") else tr("Tout effacer", "Reset all"), color = Danger)
            }
        },
    )
}
