# Lumia Tiles

A Windows Phone / Lumia Metro home launcher for Android 7.0+ (API 24+) featuring 3D touch-tilt Live Tiles, parallax wallpapers, 21 Lumia accent colors, an A–Z All Apps drawer, Lock Screen preview, built-in Metro Hubs, and a SuperVOOC flash charging animation.

## Building an APK on GitHub

This repository includes a ready-to-run GitHub Actions workflow (`.github/workflows/build-apk.yml`) that builds an installable APK automatically.

### 1. Download a Debug APK (Zero Setup)
1. Push this project to GitHub.
2. Open the **Actions** tab in your GitHub repository.
3. Click the **Build Android APK** workflow run (or click **Run workflow** manually).
4. Download **LumiaTiles-debug-apk** from the **Artifacts** section and unzip `app-debug.apk` onto your Android 7.0+ device.

### 2. Optional: Build a Signed Release APK
To also generate `app-release.apk` automatically on GitHub, add these repository secrets under **Settings → Secrets and variables → Actions**:

- `KEYSTORE_BASE64`: Base64-encoded contents of your release keystore (`my-upload-key.jks`, key alias `upload`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password

### 3. Automatic GitHub Releases
Push a version tag (for example `v1.0.0`) to automatically create a GitHub Release with the built APK(s) attached.
