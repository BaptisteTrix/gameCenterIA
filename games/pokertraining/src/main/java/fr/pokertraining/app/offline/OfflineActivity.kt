package fr.pokertraining.app.offline

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
                    // le décor va jusqu'aux bords ; chaque écran garde ses marges
                    if (vm.game != null) TableScreen(vm) else Box {
                        Backdrop(dim = .55f)
                        Box(Modifier.safeDrawingPadding()) { SetupScreen(vm, ::finish) }
                    }
                }
            }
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
