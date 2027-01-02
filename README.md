<div align="center">

# 🎬 YT Downloader

### Download. Convert. Keep your media close.

A sleek, local-first media downloader with a glassmorphic web experience,
a native Android APK, and a Windows desktop EXE.

<p>
  <a href="https://github.com/Cyrus-Hackman/yt-dlp-video-downloader/actions/workflows/build-kotlin.yml"><img src="https://img.shields.io/github/actions/workflow/status/Cyrus-Hackman/yt-dlp-video-downloader/build-kotlin.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=Build" alt="Build status"></a>
  <img src="https://img.shields.io/badge/Android-APK-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android APK">
  <img src="https://img.shields.io/badge/Windows-EXE-0078D6?style=for-the-badge&logo=windows&logoColor=white" alt="Windows EXE">
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin Multiplatform">
</p>

<p>
  <a href="#-download-the-latest-release">Download the latest release</a> ·
  <a href="#-features">Features</a> ·
  <a href="#-build-from-source">Build from source</a>
</p>

</div>

> ⚠️ Download only content you own or have permission to save. Follow the terms
> of service of each platform and all applicable copyright laws.

## ✨ Why YT Downloader?

Fast, private, and practical. Your media goes directly to your device or local
computer through yt-dlp—without uploading it to a third-party conversion site.

| 📱 Android | 🪟 Windows | 🌐 Web interface |
| :---: | :---: | :---: |
| On-device downloading | Native EXE distribution | Glassmorphic local UI |
| No PC required | Uses the local server | Live progress and logs |
| APK from GitHub Releases | One-click launcher included | Playlist queue support |

## 🎁 Features

### 🎞️ Media control

- **MP4 video downloads** with selectable resolutions.
- **MP3 audio extraction** with bitrate selection.
- **Precision trimming** with start and end timecodes.
- **Playlist queues** with per-item progress tracking.

### ⚡ A polished experience

- Live percentage, speed, ETA, and logs.
- Native Windows Save As and folder dialogs.
- One-click yt-dlp update support on Windows.
- Android downloads handled directly on the device.
- Automatic APK and EXE releases through GitHub Actions.

## 🚀 Download the latest release

Every version tag builds both platforms and publishes a GitHub Release containing
the finished files.

<div align="center">

### [⬇️ Open Releases](https://github.com/Cyrus-Hackman/yt-dlp-video-downloader/releases)

</div>

| File | Use it on | What it does |
| --- | --- | --- |
| `yt-downloader-apk` | Android | Installs the on-device downloader |
| `yt-downloader-windows-exe` | Windows | Installs the Compose desktop client |

The Android APK currently targets `arm64-v8a` and `x86_64` devices. It includes
an Android-compatible yt-dlp runtime and does not require the Windows server.

### Current release

The latest release tag is **`v1.0.2`**. If it is not visible yet, push the tag
after committing your changes:

```powershell
git tag v1.0.2
git push origin v1.0.2
```

## 🧭 How it works

```text
                         ┌─────────────────────┐
                         │   GitHub Release    │
                         │     APK + EXE       │
                         └──────────┬──────────┘
                                    │
                 ┌──────────────────┴──────────────────┐
                 │                                     │
        ┌────────▼────────┐                   ┌────────▼────────┐
        │  Android APK    │                   │  Windows EXE     │
        │  yt-dlp on phone│                   │  Local API client │
        └────────┬────────┘                   └────────┬────────┘
                 │                                     │
                 │                             ┌───────▼────────┐
                 │                             │ Express server  │
                 │                             │ yt-dlp + FFmpeg │
                 │                             └────────────────┘
                 ▼
           Device Downloads
```

## 🛠️ Build from source

### Android APK

Requirements: Android Studio or Java 17 with Gradle available.

```powershell
gradle :composeApp:assembleDebug
```

The installable APK appears at:

```text
composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### Windows EXE

On Windows, run:

```powershell
gradle :composeApp:packageExe
```

The EXE distribution appears under:

```text
composeApp/build/compose/binaries/main/exe/
```

## 📦 GitHub Actions releases

The workflow at `.github/workflows/build-kotlin.yml` builds the Android APK and
Windows EXE in parallel. A release is created only when both builds succeed.

Create a new release with a semantic version tag:

```powershell
git add .
git commit -m "Prepare release v1.0.2"
git push origin main
git tag v1.0.2
git push origin v1.0.2
```

The tag must use the format `vMAJOR.MINOR.PATCH`, for example `v1.0.2`.

## 🪟 Windows setup

The Windows client uses the existing Express server as its local download engine.
Place these files in the project root:

- `yt-dlp.exe`
- `ffmpeg.exe`

Then launch the web client:

```powershell
npm install
node server.js
```

Open <http://localhost:3789>, or double-click `Start-Downloader.bat`.

## 🗂️ Project map

```text
.
├── composeApp/                         # Kotlin Multiplatform clients
│   └── src/
│       ├── commonMain/                  # Shared Compose UI and contracts
│       ├── androidMain/                 # On-device Android engine
│       └── desktopMain/                 # Windows client engine
├── public/                             # Web UI
├── server.js                           # Express API and download engine
├── pick-folder.ps1                     # Windows Save As dialog
├── pick-folder-only.ps1                # Windows folder picker
├── Start-Downloader.bat                # One-click Windows launcher
├── .github/workflows/build-kotlin.yml  # APK, EXE, and Release automation
├── build.gradle.kts                    # Root Gradle configuration
└── settings.gradle.kts                 # Gradle project settings
```

## ⚙️ Platform notes

- Android downloads are stored in the app's private Downloads directory.
- The Android embedded yt-dlp version is updated through the dependency in
  `composeApp/build.gradle.kts`.
- Websites can change their authentication, geo-restriction, or anti-bot rules;
  download success is not guaranteed for every URL.
- The Windows server needs `yt-dlp.exe` and `ffmpeg.exe` available locally.
- Privacy details are available in [PRIVACY.md](PRIVACY.md).

## 🔐 Google Play and Play Protect

The GitHub artifact is currently a debug APK intended for testing. A debug APK is
signed with a development certificate and is not the same as a Play Store release;
Android may show an unverified-app warning when it is installed outside Google
Play. That warning is not evidence that this app collects data.

For public distribution, configure a release keystore, sign the release build,
upload it through Google Play Console, and complete Google's Data safety form.
Never commit a keystore or its passwords to this repository.

## 📄 License

This project is licensed under the ISC License. Bundled Android and media
components retain their own licenses and third-party notices.

<div align="center">

### Built with Kotlin, Express, yt-dlp, and a little bit of ✨

</div>
