package fr.timesup.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.timesup.game.GameViewModel
import fr.timesup.game.MAX_TEAMS
import fr.timesup.game.MIN_TEAMS
import fr.timesup.game.ROUNDS
import fr.timesup.game.TURN_DURATIONS

/**
 * « Mes cartes » : on joue avec ses propres cartes en papier. Le téléphone donne le chrono,
 * dit quelle équipe joue et tient les points de chaque manche.
 */
@Composable
fun PaperScreen(vm: GameViewModel) {
    var renaming by remember { mutableIntStateOf(-1) }
    var confirmReset by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        TopBar("Mes cartes", onBack = vm::goHome)
        Column(
            Modifier.fadeEdges().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "Jouez avec vos propres cartes : le téléphone sert de chrono et de feuille de points.",
                style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            RoundTabs(vm.paperRound) { vm.paperRound = it }
            Clock(vm)
            Scores(vm, onRename = { renaming = it })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (vm.teamNames.size < MAX_TEAMS) SmallButton("+ Équipe", Modifier.weight(1f), onClick = vm::paperAddTeam)
                SmallButton("Nouvelle partie", Modifier.weight(1f)) { confirmReset = true }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (renaming >= 0) RenameDialog(vm, renaming) { renaming = -1 }
    if (confirmReset) AlertDialog(
        onDismissRequest = { confirmReset = false },
        title = { Text("Nouvelle partie ?") },
        text = { Text("Les points des trois manches repartent à zéro.") },
        confirmButton = { TextButton({ vm.paperNewGame(); confirmReset = false }) { Text("Remettre à zéro") } },
        dismissButton = { TextButton({ confirmReset = false }) { Text("Annuler") } },
    )
}

/** Le haut et le bas de la liste s'estompent au lieu d'être coupés net quand on la fait défiler. */
private fun Modifier.fadeEdges(edge: Dp = 20.dp) = graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
    drawContent()
    val f = (edge.toPx() / size.height).coerceIn(0f, .5f)
    drawRect(Brush.verticalGradient(0f to Color.Transparent, f to Color.Black, 1f - f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
}

@Composable
private fun RoundTabs(selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ROUNDS.forEachIndexed { i, r ->
            val on = i == selected
            Surface(
                onClick = { onSelect(i) },
                shape = RoundedCornerShape(14.dp),
                color = if (on) Ink else Color.White,
                contentColor = if (on) Yellow else Ink,
                border = InkBorder,
                modifier = Modifier.weight(1f).heightIn(min = 76.dp),
            ) {
                // Trois lignes courtes plutôt qu'une longue : tient même avec une grande taille de texte.
                Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(r.emoji, fontSize = 18.sp, maxLines = 1)
                    Text("Manche ${i + 1}", fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, softWrap = false)
                    Text(r.title, fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun Clock(vm: GameViewModel) {
    val seconds = ((vm.paperLeftMs + 999) / 1000).toInt()
    val over = vm.paperLeftMs <= 0
    val urgent = vm.paperRunning && seconds <= 5
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, border = InkBorder, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(teamColor(vm.paperTeam)))
                Spacer(Modifier.width(8.dp))
                Text("Au tour de ${vm.paperTeamName(vm.paperTeam)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Text(
                if (over) "Temps écoulé !" else "%d:%02d".format(seconds / 60, seconds % 60),
                fontSize = if (over) 40.sp else 72.sp, fontWeight = FontWeight.Black,
                color = if (over || urgent) Red else Ink, textAlign = TextAlign.Center,
            )
            if (over) {
                BigButton("Équipe suivante : ${vm.paperTeamName((vm.paperTeam + 1) % vm.teamNames.size)}", onClick = vm::paperNextTeam)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigButton(if (vm.paperRunning) "⏸ Pause" else "▶ Lancer", modifier = Modifier.weight(1.6f), onClick = vm::paperStartPause)
                    BigButton("↺", modifier = Modifier.weight(1f), colors = whiteButtonColors(), onClick = vm::paperResetTimer)
                }
                if (!vm.paperRunning) TextButton(onClick = vm::paperNextTeam) {
                    Text("Passer à l'équipe suivante", color = Ink)
                }
            }
            Text("Durée d'un tour", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TURN_DURATIONS.forEach { d ->
                    val on = d == vm.turnSeconds
                    Surface(
                        onClick = { vm.paperDuration(d) },
                        enabled = !vm.paperRunning,
                        shape = RoundedCornerShape(10.dp),
                        color = if (on) Ink else Color.White,
                        contentColor = if (on) Yellow else Ink,
                        border = InkBorder,
                        modifier = Modifier.weight(1f),
                    ) { Text("${d} s", Modifier.padding(vertical = 8.dp), fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, softWrap = false, textAlign = TextAlign.Center) }
                }
            }
        }
    }
}

@Composable
private fun Scores(vm: GameViewModel, onRename: (Int) -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, border = InkBorder, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Points · manche ${vm.paperRound + 1}", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Total", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Touchez le nom d'une équipe pour le changer.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            vm.teamNames.indices.forEach { t ->
                val points = vm.paperScores.getOrNull(t)?.getOrNull(vm.paperRound) ?: 0
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(teamColor(t)))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        vm.paperTeamName(t), Modifier.weight(1f).clickable { onRename(t) },
                        style = MaterialTheme.typography.titleMedium, maxLines = 1,
                        fontWeight = if (t == vm.paperTeam) FontWeight.Black else FontWeight.Normal,
                    )
                    Step("−", enabled = points > 0) { vm.paperPoint(t, -1) }
                    Text("$points", Modifier.width(44.dp), fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    Step("+") { vm.paperPoint(t, +1) }
                    Text("${vm.paperTotal(t)}", Modifier.width(44.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Step(label: String, enabled: Boolean = true, onClick: () -> Unit) = Surface(
    onClick = onClick, enabled = enabled, shape = CircleShape,
    color = if (label == "+") Red else Color.White, contentColor = if (label == "+") Color.White else Ink,
    modifier = Modifier.size(42.dp).border(2.dp, Ink.copy(alpha = if (enabled) 1f else .3f), CircleShape),
) { Box(contentAlignment = Alignment.Center) { Text(label, fontSize = 24.sp, fontWeight = FontWeight.Bold) } }

@Composable
private fun SmallButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) = Surface(
    onClick = onClick, shape = RoundedCornerShape(14.dp), color = Color.White, contentColor = Ink, border = InkBorder,
    modifier = modifier.heightIn(min = 52.dp),
) { Box(Modifier.padding(horizontal = 8.dp, vertical = 10.dp), contentAlignment = Alignment.Center) { Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center) } }

@Composable
private fun RenameDialog(vm: GameViewModel, team: Int, onDone: () -> Unit) {
    var name by remember { mutableStateOf(vm.teamNames.getOrElse(team) { "" }) }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text("Nom de l'équipe") },
        text = {
            OutlinedTextField(
                name, { name = it.take(24) }, singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        },
        confirmButton = { TextButton({ vm.paperRename(team, name); onDone() }) { Text("OK") } },
        dismissButton = {
            if (vm.teamNames.size > MIN_TEAMS) TextButton({ vm.paperRemoveTeam(team); onDone() }) { Text("Retirer l'équipe", color = Red) }
            else TextButton(onDone) { Text("Annuler") }
        },
    )
}
