package com.example.trio;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.webkit.CookieManager;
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
    private final WebView[] webs = new WebView[3];
    private int active = 0;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < 3; i++) {
            final int n = i;
            TextView bar = new TextView(this);
            bar.setText(titles[i]);
            bar.setTextColor(Color.WHITE);
            bar.setBackgroundColor(Color.rgb(35, 35, 45));
            bar.setGravity(Gravity.CENTER);
            root.addView(bar, new LinearLayout.LayoutParams(-1, 120));

            webs[i] = new WebView(this);
            WebSettings s = webs[i].getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            CookieManager.getInstance().setAcceptCookie(true);
            webs[i].setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                    String scheme = r.getUrl().getScheme();
                    return !("http".equals(scheme) || "https".equals(scheme));
                }
            });
            webs[i].setOnTouchListener((v, e) -> { active = n; return false; });
            webs[i].loadUrl(urls[i]);
            root.addView(webs[i], new LinearLayout.LayoutParams(-1, 0, 1));
        }
        setContentView(root);
    }

    @Override
    public void onBackPressed() {
        if (webs[active].canGoBack()) webs[active].goBack();
        else super.onBackPressed();
    }
}
