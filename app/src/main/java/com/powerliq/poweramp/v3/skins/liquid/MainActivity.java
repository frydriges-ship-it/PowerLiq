package com.powerliq.poweramp.v3.skins.liquid;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xff101521);
        getWindow().setNavigationBarColor(0xff101521);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(30), dp(24), dp(30), dp(24));
        root.setBackgroundColor(0xff101521);
        TextView title = new TextView(this);
        title.setText("PowerLiq");
        title.setTextSize(40);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);
        TextView instructions = new TextView(this);
        instructions.setText("LIQUID GLASS  /  0.1.0\n\nPoweramp → Settings → Look and Feel → Skin → PowerLiq\n\nВ Poweramp выбери скин PowerLiq в настройках оформления.");
        instructions.setGravity(Gravity.CENTER);
        instructions.setTextSize(16);
        instructions.setTextColor(0xffc7d7eb);
        instructions.setPadding(0,dp(20),0,dp(24));
        root.addView(instructions);
        Button open = new Button(this);
        open.setText("Открыть Poweramp");
        open.setOnClickListener(v -> {
            Intent intent = getPackageManager().getLaunchIntentForPackage("com.maxmpz.audioplayer");
            if (intent != null) startActivity(intent);
            else Toast.makeText(this, "Poweramp не найден", Toast.LENGTH_LONG).show();
        });
        root.addView(open);
        setContentView(root);
    }
}
