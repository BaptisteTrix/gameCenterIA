package fr.timesup.game

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Screen { HOME, RULES, SETUP, ROUND_INTRO, TURN_READY, PLAYING, TURN_SUMMARY, ROUND_END, GAME_END, PAPER }

data class RoundInfo(val title: String, val emoji: String, val rule: String)

val ROUNDS = listOf(
    RoundInfo(
        "Description", "🗣️",
        "Décrivez la carte avec autant de mots que vous voulez, sans prononcer le mot lui-même ni un mot de la même famille."
    ),
    RoundInfo(
        "Un seul mot", "☝️",
        "Un seul mot pour faire deviner ! Votre équipe n'a droit qu'à une seule proposition par carte."
    ),
    RoundInfo(
        "Mime", "🤸",
        "Plus aucun mot : mimez la carte ! Les bruitages sont tolérés."
    ),
)

const val MIN_TEAMS = 2
const val MAX_TEAMS = 6
val TURN_DURATIONS = listOf(30, 45, 60, 90)

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("timesup", Context.MODE_PRIVATE)
    private val feedback = Feedback(app) { soundOn }

    var screen by mutableStateOf(Screen.HOME)
        private set

    // --- Réglages ---
    val teamNames = mutableStateListOf<String>()
    var cardCount by mutableIntStateOf(40)
    var turnSeconds by mutableIntStateOf(30)
    var allowSkipFirstRound by mutableStateOf(false)
    var soundOn by mutableStateOf(true)
    val selectedCategories = mutableStateListOf<String>()
    val customWords = mutableStateListOf<String>()

    // --- Partie en cours ---
    var teams by mutableStateOf(listOf<String>())
        private set
    var deckSize by mutableIntStateOf(0)
        private set
    private val remaining = ArrayDeque<String>()
    var remainingCount by mutableIntStateOf(0)
        private set
    var round by mutableIntStateOf(0)
        private set
    var currentTeam by mutableIntStateOf(0)
        private set
    /** scores[équipe][manche] */
    var scores by mutableStateOf(listOf<List<Int>>())
        private set
    var currentCard by mutableStateOf<String?>(null)
        private set
    var cardSerial by mutableIntStateOf(0)
        private set
    val turnFound = mutableStateListOf<String>()
    var timeoutCard by mutableStateOf<String?>(null)
        private set
    var turnTimedOut by mutableStateOf(false)
        private set
    val summaryChecks = mutableStateMapOf<String, Boolean>()
    var timeLeftMs by mutableLongStateOf(0L)
        private set
    var paused by mutableStateOf(false)
        private set
    private var timerJob: Job? = null

    val canSkip: Boolean
        get() = (round > 0 || allowSkipFirstRound) && remainingCount > 1

    init {
        loadSettings()
    }

    // --- Navigation ---

    fun openSetup() {
        screen = Screen.SETUP
    }

    fun openRules() {
        screen = Screen.RULES
    }

    fun goHome() {
        saveSettings()
        stopTimer()
        stopPaperTimer()
        paused = false
        currentCard = null
        screen = Screen.HOME
    }

    // --- Réglages ---

    fun addTeam() {
        if (teamNames.size < MAX_TEAMS) teamNames.add("Équipe ${teamNames.size + 1}")
    }

    fun removeTeam(index: Int) {
        if (teamNames.size > MIN_TEAMS) teamNames.removeAt(index)
    }

    fun renameTeam(index: Int, name: String) {
        teamNames[index] = name.take(24)
    }

    fun toggleCategory(id: String) {
        if (id in selectedCategories) selectedCategories.remove(id) else selectedCategories.add(id)
    }

    fun selectAllCategories(all: Boolean) {
        selectedCategories.clear()
        if (all) selectedCategories.addAll(Words.categories.map { it.id })
    }

    /** Ajoute un ou plusieurs mots séparés par des virgules, points-virgules ou retours à la ligne. */
    fun addCustomWords(text: String) {
        text.split(',', ';', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { w -> if (customWords.none { it.equals(w, ignoreCase = true) }) customWords.add(w.take(40)) }
    }

    fun removeCustomWord(word: String) {
        customWords.remove(word)
    }

    fun clearCustomWords() {
        customWords.clear()
    }

    /** (mots perso, mots tirés au hasard) qui composeront la pioche. */
    fun plannedDeck(): Pair<Int, Int> {
        val custom = customWords.size
        val pool = randomPool().size
        return custom to minOf(pool, (cardCount - custom).coerceAtLeast(0))
    }

    private fun randomPool(): List<String> {
        val customKeys = customWords.map { it.lowercase() }.toSet()
        return Words.categories
            .filter { it.id in selectedCategories }
            .flatMap { it.words }
            .distinct()
            .filter { it.lowercase() !in customKeys }
    }

    // --- Déroulement de la partie ---

    fun startGame() {
        teams = teamNames.mapIndexed { i, n -> n.trim().ifEmpty { "Équipe ${i + 1}" } }
        val deck = buildDeck()
        if (deck.isEmpty() || teams.size < MIN_TEAMS) return
        saveSettings()
        saveRecent(deck)
        deckSize = deck.size
        scores = List(teams.size) { List(ROUNDS.size) { 0 } }
        round = 0
        currentTeam = 0
        resetDeck(deck)
        screen = Screen.ROUND_INTRO
    }

    private var deck: List<String> = emptyList()

    private fun buildDeck(): List<String> {
        val recent = loadRecent()
        // On mélange puis on place en dernier les cartes jouées récemment, pour varier d'une partie à l'autre
        val pool = randomPool().shuffled().sortedBy { it in recent }
        val needed = (cardCount - customWords.size).coerceAtLeast(0)
        return (customWords.toList() + pool.take(needed)).shuffled().also { deck = it }
    }

    private fun resetDeck(cards: List<String>) {
        remaining.clear()
        remaining.addAll(cards.shuffled())
        currentCard = null
        updateRemaining()
    }

    fun beginRound() {
        screen = Screen.TURN_READY
    }

    fun startTurn() {
        turnFound.clear()
        timeoutCard = null
        turnTimedOut = false
        paused = false
        timeLeftMs = turnSeconds * 1000L
        drawCard()
        screen = Screen.PLAYING
        runTimer()
    }

    fun found() {
        val card = currentCard ?: return
        if (paused) return
        feedback.found()
        turnFound.add(card)
        currentCard = null
        if (remaining.isEmpty()) endTurn(timedOut = false) else drawCard()
    }

    fun skip() {
        val card = currentCard ?: return
        if (paused || !canSkip) return
        feedback.skip()
        remaining.addLast(card)
        drawCard()
    }

    fun pause() {
        if (screen == Screen.PLAYING && !paused) {
            paused = true
            stopTimer()
        }
    }

    fun resume() {
        if (screen == Screen.PLAYING && paused) {
            paused = false
            runTimer()
        }
    }

    fun toggleSummaryCheck(word: String) {
        summaryChecks[word] = summaryChecks[word] != true
    }

    fun confirmSummary() {
        val words = turnFound + listOfNotNull(timeoutCard)
        val points = words.count { summaryChecks[it] == true }
        val back = words.filter { summaryChecks[it] != true }
        scores = scores.mapIndexed { t, rounds ->
            if (t == currentTeam) rounds.mapIndexed { r, s -> if (r == round) s + points else s } else rounds
        }
        if (back.isNotEmpty()) {
            val all = (remaining + back).shuffled()
            remaining.clear()
            remaining.addAll(all)
        }
        turnFound.clear()
        timeoutCard = null
        summaryChecks.clear()
        currentTeam = (currentTeam + 1) % teams.size
        updateRemaining()
        screen = if (remaining.isEmpty()) Screen.ROUND_END else Screen.TURN_READY
    }

    fun nextRound() {
        if (round >= ROUNDS.lastIndex) {
            screen = Screen.GAME_END
        } else {
            round++
            resetDeck(deck)
            screen = Screen.ROUND_INTRO
        }
    }

    fun total(team: Int): Int = scores.getOrNull(team)?.sum() ?: 0

    private fun drawCard() {
        currentCard = remaining.removeFirstOrNull()
        cardSerial++
        updateRemaining()
    }

    private fun updateRemaining() {
        remainingCount = remaining.size + if (currentCard != null) 1 else 0
    }

    private fun endTurn(timedOut: Boolean) {
        stopTimer()
        turnTimedOut = timedOut
        timeoutCard = currentCard
        currentCard = null
        if (timedOut) feedback.buzzer()
        summaryChecks.clear()
        turnFound.forEach { summaryChecks[it] = true }
        timeoutCard?.let { summaryChecks[it] = false }
        screen = Screen.TURN_SUMMARY
    }

    private fun runTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            var last = SystemClock.elapsedRealtime()
            while (timeLeftMs > 0) {
                delay(50)
                val now = SystemClock.elapsedRealtime()
                val before = timeLeftMs
                timeLeftMs = (timeLeftMs - (now - last)).coerceAtLeast(0)
                last = now
                val secBefore = (before + 999) / 1000
                val secNow = (timeLeftMs + 999) / 1000
                if (secNow != secBefore && secNow in 1..5) feedback.tick()
            }
            timerJob = null
            endTurn(timedOut = true)
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    // --- Mes cartes : on joue avec ses propres cartes, le téléphone sert de chrono et de feuille de points ---

    var paperScores by mutableStateOf(listOf<List<Int>>())
        private set
    var paperRound by mutableIntStateOf(0)
    var paperTeam by mutableIntStateOf(0)
        private set
    var paperLeftMs by mutableLongStateOf(30_000L)
        private set
    var paperRunning by mutableStateOf(false)
        private set
    private var paperJob: Job? = null

    /** Les équipes viennent des réglages ; les points de la partie restent tant que l'appli est ouverte. */
    fun openPaper() {
        if (paperScores.size != teamNames.size) paperScores = List(teamNames.size) { List(ROUNDS.size) { 0 } }
        paperTeam = paperTeam.coerceIn(0, teamNames.size - 1)
        if (!paperRunning) paperLeftMs = turnSeconds * 1000L
        screen = Screen.PAPER
    }

    fun paperTeamName(t: Int) = teamNames.getOrNull(t)?.trim()?.ifEmpty { null } ?: "Équipe ${t + 1}"

    fun paperTotal(t: Int) = paperScores.getOrNull(t)?.sum() ?: 0

    fun paperPoint(team: Int, delta: Int) {
        paperScores = paperScores.mapIndexed { t, rounds ->
            if (t == team) rounds.mapIndexed { r, v -> if (r == paperRound) (v + delta).coerceAtLeast(0) else v } else rounds
        }
    }

    fun paperAddTeam() {
        if (teamNames.size >= MAX_TEAMS) return
        addTeam()
        paperScores = paperScores + listOf(List(ROUNDS.size) { 0 })
        saveSettings()
    }

    fun paperRemoveTeam(t: Int) {
        if (teamNames.size <= MIN_TEAMS) return
        removeTeam(t)
        paperScores = paperScores.filterIndexed { i, _ -> i != t }
        if (paperTeam >= teamNames.size) paperTeam = 0
        saveSettings()
    }

    fun paperRename(t: Int, name: String) {
        renameTeam(t, name)
        saveSettings()
    }

    fun paperDuration(seconds: Int) {
        turnSeconds = seconds
        saveSettings()
        if (!paperRunning) paperLeftMs = seconds * 1000L
    }

    fun paperStartPause() {
        if (paperRunning) {
            stopPaperTimer()
            return
        }
        if (paperLeftMs <= 0) paperLeftMs = turnSeconds * 1000L
        paperRunning = true
        paperJob = viewModelScope.launch {
            var last = SystemClock.elapsedRealtime()
            while (paperLeftMs > 0) {
                delay(50)
                val now = SystemClock.elapsedRealtime()
                val before = paperLeftMs
                paperLeftMs = (paperLeftMs - (now - last)).coerceAtLeast(0)
                last = now
                val secBefore = (before + 999) / 1000
                val secNow = (paperLeftMs + 999) / 1000
                if (secNow != secBefore && secNow in 1..5) feedback.tick()
            }
            paperRunning = false
            paperJob = null
            feedback.buzzer()
        }
    }

    fun paperResetTimer() {
        stopPaperTimer()
        paperLeftMs = turnSeconds * 1000L
    }

    /** Au tour de l'équipe suivante : chrono remis au départ. */
    fun paperNextTeam() {
        paperTeam = (paperTeam + 1) % teamNames.size
        paperResetTimer()
    }

    fun paperNewGame() {
        paperScores = List(teamNames.size) { List(ROUNDS.size) { 0 } }
        paperRound = 0
        paperTeam = 0
        paperResetTimer()
    }

    private fun stopPaperTimer() {
        paperJob?.cancel()
        paperJob = null
        paperRunning = false
    }

    // --- Sauvegarde des réglages ---

    private fun loadSettings() {
        val savedTeams = prefs.getString("teams", null)?.split('\n')?.filter { it.isNotBlank() }
        teamNames.addAll(
            if (savedTeams != null && savedTeams.size >= MIN_TEAMS) savedTeams.take(MAX_TEAMS)
            else listOf("Équipe 1", "Équipe 2")
        )
        cardCount = prefs.getInt("cardCount", 40)
        turnSeconds = prefs.getInt("turnSeconds", 30)
        allowSkipFirstRound = prefs.getBoolean("allowSkipFirstRound", false)
        soundOn = prefs.getBoolean("soundOn", true)
        val validIds = Words.categories.map { it.id }.toSet()
        val savedCats = prefs.getString("categories", null)
        selectedCategories.addAll(
            savedCats?.split(',')?.filter { it in validIds } ?: validIds.toList()
        )
        prefs.getString("customWords", null)?.split('\n')?.filter { it.isNotBlank() }?.let { customWords.addAll(it) }
    }

    private fun saveSettings() {
        prefs.edit()
            .putString("teams", teamNames.joinToString("\n") { it.replace('\n', ' ') })
            .putInt("cardCount", cardCount)
            .putInt("turnSeconds", turnSeconds)
            .putBoolean("allowSkipFirstRound", allowSkipFirstRound)
            .putBoolean("soundOn", soundOn)
            .putString("categories", selectedCategories.joinToString(","))
            .putString("customWords", customWords.joinToString("\n"))
            .apply()
    }

    private fun loadRecent(): Set<String> =
        prefs.getString("recent", null)?.split('\n')?.toSet() ?: emptySet()

    private fun saveRecent(cards: List<String>) {
        val updated = (cards + (prefs.getString("recent", null)?.split('\n') ?: emptyList()))
            .distinct()
            .take(300)
        prefs.edit().putString("recent", updated.joinToString("\n")).apply()
    }

    override fun onCleared() {
        stopTimer()
        stopPaperTimer()
        feedback.release()
    }
}
