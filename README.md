# Dev Toggles

Two root switches for the two flags behind Developer Options, with matching
quick-settings tiles — one tap in the notification panel, like the mobile-data
toggle.

| Switch / tile | Flips | Effect |
| --- | --- | --- |
| **USB debugging (adb)** | `Settings.Global adb_enabled` | actually starts/stops `adbd` |
| **Developer options** | `Settings.Secure development_settings_enabled` (+ Global on some builds) | hides the dev menu and the flag apps read — ADB stays alive |

Reads are world-readable settings, so switches and tiles always mirror the real
state. Writes take whichever path works:

1. **Direct** — if the app holds `WRITE_SECURE_SETTINGS` (grant once via adb,
   no root prompt ever again), or
2. **Root** — `su -c settings put …` (grant the su prompt when asked).

The app shows which mode it is in, and displays a tap-to-copy chip with the
grant command while the permission is missing. Once granted, the chip hides
itself and every toggle writes instantly with no prompts.

## Install and use

```sh
adb install -r devtoggle.apk            # or: adb shell "su -c 'pm install -r /data/local/tmp/devtoggle.apk'"
adb shell pm grant lk.live.devtoggle android.permission.WRITE_SECURE_SETTINGS
```

Then add the **ADB** and **Dev options** tiles: pull the shade fully down →
edit (pencil) → drag them in.

## Build

JDK 21 and the Android SDK (any recent AGP-compatible setup; the Gradle
wrapper fetches the rest):

```sh
./gradlew :app:assembleRelease
```

Output: `app/build/outputs/apk/release/devtoggle.apk` (~17 KB — no AndroidX,
no Kotlin, framework widgets only).

**Signing:** `app/key.jks` is gitignored. Before your first release build,
generate your own:

```sh
keytool -genkeypair -v -keystore app/key.jks -alias devtoggle \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass devtoggle -keypass devtoggle \
  -dname "CN=DevToggle, OU=DevToggle, O=DevToggle, L=Internet, ST=Internet, C=LK"
```

(Or change the `signingConfigs` block in `app/build.gradle.kts` to your own
key. Keep whatever key you pick — updating over an installed copy needs the
same signature.)

## Project layout

```
app/src/main/java/lk/live/devtoggle/
  MainActivity.java      two switches + grant status + tap-to-copy chip
  Toggles.java            reads (direct), writes (direct-or-su)
  AdbTileService.java     "ADB" quick-settings tile
  DevTileService.java    "Dev options" quick-settings tile
app/src/main/res/        manifest, strings, dark theme, QS icons,
                          adaptive {} launcher icon (bg/fg/monochrome)
design/                  the icon candidates the launcher glyph was picked from
```

`minSdk 26` (adaptive icons are the newest thing used), `targetSdk 28`,
`applicationId lk.live.devtoggle`.
