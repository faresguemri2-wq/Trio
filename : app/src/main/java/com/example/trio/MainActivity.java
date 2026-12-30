package com.example.trio;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final String[] titles = {"تيك توك", "فيسبوك", "الأنشطة"};
    private final String[] urls = {
        "https://www.tiktok.com/",
        "https://m.facebook.com/",
        "https://m.facebook.com/notifications"
    };
    private final LinearLayout[] panels = new LinearLayout[3];
    private final WebView[] webs = new WebView[3];
    private int big = 0;
    private int active = 0;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        for (int i = 0; i < 3; i++) {
            final int n = i;
            panels[i] = new LinearLayout(this);
            panels[i].setOrientation(LinearLayout.VERTICAL);

            TextView bar = new TextView(this);
            bar.setText(titles[i]);
            bar.setTextColor(Color.WHITE);
            bar.setBackgroundColor(Color.rgb(35, 35, 45));
            bar.setGravity(Gravity.CENTER);
            int height = (int) (40 * getResources().getDisplayMetrics().density);
            panels[i].addView(bar, new LinearLayout.LayoutParams(-1, height));
            bar.setOnClickListener(v -> {
                big = (big == n) ? -1 : n;
                active = n;
                resize();
            });
            bar.setOnLongClickListener(v -> {
                webs[n].loadUrl(urls[n]);
                return true;
            });

            webs[i] = createWeb(i);
            panels[i].addView(webs[i], new LinearLayout.LayoutParams(-1, 0, 1));
            root.addView(panels[i]);
        }
        setContentView(root);
        resize();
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

    private void resize() {
        for (int i = 0; i < 3; i++) {
            float weight = big == -1 ? 1 : (i == big ? 8 : 1.5f);
            panels[i].setLayoutParams(new LinearLayout.LayoutParams(-1, 0, weight));
        }
    }

    @Override
    public void onBackPressed() {
        if (webs[active].canGoBack()) webs[active].goBack();
        else super.onBackPressed();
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
        for (WebView w : webs) w.onResume();
    }

    @Override
    protected void onDestroy() {
        for (WebView w : webs) w.destroy();
        super.onDestroy();
    }
}
