package pl.niegas;

import android.service.quicksettings.TileService;

public class Tile extends TileService {
    @Override public void onStartListening() {
        if (!Awake.on) Awake.restore(this);
        show(Awake.on);
    }

    @SuppressWarnings("deprecation")
    @Override public void onClick() {
        if (Awake.allowed(this)) show(Awake.toggle(this));
        else startActivityAndCollapse(new android.content.Intent(this, Menu.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void show(boolean on) {
        android.service.quicksettings.Tile t = getQsTile();
        if (t == null) return;
        t.setState(on ? android.service.quicksettings.Tile.STATE_ACTIVE : android.service.quicksettings.Tile.STATE_INACTIVE);
        t.setSubtitle(on ? Awake.untilText(this) : null);
        t.updateTile();
    }
}
