# Glass Launcher — Build Note

- `java` / `ANDROID_HOME` are not installed on this local Windows machine, so Gradle compilation was not run locally.
- Push this folder to GitHub with `.github/workflows/release.yml` to build, lint, unit-test, sign, and publish `app-release.apk` + `app-release.apk.sha256` automatically (matching `forceracing-bot-android`).
