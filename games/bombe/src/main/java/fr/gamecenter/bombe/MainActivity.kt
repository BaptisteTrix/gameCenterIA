package fr.gamecenter.bombe

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import fr.gamecenter.reglages.EdgePanel
import fr.gamecenter.reglages.PleinEcran

class MainActivity : ComponentActivity() {
    private val vm: BombViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        PleinEcran.apply(this)
        setContent { BombApp(vm, ::finish) }
        EdgePanel.attach(this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) PleinEcran.apply(this)
    }

    override fun onPause() {
        super.onPause()
        vm.pause()
    }
}
