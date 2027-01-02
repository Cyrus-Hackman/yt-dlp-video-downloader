package com.cyrus.ytdownloader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Ink = Color(0xFF080B14)
private val Panel = Color(0xCC151B2D)
private val PanelSoft = Color(0x991B243A)
private val Blue = Color(0xFF78A9FF)
private val Violet = Color(0xFFA78BFA)
private val Mint = Color(0xFF67E8C1)
private val Muted = Color(0xFFA5B1C8)

private val PremiumColors = androidx.compose.material3.darkColorScheme(
    primary = Blue,
    secondary = Violet,
    tertiary = Mint,
    background = Ink,
    surface = Panel,
    onBackground = Color(0xFFF5F7FF),
    onSurface = Color(0xFFF5F7FF),
)

@Composable
fun DownloaderApp() {
    val scope = rememberCoroutineScope()
    val engine = remember { createDownloaderEngine() }
    var url by remember { mutableStateOf("") }
    var format by remember { mutableStateOf("mp4") }
    var quality by remember { mutableStateOf("best") }
    var info by remember { mutableStateOf<DownloadInfo?>(null) }
    var status by remember { mutableStateOf("Ready when you are") }
    var progress by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = PremiumColors) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Ink, Color(0xFF111A34), Color(0xFF160F2B)))
            )
        ) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Header()

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(26.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Create a download", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text("Paste a link and keep a high-quality copy on your device.", color = Muted, fontSize = 13.sp)
                        OutlinedTextField(
                            value = url,
                            onValueChange = { url = it; info = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Media URL") },
                            placeholder = { Text("https://youtube.com/watch?v=...") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Blue,
                                unfocusedBorderColor = Color(0xFF39445E),
                                focusedLabelColor = Blue,
                                cursorColor = Blue,
                            ),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FormatMenu(format, Modifier.weight(1f)) { format = it; quality = if (it == "mp4") "best" else "320" }
                            QualityMenu(quality, qualityOptions(format, info), Modifier.weight(1f)) { quality = it }
                        }
                        Button(
                            enabled = !busy && url.isNotBlank(),
                            onClick = {
                                scope.launch {
                                    busy = true; status = "Checking the link..."
                                    runCatching {
                                        info = engine.fetchInfo(url)
                                        quality = if (format == "mp4") info?.videoQualities?.firstOrNull()?.toString() ?: "best" else "320"
                                        status = "Ready to download"
                                    }.onFailure { status = it.message ?: "Could not read this link" }
                                    busy = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Ink),
                        ) { Text(if (busy) "Working..." else "Fetch media info  →", fontWeight = FontWeight.Bold) }
                    }
                }

                info?.let { media ->
                    Card(colors = CardDefaults.cardColors(containerColor = PanelSoft), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("MEDIA FOUND", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                            Text(media.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text("${format.uppercase()}  ·  ${if (quality == "best") "Best available" else quality}", color = Muted, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            Button(
                                enabled = !busy,
                                onClick = {
                                    scope.launch {
                                        busy = true; progress = 0; status = "Downloading..."
                                        runCatching { engine.download(url, format, quality) { value, message -> progress = value; status = message } }
                                            .onFailure { status = it.message ?: "Download failed" }
                                        busy = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(15.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Violet, contentColor = Ink),
                            ) { Text(if (busy) "Downloading..." else "Download to device  ↓", fontWeight = FontWeight.Bold) }
                        }
                    }
                }

                if (progress > 0 || busy) {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("DOWNLOAD STATUS", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Text("$progress%", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(progress = { (progress.coerceIn(0, 100) / 100f) }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)), color = Mint, trackColor = Color(0xFF2D3852))
                            Text(status, color = Muted, fontSize = 13.sp)
                        }
                    }
                } else {
                    Text(status, Modifier.padding(horizontal = 4.dp), color = Muted, fontSize = 13.sp)
                }

                Text("Downloads stay on your device. No account required.", Modifier.padding(horizontal = 4.dp), color = Color(0xFF74809A), fontSize = 12.sp)
            }
        }
    }
}

@Composable private fun Header() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = Color(0x3378A9FF), shape = RoundedCornerShape(16.dp), modifier = Modifier.size(52.dp)) {
            Box(contentAlignment = Alignment.Center) { Text("▶", color = Blue, fontSize = 22.sp) }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("YT DOWNLOADER", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Text("Private • Fast • Yours", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun qualityOptions(format: String, info: DownloadInfo?): List<String> = if (format == "mp4") {
    listOf("best") + (info?.videoQualities?.map(Int::toString) ?: emptyList())
} else {
    info?.audioQualities?.map(Int::toString) ?: listOf("320", "256", "192", "128")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun FormatMenu(value: String, modifier: Modifier, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, { expanded = !expanded }, modifier) {
        OutlinedTextField(value, {}, Modifier.menuAnchor().fillMaxWidth(), readOnly = true, label = { Text("Format") }, shape = RoundedCornerShape(15.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Blue, unfocusedBorderColor = Color(0xFF39445E), focusedLabelColor = Blue))
        ExposedDropdownMenu(expanded, { expanded = false }) { listOf("mp4", "mp3").forEach { item -> DropdownMenuItem(text = { Text(item.uppercase()) }, onClick = { onChange(item); expanded = false }) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun QualityMenu(value: String, options: List<String>, modifier: Modifier, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, { expanded = !expanded }, modifier) {
        OutlinedTextField(value, {}, Modifier.menuAnchor().fillMaxWidth(), readOnly = true, label = { Text("Quality") }, shape = RoundedCornerShape(15.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF39445E), focusedLabelColor = Violet))
        ExposedDropdownMenu(expanded, { expanded = false }) { options.distinct().forEach { item -> DropdownMenuItem(text = { Text(if (item == "best") "Best available" else item) }, onClick = { onChange(item); expanded = false }) } }
    }
}
