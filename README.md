# BELGO Android App

WebView Android wrapper for https://belgo.id/ with BELGO launcher branding, Android 12+ splash screen, and system-bar inset handling.

## Build
GitHub Actions workflow: `.github/workflows/build-apk.yml`.
The debug APK is uploaded as artifact `BELGO-APK`.

## Branding assets
- `mipmap-*`: legacy launcher icons.
- `mipmap-anydpi-v26`: adaptive launcher icons.
- `drawable-nodpi/belgo_splash_icon.png`: splash-screen emblem.

## Notes
- App opens `https://belgo.id/`; existing web login and role routing remain website-controlled.
- This project does not change the BELGO website, database, or server-side login pages.
- The current build produces a debug APK for testing, not a signed Play Store release.
