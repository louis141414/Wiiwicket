# Wiiwicket

**Wiiwicket v0.1** is an offline-first Android Mii editor by **louis**. It provides
a native-style app for creating, editing, rendering, and importing Miis while
keeping the core runtime assets in the app package. Optional online imports are
available separately.

Wiiwicket is not affiliated with Nintendo.

## What is it based on?

Wiiwicket builds on the Mii Creator experience and Mii data formats. Its local
renderer uses FFL.js and Three.js, and its QR import flow uses a packaged QR
decoder. Upstream and third-party notices are listed in
[THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md).

## Features

- Local FFL/WASM and Three.js Mii rendering; no remote renderer is required.
- A large Create Mii button, cog Settings button, themes, and shared loading UI.
- Offline Mii library storage and QR image import.
- Optional original NNID/PNID archive lookup and online QR-image URL import.
  These features require internet and are not used during normal offline use.
- Pending QR imports are restored after an app reload until the user saves,
  cancels, or chooses Don't Save.
- Compact QR export at 960×540. The encoded QR payload is unchanged.
- Optional camera scanning with Android camera permission. Image import remains
  available on devices without a camera.

## Project layout

- `androidApp/` — Android activity, manifest, resources, and packaged assets.
- `mii-creator-temp/` — TypeScript, Sass, local renderer, and app bundle source.
- `mii-creator-temp/public/` — generated app bundle and offline runtime assets.
- `androidApp/src/main/assets/mii-creator/` — assets packaged into the APK.
- `shared/` and the other modules — existing Kotlin Multiplatform project code.

The Android package ID and the internal `mii-creator` asset path are kept stable
for compatibility. Visible app names and version strings use Wiiwicket and
`v0.1`.

## Build from source

Use Git Bash on Windows. You need the Android SDK/Gradle environment and the
Node.js path already used by this project.

```bash
export PATH="$HOME/.gradle/node-v24.22.1-win-x64:$PATH"
cd "$HOME/AndroidStudioProjects/Wiiwicket/mii-creator-temp"

# Build the TypeScript and Sass app bundle.
npm exec --yes --package=bun -- bun build.ts --once

# Copy the complete bundle and local assets into the Android app.
mkdir -p ../androidApp/src/main/assets/mii-creator
cp -a public/. ../androidApp/src/main/assets/mii-creator/

cd ..
./gradlew :androidApp:assembleDebug
```

The debug APK is written to:

```text
androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

Install it on the emulator with:

```bash
ADB="$HOME/AppData/Local/Android/Sdk/platform-tools/adb.exe"
"$ADB" -s emulator-5554 install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

For a forced Android rebuild when stale outputs are suspected:

```bash
./gradlew :androidApp:assembleDebug --rerun-tasks
```

## Offline runtime assets

The app package includes `FFLResHigh.dat`, the FFL WASM module, body and hat
models, fonts, images, language data, and the local QR decoder. Core editing,
rendering, library storage, and QR image import do not require an internet
connection. Optional NNID/PNID lookup uses the original third-party archive at
`mii-unsecure.ariankordi.net`; it does not use an official Nintendo login.
Online QR URL import downloads only the URL you enter. Android includes a native
download fallback for hosts that block browser CORS; other environments may
require the destination site to permit cross-origin access.

## Runtime requirements

- Android 7.0 (API 24) or newer, as declared by `minSdk`.
- An Android WebView with JavaScript, DOM storage, WebGL, and WASM support.
- Enough device storage for the packaged models and user-saved Miis.
- Internet access only for the optional NNID/PNID and online QR URL imports.
- Camera hardware and Android camera permission only when using camera scan.
  The emulator used for testing has no camera, so QR image import is the
  available test path there.

## Licence and attribution

Wiiwicket's original code is covered by the custom
[Personal Use and Attribution License](./LICENSE). Public builds must display
**Wiiwicket by louis** and retain the licence and third-party notices.
Commercial use requires separate permission from louis. See
[THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md) for upstream and dependency
notices.
