package fr.timesup.game.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import fr.timesup.game.R
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.timesup.game.GameViewModel
import fr.timesup.game.Screen

@Composable
fun TimesUpApp(vm: GameViewModel) {
    var confirmQuit by remember { mutableStateOf(false) }
    val inGame = vm.screen !in setOf(Screen.HOME, Screen.SETUP, Screen.RULES, Screen.GAME_END)

    BackHandler(enabled = vm.screen != Screen.HOME) {
        if (inGame) {
            vm.pause()
            confirmQuit = true
        } else {
            vm.goHome()
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // Pas de graduations derrière les longues listes, pour rester lisible.
        Cadran(ticks = if (vm.screen == Screen.SETUP || vm.screen == Screen.RULES || vm.screen == Screen.PAPER) null else Red)
        AnimatedContent(
            targetState = vm.screen,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
            label = "screen",
        ) { screen ->
            // Sur tablette, le contenu reste à une largeur confortable, centré sur le cadran.
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
              Box(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                when (screen) {
                    Screen.HOME -> HomeScreen(vm)
                    Screen.RULES -> RulesScreen(vm)
                    Screen.SETUP -> SetupScreen(vm)
                    Screen.ROUND_INTRO -> RoundIntroScreen(vm)
                    Screen.TURN_READY -> TurnReadyScreen(vm)
                    Screen.PLAYING -> PlayingScreen(vm, onQuit = { confirmQuit = true })
                    Screen.TURN_SUMMARY -> TurnSummaryScreen(vm)
                    Screen.ROUND_END -> RoundEndScreen(vm)
                    Screen.GAME_END -> GameEndScreen(vm)
                    Screen.PAPER -> PaperScreen(vm)
                }
              }
            }
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text("Quitter la partie ?") },
            text = { Text("La partie en cours et les scores seront perdus.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmQuit = false
                    vm.goHome()
                }) { Text("Quitter") }
            },
            dismissButton = {
                TextButton(onClick = { confirmQuit = false }) { Text("Continuer") }
            },
        )
    }
}

@Composable
fun HomeScreen(vm: GameViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painterResource(R.drawable.timesup_medal),
            contentDescription = null,
            modifier = Modifier
                .size(190.dp)
                .border(5.dp, Ink, CircleShape)
                .clip(CircleShape),
        )
        Spacer(Modifier.height(28.dp))
        OutlinedTitle("TIME'S UP!")
        Spacer(Modifier.height(8.dp))
        Text(
            "Décrire, un mot, mimer :\nle jeu d'ambiance en 3 manches",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        BigButton("Nouvelle partie", onClick = vm::openSetup)
        Spacer(Modifier.height(12.dp))
        // Avec ses propres cartes en papier : chrono et feuille de points seulement.
        OutlinedButton(
            onClick = vm::openPaper,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .inkShadow(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = whiteButtonColors(),
            border = InkBorder,
        ) { Text("🃏 Jouer avec mes cartes", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = vm::openRules,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .inkShadow(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = whiteButtonColors(),
            border = InkBorder,
        ) { Text("Règles du jeu", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun RulesScreen(vm: GameViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        TopBar("Règles du jeu", onBack = vm::goHome)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RuleBlock(
                "🎯 Le but",
                "Faire deviner un maximum de cartes à son équipe. Les mêmes cartes sont jouées pendant les 3 manches : " +
                    "retenez-les bien, elles reviennent !"
            )
            RuleBlock(
                "🔁 Un tour",
                "À chaque tour, une équipe a un temps limité. Un joueur fait deviner les cartes une à une, ses coéquipiers " +
                    "répondent. Appuyez sur « Trouvé ! » quand c'est bon. Changez de joueur qui fait deviner à chaque tour de l'équipe."
            )
            RuleBlock("🗣️ Manche 1 — Description", fr.timesup.game.ROUNDS[0].rule + " Par défaut, on ne peut pas passer de carte.")
            RuleBlock("☝️ Manche 2 — Un seul mot", fr.timesup.game.ROUNDS[1].rule + " Vous pouvez passer une carte.")
            RuleBlock("🤸 Manche 3 — Mime", fr.timesup.game.ROUNDS[2].rule + " Vous pouvez passer une carte.")
            RuleBlock(
                "⏰ Fin du temps",
                "La carte en cours retourne dans la pioche. Si elle a été trouvée pile à la sonnerie, vous pouvez la valider " +
                    "sur l'écran récapitulatif. Décochez une carte en cas de triche ou d'erreur."
            )
            RuleBlock(
                "🏆 Victoire",
                "Chaque carte trouvée rapporte 1 point. Une manche se termine quand toute la pioche a été devinée. " +
                    "Après les 3 manches, l'équipe qui a le plus de points gagne !"
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RuleBlock(title: String, text: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

/**
 * Faux tant que [delayMs] ne s'est pas écoulé depuis l'affichage : évite qu'un joueur qui tapait
 * frénétiquement sur « Trouvé ! » à la sonnerie valide l'écran suivant par accident.
 */
@Composable
fun rememberTapGuard(delayMs: Long = 1000): Boolean {
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMs)
        ready = true
    }
    return ready
}

/** Icônes de la barre d'état en clair (pour les écrans sur fond coloré). */
@Composable
fun LightStatusBarIcons() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        onDispose { controller?.isAppearanceLightStatusBars = true }
    }
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    guarded: Boolean = false,
    colors: ButtonColors = redButtonColors(),
) {
    val ready = if (guarded) rememberTapGuard() else true
    Button(
        onClick = onClick,
        enabled = enabled && ready,
        colors = colors,
        shape = RoundedCornerShape(16.dp),
        border = InkBorder,
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .inkShadow(16.dp),
    ) {
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
