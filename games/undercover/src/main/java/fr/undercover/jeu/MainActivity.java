package fr.undercover.jeu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;

    /** Pont exposé au jeu sous le nom window.AndroidStore. */
    public static class Store {
        private final Context ctx;
        private final SharedPreferences prefs;

        Store(Context ctx) {
            this.ctx = ctx;
            this.prefs = ctx.getSharedPreferences("undercover", MODE_PRIVATE);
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
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("file:///android_asset/undercover/index.html");
        setContentView(web);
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
