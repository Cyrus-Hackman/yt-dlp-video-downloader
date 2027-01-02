# YT Downloader Privacy Policy

**Last updated:** January 2, 2027

YT Downloader is a local-first application. It does not require an account and
does not collect, sell, or share personal information.

## What the app does

When you paste a media URL, the app sends that URL to the selected media service
through yt-dlp so it can retrieve information and perform the download. The
downloaded file is written to your device or local computer.

## What the app does not collect

The app does not include advertising, analytics, tracking SDKs, or user profiles.
It does not request access to:

- Contacts
- Location
- Camera
- Microphone
- SMS or call logs
- Photos or files outside its download location

The Android app requests only the `INTERNET` permission required to retrieve media.

## Storage

Android downloads are stored in the app's private Downloads directory. The
Windows client saves files through the local Express server and the destination
selected by the user.

## Windows network behavior

The Windows client can communicate with the local Express server at
`127.0.0.1:3789`. That server launches yt-dlp and FFmpeg locally. yt-dlp may
connect to the media service named by the URL in order to complete the requested
download.

## Third-party software

This project uses yt-dlp, FFmpeg, Kotlin/Compose, and other open-source
dependencies. Those components retain their own licenses and notices. Network
requests made by yt-dlp are governed by the policies and terms of the destination
media service.

## Data deletion

There is no YT Downloader account or remote user profile to delete. Remove local
downloaded files from the device or computer whenever you choose.

## Contact

For privacy questions, open an issue in the project repository:

<https://github.com/Cyrus-Hackman/yt-dlp-video-downloader/issues>
