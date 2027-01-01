package com.cyrus.ytdownloader

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun DownloaderApp() {
    val scope = rememberCoroutineScope()
    val engine = remember { createDownloaderEngine() }
    var url by remember { mutableStateOf("") }
    var format by remember { mutableStateOf("mp4") }
    var quality by remember { mutableStateOf("best") }
    var info by remember { mutableStateOf<DownloadInfo?>(null) }
    var status by remember { mutableStateOf("Ready") }
    var progress by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }

    MaterialTheme {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("YT Downloader", style = MaterialTheme.typography.headlineMedium)
            Text("On-device yt-dlp downloader")
            OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth(), label = { Text("YouTube URL") }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy && url.isNotBlank(), onClick = {
                    scope.launch {
                        busy = true; status = "Reading video information..."
                        runCatching {
                            info = engine.fetchInfo(url)
                            quality = if (format == "mp4") info?.videoQualities?.firstOrNull()?.toString() ?: "best" else "320"
                            status = "Ready to download"
                        }.onFailure { status = it.message ?: "Could not fetch video information" }
                        busy = false
                    }
                }) { Text("Fetch info") }
                Button(enabled = !busy && info != null, onClick = {
                    scope.launch {
                        busy = true; progress = 0; status = "Downloading..."
                        runCatching { engine.download(url, format, quality) { p, message -> progress = p; status = message } }
                            .onFailure { status = it.message ?: "Download failed" }
                        busy = false
                    }
                }) { Text("Download") }
            }
            FormatMenu(format) { format = it; quality = if (it == "mp4") "best" else "320" }
            QualityMenu(
                value = quality,
                options = if (format == "mp4") listOf("best") + (info?.videoQualities?.map(Int::toString) ?: emptyList())
                else info?.audioQualities?.map(Int::toString) ?: listOf("320", "256", "192", "128"),
                onChange = { quality = it },
            )
            info?.let { Text("Title: ${it.title}") }
            Text("Files are saved to the app's Downloads folder.")
            if (progress > 0) Text("Progress: $progress%")
            Spacer(Modifier.height(8.dp))
            Text(status)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun FormatMenu(value: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
        OutlinedTextField(value, {}, Modifier.menuAnchor(), readOnly = true, label = { Text("Format") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
        ExposedDropdownMenu(expanded, { expanded = false }) {
            listOf("mp4", "mp3").forEach { item -> DropdownMenuItem(text = { Text(item.uppercase()) }, onClick = { onChange(item); expanded = false }) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun QualityMenu(value: String, options: List<String>, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
        OutlinedTextField(value, {}, Modifier.menuAnchor(), readOnly = true, label = { Text("Quality / bitrate") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
        ExposedDropdownMenu(expanded, { expanded = false }) {
            options.distinct().forEach { item -> DropdownMenuItem(text = { Text(if (item == "best") "Best available" else item) }, onClick = { onChange(item); expanded = false }) }
        }
    }
}
