package fr.timesup.game

import android.graphics.Color
import androidx.activity.SystemBarStyle
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
        setContent {
            TimesUpTheme {
                TimesUpApp(vm)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vm.pause()
    }
}
