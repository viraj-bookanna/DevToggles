package lk.live.devtoggle;

import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/** The "Dev options" quick-settings tile - same shape as {@link AdbTileService}. */
public class DevTileService extends TileService {

    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    public void onStartListening() {
        update();
    }

    @Override
    public void onTileAdded() {
        update();
    }

    @Override
    public void onClick() {
        final boolean now = Toggles.read(this, Toggles.DEV);
        setTile(!now);
        new Thread(() -> {
            boolean ok = Toggles.put(this, Toggles.DEV, !now);
            main.post(() -> {
                if (ok) {
                    update();
                } else {
                    setTile(now);
                    Toast.makeText(this, getString(R.string.write_failed), Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void update() {
        setTile(Toggles.read(this, Toggles.DEV));
    }

    private void setTile(boolean active) {
        Tile t = getQsTile();
        if (t == null) return;
        t.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.updateTile();
    }
}
