package com.example.trio;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.GestureDetector;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

private final String[] urls = {
    "https://www.tiktok.com/",
    "https://m.facebook.com/",
    "https://www.instagram.com/"
};

private final String[] names = {
    "TIKTOK", "FACEBOOK", "INSTAGRAM"
};

private final int[] colors = {
    0xFFFF315B, 0xFF1877F2, 0xFFE84A91
};

private final String[] icons = {"♪", "f", "◎"};

private WebView[] webs = new WebView[3];
private LinearLayout[] cards = new LinearLayout[3];
private TextView[] labels = new TextView[3];

private LinearLayout root;
private LinearLayout dock;
private FrameLayout social;

private ValueAnimator animator;

private int open = 0;
private boolean full = false;
private boolean tiktokBig = false;

private int dp(float value) {
    return (int)(value *
        getResources().getDisplayMetrics().density + 0.5f);
}

@Override
protected void onCreate(Bundle state) {
    super.onCreate(state);

    getWindow().setStatusBarColor(0xFF08080D);
    getWindow().setNavigationBarColor(0xFF08080D);

    CookieManager.getInstance().setAcceptCookie(true);

    build();
    apply();
}

private GradientDrawable shape(
    int color, int stroke, int radius) {

    GradientDrawable d = new GradientDrawable();
    d.setColor(color);
    d.setCornerRadius(dp(radius));

    if (stroke != 0) {
        d.setStroke(dp(2), stroke);
    }

    return d;
}

private TextView makeText(
    String value, int size, int color) {

    TextView t = new TextView(this);
    t.setText(value);
    t.setTextSize(size);
    t.setTextColor(color);
    t.setGravity(Gravity.CENTER);
    t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

    return t;
}

private void build() {

    root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setBackgroundColor(0xFF08080D);

    LinearLayout header = new LinearLayout(this);
    header.setGravity(Gravity.CENTER_VERTICAL);
    header.setPadding(dp(17), dp(5), dp(17), dp(5));

    TextView logo = makeText(
        "TRIO", 25, Color.WHITE);

    logo.setLetterSpacing(0.15f);

    header.addView(logo,
        new LinearLayout.LayoutParams(0, dp(48), 1));

    TextView subtitle = makeText(
        "SOCIAL SPACE", 10, 0xFF9999AB);

    header.addView(subtitle);

    root.addView(header,
        new LinearLayout.LayoutParams(-1, dp(55)));

    for (int i = 0; i < 3; i++) {
        webs[i] = createWeb(i);
    }

    root.addView(webs[0],
        new LinearLayout.LayoutParams(-1, 0, 1));

    social = new FrameLayout(this);
    social.setPadding(0, dp(3), 0, 0);

    social.addView(webs[1]);
    social.addView(webs[2]);

    root.addView(social,
        new LinearLayout.LayoutParams(-1, 0, 0));

    dock = new LinearLayout(this);
    dock.setOrientation(LinearLayout.HORIZONTAL);
    dock.setPadding(dp(7), dp(7), dp(7), dp(7));

    dock.setBackgroundColor(0xFF11111A);

    for (int i : new int[]{1, 0, 2}) {

        cards[i] = createCard(i);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, 1);

        p.setMargins(dp(4), 0, dp(4), 0);

        dock.addView(cards[i], p);
    }

    root.addView(dock,
        new LinearLayout.LayoutParams(-1, dp(91)));

    setContentView(root);
}

private LinearLayout createCard(int n) {

    LinearLayout card = new LinearLayout(this);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setGravity(Gravity.CENTER);
    card.setPadding(dp(3), dp(4), dp(3), dp(4));

    TextView icon = makeText(
        icons[n], 27, colors[n]);

    TextView name = makeText(
        names[n], 9, Color.WHITE);

    card.addView(icon);
    card.addView(name);

    labels[n] = name;

    GestureDetector detector = new GestureDetector(
        this,
        new GestureDetector.SimpleOnGestureListener() {

            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {

                open = open == n ? 0 : n;
                full = false;
                tiktokBig = false;

                apply();
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {

                open = n;
                full = true;
                tiktokBig = false;

                apply();
                return true;
            }
        }
    );

    card.setOnTouchListener(
        (v, e) -> detector.onTouchEvent(e)
    );

    return card;
}

private WebView createWeb(int n) {

    WebView web = new WebView(this);

    WebSettings settings = web.getSettings();

    settings.setJavaScriptEnabled(true);
    settings.setDomStorageEnabled(true);
    settings.setDatabaseEnabled(true);
    settings.setMediaPlaybackRequiresUserGesture(true);
    settings.setLoadWithOverviewMode(true);
    settings.setUseWideViewPort(true);

    web.setBackgroundColor(0xFF08080D);

    web.setWebChromeClient(new WebChromeClient());

    web.setWebViewClient(new WebViewClient() {

        @Override
        public boolean shouldOverrideUrlLoading(
            WebView view, WebResourceRequest request) {

            String scheme = request.getUrl().getScheme();

            return !("http".equals(scheme)
                || "https".equals(scheme));
        }
    });

    web.loadUrl(urls[n]);

    return web;
}

private void paint(int n) {

    GradientDrawable bg = shape(
        open == n ? 0xFF292938 : 0xFF171720,
        open == n ? colors[n] : 0xFF292938,
        13
    );

    cards[n].setBackground(bg);

    labels[n].setTextColor(
        open == n ? colors[n] : Color.WHITE
    );
}

private void setWeight(View view, float weight) {

    LinearLayout.LayoutParams p =
        (LinearLayout.LayoutParams)view.getLayoutParams();

    p.weight = weight;
    view.setLayoutParams(p);
}

private void apply() {

    webs[1].setVisibility(
        open == 1 ? View.VISIBLE : View.GONE);

    webs[2].setVisibility(
        open == 2 ? View.VISIBLE : View.GONE);

    for (int i = 0; i < 3; i++) {
        paint(i);
    }

    dock.setVisibility(
        full ? View.GONE : View.VISIBLE);

    float target = open == 0
        ? 0
        : full
            ? 1
            : tiktokBig ? 0.35f : 0.65f;

    if (animator != null) {
        animator.cancel();
    }

    float start =
        ((LinearLayout.LayoutParams)
            social.getLayoutParams()).weight;

    animator = ValueAnimator.ofFloat(start, target);

    animator.setDuration(300);

    animator.addUpdateListener(a -> {

        float value = (float)a.getAnimatedValue();

        setWeight(social, value);
        setWeight(webs[0], 1 - value);
    });

    animator.start();

    for (int i = 0; i < 3; i++) {

        boolean visible = i == 0
            ? !(full && open != 0)
            : open == i;

        if (visible) {
            webs[i].onResume();
        } else {
            webs[i].onPause();
        }
    }
}

@Override
public void onBackPressed() {

    WebView current = webs[
        open != 0 && !tiktokBig ? open : 0
    ];

    if (current.canGoBack()) {
        current.goBack();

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

    for (WebView web : webs) {
        web.onPause();
    }

    CookieManager.getInstance().flush();
}

@Override
protected void onResume() {
    super.onResume();

    if (webs[0] != null) {
        apply();
    }
}

@Override
protected void onDestroy() {

    if (animator != null) {
        animator.cancel();
    }

    for (WebView web : webs) {
        if (web != null) {
            web.stopLoading();
            web.destroy();
        }
    }

    super.onDestroy();
}

}
