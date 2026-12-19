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
    private var installed by mutableStateOf(emptySet<String>())
    private val progress = mutableStateMapOf<String, Float>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Home(installed, progress, ::open)
            }
        }
    }

    // Au retour d'une installation ou d'un jeu, l'état des cartes est relu.
    override fun onResume() {
        super.onResume()
        installed = GAMES.map { it.packageName }
            .filter { packageManager.getLaunchIntentForPackage(it) != null }
            .toSet()
    }

    private fun open(game: Game) {
        val launch = packageManager.getLaunchIntentForPackage(game.packageName)
        if (launch != null) {
            startActivity(launch)
            return
        }
        if (game.id in progress) return
        if (!packageManager.canRequestPackageInstalls()) {
            toast("Autorise Game Center IA à installer des applis, puis touche à nouveau le jeu")
            startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
            )
            return
        }
        progress[game.id] = 0f
        val app = applicationContext
        worker.execute {
            try {
                val apk = download(app, game) { p -> runOnUiThread { progress[game.id] = p } }
                install(app, apk)
            } catch (e: Exception) {
                runOnUiThread { toast("Téléchargement de ${game.title} impossible (${e.message})") }
            } finally {
                runOnUiThread { progress.remove(game.id) }
            }
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}

@Composable
private fun Home(installed: Set<String>, progress: Map<String, Float>, onOpen: (Game) -> Unit) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B1740), Color(0xFF08070F))))
            .safeDrawingPadding()
    ) {
        val columns = columnsFor(maxWidth.value.toInt())
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("Game Center IA", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    Text("Choisis ton jeu", color = Color(0xFFB9B4E0), fontSize = 16.sp)
                }
            }
            items(GAMES, key = { it.id }) { game ->
                GameCard(game, game.packageName in installed, progress[game.id]) { onOpen(game) }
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
private fun GameCard(game: Game, installed: Boolean, progress: Float?, onClick: () -> Unit) {
    val context = LocalContext.current
    val image = remember(game.id) { loadImage(context, game.id) }
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(game.colors.first), Color(game.colors.second))))
            .clickable(onClickLabel = if (installed) "Jouer" else "Installer", onClick = onClick)
    ) {
        if (image != null) {
            Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Text(game.emoji, fontSize = 96.sp, modifier = Modifier.align(Alignment.Center))
        }
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6000000))))
                .padding(start = 18.dp, end = 18.dp, top = 36.dp, bottom = 16.dp)
        ) {
            Text(game.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(game.tagline, color = Color(0xFFDAD8EA), fontSize = 14.sp)
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    color = Color.White,
                )
            }
        }
        if (!installed) {
            Text(
                if (progress != null) "Téléchargement…" else "⬇ Installer",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB3000000))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}
