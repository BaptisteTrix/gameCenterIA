package fr.timesup.game

import android.graphics.Color
import androidx.activity.SystemBarStyle
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import fr.timesup.game.ui.TimesUpApp
import fr.timesup.game.ui.TimesUpTheme

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        // L'écran reste allumé pendant la partie
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        fullScreen()
        setContent {
            TimesUpTheme {
                TimesUpApp(vm)
            }
        }
        fr.gamecenter.reglages.EdgePanel.attach(this)
    }

    // Le clavier ou une autre fenêtre peuvent faire revenir les barres : on les masque de nouveau.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) fullScreen()
    }

    /** Masque les informations du haut et les boutons du bas ; un balayage les fait revenir un instant. */
    private fun fullScreen() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onPause() {
        super.onPause()
        vm.pause()
    }
}
