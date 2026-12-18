# One UI 9 Style Launcher (Kotlin + Jetpack Compose)

A lightweight Android launcher project designed for **Tecno (HiOS)** and **Infinix (XOS)** phones, featuring:
- **Real Icon Pack support (`appfilter.xml`)** instead of just squircle-rescaling stock icons.
- **Wallpaper Color Palette engine** (Material Palette tinting).
- **One UI style Home Screen & App Drawer** with bottom search pill.
- **Optional Status Bar & Navigation Bar overlays** (OFF by default) with an **automatic fail-safe watchdog** that immediately disables them if any crash, lag, or hook occurs.
- **GitHub Actions cloud APK build** (`.github/workflows/build.yml`).

## How to Build the APK (No PC Needed)
1. Create a new GitHub repository and upload all files from this zip.
2. Go to the **Actions** tab in GitHub.
3. Click the **Build Debug APK** workflow run.
4. Once it finishes (green checkmark), download **`OneUI9-Launcher-Debug-APK`** from **Artifacts**, unzip it, and install `app-debug.apk` on your phone.
