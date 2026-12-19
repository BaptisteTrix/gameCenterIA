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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.util.concurrent.Executors

private val worker = Executors.newCachedThreadPool()

class MainActivity : ComponentActivity() {
    private var installed by mutableStateOf(emptySet<String>())
    private val progress = mutableStateMapOf<String, Float>()
    private var outdated by mutableStateOf(emptySet<String>())
    private var checking by mutableStateOf(false)
    private var versions: Versions? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Home(installed, outdated, progress, checking, ::refresh, ::open)
            }
        }
    }

    // Au retour d'une installation ou d'un jeu, l'état des cartes est relu.
    override fun onResume() {
        super.onResume()
        onInstalled = ::readState
        readState()
    }

    override fun onDestroy() {
        onInstalled = null
        super.onDestroy()
    }

    private fun readState() {
        installed = GAMES.map { it.packageName }
            .filter { packageManager.getLaunchIntentForPackage(it) != null }
            .toSet()
        findOutdated()
    }

    /** Compare les jeux installés à ceux publiés, hors du fil d'affichage. */
    private fun findOutdated(onDone: (Set<String>) -> Unit = {}) {
        val published = versions ?: return
        val present = GAMES.filter { it.packageName in installed }
        worker.execute {
            val result = present.filter { game ->
                runCatching {
                    val apk = File(packageManager.getApplicationInfo(game.packageName, 0).sourceDir)
                    isOutdated(game, sha256(apk), published)
                }.getOrDefault(false)
            }.map { it.packageName }.toSet()
            runOnUiThread {
                outdated = result
                onDone(result)
            }
        }
    }

    /** Bouton « Actualiser » : le lanceur d'abord, puis les jeux. */
    private fun refresh() {
        if (checking) return
        checking = true
        worker.execute {
            try {
                val published = parseVersions(fetchText(VERSIONS_URL))
                runOnUiThread {
                    versions = published
                    @Suppress("DEPRECATION")
                    val current = packageManager.getPackageInfo(packageName, 0).versionCode.toLong()
                    if (published.launcher > current) {
                        checking = false
                        toast("Nouvelle version du game center : téléchargement")
                        fetchAndInstall("self", SELF_APK_URL, packageName, "Game Center IA")
                    } else {
                        findOutdated { late ->
                            checking = false
                            toast(
                                if (late.isEmpty()) "Tout est à jour"
                                else "Touche les jeux marqués « Mettre à jour »"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    checking = false
                    toast("Actualisation impossible (${e.message})")
                }
            }
        }
    }

    private fun open(game: Game) {
        val launch = packageManager.getLaunchIntentForPackage(game.packageName)
        if (launch != null && game.packageName !in outdated) {
            startActivity(launch)
            return
        }
        fetchAndInstall(game.id, game.apkUrl, game.packageName, game.title)
    }

    private fun fetchAndInstall(key: String, url: String, target: String, title: String) {
        if (key in progress) return
        if (!packageManager.canRequestPackageInstalls()) {
            toast("Autorise Game Center IA à installer des applis, puis recommence")
            startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
            )
            return
        }
        progress[key] = 0f
        val app = applicationContext
        worker.execute {
            try {
                val apk = download(app, url, target) { p -> runOnUiThread { progress[key] = p } }
                install(app, apk)
            } catch (e: Exception) {
                runOnUiThread { toast("Téléchargement de $title impossible (${e.message})") }
            } finally {
                runOnUiThread { progress.remove(key) }
            }
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}

@Composable
private fun Home(
    installed: Set<String>,
    outdated: Set<String>,
    progress: Map<String, Float>,
    checking: Boolean,
    onRefresh: () -> Unit,
    onOpen: (Game) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B1740), Color(0xFF08070F))))
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Toujours deux affiches par ligne ; la largeur est bornée pour qu'elles tiennent à l'écran sur tablette.
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("Game Center IA", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    Text("Choisis ton jeu", color = Color(0xFFB9B4E0), fontSize = 16.sp)
                    val self = progress["self"]
                    Button(
                        onClick = onRefresh,
                        enabled = !checking && self == null,
                        modifier = Modifier.padding(top = 12.dp),
                    ) {
                        Text(
                            when {
                                self != null -> "Mise à jour ${(self * 100).toInt()} %"
                                checking -> "Vérification…"
                                else -> "⟳ Actualiser"
                            }
                        )
                    }
                }
            }
            items(GAMES, key = { it.id }) { game ->
                GameCard(game, game.packageName in installed, game.packageName in outdated, progress[game.id]) { onOpen(game) }
            }
        }
    }
}

private fun loadImage(context: Context, id: String): ImageBitmap? {
    val name = context.assets.list("images")?.firstOrNull { it.substringBeforeLast('.') == id }
        ?: return null
    return context.assets.open("images/$name").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
}

@Composable
private fun GameCard(game: Game, installed: Boolean, outdated: Boolean, progress: Float?, onClick: () -> Unit) {
    val context = LocalContext.current
    val image = remember(game.id) { loadImage(context, game.id) }
    Column(
        Modifier.clickable(onClickLabel = if (!installed) "Installer" else if (outdated) "Mettre à jour" else "Jouer", onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(game.colors.first), Color(game.colors.second))))
        ) {
            if (image != null) {
                Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(game.emoji, fontSize = 64.sp, modifier = Modifier.align(Alignment.Center))
            }
            if (!installed || outdated) {
                Text(
                    when {
                        progress != null -> "Téléchargement…"
                        installed -> "⟳ Mettre à jour"
                        else -> "⬇ Installer"
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xB3000000))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp),
                    color = Color.White,
                )
            }
        }
        Text(
            game.title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
