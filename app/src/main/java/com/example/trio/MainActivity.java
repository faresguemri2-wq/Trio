package com.example.trio;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

private final String[] names = {
    "TikTok",
    "Facebook",
    "Instagram"
};

private final String[] packages = {
    "com.zhiliaoapp.musically",
    "com.facebook.katana",
    "com.instagram.android"
};

private final String[] symbols = {
    "♪", "f", "◎"
};

private final int[] accents = {
    0xFFFF315B,
    0xFF3287FF,
    0xFFE84A91
};

private TextView[] statuses = new TextView[3];

private int dp(float value) {
    return (int)(value * getResources()
        .getDisplayMetrics().density + 0.5f);
}

@Override
protected void onCreate(Bundle state) {
    super.onCreate(state);

    getWindow().setStatusBarColor(0xFF09090F);
    getWindow().setNavigationBarColor(0xFF09090F);

    buildInterface();
}

private GradientDrawable background(
    int color, int stroke, float radius) {

    GradientDrawable d = new GradientDrawable();
    d.setColor(color);
    d.setCornerRadius(dp(radius));

    if (stroke != 0) {
        d.setStroke(dp(1), stroke);
    }

    return d;
}

private TextView makeText(
    String value, int size, int color, boolean bold) {

    TextView t = new TextView(this);
    t.setText(value);
    t.setTextSize(size);
    t.setTextColor(color);
    t.setGravity(Gravity.CENTER);

    if (bold) {
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
    }

    return t;
}

private void buildInterface() {

    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.setBackgroundColor(0xFF09090F);

    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(dp(22), dp(28), dp(22), dp(25));

    scroll.addView(root);

    TextView brand = makeText(
        "TRIO", 38, Color.WHITE, true);

    brand.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
    brand.setLetterSpacing(0.18f);

    root.addView(brand);

    TextView subtitle = makeText(
        "YOUR SOCIAL WORLD",
        11, 0xFF9999AC, true);

    subtitle.setGravity(Gravity.LEFT);
    subtitle.setLetterSpacing(0.20f);

    root.addView(subtitle);

    addSpace(root, 32);

    LinearLayout welcome = new LinearLayout(this);
    welcome.setOrientation(LinearLayout.VERTICAL);
    welcome.setPadding(dp(18), dp(20), dp(18), dp(20));
    welcome.setBackground(background(
        0xFF171725, 0xFF292940, 20));

    TextView title = makeText(
        "Everything. In One Place.",
        22, Color.WHITE, true);

    title.setGravity(Gravity.LEFT);

    TextView description = makeText(
        "Your favorite social platforms,\n" +
        "connected through one elegant space.",
        13, 0xFFB1B1C4, false);

    description.setGravity(Gravity.LEFT);
    description.setLineSpacing(dp(5), 1);

    welcome.addView(title);
    addSpace(welcome, 10);
    welcome.addView(description);

    root.addView(welcome);

    addSpace(root, 30);

    TextView section = makeText(
        "YOUR PLATFORMS",
        12, 0xFF9999AC, true);

    section.setGravity(Gravity.LEFT);
    section.setLetterSpacing(0.15f);

    root.addView(section);

    addSpace(root, 15);

    for (int i = 0; i < 3; i++) {
        root.addView(createCard(i));

        addSpace(root, 13);
    }

    addSpace(root, 20);

    TextView footer = makeText(
        "TRIO  •  SOCIAL EXPERIENCE",
        10, 0xFF777789, true);

    root.addView(footer);

    setContentView(scroll);
}

private View createCard(int index) {

    LinearLayout card = new LinearLayout(this);
    card.setOrientation(LinearLayout.HORIZONTAL);
    card.setGravity(Gravity.CENTER_VERTICAL);
    card.setPadding(dp(15), dp(16), dp(15), dp(16));

    card.setBackground(background(
        0xFF171722, 0xFF30303D, 18));

    LinearLayout.LayoutParams params =
        new LinearLayout.LayoutParams(
            -1, dp(105));

    card.setLayoutParams(params);

    TextView icon = makeText(
        symbols[index],
        31, accents[index], true);

    icon.setBackground(background(
        0xFF252535, 0, 16));

    LinearLayout.LayoutParams iconParams =
        new LinearLayout.LayoutParams(
            dp(57), dp(57));

    card.addView(icon, iconParams);

    LinearLayout details = new LinearLayout(this);
    details.setOrientation(LinearLayout.VERTICAL);
    details.setGravity(Gravity.CENTER_VERTICAL);

    LinearLayout.LayoutParams detailParams =
        new LinearLayout.LayoutParams(
            0, -1, 1);

    detailParams.setMargins(dp(14), 0, dp(8), 0);

    card.addView(details, detailParams);

    TextView name = makeText(
        names[index], 17, Color.WHITE, true);

    name.setGravity(Gravity.LEFT);

    statuses[index] = makeText(
        "Checking...", 11, 0xFF9999AC, false);

    statuses[index].setGravity(Gravity.LEFT);

    details.addView(name);
    addSpace(details, 5);
    details.addView(statuses[index]);

    TextView arrow = makeText(
        "›", 30, Color.WHITE, false);

    card.addView(arrow,
        new LinearLayout.LayoutParams(
            dp(25), dp(45)));

    final int selected = index;

    card.setOnClickListener(v -> launch(selected));

    card.setOnLongClickListener(v -> {
        openStore(selected);
        return true;
    });

    return card;
}

private boolean installed(int index) {

    try {
        getPackageManager().getPackageInfo(
            packages[index], 0);

        return true;

    } catch (PackageManager.NameNotFoundException e) {
        return false;
    }
}

private void launch(int index) {

    try {

        Intent intent = getPackageManager()
            .getLaunchIntentForPackage(packages[index]);

        if (intent != null) {

            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(intent);

        } else {

            Toast.makeText(
                this,
                names[index] + " is not available",
                Toast.LENGTH_SHORT
            ).show();

            openStore(index);
        }

    } catch (Exception e) {

        Toast.makeText(
            this,
            "Unable to open " + names[index],
            Toast.LENGTH_SHORT
        ).show();
    }
}

private void openStore(int index) {

    try {

        Intent intent = new Intent(
            Intent.ACTION_VIEW,
            Uri.parse(
                "market://details?id=" + packages[index]
            )
        );

        startActivity(intent);

    } catch (Exception e) {

        Toast.makeText(
            this,
            "Google Play is unavailable",
            Toast.LENGTH_SHORT
        ).show();
    }
}

private void addSpace(LinearLayout layout, int height) {

    View space = new View(this);

    layout.addView(space,
        new LinearLayout.LayoutParams(
            1, dp(height)));
}

@Override
protected void onResume() {
    super.onResume();

    if (statuses == null) return;

    for (int i = 0; i < 3; i++) {

        if (statuses[i] == null) continue;

        statuses[i].setText(
            installed(i)
            ? "INSTALLED  •  TAP TO OPEN"
            : "NOT INSTALLED  •  TAP TO CHECK"
        );

        statuses[i].setTextColor(
            installed(i)
            ? 0xFF63D9A0
            : 0xFFFFB36A
        );
    }
}

}
