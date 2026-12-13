package lk.live.devtoggle;

import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/**
 * The "ADB" quick-settings tile. Label and icon come from the manifest; only the
 * state flips here, and it is read back from the same world-readable setting the
 * app uses, so tile, app and the Developer Options screen can never disagree.
 */
public class AdbTileService extends TileService {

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
        final boolean now = Toggles.read(this, Toggles.ADB);
        setTile(!now); // reflect the tap immediately; corrected below if the write fails
        new Thread(() -> {
            boolean ok = Toggles.put(this, Toggles.ADB, !now);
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
        setTile(Toggles.read(this, Toggles.ADB));
    }

    private void setTile(boolean active) {
        Tile t = getQsTile();
        if (t == null) return;
        t.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.updateTile();
    }
}
