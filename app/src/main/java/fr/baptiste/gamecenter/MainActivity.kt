package fr.baptiste.gamecenter

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.util.concurrent.Executors

private val worker = Executors.newCachedThreadPool()

class MainActivity : ComponentActivity() {
    private var download by mutableStateOf<Float?>(null)
    private var checking by mutableStateOf(false)
    /** Avance à chaque lancement et à chaque retour d'un jeu : les affiches multiples tournent. */
    private var turn by mutableIntStateOf(0)
    private var playing = false
    private var look by mutableIntStateOf(1)
    /** Dernier jeu lancé : son affiche porte le ruban « Récent ». */
    private var last by mutableStateOf<String?>(null)
    /** Nouveautés de la version installée, montrées une fois après « Actualiser ». */
    private var news by mutableStateOf<List<Change>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        fullScreen()
        applySplash(this, currentIcon(this))
        val prefs = getSharedPreferences("hub", MODE_PRIVATE)
        turn = prefs.getInt("turn", -1)
        last = prefs.getString("last", null)
        // Demandé une seule fois : nouvelle liste de joueurs habituels. Elle reste modifiable ensuite dans chaque jeu.
        if (!prefs.getBoolean("joueurs_decembre_2026", false)) {
            fr.gamecenter.reglages.Joueurs.save(this, listOf("Sébastien", "Baptiste", "Maxime", "Tata", "Martine"))
            prefs.edit().putBoolean("joueurs_decembre_2026", true).apply()
        }
        playing = savedInstanceState?.getBoolean("playing") ?: false
        // Une rotation de l'écran recrée l'activité sans que ce soit un nouveau démarrage.
        look = looks().getInt("current", 1)
        if (savedInstanceState == null) {
            nextTurn()
            loadNews()
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                if (news.isNotEmpty()) NewsDialog(news) { news = emptyList() }
                Home(download, checking, turn, look, last, ::update) {
                    playing = true
                    last = it.id
                    getSharedPreferences("hub", MODE_PRIVATE).edit().putString("last", it.id).apply()
                    startActivity(Intent(this, it.activity))
                }
            }
        }
        fr.gamecenter.reglages.EdgePanel.attach(this)
    }

    override fun onResume() {
        super.onResume()
        if (playing) {
            playing = false
            nextTurn()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("playing", playing)
    }

    private fun nextTurn() {
        turn++
        getSharedPreferences("hub", MODE_PRIVATE).edit().putInt("turn", turn).apply()
        // Le jeu lit ce même réglage pour prendre le thème de l'image montrée ici.
        look = nextLook(looks().getInt("current", 0), looks().getInt("choice", 0))
        looks().edit().putInt("current", look).apply()
    }

    private fun loadNews() {
        val text = readChangelog(this)
        val head = text.lineSequence().firstOrNull()?.substringBefore('|')?.toLongOrNull() ?: return
        val prefs = getSharedPreferences("hub", MODE_PRIVATE)
        news = newChanges(parseChangelog(text), head, prefs.getLong("seenBuild", 0))
        prefs.edit().putLong("seenBuild", head).apply()
    }

    private fun looks() = getSharedPreferences("undercover_look", MODE_PRIVATE)

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) fullScreen()
    }

    /** Plein écran commun : voir PleinEcran (le geste retour marche en un seul glissement). */
    private fun fullScreen() = fr.gamecenter.reglages.PleinEcran.apply(this)

    /** Bouton « Actualiser » : installe la version publiée sur GitHub si elle est plus récente. */
    private fun update() {
        if (checking || download != null) return
        checking = true
        worker.execute {
            try {
                val published = parseVersion(fetchText(VERSIONS_URL))
                runOnUiThread {
                    checking = false
                    @Suppress("DEPRECATION")
                    val current = packageManager.getPackageInfo(packageName, 0).versionCode.toLong()
                    if (published > current) fetchAndInstall() else toast("Tout est à jour")
                }
            } catch (e: Exception) {
                runOnUiThread {
                    checking = false
                    toast("Actualisation impossible (${e.message})")
                }
            }
        }
    }

    private fun fetchAndInstall() {
        if (!packageManager.canRequestPackageInstalls()) {
            toast("Autorise Game Center IA à installer des applis, puis recommence")
            startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
            )
            return
        }
        download = 0f
        val app = applicationContext
        worker.execute {
            try {
                val apk = download(app, SELF_APK_URL, app.packageName) { p -> runOnUiThread { download = p } }
                install(app, apk)
            } catch (e: Exception) {
                runOnUiThread { toast("Mise à jour impossible (${e.message})") }
            } finally {
                runOnUiThread { download = null }
            }
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}

@Composable
private fun Home(
    download: Float?,
    checking: Boolean,
    turn: Int,
    look: Int,
    last: String?,
    onRefresh: () -> Unit,
    onOpen: (Game) -> Unit,
) {
    val context = LocalContext.current
    var icon by remember { mutableStateOf(currentIcon(context)) }
    var picking by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf<List<PatchNote>?>(null) }
    var erasing by remember { mutableStateOf(false) }
    val prefs = remember { context.getSharedPreferences("hub", Context.MODE_PRIVATE) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("favoris", emptySet())!!.toSet()) }
    var onlyFavorites by remember { mutableStateOf(prefs.getBoolean("filtre_favoris", false)) }
    fun toggle(game: Game) {
        favorites = if (game.id in favorites) favorites - game.id else favorites + game.id
        prefs.edit().putStringSet("favoris", favorites).apply()
    }
    fun filter(on: Boolean) {
        onlyFavorites = on
        prefs.edit().putBoolean("filtre_favoris", on).apply()
    }
    val shown = if (onlyFavorites) GAMES.filter { it.id in favorites } else GAMES
    val recentGame = GAMES.firstOrNull { it.id == last }
    notes?.let { PatchNotesDialog(it) { notes = null } }
    if (erasing) {
        EraseDialog(onDismiss = { erasing = false }) { ids ->
            fr.gamecenter.reglages.Effacement.effacer(context, ids)
            erasing = false
            Toast.makeText(context, "Données effacées. Les prénoms sont gardés.", Toast.LENGTH_SHORT).show()
        }
    }
    if (picking) {
        IconDialog(icon, onDismiss = { picking = false }) {
            chooseIcon(context, it)
            icon = it
            picking = false
        }
    }
    Background()
    // Le cadre va d'un bord à l'autre ; seul le contenu évite la caméra.
    Frame()
    Box(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Toujours deux affiches par ligne ; la largeur est bornée pour qu'elles tiennent à l'écran sur tablette.
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Header(download, checking, icon, onRefresh, onNotes = { notes = patchNotes(parseChangelog(readChangelog(context))) }, onErase = { erasing = true }) { picking = true }
            }
            recentGame?.let { game ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LastGame(game, if (game.id == "undercover") look - 1 else turn) { onOpen(game) }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
                    FilterChip("Tous", !onlyFavorites) { filter(false) }
                    FilterChip("★ Favoris", onlyFavorites) { filter(true) }
                }
            }
            if (shown.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "Aucun favori pour l'instant.\nTouche l'étoile ☆ d'une affiche pour l'ajouter ici.",
                    color = Cream, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 15.sp,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                )
            }
            items(shown, key = { it.id }) { game ->
                GameCard(
                    game, if (game.id == "undercover") look - 1 else turn, recent = game.id == last,
                    favorite = game.id in favorites, onStar = { toggle(game) },
                ) { onOpen(game) }
            }
        }
    }
}

@Composable
private fun Header(download: Float?, checking: Boolean, icon: AppIcon, onRefresh: () -> Unit, onNotes: () -> Unit, onErase: () -> Unit, onIcon: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        // Le médaillon reprend l'icône choisie : son dessin occupe les deux tiers de l'image.
        Image(
            painterResource(icon.picture),
            contentDescription = "Changer l'icône de l'appli",
            modifier = Modifier
                .clickable(onClick = onIcon)
                .size(132.dp)
                .border(3.dp, GoldBrush, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
                .graphicsLayer(scaleX = 1.5f, scaleY = 1.5f),
        )
        Text(
            "Game Center IA",
            style = TextStyle(brush = GoldBrush),
            fontFamily = FontFamily.Serif,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp),
        )
        Divider()
        Text("Choisis ton jeu", color = Cream, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 16.sp)
        Button(
            onClick = onRefresh,
            enabled = !checking && download == null,
            colors = ButtonDefaults.buttonColors(
                containerColor = Ruby,
                contentColor = Cream,
                disabledContainerColor = Navy,
                disabledContentColor = Gold,
            ),
            border = BorderStroke(2.dp, GoldBrush),
            modifier = Modifier.padding(top = 10.dp),
        ) {
            Text(
                when {
                    download != null -> "Mise à jour ${(download * 100).toInt()} %"
                    checking -> "Vérification…"
                    else -> "⟳ Actualiser"
                },
                fontFamily = FontFamily.Serif,
            )
        }
        Row {
            TextButton(onClick = onIcon) {
                Text("Changer l'icône", color = LightGold, fontFamily = FontFamily.Serif)
            }
            TextButton(onClick = onNotes) {
                Text("Notes de version", color = LightGold, fontFamily = FontFamily.Serif)
            }
        }
        TextButton(onClick = onErase) {
            Text("Effacer des données", color = LightGold, fontFamily = FontFamily.Serif)
        }
    }
}

/** Choix des jeux dont on efface les données ; les prénoms des joueurs sont toujours gardés. */
@Composable
private fun EraseDialog(onDismiss: () -> Unit, onErase: (Set<String>) -> Unit) {
    var chosen by remember { mutableStateOf(emptySet<String>()) }
    var sure by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepGreen,
        title = { Text(if (sure) "Vraiment effacer ?" else "Effacer des données", color = LightGold, fontFamily = FontFamily.Serif) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Scores, statistiques, parties en cours, réglages et mots déjà joués seront effacés. Les prénoms des joueurs sont gardés.",
                    color = Cream, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp),
                )
                if (sure) {
                    Text(GAMES.filter { it.id in chosen }.joinToString(", ") { it.title }, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                } else {
                    Row(Modifier.fillMaxWidth().clickable { chosen = if (chosen.size == GAMES.size) emptySet() else GAMES.map { it.id }.toSet() }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(chosen.size == GAMES.size, null, colors = CheckboxDefaults.colors(checkedColor = Gold, uncheckedColor = Cream, checkmarkColor = DeepGreen))
                        Text("Tous les jeux", color = LightGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
                    }
                    GAMES.forEach { game ->
                        Row(Modifier.fillMaxWidth().clickable { chosen = if (game.id in chosen) chosen - game.id else chosen + game.id }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(game.id in chosen, null, colors = CheckboxDefaults.colors(checkedColor = Gold, uncheckedColor = Cream, checkmarkColor = DeepGreen))
                            Text("${game.emoji} ${game.title}", color = Cream, modifier = Modifier.padding(start = 10.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (sure) onErase(chosen) else sure = true }, enabled = chosen.isNotEmpty()) {
                Text(if (sure) "Oui, effacer" else "Effacer", color = if (chosen.isEmpty()) Gold.copy(alpha = .4f) else Color(0xFFFF8A80))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler", color = LightGold) } },
    )
}

@Composable
private fun IconDialog(current: AppIcon, onDismiss: () -> Unit, onChoose: (AppIcon) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepGreen,
        title = { Text("Icône de l'appli", color = LightGold, fontFamily = FontFamily.Serif) },
        text = {
            Column {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ICONS.forEach { icon ->
                    Column(Modifier.clickable { onChoose(icon) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painterResource(icon.picture),
                            contentDescription = icon.label,
                            modifier = Modifier
                                .size(76.dp)
                                .border(if (icon == current) 4.dp else 1.dp, if (icon == current) Ruby else Gold, CircleShape)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .graphicsLayer(scaleX = 1.5f, scaleY = 1.5f),
                        )
                        Text(icon.label, color = Cream, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
                // Android ferme une appli dont on change l'icône : mieux vaut le dire avant.
                Text("L'appli se fermera. Rouvre-la depuis ton téléphone.", color = Gold, fontSize = 13.sp, modifier = Modifier.padding(top = 16.dp))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer", color = LightGold) } },
    )
}

private fun readChangelog(context: Context): String =
    runCatching { context.assets.open("changelog.txt").bufferedReader().use { it.readText() } }.getOrDefault("")

/** Les trois dernières versions publiées, avec leur date. */
@Composable
private fun PatchNotesDialog(notes: List<PatchNote>, onDismiss: () -> Unit) {
    val format = remember { java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.FRENCH) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepGreen,
        title = { Text("Notes de version", color = LightGold, fontFamily = FontFamily.Serif) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                if (notes.isEmpty()) Text("Aucune note pour l'instant.", color = Cream)
                notes.forEach { note ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            (note.version?.let { "Version 1.$it" } ?: "Dernières nouveautés") +
                                " · " + format.format(java.util.Date(note.time * 1000)),
                            color = Gold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        )
                        note.changes.forEach { change ->
                            Row {
                                Text("✦", color = Gold, modifier = Modifier.padding(end = 8.dp))
                                Text(change, color = Cream, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer", color = LightGold) } },
    )
}

@Composable
private fun NewsDialog(changes: List<Change>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepGreen,
        title = { Text("Quoi de neuf ?", color = LightGold, fontFamily = FontFamily.Serif) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                changes.forEach { change ->
                    Row {
                        Text("✦", color = Gold, modifier = Modifier.padding(end = 8.dp))
                        Text(change.text, color = Cream, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Super !", color = LightGold) } },
    )
}

private fun loadImage(context: Context, id: String, turn: Int): ImageBitmap? {
    val name = pickImage(context.assets.list("images").orEmpty().toList(), id, turn) ?: return null
    return context.assets.open("images/$name").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
}

/** Bandeau « Dernier jeu » : relancer d'un geste le jeu de la dernière fois. */
@Composable
private fun LastGame(game: Game, turn: Int, onPlay: () -> Unit) {
    val context = LocalContext.current
    val image = remember(game.id, turn) { loadImage(context, game.id, turn) }
    Row(
        Modifier.fillMaxWidth().goldFrame().clickable(onClickLabel = "Jouer", onClick = onPlay).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.width(92.dp).aspectRatio(2f / 3f).clip(RoundedCornerShape(10.dp)).border(1.dp, Gold, RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(Color(game.colors.first), Color(game.colors.second)))),
        ) {
            if (image != null) Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text(game.emoji, fontSize = 40.sp, modifier = Modifier.align(Alignment.Center))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Dernier jeu", color = Gold, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 14.sp)
            Text(
                game.title, style = TextStyle(brush = GoldBrush), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = if (game.title.length > 11) 21.sp else 24.sp, maxLines = 1, softWrap = false,
            )
            Text(game.tagline, color = Cream, fontSize = 14.sp)
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = Ruby, contentColor = Cream),
                border = BorderStroke(2.dp, GoldBrush),
                modifier = Modifier.padding(top = 4.dp),
            ) { Text("▶ Jouer", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun FilterChip(text: String, on: Boolean, onClick: () -> Unit) = Text(
    text,
    color = if (on) Cream else LightGold,
    fontFamily = FontFamily.Serif,
    fontWeight = FontWeight.Bold,
    fontSize = 15.sp,
    modifier = Modifier
        .clip(RoundedCornerShape(50))
        .background(if (on) Ruby else Navy.copy(alpha = .6f))
        .border(if (on) 2.dp else 1.dp, if (on) GoldBrush else Brush.linearGradient(listOf(Gold, Gold)), RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .padding(horizontal = 22.dp, vertical = 8.dp),
)

@Composable
private fun GameCard(game: Game, turn: Int, recent: Boolean, favorite: Boolean, onStar: () -> Unit, onClick: () -> Unit) {
    val context = LocalContext.current
    val image = remember(game.id, turn) { loadImage(context, game.id, turn) }
    Column(
        Modifier.clickable(onClickLabel = "Jouer", onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .goldFrame()
                .background(Brush.linearGradient(listOf(Color(game.colors.first), Color(game.colors.second))))
        ) {
            if (image != null) {
                Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(game.emoji, fontSize = 64.sp, modifier = Modifier.align(Alignment.Center))
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(40.dp).clip(CircleShape)
                    .background(Navy.copy(alpha = .75f)).border(1.5.dp, GoldBrush, CircleShape)
                    .clickable(onClickLabel = if (favorite) "Retirer des favoris" else "Ajouter aux favoris", onClick = onStar),
                contentAlignment = Alignment.Center,
            ) { Text(if (favorite) "★" else "☆", color = if (favorite) Gold else Cream, fontSize = 22.sp) }
            if (recent) Text(
                "Récent",
                color = Cream,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Ruby, RoundedCornerShape(50))
                    .border(1.5.dp, GoldBrush, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }
        Text(
            game.title,
            color = LightGold,
            fontFamily = FontFamily.Serif,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
