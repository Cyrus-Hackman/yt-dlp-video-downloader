# YT Downloader

![Android](https://img.shields.io/badge/Android-APK-3DDC84?logo=android&logoColor=white)
![Windows](https://img.shields.io/badge/Windows-EXE-0078D6?logo=windows&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)
![Node.js](https://img.shields.io/badge/Node.js-18%2B-339933?logo=node.js&logoColor=white)

A local media downloader with a glassmorphic web interface, an on-device Android
client, and a Windows desktop client.

> Download only media you own or have permission to save. Respect each platform's
> terms of service and applicable copyright laws.

## Downloads

Every push to `main` runs the **Build Kotlin clients** workflow on GitHub Actions.
After it completes, open the workflow run and download one of these artifacts:

| Artifact | Platform | Notes |
| --- | --- | --- |
| `yt-downloader-apk` | Android | Installable debug APK, built and signed by GitHub Actions |
| `yt-downloader-windows-exe` | Windows | Compose Desktop EXE distribution |

The Android APK runs yt-dlp on the phone and does not require the Node server.
The Windows client connects to the local Node server at `127.0.0.1:3789`.

## Features

- MP4 video downloads with selectable quality.
- MP3 audio extraction and bitrate selection.
- Playlist queue support in the web and Windows client.
- Video trimming with start and end timecodes.
- Live download progress and logs.
- Native Android downloader with an embedded yt-dlp runtime.
- Windows desktop packaging through Compose Multiplatform.
- GitHub Actions builds for APK and EXE artifacts.

## Project structure

```text
.
├── composeApp/                         # Kotlin Multiplatform clients
│   └── src/
│       ├── commonMain/                  # Shared Compose UI and engine contract
│       ├── androidMain/                 # On-device Android yt-dlp engine
│       └── desktopMain/                 # Windows client and server adapter
├── public/                             # Existing web interface
├── server.js                           # Express download API
├── pick-folder.ps1                     # Windows Save As dialog
├── pick-folder-only.ps1                # Windows folder picker
├── Start-Downloader.bat                # Windows web-client launcher
├── .github/workflows/build-kotlin.yml  # APK and EXE workflow
├── build.gradle.kts                    # Root Kotlin build configuration
└── settings.gradle.kts                 # Gradle project settings
```

## Android APK

The Android client downloads directly on the device. It does not need `server.js`,
`yt-dlp.exe`, `ffmpeg.exe`, or a Windows computer.

Downloads are stored in the app's private Downloads directory. The embedded
Android yt-dlp library currently supports `arm64-v8a` and `x86_64` devices.

### Build locally

Open the project in Android Studio, or run:

```powershell
gradle :composeApp:assembleDebug
```

The APK is generated at:

```text
composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### Build with GitHub Actions

1. Push the project to GitHub.
2. Open the **Actions** tab.
3. Select **Build Kotlin clients**.
4. Run the workflow or wait for a push to `main`.
5. Download the `yt-downloader-apk` artifact.

## Windows EXE

The Windows client uses the existing Express server as its download engine. Make
sure `yt-dlp.exe` and `ffmpeg.exe` are in the repository root when running the
server locally.

### Start the web client

Double-click `Start-Downloader.bat`, or run:

```powershell
npm install
node server.js
```

Then open <http://localhost:3789>.

### Build the EXE locally

On Windows with Java 17 and Gradle installed:

```powershell
gradle :composeApp:packageExe
```

The EXE distribution is generated under:

```text
composeApp/build/compose/binaries/main/exe/
```

## GitHub Actions

The workflow has two jobs:

- `android` builds the installable debug APK with `assembleDebug`.
- `windows-exe` packages the Windows EXE with `packageExe`.

Both jobs use Java 17 and Gradle 8.10.2. Build output is uploaded as a workflow
artifact rather than committed to the repository.

## Android limitations

The Android client uses a bundled yt-dlp runtime, so the APK is considerably
larger than a normal Compose application. Websites can change their protections,
geo-restrictions, authentication requirements, or download policies at any time.
The bundled yt-dlp version is updated by changing the
`yt-dlp-android-compat` dependency in `composeApp/build.gradle.kts`.

## License

This project is licensed under the ISC License. The Android yt-dlp dependency and
its bundled third-party components retain their own licenses and notices.
