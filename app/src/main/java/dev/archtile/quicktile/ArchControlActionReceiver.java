package dev.archtile.quicktile;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class ArchControlActionReceiver extends BroadcastReceiver {
    private static final String TAG = "ArchControlReceiver";

    @Override
    public void onReceive(Context context, Intent ignored) {
        Intent command = new Intent("com.termux.RUN_COMMAND");
        command.setComponent(new ComponentName(
                "com.termux",
                "com.termux.app.RunCommandService"
        ));
        command.putExtra(
                "com.termux.RUN_COMMAND_PATH",
                "/data/data/com.termux/files/usr/bin/bash"
        );
        command.putExtra(
                "com.termux.RUN_COMMAND_ARGUMENTS",
                new String[]{"-c", "exec \"$HOME/bin/arch-desktop\""}
        );
        command.putExtra(
                "com.termux.RUN_COMMAND_WORKDIR",
                "/data/data/com.termux/files/home"
        );
        command.putExtra("com.termux.RUN_COMMAND_BACKGROUND", false);
        command.putExtra("com.termux.RUN_COMMAND_LABEL", "Arch Linux");

        try {
            context.startService(command);
        } catch (Exception e) {
            Log.e(TAG, "Не удалось передать команду Termux", e);
        }
    }
}
