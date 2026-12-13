package lk.live.devtoggle;

import android.content.Context;
import android.provider.Settings;

import java.io.InputStream;

/**
 * The two flags behind Developer Options. Reads are world-readable settings, so they cost
 * nothing and need no permission. Writes are gated: they succeed directly when the app holds
 * WRITE_SECURE_SETTINGS (grant once with "adb shell pm grant" - no root needed after that),
 * and otherwise fall through to a root shell ("su -c settings put ...").
 */
public final class Toggles {

    public static final int ADB = 0;
    public static final int DEV = 1;

    private static final String KEY_ADB = "adb_enabled";
    private static final String KEY_DEV = "development_settings_enabled";

    private Toggles() { }

    public static boolean read(Context ctx, int what) {
        try {
            if (what == ADB)
                return Settings.Global.getInt(ctx.getContentResolver(), KEY_ADB, 0) != 0;
            return Settings.Secure.getInt(ctx.getContentResolver(), KEY_DEV, 0) != 0
                    || Settings.Global.getInt(ctx.getContentResolver(), KEY_DEV, 0) != 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean put(Context ctx, int what, boolean on) {
        int v = on ? 1 : 0;
        if (what == ADB) {
            try {
                if (Settings.Global.putInt(ctx.getContentResolver(), KEY_ADB, v)) return true;
            } catch (Exception ignored) { }
            return su("settings put global " + KEY_ADB + " " + v);
        }
        // Some builds keep the developer flag in Secure, some in Global - write both.
        boolean any = false;
        try { any = Settings.Secure.putInt(ctx.getContentResolver(), KEY_DEV, v); } catch (Exception ignored) { }
        try { any |= Settings.Global.putInt(ctx.getContentResolver(), KEY_DEV, v); } catch (Exception ignored) { }
        if (any) return true;
        return su("settings put secure " + KEY_DEV + " " + v
                + " ; settings put global " + KEY_DEV + " " + v);
    }

    /** One su invocation per write. Output is drained so su never blocks on a full pipe. */
    private static boolean su(String cmd) {
        Process p = null;
        try {
            p = new ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start();
            InputStream in = p.getInputStream();
            byte[] buf = new byte[1024];
            while (in.read(buf) != -1) { /* drain */ }
            return p.waitFor() == 0;
        } catch (Exception e) {
            return false;
        } finally {
            if (p != null) p.destroy();
        }
    }
}
