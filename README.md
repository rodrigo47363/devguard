# DevGuard 🛡️

**DevGuard** is a lightweight, native Android utility (no root required) designed to quickly toggle **Developer Options** (`development_settings_enabled`), **USB Debugging** (`adb_enabled`), and **Wireless Debugging** (`adb_wifi_enabled`) using `WRITE_SECURE_SETTINGS`.

This allows security-sensitive apps—such as banking and fintech applications (Revolut, BBVA, Klar, BanCoppel)—and games (Fortnite) that aggressively block or crash when debugging flags are active, to run smoothly without triggering debugging warnings.

---

## Directory Structure

```text
devguard/
├── AndroidManifest.xml       # App manifest declaring permissions and activities
├── src/                      # Java source code
├── res/                      # Android resources (drawables, icons)
├── docs/                     # Documentation & analysis reports
├── build.sh                  # Manual CLI build & signing script
├── audit.sh                  # Device state and debugging flags audit script
├── recover.sh                # ADB recovery script for permission granting & troubleshooting
└── ui_icons.py               # UI icon helper utility
```

---

## Requirements

To build and sign DevGuard from source, your build environment requires:
- **JDK 17+** (`javac`, `d8`)
- **Android SDK Build-Tools** (`aapt2`, `zipalign`, `apksigner`)
- **Android Platform Tools** (`adb`)
- A user-supplied signing keystore (`keystore.jks`) — *Note: Keystore and build outputs are excluded from version control.*

---

## Building & Signing

1. Place your signing keystore (`keystore.jks`) in the project root directory.
2. Run the build script:
   ```bash
   ./build.sh
   ```
   This will compile the resources and source files, dex classes, package the APK, align it with `zipalign`, and sign it with `apksigner` to produce `DevGuard.apk`.

---

## Installation & Setup

1. Install the APK on your device:
   ```bash
   adb install DevGuard.apk
   ```
2. Grant the required `WRITE_SECURE_SETTINGS` permission via ADB (one-time setup):
   ```bash
   adb shell pm grant com.local.devguard android.permission.WRITE_SECURE_SETTINGS
   ```

---

## Utilities & Audit Scripts

- **`audit.sh`**: Inspects current device debugging flags and system settings to verify whether developer options or USB/wireless debugging are exposed.
  ```bash
  ./audit.sh
  ```
- **`recover.sh`**: Automates ADB connectivity checks and permission re-application in case settings get reset or ADB debugging is locked out.
  ```bash
  ./recover.sh
  ```

---

## Documentation

- Detailed case study and analysis report regarding BanCoppel and banking app protection triggers can be found in [`docs/reporte_devguard_bancoppel.md`](docs/reporte_devguard_bancoppel.md).
