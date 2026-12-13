package lk.live.devtoggle;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Two switches over the two developer flags, plus a grant status line:
 * with WRITE_SECURE_SETTINGS granted the status turns green, the copyable
 * adb command hides itself, and every toggle writes directly - no root prompt.
 */
public class MainActivity extends Activity {

    private final Handler main = new Handler(Looper.getMainLooper());
    private Switch swAdb;
    private Switch swDev;
    private TextView status;
    private TextView copyCaption;
    private TextView cmdChip;
    private boolean suppress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(24);
        root.setPadding(pad, pad, pad, pad);

        swAdb = makeSwitch(getString(R.string.switch_adb));
        swDev = makeSwitch(getString(R.string.switch_dev));

        status = new TextView(this);
        status.setTextSize(13f);
        status.setPadding(0, dp(12), 0, 0);

        copyCaption = new TextView(this);
        copyCaption.setText(getString(R.string.tap_to_copy));
        copyCaption.setTextColor(0xFF8A939E);
        copyCaption.setTextSize(12f);
        copyCaption.setPadding(0, dp(20), 0, dp(4));

        cmdChip = new TextView(this);
        cmdChip.setText(getString(R.string.cmd_grant));
        cmdChip.setTypeface(Typeface.MONOSPACE);
        cmdChip.setTextSize(12.5f);
        cmdChip.setTextColor(0xFFC9D4E0);
        cmdChip.setBackgroundResource(R.drawable.bg_cmd_chip);
        cmdChip.setPadding(dp(12), dp(10), dp(12), dp(10));
        cmdChip.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("pm grant", getString(R.string.cmd_grant)));
            Toast.makeText(this, getString(R.string.copied), Toast.LENGTH_SHORT).show();
        });

        root.addView(swAdb);
        root.addView(swDev);
        root.addView(status);
        root.addView(copyCaption);
        root.addView(cmdChip);
        setContentView(root);

        swAdb.setOnCheckedChangeListener((b, c) -> toggle(Toggles.ADB, c));
        swDev.setOnCheckedChangeListener((b, c) -> toggle(Toggles.DEV, c));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    /** Reads are world-readable, and so is the grant: one checkSelfPermission. */
    private void refresh() {
        suppress = true;
        swAdb.setChecked(Toggles.read(this, Toggles.ADB));
        swDev.setChecked(Toggles.read(this, Toggles.DEV));
        suppress = false;

        boolean granted = checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            status.setText(getString(R.string.status_granted));
            status.setTextColor(0xFF5BAF6E);
            copyCaption.setVisibility(View.GONE);
            cmdChip.setVisibility(View.GONE);
        } else {
            status.setText(getString(R.string.status_root));
            status.setTextColor(0xFF8A939E);
            copyCaption.setVisibility(View.VISIBLE);
            cmdChip.setVisibility(View.VISIBLE);
        }
    }

    /** Writes can take a second (the root prompt), so they run off the UI thread. */
    private void toggle(int what, boolean want) {
        if (suppress) return;
        new Thread(() -> {
            boolean ok = Toggles.put(this, what, want);
            main.post(() -> {
                if (!ok) {
                    Toast.makeText(this, getString(R.string.write_failed), Toast.LENGTH_SHORT).show();
                }
                refresh();
            });
        }).start();
    }

    private Switch makeSwitch(String label) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(17f);
        s.setTextColor(Color.WHITE);
        s.setPadding(0, dp(16), 0, dp(16));
        return s;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
