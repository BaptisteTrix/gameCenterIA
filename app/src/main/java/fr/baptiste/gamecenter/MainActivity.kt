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

// Accueil sombre et sobre : bandeau du dernier jeu, filtres Tous / Favoris, grille d'affiches.
private val Night = Color(0xFF0F1015)
private val Panel = Color(0xFF1D1E26)
private val Lime = Color(0xFFDDF58A)
private val Muted = Color(0xFFA9AAB3)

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
    val prefs = remember { context.getSharedPreferences("hub", Context.MODE_PRIVATE) }
    var icon by remember { mutableStateOf(currentIcon(context)) }
    var picking by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf<List<PatchNote>?>(null) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("favoris", emptySet())!!.toSet()) }
    var onlyFavorites by remember { mutableStateOf(prefs.getBoolean("filtre_favoris", false)) }
    fun toggle(game: Game) {
        favorites = if (game.id in favorites) favorites - game.id else favorites + game.id
        prefs.edit().putStringSet("favoris", favorites).apply()
    }
    notes?.let { PatchNotesDialog(it) { notes = null } }
    if (picking) {
        IconDialog(icon, onDismiss = { picking = false }) {
            chooseIcon(context, it)
            icon = it
            picking = false
        }
    }
    val shown = if (onlyFavorites) GAMES.filter { it.id in favorites } else GAMES
    val hero = GAMES.firstOrNull { it.id == last }
    Box(Modifier.fillMaxSize().background(Night).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        // Toujours deux affiches par ligne ; la largeur est bornée pour qu'elles tiennent à l'écran sur tablette.
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Header(
                    download, checking, onRefresh,
                    onNotes = { notes = patchNotes(parseChangelog(readChangelog(context))) },
                    onIcon = { picking = true },
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Hero(hero ?: GAMES.first(), seen = hero != null, if ((hero ?: GAMES.first()).id == "undercover") look - 1 else turn) {
                    onOpen(hero ?: GAMES.first())
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Chip("Tous", !onlyFavorites) { onlyFavorites = false; prefs.edit().putBoolean("filtre_favoris", false).apply() }
                    Chip("Favoris", onlyFavorites) { onlyFavorites = true; prefs.edit().putBoolean("filtre_favoris", true).apply() }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { (shown.ifEmpty { GAMES }).random().let(onOpen) }) {
                        Text("Au hasard", color = Lime, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (shown.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "Aucun favori pour l'instant.\nTouche l'étoile ☆ d'un jeu pour l'ajouter ici.",
                    color = Muted, fontSize = 15.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                )
            }
            items(shown, key = { it.id }) { game ->
                GameCard(game, if (game.id == "undercover") look - 1 else turn, favorite = game.id in favorites, onStar = { toggle(game) }) { onOpen(game) }
            }
        }
    }
}

@Composable
private fun Header(download: Float?, checking: Boolean, onRefresh: () -> Unit, onNotes: () -> Unit, onIcon: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Game Center", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("IA", color = Lime, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(end = 6.dp))
            Box {
                IconButton(onClick = { menu = true }) { Text("⚙", color = Muted, fontSize = 26.sp) }
                DropdownMenu(menu, onDismissRequest = { menu = false }, containerColor = Panel) {
                    DropdownMenuItem({ Text("⟳  Actualiser l'appli", color = Color.White) }, onClick = { menu = false; onRefresh() })
                    DropdownMenuItem({ Text("📝  Notes de version", color = Color.White) }, onClick = { menu = false; onNotes() })
                    DropdownMenuItem({ Text("🎨  Changer l'icône", color = Color.White) }, onClick = { menu = false; onIcon() })
                }
            }
        }
        // La mise à jour se lance depuis le menu ⚙ ; on suit ici sa progression.
        if (checking || download != null) Text(
            if (download != null) "Mise à jour… ${(download * 100).toInt()} %" else "Recherche d'une mise à jour…",
            color = Lime, fontSize = 14.sp,
        )
    }
}

/** Grand bandeau du dernier jeu lancé (ou du premier, au tout premier lancement). */
@Composable
private fun Hero(game: Game, seen: Boolean, turn: Int, onPlay: () -> Unit) {
    val context = LocalContext.current
    val image = remember(game.id, turn) { loadImage(context, game.id, turn) }
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(RoundedCornerShape(26.dp)).background(Panel).clickable(onClick = onPlay),
    ) {
        Column(Modifier.weight(1f).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (seen) "DERNIER JEU" else "À DÉCOUVRIR", color = Lime, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(game.title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 30.sp)
            Text(game.tagline, color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Night),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
            ) { Text("▶  Jouer", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        }
        Box(
            Modifier.weight(.85f).fillMaxHeight().heightIn(min = 190.dp).padding(4.dp).clip(RoundedCornerShape(23.dp))
                .background(Brush.linearGradient(listOf(Color(game.colors.first), Color(game.colors.second)))),
        ) {
            if (image != null) Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text(game.emoji, fontSize = 56.sp, modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
private fun Chip(text: String, on: Boolean, onClick: () -> Unit) = Box(
    Modifier.clip(RoundedCornerShape(10.dp))
        .background(if (on) Lime else Color.Transparent)
        .border(1.5.dp, if (on) Lime else Muted.copy(alpha = .6f), RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 9.dp),
) { Text(text, color = if (on) Night else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium) }

@Composable
private fun IconDialog(current: AppIcon, onDismiss: () -> Unit, onChoose: (AppIcon) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Icône de l'appli", color = Lime) },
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
                                .border(if (icon == current) 4.dp else 1.dp, if (icon == current) Lime else Muted, CircleShape)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .graphicsLayer(scaleX = 1.5f, scaleY = 1.5f),
                        )
                        Text(icon.label, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
                // Android ferme une appli dont on change l'icône : mieux vaut le dire avant.
                Text("L'appli se fermera. Rouvre-la depuis ton téléphone.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 16.dp))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer", color = Lime) } },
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
        containerColor = Panel,
        title = { Text("Notes de version", color = Lime) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                if (notes.isEmpty()) Text("Aucune note pour l'instant.", color = Color.White)
                notes.forEach { note ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            (note.version?.let { "Version 1.$it" } ?: "Dernières nouveautés") +
                                " · " + format.format(java.util.Date(note.time * 1000)),
                            color = Muted, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        )
                        note.changes.forEach { change ->
                            Row {
                                Text("✦", color = Muted, modifier = Modifier.padding(end = 8.dp))
                                Text(change, color = Color.White, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer", color = Lime) } },
    )
}

@Composable
private fun NewsDialog(changes: List<Change>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Quoi de neuf ?", color = Lime) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                changes.forEach { change ->
                    Row {
                        Text("✦", color = Muted, modifier = Modifier.padding(end = 8.dp))
                        Text(change.text, color = Color.White, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Super !", color = Lime) } },
    )
}

private fun loadImage(context: Context, id: String, turn: Int): ImageBitmap? {
    val name = pickImage(context.assets.list("images").orEmpty().toList(), id, turn) ?: return null
    return context.assets.open("images/$name").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
}

@Composable
private fun GameCard(game: Game, turn: Int, favorite: Boolean, onStar: () -> Unit, onClick: () -> Unit) {
    val context = LocalContext.current
    val image = remember(game.id, turn) { loadImage(context, game.id, turn) }
    Column(Modifier.clip(RoundedCornerShape(20.dp)).background(Panel).clickable(onClickLabel = "Jouer", onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(3f / 4f)
                .background(Brush.linearGradient(listOf(Color(game.colors.first), Color(game.colors.second)))),
        ) {
            if (image != null) {
                Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(game.emoji, fontSize = 64.sp, modifier = Modifier.align(Alignment.Center))
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(44.dp).clip(CircleShape)
                    .background(Night.copy(alpha = .72f)).clickable(onClickLabel = if (favorite) "Retirer des favoris" else "Ajouter aux favoris", onClick = onStar),
                contentAlignment = Alignment.Center,
            ) { Text(if (favorite) "★" else "☆", color = if (favorite) Lime else Color.White, fontSize = 24.sp) }
        }
        Text(
            game.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
        )
    }
}
