package dev.archtile.quicktile;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String TERMUX_PACKAGE = "com.termux";
    private static final String TERMUX_SERVICE = "com.termux.app.RunCommandService";
    private static final String TERMUX_BASH =
            "/data/data/com.termux/files/usr/bin/bash";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(36), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(11, 19, 43));

        TextView title = new TextView(this);
        title.setText("Панели");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.START);
        root.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));

        TextView hint = new TextView(this);
        hint.setText("Выберите панель для запуска");
        hint.setTextColor(Color.rgb(170, 185, 210));
        hint.setTextSize(14);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
        root.addView(hint, hintParams);

        TextView panel = new TextView(this);
        panel.setText("▲   Arch Linux\n      Desktop · i3wm");
        panel.setTextColor(Color.WHITE);
        panel.setTextSize(16);
        panel.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(dp(18), dp(12), dp(18), dp(12));
        panel.setBackgroundColor(Color.rgb(35, 48, 76));
        panel.setClickable(true);
        panel.setFocusable(true);

        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(76));
        panelParams.topMargin = dp(14);
        root.addView(panel, panelParams);
        panel.setOnClickListener(v -> launchArch());

        TextView footer = new TextView(this);
        footer.setText("Запуск через Termux и Termux:X11");
        footer.setTextColor(Color.rgb(135, 155, 185));
        footer.setTextSize(12);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54));
        footerParams.topMargin = dp(18);
        root.addView(footer, footerParams);

        setContentView(root);
    }

    private void launchArch() {
        try {
            Intent intent = new Intent("com.termux.RUN_COMMAND");
            intent.setComponent(new ComponentName(TERMUX_PACKAGE, TERMUX_SERVICE));
            intent.putExtra("com.termux.RUN_COMMAND_PATH", TERMUX_BASH);
            intent.putExtra(
                    "com.termux.RUN_COMMAND_ARGUMENTS",
                    new String[]{"-c", "exec \"$HOME/bin/arch-desktop\""}
            );
            intent.putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home");
            intent.putExtra("com.termux.RUN_COMMAND_BACKGROUND", false);
            intent.putExtra("com.termux.RUN_COMMAND_LABEL", "Arch Linux desktop");
            startService(intent);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Не запущен Termux или не выдано разрешение RUN_COMMAND",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
