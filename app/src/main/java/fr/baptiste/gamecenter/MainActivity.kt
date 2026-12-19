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
import java.util.concurrent.Executors

private val worker = Executors.newCachedThreadPool()

class MainActivity : ComponentActivity() {
    private var download by mutableStateOf<Float?>(null)
    private var checking by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Home(download, checking, ::update) { startActivity(Intent(this, it.activity)) }
            }
        }
    }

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
                    Button(
                        onClick = onRefresh,
                        enabled = !checking && download == null,
                        modifier = Modifier.padding(top = 12.dp),
                    ) {
                        Text(
                            when {
                                download != null -> "Mise à jour ${(download * 100).toInt()} %"
                                checking -> "Vérification…"
                                else -> "⟳ Actualiser"
                            }
                        )
                    }
                }
            }
            items(GAMES, key = { it.id }) { game ->
                GameCard(game) { onOpen(game) }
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
private fun GameCard(game: Game, onClick: () -> Unit) {
    val context = LocalContext.current
    val image = remember(game.id) { loadImage(context, game.id) }
    Column(
        Modifier.clickable(onClickLabel = "Jouer", onClick = onClick),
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
