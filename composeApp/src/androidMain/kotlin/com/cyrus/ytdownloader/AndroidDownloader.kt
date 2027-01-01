package com.cyrus.ytdownloader

import android.content.Context
import android.os.Environment
import dev.ffmpegkit_maintained.ytdlp.compat.YoutubeDL
import dev.ffmpegkit_maintained.ytdlp.compat.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withContext
import java.io.File

internal object AndroidDownloaderContext {
    lateinit var context: Context
}

private class AndroidDownloader : DownloaderEngine {
    init {
        YoutubeDL.init(AndroidDownloaderContext.context)
    }

    override suspend fun fetchInfo(url: String): DownloadInfo = withContext(Dispatchers.IO) {
        // The current embedded API exposes downloads directly. The URL is validated
        // by yt-dlp when the download starts, so keep this lightweight preflight.
        DownloadInfo(url.substringAfterLast('/').ifBlank { "Ready to download" }, videoQualities = listOf())
    }

    override suspend fun download(url: String, type: String, quality: String, report: (Int, String) -> Unit): String = withContext(Dispatchers.IO) {
        val folder = File(AndroidDownloaderContext.context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "YT Downloader")
        folder.mkdirs()
        val request = YoutubeDLRequest(url)
        request.addOption("-o", File(folder, "%(title)s.%(ext)s").absolutePath)
        if (type == "mp3") {
            request.addOption("-x")
            request.addOption("--audio-format", "mp3")
            request.addOption("--audio-quality", "${quality}K")
        } else if (quality == "best") {
            request.addOption("-f", "bestvideo+bestaudio/best")
            request.addOption("--merge-output-format", "mp4")
        } else {
            request.addOption("-f", "bestvideo[height<=${quality}]+bestaudio/best[height<=${quality}]")
            request.addOption("--merge-output-format", "mp4")
        }
        val finished = CompletableDeferred<Unit>()
        YoutubeDL.executeAsync(request) { progress, eta, _ ->
            report(progress.toInt(), "Downloading... ETA ${eta}s")
            if (progress >= 100) finished.complete(Unit)
        }
        finished.await()
        report(100, "Completed")
        folder.absolutePath
    }
}

actual fun createDownloaderEngine(): DownloaderEngine = AndroidDownloader()
