# GitHub setup from Android phone (no laptop)

If uploading folders/hidden `.github` from a phone is awkward, use the archive-first route below.

1. Create a new GitHub repository from the GitHub app or mobile browser.
2. Upload this project archive to the repository root and name it exactly `nanis-rasoi-android.zip` (the ZIP itself, not the extracted directory).
3. In the repository, tap **Add file → Create new file**.
4. Name the file exactly `.github/workflows/build-apk.yml`.
5. Copy the workflow below into the file and commit it to `main`.
6. Open **Actions → Build APK from uploaded project ZIP → Run workflow**.
7. After it finishes, open the run and download the **Nanis-Rasoi-POS-APK** artifact. Extract the artifact ZIP and install the `.apk` file.

```yaml
name: Build APK from uploaded project ZIP
on:
  workflow_dispatch:
  push:
    branches: [main, master]
permissions:
  contents: read
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - uses: android-actions/setup-android@v3
      - name: Install Android SDK
        run: sdkmanager 'platforms;android-35' 'build-tools;35.0.0'
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.9'
      - name: Extract project archive
        run: unzip -q nanis-rasoi-android.zip -d extracted
      - name: Build APK
        run: gradle --no-daemon -p extracted/nanis-rasoi-android assembleDebug
      - uses: actions/upload-artifact@v4
        with:
          name: Nanis-Rasoi-POS-APK
          path: extracted/nanis-rasoi-android/app/build/outputs/apk/debug/app-debug.apk
          retention-days: 30
```

This archive-first method is ideal when using GitHub only from a phone. Once the source files are extracted and committed to the repository, use the included `.github/workflows/build-apk.yml` workflow directly.
