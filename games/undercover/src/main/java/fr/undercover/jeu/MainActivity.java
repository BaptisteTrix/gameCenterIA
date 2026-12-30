package fr.undercover.jeu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.view.WindowManager;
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

    /** Pont exposé au jeu sous le nom window.AndroidStore. */
    public static class Store {
        private final Context ctx;
        private final SharedPreferences prefs;

        Store(Context ctx) {
            this.ctx = ctx;
            this.prefs = ctx.getSharedPreferences("undercover", MODE_PRIVATE);
        }


        /** Prénoms communs à tous les jeux du Game Center, un par ligne. */
        @JavascriptInterface
        public String roster() {
            return ctx.getSharedPreferences("joueurs_communs", MODE_PRIVATE).getString("names", "");
        }

        @JavascriptInterface
        public void setRoster(String names) {
            int count = 0;
            for (String n : names.split("\n")) if (!n.trim().isEmpty()) count++;
            if (count >= 2) ctx.getSharedPreferences("joueurs_communs", MODE_PRIVATE).edit().putString("names", names.trim()).apply();
        }

        @JavascriptInterface
        public String load() {
            return prefs.getString("state", null);
        }

        @JavascriptInterface
        public void save(String json) {
            prefs.edit().putString("state", json).apply();
        }

        /** Thème affiché (1 à 3), partagé avec le menu du Game Center. */
        @JavascriptInterface
        public int theme() {
            return look().getInt("current", 1);
        }

        /** 0 : un thème au hasard à chaque retour au menu ; 1 à 3 : thème fixé. */
        @JavascriptInterface
        public int themeChoice() {
            return look().getInt("choice", 0);
        }

        @JavascriptInterface
        public void setTheme(int choice) {
            SharedPreferences.Editor edit = look().edit().putInt("choice", choice);
            if (choice > 0) edit.putInt("current", choice);
            edit.apply();
        }

        /** En mode aléatoire, « Rejouer » passe à un autre thème que celui affiché. Renvoie le thème affiché. */
        @JavascriptInterface
        public int shuffleTheme() {
            SharedPreferences look = look();
            int current = look.getInt("current", 1);
            if (look.getInt("choice", 0) != 0) return current;
            int next = 1 + (current + new java.util.Random().nextInt(2)) % 3;
            look.edit().putInt("current", next).apply();
            return next;
        }

        private SharedPreferences look() {
            return ctx.getSharedPreferences("undercover_look", MODE_PRIVATE);
        }

        @JavascriptInterface
        public void copy(String text) {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Undercover", text));
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // L'écran reste allumé pendant la partie
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        web = new WebView(this);
        // Couleurs de fond et des barres assorties au thème en cours.
        int theme = getSharedPreferences("undercover_look", MODE_PRIVATE).getInt("current", 1);
        int color = Color.parseColor(theme == 2 ? "#22160B" : theme == 3 ? "#1B1008" : "#240A0F");
        getWindow().setStatusBarColor(color);
        getWindow().setNavigationBarColor(color);
        web.setBackgroundColor(color);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setTextZoom(100);
        web.addJavascriptInterface(new Store(getApplicationContext()), "AndroidStore");
        web.addJavascriptInterface(new fr.gamecenter.reglages.Reglages.Js(this), "Reglages");
        web.setWebViewClient(new WebViewClient() {
            // La page du jeu ne doit jamais quitter les fichiers de l'appli : les ponts Java resteraient
            // accessibles à une page étrangère.
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
                return !request.getUrl().toString().startsWith("file:///android_asset/");
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                applyNotch();
            }
        });
        web.loadUrl("file:///android_asset/undercover/index.html");
        // Le décor monte jusqu'au bord ; le contenu seul descend sous la caméra. La fenêtre n'étant
        // plus réduite par Android, on réserve nous-mêmes la place du clavier.
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(color);
        root.addView(web);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            DisplayCutout cutout = Build.VERSION.SDK_INT >= 28 ? insets.getDisplayCutout() : null;
            notch = cutout == null ? 0 : Math.round(cutout.getSafeInsetTop() / getResources().getDisplayMetrics().density);
            if (Build.VERSION.SDK_INT >= 30) {
                view.setPadding(cutout == null ? 0 : cutout.getSafeInsetLeft(), 0,
                        cutout == null ? 0 : cutout.getSafeInsetRight(),
                        // clavier, ou fine barre de navigation par gestes : les boutons restent au-dessus
                        Math.max(insets.getInsets(WindowInsets.Type.ime()).bottom, insets.getInsets(WindowInsets.Type.navigationBars()).bottom));
            }
            applyNotch();
            return insets;
        });
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams params = getWindow().getAttributes();
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(params);
        }
        setContentView(root);
        fullScreen();
        fr.gamecenter.reglages.EdgePanel.attach(this);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) fullScreen();
    }

    /** Plein écran commun : voir PleinEcran (le geste retour marche en un seul glissement). */
    @SuppressWarnings("deprecation")
    private void fullScreen() {
        fr.gamecenter.reglages.PleinEcran.apply(this);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.appBack ? window.appBack() : false", value -> {
            if (!"true".equals(value)) MainActivity.super.onBackPressed();
        });
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
