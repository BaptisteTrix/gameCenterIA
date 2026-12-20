package fr.famille.complice;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;
    private int notch;

    private void applyNotch() {
        web.evaluateJavascript("document.documentElement.style.setProperty('--notch','" + notch + "px')", null);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        w.setStatusBarColor(Color.parseColor("#2A1C10"));
        w.setNavigationBarColor(Color.parseColor("#2A1C10"));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#B98F5A"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                applyNotch();
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");
        web.addJavascriptInterface(new fr.gamecenter.reglages.Reglages.Js(this), "Reglages");
        // Le fond monte jusqu'au bord ; le contenu seul descend sous la caméra. La fenêtre n'étant
        // plus réduite par Android, on réserve nous-mêmes la place du clavier.
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#B98F5A"));
        root.addView(web);
        if (Build.VERSION.SDK_INT >= 30) w.setDecorFitsSystemWindows(false);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            DisplayCutout cutout = Build.VERSION.SDK_INT >= 28 ? insets.getDisplayCutout() : null;
            notch = cutout == null ? 0 : Math.round(cutout.getSafeInsetTop() / getResources().getDisplayMetrics().density);
            if (Build.VERSION.SDK_INT >= 30) {
                view.setPadding(cutout == null ? 0 : cutout.getSafeInsetLeft(), 0,
                        cutout == null ? 0 : cutout.getSafeInsetRight(), insets.getInsets(WindowInsets.Type.ime()).bottom);
            }
            applyNotch();
            return insets;
        });
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams params = w.getAttributes();
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(params);
        }
        setContentView(root);
        fullScreen();
        fr.gamecenter.reglages.EdgePanel.attach(this);

        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/complice/index.html");
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) fullScreen();
    }

    /** Masque les informations du haut et les boutons du bas ; un balayage les fait revenir un instant. */
    @SuppressWarnings("deprecation")
    private void fullScreen() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController bars = getWindow().getInsetsController();
            if (bars == null) return;
            bars.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            bars.hide(WindowInsets.Type.systemBars());
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        // Le jeu décide : retour à l'écran précédent ou confirmation pour quitter la partie.
        web.evaluateJavascript("(window.handleBack && window.handleBack()) ? '1' : '0'", v -> {
            if (!"\"1\"".equals(v)) finish();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    private class Bridge {
        /** Prénoms communs à tous les jeux du Game Center, un par ligne. */
        @JavascriptInterface
        public String roster() {
            return MainActivity.this.getSharedPreferences("joueurs_communs", MODE_PRIVATE).getString("names", "");
        }

        @JavascriptInterface
        public void setRoster(String names) {
            int count = 0;
            for (String n : names.split("\n")) if (!n.trim().isEmpty()) count++;
            if (count >= 2) MainActivity.this.getSharedPreferences("joueurs_communs", MODE_PRIVATE).edit().putString("names", names.trim()).apply();
        }
        @JavascriptInterface
        public void vibrate(int ms) {
            if (!fr.gamecenter.reglages.Reglages.vibration(MainActivity.this)) return;
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            else v.vibrate(ms);
        }
    }
}
