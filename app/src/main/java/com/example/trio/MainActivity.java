package com.example.trio;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final String[] urls = {
        "https://www.tiktok.com/",
        "https://m.facebook.com/",
        "https://www.instagram.com/"
    };
    private final String[] names = {"تيك توك", "فيسبوك", "إنستغرام"};
    private final String[] apps = {
        "com.zhiliaoapp.musically", "com.facebook.katana", "com.instagram.android"
    };
    private final int[] colors = {0xFFFE2C55, 0xFF1877F2, 0xFFC13584};
    private final WebView[] webs = new WebView[3];
    private final LinearLayout[] tiles = new LinearLayout[3];
    private FrameLayout social;
    private LinearLayout dock;
    private ValueAnimator animator;
    private int open = 0;          // 0 تيك توك فقط، 1 فيسبوك، 2 إنستغرام
    private boolean full = false;
    private boolean tiktokBig = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0E0E12);

        for (int i = 0; i < 3; i++) webs[i] = createWeb(i);
        root.addView(webs[0], new LinearLayout.LayoutParams(-1, 0, 1));
        social = new FrameLayout(this);
        social.setPadding(0, dp(3), 0, 0);
        social.addView(webs[1]);
        social.addView(webs[2]);
        root.addView(social, new LinearLayout.LayoutParams(-1, 0, 0));

        dock = new LinearLayout(this);
        dock.setPadding(dp(6), dp(4), dp(6), dp(4));
        for (int i : new int[]{1, 0, 2}) {
            tiles[i] = createTv(i);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
            p.setMargins(dp(5), 0, dp(5), 0);
            dock.addView(tiles[i], p);
        }
        root.addView(dock, new LinearLayout.LayoutParams(-1, dp(96)));
        setContentView(root);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private LinearLayout createTv(int n) {
        LinearLayout tv = new LinearLayout(this);
        tv.setOrientation(LinearLayout.VERTICAL);
        tv.addView(text("╲  ╱", 10));

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setGravity(Gravity.CENTER);
        try {
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(getPackageManager().getApplicationIcon(apps[n]));
            screen.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));
        } catch (Exception e) {
            screen.addView(text("📺", 22));
        }
        screen.addView(text(names[n], 12));
        tv.addView(screen, new LinearLayout.LayoutParams(-1, 0, 1));

        GestureDetector taps = new GestureDetector(this,
            new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    open = (open == n) ? 0 : n;
                    full = false;
                    tiktokBig = false;
                    apply();
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    open = n;
                    full = true;
                    apply();
                    return true;
                }

                @Override
                public void onLongPress(MotionEvent e) {
                    openApp(n);
                }
            });
        tv.setOnTouchListener((v, e) -> taps.onTouchEvent(e));
        return tv;
    }

    private void paint(int n) {
        GradientDrawable box = new GradientDrawable();
        box.setCornerRadius(dp(14));
        box.setColor(open == n ? colors[n] : 0xFF23232D);
        box.setStroke(dp(3), open == n ? Color.WHITE : colors[n]);
        tiles[n].getChildAt(1).setBackground(box);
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
                    boolean wantTiktok = n == 0;
                    if (open != 0 && !full && tiktokBig != wantTiktok) {
                        tiktokBig = wantTiktok;
                        apply();
                    }
                    return false;
                }
            });
        web.setOnTouchListener((v, e) -> {
            taps.onTouchEvent(e);
            return false;
        });
        web.loadUrl(urls[n]);
        return web;
    }

    private void openApp(int n) {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        i.setPackage(apps[n]);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "التطبيق غير مثبت", Toast.LENGTH_SHORT).show();
        }
    }

    private void setWeight(View v, float w) {
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) v.getLayoutParams();
        p.weight = w;
        v.setLayoutParams(p);
    }

    private void apply() {
        if (open != 0) {
            webs[1].setVisibility(open == 1 ? View.VISIBLE : View.GONE);
            webs[2].setVisibility(open == 2 ? View.VISIBLE : View.GONE);
        }
        paint(0);
        paint(1);
        paint(2);
        dock.setVisibility(full ? View.GONE : View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(!full ? 0
            : View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        float target = open == 0 ? 0 : full ? 1 : tiktokBig ? 0.35f : 0.65f;
        float start = ((LinearLayout.LayoutParams) social.getLayoutParams()).weight;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(start, target);
        animator.setDuration(250);
        animator.addUpdateListener(a -> {
            float w = (float) a.getAnimatedValue();
            setWeight(social, w);
            setWeight(webs[0], 1 - w);
        });
        animator.start();

        for (int i = 0; i < 3; i++) {
            boolean shown = i == 0 ? !(full && open != 0) : open == i;
            if (shown) {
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
        WebView web = webs[(open != 0 && !tiktokBig) ? open : 0];
        if (web.canGoBack()) {
            web.goBack();
        } else if (full) {
            full = false;
            apply();
        } else if (open != 0) {
            open = 0;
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
