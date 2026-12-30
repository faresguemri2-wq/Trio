package com.example.trio;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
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

public class MainActivity extends Activity {
    private final String[] titles = {"تيك توك", "فيسبوك", "الأنشطة"};
    private final String[] urls = {
        "https://www.tiktok.com/",
        "https://m.facebook.com/",
        "https://m.facebook.com/notifications"
    };
    private final int[] colors = {0xFFFE2C55, 0xFF1877F2, 0xFF2E7D32};
    private final LinearLayout[] panels = new LinearLayout[3];
    private final TextView[] bars = new TextView[3];
    private final WebView[] webs = new WebView[3];
    private int focus = 0;
    private int active = 0;
    private boolean loggedIn;

    private static final String HIDE_ADS =
        "(function(){if(window.trio)return;window.trio=1;"
        + "var t=['تجربة التطبيق الكاملة','فيسبوك لهاتف Android',"
        + "'full app experience','Facebook for Android'];"
        + "setInterval(function(){if(!document.body)return;"
        + "var w=document.createTreeWalker(document.body,4),n;"
        + "while(n=w.nextNode()){if(!t.some(function(x){return n.nodeValue.indexOf(x)>-1}))continue;"
        + "var e=n.parentElement,f=null;"
        + "for(var p=e;p&&p!=document.body;p=p.parentElement){"
        + "if(getComputedStyle(p).position=='fixed'){f=p;break;}}"
        + "if(!f){f=e;while(f.parentElement&&f.parentElement!=document.body"
        + "&&f.parentElement.offsetHeight<110)f=f.parentElement;}"
        + "f.style.display='none';}},1500);})()";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        loggedIn = hasLogin();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        for (int i = 0; i < 3; i++) {
            final int n = i;
            panels[i] = new LinearLayout(this);
            panels[i].setOrientation(LinearLayout.VERTICAL);

            LinearLayout header = new LinearLayout(this);
            bars[i] = label(titles[i]);
            bars[i].setOnClickListener(v -> {
                focus = (focus == n) ? -1 : n;
                active = n;
                layoutPanels();
            });
            TextView reload = label("⟳");
            reload.setBackgroundColor(0xFF23232D);
            reload.setOnClickListener(v -> webs[n].loadUrl(urls[n]));
            header.addView(bars[i], new LinearLayout.LayoutParams(0, -1, 1));
            header.addView(reload, new LinearLayout.LayoutParams(dp(52), -1));
            panels[i].addView(header, new LinearLayout.LayoutParams(-1, dp(40)));

            webs[i] = createWeb(i);
            panels[i].addView(webs[i], new LinearLayout.LayoutParams(-1, 0, 1));
            root.addView(panels[i]);
        }
        setContentView(root);
        layoutPanels();
    }

    private TextView label(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(Color.WHITE);
        v.setTextSize(16);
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

            @Override
            public void onPageFinished(WebView v, String url) {
                v.evaluateJavascript(HIDE_ADS, null);
                if (n == 1 && !loggedIn && hasLogin()) {
                    loggedIn = true;
                    webs[2].loadUrl(urls[2]);
                }
            }
        });
        web.setOnTouchListener((v, e) -> {
            active = n;
            return false;
        });
        web.loadUrl(urls[n]);
        return web;
    }

    private boolean hasLogin() {
        String c = CookieManager.getInstance().getCookie("https://m.facebook.com/");
        return c != null && c.contains("c_user=");
    }

    private void layoutPanels() {
        for (int i = 0; i < 3; i++) {
            boolean open = focus == -1 || focus == i;
            panels[i].setLayoutParams(open
                ? new LinearLayout.LayoutParams(-1, 0, 1)
                : new LinearLayout.LayoutParams(-1, -2));
            webs[i].setVisibility(open ? View.VISIBLE : View.GONE);
            bars[i].setBackgroundColor(open ? colors[i] : 0xFF23232D);
            if (open) {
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
        layoutPanels();
    }
}
