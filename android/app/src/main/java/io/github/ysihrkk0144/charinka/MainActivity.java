package io.github.ysihrkk0144.charinka;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;

public final class MainActivity extends Activity {
    private static final String GAME_HOST = "appassets.androidplatform.net";
    private static final String GAME_URL = "https://" + GAME_HOST + "/index.html";
    private static final int BACKGROUND = Color.rgb(38, 49, 58);
    private WebView game;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout viewport = new FrameLayout(this);
        viewport.setBackgroundColor(BACKGROUND);
        if (Build.VERSION.SDK_INT >= 28) {
            viewport.setOnApplyWindowInsetsListener((view, insets) -> {
                DisplayCutout cutout = insets.getDisplayCutout();
                int left = cutout == null ? 0 : cutout.getSafeInsetLeft();
                int top = cutout == null ? 0 : cutout.getSafeInsetTop();
                int right = cutout == null ? 0 : cutout.getSafeInsetRight();
                int bottom = cutout == null ? 0 : cutout.getSafeInsetBottom();
                if (Build.VERSION.SDK_INT >= 30) {
                    bottom = Math.max(bottom, insets.getInsets(WindowInsets.Type.ime()).bottom);
                }
                view.setPadding(left, top, right, bottom);
                return insets;
            });
        }

        game = new WebView(this);
        game.setBackgroundColor(BACKGROUND);
        game.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebView.setWebContentsDebuggingEnabled(false);
        WebSettings settings = game.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setTextZoom(100);
        game.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !GAME_URL.equals(request.getUrl().toString());
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (!"https".equals(uri.getScheme()) || !GAME_HOST.equals(uri.getHost())
                        || !"GET".equals(request.getMethod())) {
                    return unavailable();
                }
                try {
                    if ("/index.html".equals(uri.getPath())) {
                        return new WebResourceResponse("text/html", "UTF-8",
                                getAssets().open("index.html"));
                    }
                    if ("/apple-touch-icon.png".equals(uri.getPath()) || "/favicon.ico".equals(uri.getPath())) {
                        return new WebResourceResponse("image/png", null,
                                getAssets().open("apple-touch-icon.png"));
                    }
                } catch (IOException e) {
                    android.util.Log.e("Charinka", "Game asset missing", e);
                }
                return unavailable();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!GAME_URL.equals(url)) return;
                // 横向きと全画面はActivity側で切り替える。
                view.evaluateJavascript("""
                        goLandscape = async () => fit();
                        document.getElementById('landscapeBtn').style.display = 'none';
                        """, null);
            }
        });
        viewport.addView(game, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(viewport);
        hideSystemBars();
        game.loadUrl(GAME_URL);
    }

    private static WebResourceResponse unavailable() {
        return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
                Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
    }

    private void hideSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.systemBars());
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @Override
    protected void onPause() {
        game.evaluateJavascript(
                "if (typeof screen === 'string' && screen === 'playing' && !player.dead && !player.cleared) pauseGame();",
                null);
        game.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        game.onResume();
    }

    @Override
    public void onBackPressed() {
        game.evaluateJavascript("""
                (() => {
                  if (typeof screen !== 'string' || screen === 'title') return false;
                  if (screen === 'playing' && !player.dead && !player.cleared) pauseGame();
                  else if (screen === 'arrival') showClear(false);
                  else show('title');
                  return true;
                })();
                """, handled -> {
            if (!"true".equals(handled) && !isFinishing()) finish();
        });
    }

    @Override
    protected void onDestroy() {
        ((FrameLayout) game.getParent()).removeView(game);
        game.destroy();
        super.onDestroy();
    }
}
