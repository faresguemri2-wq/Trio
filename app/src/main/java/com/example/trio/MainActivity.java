package com.example.trio;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final String[] titles = {"تيك توك", "إنستغرام", "فيسبوك"};
    private final String[] urls = {
        "https://www.tiktok.com/",
        "https://www.instagram.com/",
        "https://m.facebook.com/"
    };
    private final int[] colors = {0xFFFE2C55, 0xFFC13584, 0xFF1877F2};
    private final LinearLayout[] panels = new LinearLayout[3];
    private final WebView[] webs = new WebView[3];
    private LinearLayout side;
    private int focus = -1;
    private int active = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable reminder = new Runnable() {
        @Override
        public void run() {
            Toast.makeText(MainActivity.this,
                "⏱ مرت 30 دقيقة، خذ استراحة", Toast.LENGTH_LONG).show();
            handler.postDelayed(this, 30 * 60 * 1000);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setBackgroundColor(Color.BLACK);
        side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < 3; i++) panels[i] = createPanel(i);

        side.addView(panels[1], new LinearLayout.LayoutParams(-1, 0, 1));
        side.addView(panels[2], new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(side, new LinearLayout.LayoutParams(0, -1, 1));
        LinearLayout.LayoutParams tiktok = new LinearLayout.LayoutParams(0, -1, 1);
        tiktok.leftMargin = dp(2);
        root.addView(panels[0], tiktok);
        setContentView(root);
    }

    private LinearLayout createPanel(int n) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout header = new LinearLayout(this);
        header.setBackgroundColor(colors[n]);

        TextView title = button(titles[n] + " ⤢");
        title.setOnClickListener(v -> {
            focus = (focus == n) ? -1 : n;
            active = n;
            update();
        });
        header.addView(title, new LinearLayout.LayoutParams(0, -1, 1));

        if (n == 2) {
            TextView snap = button("👻");
            snap.setOnClickListener(v -> openSnapchat());
            header.addView(snap, new LinearLayout.LayoutParams(dp(40), -1));
        }
        TextView reload = button("⟳");
        reload.setOnClickListener(v -> webs[n].loadUrl(urls[n]));
        header.addView(reload, new LinearLayout.LayoutParams(dp(40), -1));

        panel.addView(header, new LinearLayout.LayoutParams(-1, dp(38)));
        webs[n] = createWeb(n);
        panel.addView(webs[n], new LinearLayout.LayoutParams(-1, 0, 1));
        return panel;
    }

    private TextView button(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(Color.WHITE);
        v.setTextSize(15);
        v.setGravity(Gravity.CENTER);
        return v;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private WebView createWeb(int n) {
        WebView web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String scheme = r.getUrl().getScheme();
                return !("http".equals(scheme) || "https".equals(scheme));
            }
        });
        web.setOnTouchListener((v, e) -> {
            active = n;
            return false;
        });
        web.loadUrl(urls[n]);
        return web;
    }

    private void openSnapchat() {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        i.setPackage("com.snapchat.android");
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "سناب شات غير مثبت", Toast.LENGTH_SHORT).show();
        }
    }

    private void update() {
        panels[0].setVisibility(focus <= 0 ? View.VISIBLE : View.GONE);
        side.setVisibility(focus != 0 ? View.VISIBLE : View.GONE);
        panels[1].setVisibility(focus == 2 ? View.GONE : View.VISIBLE);
        panels[2].setVisibility(focus == 1 ? View.GONE : View.VISIBLE);
        for (int i = 0; i < 3; i++) {
            if (focus == -1 || focus == i) {
                webs[i].onResume();
            } else {
                webs[i].evaluateJavascript(
                    "document.querySelectorAll('video').forEach(function(v){v.pause()})", null);
                webs[i].onPause();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webs[active].canGoBack()) {
            webs[active].goBack();
        } else if (focus != -1) {
            focus = -1;
            update();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(reminder);
        for (WebView w : webs) w.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(reminder, 30 * 60 * 1000);
        update();
    }
}
