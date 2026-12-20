package fr.gamecenter.reglages

import android.app.Activity
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.ActionMode
import android.view.Gravity
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.SearchEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

/**
 * Panneau Son / Vibrations, ouvert d'un glissement depuis le bord droit (au milieu de l'écran),
 * dans n'importe quel jeu. Un appel à [attach] dans onCreate suffit, après setContentView.
 */
object EdgePanel {
    private const val HINTS = 3

    @JvmStatic
    fun attach(activity: Activity) {
        val window = activity.window
        val decor = window.decorView as ViewGroup
        val density = activity.resources.displayMetrics.density
        val swipe = EdgeSwipe(density)
        var panel: View? = null

        fun close() {
            val p = panel ?: return
            panel = null
            p.animate().alpha(0f).setDuration(150).withEndAction { decor.removeView(p) }.start()
        }

        fun open() {
            if (panel != null) return
            panel = build(activity, ::close).also { decor.addView(it) }
        }

        // Android garde ce bord pour le geste « retour » : on lui retire la bande du milieu.
        decor.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            if (Build.VERSION.SDK_INT >= 29) {
                val band = (EdgeSwipe.BAND_DP * density).toInt()
                val top = v.height / 2 - band / 2
                v.systemGestureExclusionRects = listOf(Rect(v.width - (EdgeSwipe.EDGE_DP * density).toInt(), top, v.width, top + band))
            }
        }

        val original = window.callback
        val held = mutableListOf<MotionEvent>()
        fun giveBack() {
            held.forEach { original.dispatchTouchEvent(it); it.recycle() }
            held.clear()
        }
        fun drop() {
            held.forEach { it.recycle() }
            held.clear()
        }

        window.callback = object : Window.Callback by original {
            override fun dispatchTouchEvent(event: MotionEvent): Boolean {
                if (panel != null) return original.dispatchTouchEvent(event)
                val verdict = when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> swipe.down(event.x, event.y, decor.width, decor.height)
                    MotionEvent.ACTION_MOVE -> swipe.move(event.x, event.y)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> swipe.up()
                    else -> if (held.isEmpty()) EdgeSwipe.Verdict.PASS else swipe.up()
                }
                return when (verdict) {
                    EdgeSwipe.Verdict.PASS -> original.dispatchTouchEvent(event)
                    EdgeSwipe.Verdict.WAIT -> { held += MotionEvent.obtain(event); true }
                    EdgeSwipe.Verdict.OPEN -> { drop(); open(); true }
                    EdgeSwipe.Verdict.GIVE_BACK -> { giveBack(); original.dispatchTouchEvent(event) }
                }
            }

            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (panel != null && event.keyCode == KeyEvent.KEYCODE_BACK) {
                    if (event.action == KeyEvent.ACTION_UP) close()
                    return true
                }
                return original.dispatchKeyEvent(event)
            }

            // Méthodes que la délégation de Kotlin ne transmet pas d'elle-même (valeurs par défaut de Java).
            override fun onSearchRequested(searchEvent: SearchEvent?): Boolean = original.onSearchRequested(searchEvent)
            override fun onWindowStartingActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? =
                original.onWindowStartingActionMode(callback, type)
            override fun onProvideKeyboardShortcuts(data: MutableList<android.view.KeyboardShortcutGroup>?, menu: Menu?, deviceId: Int) =
                original.onProvideKeyboardShortcuts(data, menu, deviceId)
            override fun onPointerCaptureChanged(hasCapture: Boolean) = original.onPointerCaptureChanged(hasCapture)
        }

        // Les premières fois, on rappelle que le geste existe.
        val prefs = activity.getSharedPreferences("reglages_communs", Activity.MODE_PRIVATE)
        val shown = prefs.getInt("astuces", 0)
        if (shown < HINTS) {
            prefs.edit().putInt("astuces", shown + 1).apply()
            Toast.makeText(activity, "Astuce : glisse depuis le bord droit, au milieu, pour couper le son ou les vibrations", Toast.LENGTH_LONG).show()
        }
    }

    private fun build(activity: Activity, onClose: () -> Unit): View {
        val density = activity.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()
        val gold = Color.parseColor("#F7E3A1")
        val cream = Color.parseColor("#F5ECD2")

        val root = FrameLayout(activity).apply {
            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundColor(Color.argb(140, 0, 0, 0))
            isClickable = true
            setOnClickListener { onClose() }
            alpha = 0f
            animate().alpha(1f).setDuration(150).start()
        }
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(20), dp(22), dp(16))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F21A1410"))
                cornerRadius = dp(18).toFloat()
                setStroke(dp(2), Color.parseColor("#D8B25A"))
            }
            isClickable = true
            elevation = dp(8).toFloat()
        }
        card.addView(TextView(activity).apply {
            text = "Réglages"
            setTextColor(gold)
            textSize = 22f
            typeface = android.graphics.Typeface.SERIF
            setPadding(0, 0, 0, dp(8))
        })
        fun row(label: String, on: Boolean, change: (Boolean) -> Unit) = card.addView(Switch(activity).apply {
            text = label
            textSize = 18f
            setTextColor(cream)
            isChecked = on
            minHeight = dp(52)
            switchPadding = dp(24)
            setOnCheckedChangeListener { _, checked -> change(checked) }
        })
        row("🔊  Son", Reglages.son(activity)) { Reglages.setSon(activity, it) }
        row("📳  Vibrations", Reglages.vibration(activity)) {
            Reglages.setVibration(activity, it)
            if (it) Reglages.vibrate(activity, longArrayOf(0, 60))
        }
        card.addView(TextView(activity).apply {
            text = "Pour tous les jeux"
            setTextColor(Color.parseColor("#B5A283"))
            textSize = 13f
            setPadding(0, dp(6), 0, 0)
        })
        card.addView(TextView(activity).apply {
            text = "Fermer"
            setTextColor(gold)
            textSize = 16f
            gravity = Gravity.END
            setPadding(0, dp(14), 0, dp(4))
            setOnClickListener { onClose() }
        })
        root.addView(card, FrameLayout.LayoutParams(dp(290), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END or Gravity.CENTER_VERTICAL).apply {
            marginEnd = dp(16)
        })
        card.translationX = dp(320).toFloat()
        card.animate().translationX(0f).setDuration(220).start()
        return root
    }
}
