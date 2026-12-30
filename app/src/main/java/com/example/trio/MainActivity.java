package com.example.trio;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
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
    private final String[][] apps = {
        {"com.zhiliaoapp.musically", "com.ss.android.ugc.trill"},
        {"com.instagram.android"},
        {"com.facebook.katana", "com.facebook.lite"}
    };
    private final int[] colors = {0xFFFE2C55, 0xFFC13584, 0xFF1877F2};
    private final LinearLayout[] panels = new LinearLayout[3];
    private final WebView[] webs = new WebView[3];
    private LinearLayout side;
    private ValueAnimator animator;
    private int big = -1;
    private int full = -1;
    private int active = 0;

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
        root.addView(panels[0], new LinearLayout.LayoutParams(0, -1, 1));
        setContentView(root);
    }

    private LinearLayout createPanel(int n) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(1), dp(1), dp(1), dp(1));

        LinearLayout header = new LinearLayout(this);
        header.setBackgroundColor(colors[n]);

        TextView title = button(titles[n]);
        GestureDetector taps = new GestureDetector(this,
            new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    active = n;
                    big = (big == n) ? -1 : n;
                    apply();
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    active = n;
                    full = (full == n) ? -1 : n;
                    apply();
                    return true;
                }
            });
        title.setOnTouchListener((v, e) -> taps.onTouchEvent(e));
        header.addView(title, new LinearLayout.LayoutParams(0, -1, 1));

        TextView open = button("↗");
        open.setOnClickListener(v -> openApp(apps[n]));
        header.addView(open, new LinearLayout.LayoutParams(dp(34), -1));

        if (n == 2) {
            TextView snap = button("👻");
            snap.setOnClickListener(v -> openApp(new String[]{"com.snapchat.android"}));
            header.addView(snap, new LinearLayout.LayoutParams(dp(34), -1));
        }

        TextView reload = button("⟳");
        reload.setOnClickListener(v -> webs[n].loadUrl(urls[n]));
        header.addView(reload, new LinearLayout.LayoutParams(dp(34), -1));

        panel.addView(header, new LinearLayout.LayoutParams(-1, dp(40)));
        webs[n] = createWeb(n);
        panel.addView(webs[n], new LinearLayout.LayoutParams(-1, 0, 1));
        return panel;
    }

    private TextView button(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(Color.WHITE);
        v.setTextSize(13);
        v.setSingleLine(true);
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
        GestureDetector taps = new GestureDetector(this,
            new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onSingleTapUp(MotionEvent e) {
                    if (full == -1 && big != n) {
                        big = n;
                        apply();
                    }
                    return false;
                }
            });
        web.setOnTouchListener((v, e) -> {
            active = n;
            taps.onTouchEvent(e);
            return false;
        });
        web.loadUrl(urls[n]);
        return web;
    }

    private void openApp(String[] packages) {
        for (String name : packages) {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_LAUNCHER);
            i.setPackage(name);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
            try {
                startActivity(i);
                return;
            } catch (Exception ignored) {
            }
        }
        Toast.makeText(this, "التطبيق غير مثبت", Toast.LENGTH_SHORT).show();
    }

    private float weight(View v) {
        return ((LinearLayout.LayoutParams) v.getLayoutParams()).weight;
    }

    private void setWeight(View v, float w) {
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) v.getLayoutParams();
        p.weight = w;
        v.setLayoutParams(p);
    }

    private void apply() {
        panels[0].setVisibility(full <= 0 ? View.VISIBLE : View.GONE);
        side.setVisibility(full != 0 ? View.VISIBLE : View.GONE);
        panels[1].setVisibility(full == 2 ? View.GONE : View.VISIBLE);
        panels[2].setVisibility(full == 1 ? View.GONE : View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(full == -1 ? 0
            : View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        View[] views = {panels[0], side, panels[1], panels[2]};
        float[] to = {
            big == 0 ? 1.8f : 1,
            big > 0 ? 1.8f : 1,
            big == 1 ? 1.8f : 1,
            big == 2 ? 1.8f : 1
        };
        float[] from = new float[4];
        for (int i = 0; i < 4; i++) from[i] = weight(views[i]);

        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(220);
        animator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            for (int i = 0; i < 4; i++) {
                setWeight(views[i], from[i] + (to[i] - from[i]) * t);
            }
        });
        animator.start();

        for (int i = 0; i < 3; i++) {
            if (full == -1 || full == i) {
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
        } else if (full != -1 || big != -1) {
            if (full != -1) full = -1;
            else big = -1;
            apply();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        for (WebView w : webs) w.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onResume() {
        super.onResume();
        apply();
    }
}
