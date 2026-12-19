package fr.timesup.game.ui

import androidx.compose.foundation.border
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.timesup.game.GameViewModel
import fr.timesup.game.ROUNDS

@Composable
fun RoundIntroScreen(vm: GameViewModel) {
    val info = ROUNDS[vm.round]
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "MANCHE ${vm.round + 1} / ${ROUNDS.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(16.dp))
            Text(info.emoji, fontSize = 88.sp)
            Spacer(Modifier.height(8.dp))
            Text(info.title, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(20.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Text(
                    info.rule,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(20.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "${vm.deckSize} cartes · ${vm.turnSeconds} s par tour" +
                    if (vm.round > 0 || vm.allowSkipFirstRound) " · passer autorisé" else " · pas de passe",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (vm.round > 0) {
                Spacer(Modifier.height(24.dp))
                Scoreboard(vm, upToRound = vm.round - 1)
            }
        }
        Spacer(Modifier.height(16.dp))
        BigButton("C'est parti !", onClick = vm::beginRound, guarded = true)
    }
}

@Composable
fun TurnReadyScreen(vm: GameViewModel) {
    val color = teamColor(vm.currentTeam)
    LightStatusBarIcons()
    Box(Modifier.fillMaxSize()) {
        Cadran(base = color, ring = Color.White.copy(alpha = 0.08f).compositeOver(color), ticks = Color.White.copy(alpha = 0.45f))
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Au tour de l'équipe", style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.85f))
                Spacer(Modifier.height(8.dp))
                Text(
                    vm.teams[vm.currentTeam],
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "${ROUNDS[vm.round].emoji} Manche ${vm.round + 1} : ${ROUNDS[vm.round].title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${vm.remainingCount} carte${if (vm.remainingCount > 1) "s" else ""} restante${if (vm.remainingCount > 1) "s" else ""} · ${vm.turnSeconds} secondes",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(32.dp))
                Text(
                    "Donnez le téléphone à la personne qui fait deviner.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = vm::startTurn,
                enabled = rememberTapGuard(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = color,
                    disabledContainerColor = Color(0xFFEDEDED),
                    disabledContentColor = color.copy(alpha = 0.6f),
                ),
                shape = RoundedCornerShape(18.dp),
                border = InkBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .inkShadow(18.dp),
            ) {
                Text("▶  Lancer le chrono", fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun PlayingScreen(vm: GameViewModel, onQuit: () -> Unit) {
    val color = teamColor(vm.currentTeam)
    val totalMs = vm.turnSeconds * 1000f
    val seconds = ((vm.timeLeftMs + 999) / 1000).toInt()
    val urgent = seconds <= 5
    val timerColor by animateColorAsState(
        if (urgent) MaterialTheme.colorScheme.error else color,
        tween(300),
        label = "timerColor",
    )

    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .inkShadow(16.dp, 4.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(InkBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    vm.teams[vm.currentTeam],
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Text(
                    "${ROUNDS[vm.round].emoji} ${ROUNDS[vm.round].title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(onClick = { if (vm.paused) vm.resume() else vm.pause() }) {
                Text(if (vm.paused) "Reprendre" else "Pause")
            }
        }

        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .size(148.dp)
                .background(Color.White, CircleShape)
                .border(InkBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                progress = { vm.timeLeftMs / totalMs },
                modifier = Modifier.size(132.dp),
                color = timerColor,
                strokeWidth = 12.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )
            Text(
                "$seconds",
                fontSize = 52.sp,
                fontWeight = FontWeight.Black,
                color = timerColor,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            fontWeight = FontWeight.Bold,
            text = "✅ ${vm.turnFound.size} trouvée${if (vm.turnFound.size > 1) "s" else ""}   ·   🃏 ${vm.remainingCount} restante${if (vm.remainingCount > 1) "s" else ""}",
            style = MaterialTheme.typography.titleSmall,
            color = Ink,
            modifier = Modifier
                .background(Color.White, CircleShape)
                .padding(horizontal = 14.dp, vertical = 4.dp),
        )
        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .inkShadow(28.dp, 8.dp),
            shape = RoundedCornerShape(28.dp),
            border = InkBorder,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                if (vm.paused) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⏸️", fontSize = 64.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Pause", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(20.dp))
                        Button(onClick = vm::resume) { Text("Reprendre") }
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = onQuit) { Text("Quitter la partie") }
                    }
                } else {
                    AnimatedContent(
                        targetState = vm.cardSerial to vm.currentCard,
                        transitionSpec = {
                            (slideInHorizontally { it / 2 } + fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith
                                (slideOutHorizontally { -it / 2 } + fadeOut())
                        },
                        label = "card",
                    ) { (_, word) ->
                        Text(
                            word ?: "",
                            fontSize = cardFontSize(word ?: ""),
                            lineHeight = cardFontSize(word ?: "") * 1.15f,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = vm::skip,
                enabled = vm.canSkip && !vm.paused,
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp)
                    .inkShadow(20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = whiteButtonColors(),
                border = InkBorder,
            ) {
                Text("Passer", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = vm::found,
                enabled = !vm.paused,
                colors = redButtonColors(),
                border = InkBorder,
                modifier = Modifier
                    .weight(1.6f)
                    .height(84.dp)
                    .inkShadow(20.dp),
                shape = RoundedCornerShape(20.dp),
            ) {
                Text("Trouvé !", fontSize = 26.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

private fun cardFontSize(word: String) = when {
    word.length <= 10 -> 46.sp
    word.length <= 16 -> 40.sp
    word.length <= 24 -> 34.sp
    else -> 28.sp
}

@Composable
fun TurnSummaryScreen(vm: GameViewModel) {
    val points = vm.summaryChecks.count { it.value }
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp),
    ) {
        Text(
            if (vm.turnTimedOut) "⏰ Temps écoulé !" else "🎉 Plus de cartes !",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            vm.teams[vm.currentTeam],
            style = MaterialTheme.typography.titleMedium,
            color = teamColor(vm.currentTeam),
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Décochez une carte en cas d'erreur : elle retournera dans la pioche.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(InkBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp),
        ) {
            if (vm.turnFound.isEmpty()) {
                item {
                    Text(
                        "Aucune carte trouvée 😅",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            items(vm.turnFound) { word ->
                CheckRow(word, vm.summaryChecks[word] == true) { vm.toggleSummaryCheck(word) }
            }
            vm.timeoutCard?.let { word ->
                item {
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Text(
                        "Carte en cours à la sonnerie — trouvée de justesse ?",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CheckRow(word, vm.summaryChecks[word] == true) { vm.toggleSummaryCheck(word) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "+$points point${if (points > 1) "s" else ""}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = Ink,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .background(Color.White, CircleShape)
                .padding(horizontal = 18.dp, vertical = 2.dp),
        )
        Spacer(Modifier.height(12.dp))
        BigButton("Valider", onClick = vm::confirmSummary, guarded = true)
    }
}

@Composable
private fun CheckRow(word: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
        Text(
            word,
            style = MaterialTheme.typography.titleMedium,
            color = if (checked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun RoundEndScreen(vm: GameViewModel) {
    val last = vm.round == ROUNDS.lastIndex
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("🏁", fontSize = 72.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "Fin de la manche ${vm.round + 1}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Toutes les cartes ont été devinées !",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
            Scoreboard(vm, upToRound = vm.round)
        }
        Spacer(Modifier.height(16.dp))
        BigButton(if (last) "Voir les résultats 🏆" else "Manche suivante", onClick = vm::nextRound, guarded = true)
    }
}

@Composable
fun GameEndScreen(vm: GameViewModel) {
    val best = vm.teams.indices.maxOf { vm.total(it) }
    val winners = vm.teams.indices.filter { vm.total(it) == best }
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("🏆", fontSize = 96.sp)
            Spacer(Modifier.height(8.dp))
            if (winners.size == 1) {
                Text("Victoire de l'équipe", style = MaterialTheme.typography.titleLarge)
                Text(
                    vm.teams[winners[0]],
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = teamColor(winners[0]),
                    textAlign = TextAlign.Center,
                )
            } else {
                Text("Égalité !", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
                Text(
                    winners.joinToString(" & ") { vm.teams[it] },
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                "$best point${if (best > 1) "s" else ""}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
            Scoreboard(vm, upToRound = ROUNDS.lastIndex, sorted = true)
        }
        Spacer(Modifier.height(16.dp))
        BigButton("Rejouer", onClick = vm::startGame, guarded = true)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = vm::goHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = whiteButtonColors(),
            border = InkBorder,
        ) { Text("Accueil", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun Scoreboard(vm: GameViewModel, upToRound: Int, sorted: Boolean = false) {
    val order = vm.teams.indices.let { idx -> if (sorted) idx.sortedByDescending { vm.total(it) } else idx.toList() }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = InkBorder,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Équipe", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                for (r in 0..upToRound) {
                    Text(
                        "M${r + 1}",
                        Modifier.width(40.dp),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text("Total", Modifier.width(52.dp), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.End)
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            order.forEachIndexed { rank, t ->
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (sorted) {
                        Text("${rank + 1}.", Modifier.width(26.dp), fontWeight = FontWeight.Bold)
                    }
                    Box(
                        Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(teamColor(t))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        vm.teams[t],
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                    for (r in 0..upToRound) {
                        Text(
                            "${vm.scores[t][r]}",
                            Modifier.width(40.dp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        "${(0..upToRound).sumOf { vm.scores[t][it] }}",
                        Modifier.width(52.dp),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}
