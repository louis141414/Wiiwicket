<div align="center">

<img src="assets/wiiwicket-logo.svg" alt="Wiiwicket logo" width="220">

# Wiiwicket

### Your Miis. Your creativity. Offline.

**An offline-first Android Mii editor by louis.**

[![Version](https://img.shields.io/badge/version-0.1-blueviolet?style=for-the-badge)](https://github.com/louis141414/WiiWicket)
[![Platform](https://img.shields.io/badge/platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Offline first](https://img.shields.io/badge/offline-first-success?style=for-the-badge)](#offline-first)
[![License](https://img.shields.io/badge/license-Personal%20Use-orange?style=for-the-badge)](./LICENSE)

[Features](#features) | [Screenshots](#screenshots) | [Installation](#installation) | [Build from source](#build-from-source)

</div>

---

## About

**Wiiwicket v0.1** is an offline-first Android Mii editor developed by **louis**. It provides a native-style app for creating, editing, rendering, importing, and managing Miis while keeping the core runtime assets inside the application package.

Core editing and importing features work without an internet connection. Optional online imports are available separately.

Wiiwicket is an independent project and is not affiliated with, endorsed by, or sponsored by Nintendo.

## Screenshots

<div align="center">

| | |
|:---:|:---:|
| <img src="assets/Screenshot1.jpg" alt="Wiiwicket screenshot 1" width="100%"> | <img src="assets/Screenshot2.jpg" alt="Wiiwicket screenshot 2" width="100%"> |
| <img src="assets/Screenshot3.jpg" alt="Wiiwicket screenshot 3" width="100%"> | <img src="assets/Screenshot4.jpg" alt="Wiiwicket screenshot 4" width="100%"> |

<img src="assets/Screenshot5.jpg" alt="Wiiwicket screenshot 5" width="65%">

</div>

## Features

### Mii creation and editing

- Create and customize Miis.
- Local FFL/WASM and Three.js Mii rendering. No remote renderer is required.
- A large Create Mii button, a cog Settings button, themes, and shared loading UI.

### Offline Mii library

- Store and manage Miis locally.
- Import Miis from QR images without an internet connection.
- Pending QR imports are restored after an app reload until the user saves, cancels, or chooses Don't Save.

### QR import and export

- Import Miis using QR images.
- Compact QR export at 960×540. The encoded QR payload is unchanged.
- Optional camera scanning with Android camera permission.
- Image import remains available on devices without a camera.

### Optional online features

- Original NNID/PNID archive lookup.
- Online QR-image URL import.
- Native Android download fallback for hosts that block browser CORS.

These features require internet access and are not used during normal offline use. NNID/PNID lookup uses the third-party archive at `mii-unsecure.ariankordi.net`; it does not use an official Nintendo login. Online QR URL import downloads only the URL entered by the user.

## Offline first

Wiiwicket packages its core runtime assets directly inside the Android application. Normal editing, rendering, library storage, and QR image import do not require an internet connection.

| Feature | Internet required |
|---|:---:|
| Mii creation and editing | No |
| Local Mii rendering | No |
| Local Mii library | No |
| QR image import | No |
| QR export | No |
| NNID/PNID archive lookup | Yes |
| Online QR URL import | Yes |

## Technology

Wiiwicket builds on the Mii Creator experience and Mii data formats. Its local renderer uses FFL.js and Three.js, and its QR import flow uses a packaged QR decoder.

| Technology | Purpose |
|---|---|
| Kotlin Multiplatform | Existing application project structure |
| Android | Mobile application platform |
| TypeScript | Application logic |
| Sass | Application styling |
| FFL.js and WebAssembly | Local Mii rendering runtime |
| Three.js | 3D rendering |
| Packaged QR decoder | QR image importing |

Upstream and third-party notices are listed in [THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md).

## Installation

Wiiwicket is currently at version **0.1**. To install a debug build, first build the APK using the instructions below, then install it on a compatible Android device.

The generated debug APK is located at:

```text
androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

## Build from source

Use Git Bash on Windows. You need the Android SDK and Gradle environment, along with the Node.js path already used by this project.

### 1. Configure Node.js

```bash
export PATH="$HOME/.gradle/node-v24.22.1-win-x64:$PATH"
```

### 2. Navigate to the application source

```bash
cd "$HOME/AndroidStudioProjects/Wiiwicket/mii-creator-temp"
```

### 3. Build the TypeScript and Sass app bundle

```bash
npm exec --yes --package=bun -- bun build.ts --once
```

### 4. Copy the complete bundle and local assets into the Android app

```bash
mkdir -p ../androidApp/src/main/assets/mii-creator
cp -a public/. ../androidApp/src/main/assets/mii-creator/
```

### 5. Build the Android APK

```bash
cd ..
./gradlew :androidApp:assembleDebug
```

The debug APK is written to:

```text
androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

### 6. Install on an emulator

```bash
ADB="$HOME/AppData/Local/Android/Sdk/platform-tools/adb.exe"
"$ADB" -s emulator-5554 install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

### Force an Android rebuild

If stale build outputs are suspected, run:

```bash
./gradlew :androidApp:assembleDebug --rerun-tasks
```

## Project structure

```text
Wiiwicket/
├── androidApp/
│   └── src/main/assets/mii-creator/
├── mii-creator-temp/
│   ├── public/
│   ├── TypeScript and Sass source
│   └── build.ts
├── shared/
├── assets/
│   ├── wiiwicket-logo.svg
│   ├── Screenshot1.jpg
│   ├── Screenshot2.jpg
│   ├── Screenshot3.jpg
│   ├── Screenshot4.jpg
│   └── Screenshot5.jpg
├── LICENSE
├── THIRD_PARTY_NOTICES.md
└── README.md
```

The Android package ID and the internal `mii-creator` asset path are kept stable for compatibility. Visible app names and version strings use Wiiwicket and `v0.1`.

## Offline runtime assets

The app package includes `FFLResHigh.dat`, the FFL WASM module, body and hat models, fonts, images, language data, and the local QR decoder.

Core editing, rendering, library storage, and QR image import do not require an internet connection. Optional NNID/PNID lookup uses the third-party archive at `mii-unsecure.ariankordi.net`; it does not use an official Nintendo login.

Online QR URL import downloads only the URL entered by the user. Android includes a native download fallback for hosts that block browser CORS. Other environments may require the destination site to permit cross-origin access.

## Runtime requirements

- Android 7.0 (API 24) or newer, as declared by `minSdk`.
- An Android WebView with JavaScript, DOM storage, WebGL, and WebAssembly support.
- Enough device storage for the packaged models and user-saved Miis.
- Internet access only for optional NNID/PNID lookup and online QR URL imports.
- Camera hardware and Android camera permission only when using camera scan.

The emulator used for testing has no camera, so QR image import is the available test path.

## License and attribution

Wiiwicket's original code is covered by the custom [Personal Use and Attribution License](./LICENSE).

- Public builds must display **Wiiwicket by louis**.
- The license and third-party notices must be retained.
- Commercial use requires separate permission from louis.

See [LICENSE](./LICENSE) and [THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md) for the full terms and upstream dependency notices.

---

<div align="center">

<img src="assets/wiiwicket-logo.svg" alt="Wiiwicket logo" width="90">

### Wiiwicket by louis

[GitHub Repository](https://github.com/louis141414/WiiWicket)

*Wiiwicket is not affiliated with Nintendo.*

</div>
