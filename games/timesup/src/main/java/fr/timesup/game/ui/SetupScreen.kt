@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package fr.timesup.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.timesup.game.GameViewModel
import fr.timesup.game.MAX_TEAMS
import fr.timesup.game.MIN_TEAMS
import fr.timesup.game.TURN_DURATIONS
import fr.timesup.game.Words
import kotlin.math.roundToInt

@Composable
fun SetupScreen(vm: GameViewModel) {
    var newWord by remember { mutableStateOf("") }
    val (customCount, randomCount) = vm.plannedDeck()
    val total = customCount + randomCount

    fun submitWord() {
        vm.addCustomWords(newWord)
        newWord = ""
    }

    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        TopBar("Nouvelle partie", onBack = vm::goHome)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SectionTitle("Équipes") }
            itemsIndexed(vm.teamNames) { i, name ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(teamColor(i))
                    )
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { vm.renameTeam(i, it) },
                        singleLine = true,
                        placeholder = { Text("Équipe ${i + 1}") },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { vm.removeTeam(i) }, enabled = vm.teamNames.size > MIN_TEAMS) {
                        Icon(Icons.Filled.Delete, contentDescription = "Supprimer l'équipe")
                    }
                }
            }
            if (vm.teamNames.size < MAX_TEAMS) {
                item {
                    TextButton(onClick = vm::addTeam) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Ajouter une équipe")
                    }
                }
            }

            item { Divider() }
            item {
                SectionTitle("Nombre de cartes : ${vm.cardCount}")
                Slider(
                    value = vm.cardCount.toFloat(),
                    onValueChange = { vm.cardCount = (it / 5).roundToInt() * 5 },
                    valueRange = 10f..80f,
                    steps = 13,
                )
            }

            item {
                SectionTitle("Durée d'un tour")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TURN_DURATIONS.forEach { s ->
                        FilterChip(
                            selected = vm.turnSeconds == s,
                            onClick = { vm.turnSeconds = s },
                            label = { Text("$s s") },
                        )
                    }
                }
            }

            item { Divider() }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Thèmes", Modifier.weight(1f))
                    val allSelected = vm.selectedCategories.size == Words.categories.size
                    TextButton(onClick = { vm.selectAllCategories(!allSelected) }) {
                        Text(if (allSelected) "Aucun" else "Tous")
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Words.categories.forEach { cat ->
                        FilterChip(
                            selected = cat.id in vm.selectedCategories,
                            onClick = { vm.toggleCategory(cat.id) },
                            label = { Text("${cat.emoji} ${cat.label}") },
                        )
                    }
                }
            }

            item { Divider() }
            item {
                SectionTitle("Mots personnalisés")
                Text(
                    "Ajoutez vos propres cartes (amis, private jokes…). Séparez-les par des virgules.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newWord,
                        onValueChange = { newWord = it },
                        singleLine = true,
                        placeholder = { Text("ex : Tonton Michel") },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitWord() }),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = ::submitWord, enabled = newWord.isNotBlank()) {
                        Icon(Icons.Filled.Add, contentDescription = "Ajouter")
                    }
                }
                if (vm.customWords.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        vm.customWords.forEach { w ->
                            InputChip(
                                selected = false,
                                onClick = { vm.removeCustomWord(w) },
                                label = { Text(w) },
                                trailingIcon = {
                                    Icon(Icons.Filled.Close, contentDescription = "Retirer", Modifier.size(18.dp))
                                },
                            )
                        }
                    }
                    TextButton(onClick = vm::clearCustomWords) { Text("Tout effacer") }
                }
            }

            item { Divider() }
            item {
                SectionTitle("Options")
                SwitchRow(
                    "Autoriser à passer en manche 1",
                    vm.allowSkipFirstRound,
                ) { vm.allowSkipFirstRound = it }
                SwitchRow("Sons", vm.soundOn) { vm.soundOn = it }
            }
        }

        HorizontalDivider(thickness = 2.dp, color = Ink)
        Surface(color = Color.Transparent) {
            Column(Modifier.padding(16.dp)) {
                val detail = when {
                    customCount == 0 -> "$total cartes"
                    randomCount == 0 -> "$total cartes perso"
                    else -> "$total cartes ($customCount perso + $randomCount au hasard)"
                }
                Text(
                    if (total == 0) "Choisissez au moins un thème ou ajoutez des mots" else "Pioche : $detail",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(8.dp))
                BigButton("Commencer", onClick = vm::startGame, enabled = total > 0)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun Divider() = HorizontalDivider(Modifier.padding(vertical = 4.dp))

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
