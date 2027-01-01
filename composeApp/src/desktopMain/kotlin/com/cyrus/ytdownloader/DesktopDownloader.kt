package com.cyrus.ytdownloader

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.URLBuilder
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.readUTF8Line
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable private data class InfoRequest(val url: String)
@Serializable private data class ServerInfo(val title: String? = null, val duration: Double = 0.0, val videoQualities: List<ServerQuality> = emptyList(), val audioQualities: List<Int> = emptyList())
@Serializable private data class ServerQuality(val height: Int)

private val desktopJson = Json { ignoreUnknownKeys = true }

private class DesktopDownloader : DownloaderEngine {
    private val client = HttpClient { install(ContentNegotiation) { json(desktopJson) } }
    private val server = "http://127.0.0.1:3789"

    override suspend fun fetchInfo(url: String): DownloadInfo {
        val response = client.post("$server/api/info") { contentType(ContentType.Application.Json); setBody(InfoRequest(url)) }
        val data: ServerInfo = response.body()
        return DownloadInfo(data.title ?: "Unknown", data.duration, data.videoQualities.map { it.height }, data.audioQualities)
    }

    override suspend fun download(url: String, type: String, quality: String, report: (Int, String) -> Unit): String {
        val endpoint = URLBuilder("$server/api/download").apply {
            parameters.append("url", url); parameters.append("type", type); parameters.append("quality", quality)
            parameters.append("saveDir", "${System.getProperty("user.home")}\\Downloads")
        }.build()
        val channel = client.get(endpoint).bodyAsChannel()
        while (!channel.isClosedForRead) {
            val line = channel.readUTF8Line() ?: break
            if (!line.startsWith("data: ")) continue
            val event = desktopJson.parseToJsonElement(line.removePrefix("data: ")).jsonObject
            event["progress"]?.jsonPrimitive?.content?.toDoubleOrNull()?.let { report(it.toInt(), "Downloading...") }
            if (event["done"]?.jsonPrimitive?.content == "true") report(100, "Completed")
            if (event["error"]?.jsonPrimitive?.content == "true") error(event["log"]?.jsonPrimitive?.content ?: "Download failed")
        }
        return "Downloads"
    }
}

actual fun createDownloaderEngine(): DownloaderEngine = DesktopDownloader()
