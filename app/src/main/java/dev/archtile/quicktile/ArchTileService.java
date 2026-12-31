package dev.archtile.quicktile;

import android.content.Intent;
import android.service.quicksettings.TileService;

public class ArchTileService extends TileService {
    @Override
    public void onClick() {
        super.onClick();

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivityAndCollapse(intent);
    }
}
