# Nani's Rasoi POS — Android APK project

Offline-first stall POS packaged as an Android app. The app keeps the existing HTML/CSS/JS POS in a WebView using the Android app-assets HTTPS origin, so IndexedDB data is stored on the phone. No server or account is required for local billing.

## WhatsApp and PDF sharing

On Android, the Bill ready **Ebill + Caption** and Orders **Send PDF + Caption** actions pass the PDF and message together in one share intent and try to open a direct chat for the entered number—including unsaved numbers. This uses WhatsApp's undocumented `jid` intent extra, so behavior may vary across WhatsApp versions. WhatsApp may ignore or separate text captions on PDF documents; Android intents cannot guarantee WhatsApp will combine them into one message. If direct routing is unavailable, the fallback chooser keeps the PDF and message in the same share request rather than opening a separate text chat.

The Bill ready dialog and Orders page use the same **Send PDF + Caption** action. Orders also supports editing and deleting saved orders. Excel exports open Android's save-location picker; standard browsers use their file-save picker when available, otherwise the browser download behavior.

## Build APK from your phone using GitHub Actions

1. Download and extract this project ZIP.
2. Create a GitHub repository (for example `nanis-rasoi-pos-android`).
3. In GitHub mobile or your phone's browser, upload the extracted project files/folders to the repository. Ensure `.github/workflows/build-apk.yml` is included. GitHub's web uploader may not upload hidden `.github` folders easily; if so, create the workflow file in GitHub using **Add file → Create new file** and enter `.github/workflows/build-apk.yml`.
4. Push/commit to `main` (or `master`). The workflow starts automatically.
5. Open the repository → **Actions** → **Build Nani's Rasoi Android APK** → latest successful run.
6. Under **Artifacts**, download `Nanis-Rasoi-POS-APK`. Extract the artifact ZIP to get `Nanis-Rasoi-POS-debug.apk`.
7. Open the APK on your Android phone and allow installation from that source if Android prompts you.

To manually build, go to Actions → Build Nani's Rasoi Android APK → **Run workflow**.

## Publish a direct release download

After the project is pushed, go to Actions → **Publish APK to GitHub Releases** → Run workflow, enter a tag such as `v1.0.0`. The workflow builds the APK and attaches it to a GitHub Release. The release APK is debug-signed for convenient testing/stall use, not a production Play Store signing key.

## Important data notes

- Orders and settings are stored in this app's local WebView IndexedDB. They do not sync to other devices.
- Use the in-app backup feature daily and copy the JSON backup to Drive or another safe location.
- Confirm UPI payment in your UPI app before changing an order's payment status.
- Excel exports and backups use Android's system save-location picker. A standard browser/PWA uses its file-save picker when available or its normal download behavior.
- The native PDF share bridge works on Android. A standard browser/PWA still uses its browser share/download fallback.

## Project

- `app/src/main/assets/www/` — POS web app and bundled assets
- `app/src/main/java/.../MainActivity.java` — Android WebView, PDF/WhatsApp bridge, and save-location picker
- `app/src/main/res/xml/file_paths.xml` — secure FileProvider cache path
- `.github/workflows/build-apk.yml` — builds downloadable APK artifact
- `.github/workflows/release-apk.yml` — builds and attaches APK to a GitHub Release
