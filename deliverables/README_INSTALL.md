# Glass Launcher — Install & Update Guide

## Install
1. Download `GlassLauncher-vX.Y.Z.apk` from the latest GitHub Release.
2. (Optional) Verify checksum against `GlassLauncher-vX.Y.Z.apk.sha256`.
3. Transfer or open the APK on Android 12+ (API 31+) and allow "Install unknown apps" for your browser/file manager.
4. Open **Glass Launcher** and set it as your default **Home app** in Android Settings → Apps → Default apps → Home app.

## Updates (Automatic CI Release Pipeline)
- Push a version tag (e.g. `git tag v1.0.1 && git push origin v1.0.1`).
- GitHub Actions runs `lintRelease`, `testReleaseUnitTest`, `assembleRelease`, signs the APK (if signing secrets are configured), computes SHA-256, and publishes the release.
- Inside the launcher, open **Settings → Privacy, Backup & Updates → Check for Updates**.

## Optional Permissions
- **Contacts**: only requested when you tap Allow inside Search.
- **Usage Access**: enables most-used sorting, Calm Fade, and Screen Time widget.
- **Notification Access**: enables notification dots on app icons.
- **Biometrics**: protects hidden apps behind fingerprint/PIN.
- **Internet**: unused in background; only used when you manually tap **Check for Updates** or enable opt-in **Weather**.
