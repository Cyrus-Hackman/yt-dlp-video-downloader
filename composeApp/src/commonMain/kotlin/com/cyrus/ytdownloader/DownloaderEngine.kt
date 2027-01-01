package com.cyrus.ytdownloader

data class DownloadInfo(val title: String, val duration: Double = 0.0, val videoQualities: List<Int> = emptyList(), val audioQualities: List<Int> = listOf(320, 256, 192, 128, 96, 64))

interface DownloaderEngine {
    suspend fun fetchInfo(url: String): DownloadInfo
    suspend fun download(url: String, type: String, quality: String, report: (Int, String) -> Unit): String
}

expect fun createDownloaderEngine(): DownloaderEngine
