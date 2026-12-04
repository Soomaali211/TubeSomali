package com.soomaali.tubesomali

import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TubeSomaliApp() }
    }
}

@Composable
private fun TubeSomaliApp() {
    val context = LocalContext.current
    var rightsConfirmed by remember { mutableStateOf(false) }
    var showRights by remember { mutableStateOf(false) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var cues by remember { mutableStateOf(emptyList<SubtitleCue>()) }
    var subtitleError by remember { mutableStateOf<String?>(null) }
    var currentPosition by remember { mutableStateOf(0L) }
    var youtubeUrl by remember { mutableStateOf("") }
    var youtubeId by remember { mutableStateOf<String?>(null) }
    var youtubeError by remember { mutableStateOf<String?>(null) }
    var youtubeWebView by remember { mutableStateOf<WebView?>(null) }
    var subtitlesVisible by remember { mutableStateOf(true) }
    var originalVolume by remember { mutableStateOf(100f) }

    val player = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(player) {
        onDispose {
            player.release()
            youtubeWebView?.stopLoading()
            youtubeWebView?.destroy()
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            youtubeId = null
            youtubeWebView = null
            videoUri = uri
            cues = emptyList()
            subtitleError = null
            currentPosition = 0L
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.playWhenReady = false
        }
    }

    val subtitlePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    it.readText()
                } ?: error("Faylka lama akhrin karin.")
            }.onSuccess { content ->
                val parsed = SubtitleParser.parse(content)
                cues = parsed
                subtitlesVisible = true
                subtitleError = if (parsed.isEmpty()) {
                    "SRT/VTT sax ah lagama helin faylka."
                } else null
                currentPosition = 0L
            }.onFailure {
                subtitleError = it.message ?: "Faylka subtitles-ka lama akhrin karin."
            }
        }
    }

    // Local Media3 clock. Do not overwrite the YouTube clock while an embed is active.
    LaunchedEffect(player, youtubeId) {
        while (youtubeId == null) {
            currentPosition = player.currentPosition.coerceAtLeast(0L)
            delay(200)
        }
    }

    // Read the official IFrame Player API clock from the trusted local embed page.
    // No addJavascriptInterface bridge is exposed to the cross-origin YouTube iframe.
    LaunchedEffect(youtubeId, youtubeWebView) {
        val webView = youtubeWebView
        if (youtubeId != null && webView != null) {
            while (youtubeId != null) {
                webView.evaluateJavascript(
                    "window.tubeSomaliGetTime ? window.tubeSomaliGetTime() : -1"
                ) { result ->
                    val seconds = result?.trim()?.trim('"')?.toDoubleOrNull()
                    if (seconds != null && seconds >= 0.0) {
                        currentPosition = (seconds * 1000.0).toLong()
                    }
                }
                delay(250)
            }
        }
    }

    val activeCue = cues.firstOrNull {
        currentPosition >= it.startMs && currentPosition < it.endMs
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("TubeSomali", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Ku dheji link-ga YouTube ama dooro fiidyow maxalli ah.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = youtubeUrl,
                    onValueChange = { youtubeUrl = it; youtubeError = null },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("YouTube URL") },
                    placeholder = { Text("https://www.youtube.com/watch?v=...") }
                )
                Button(onClick = {
                    val parsed = YouTubeUrlParser.videoId(youtubeUrl)
                    if (parsed == null) {
                        youtubeError = "Link YouTube sax ah geli (watch, youtu.be, shorts ama embed)."
                    } else {
                        youtubeId = parsed
                        youtubeError = null
                        videoUri = null
                        cues = emptyList()
                        subtitleError = null
                        currentPosition = 0L
                        youtubeWebView = null
                        player.pause()
                    }
                }, enabled = youtubeUrl.isNotBlank()) { Text("Fur YouTube") }
                youtubeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Box(
                    modifier = Modifier.fillMaxWidth().height(230.dp)
                        .background(Color.Black),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (youtubeId != null) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { viewContext ->
                                WebView(viewContext).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = true
                                    webViewClient = WebViewClient()
                                    val html = YouTubeEmbed.html(youtubeId!!)
                                    tag = html
                                    loadDataWithBaseURL(
                                        "https://www.youtube-nocookie.com",
                                        html,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                    youtubeWebView = this
                                }
                            },
                            update = { view ->
                                youtubeWebView = view
                                val html = YouTubeEmbed.html(youtubeId!!)
                                if (view.tag != html) {
                                    view.tag = html
                                    view.loadDataWithBaseURL(
                                        "https://www.youtube-nocookie.com",
                                        html,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            }
                        )
                    } else {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { viewContext ->
                                PlayerView(viewContext).apply {
                                    this.player = player
                                    useController = true
                                }
                            },
                            update = { it.player = player }
                        )
                    }
                    if (subtitlesVisible && activeCue != null) {
                        Text(
                            text = activeCue.text,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.fillMaxWidth()
                                .background(Color(0xCC000000))
                                .padding(10.dp)
                        )
                    }
                }

                Text(
                    if (youtubeId != null) "YouTube video: $youtubeId"
                    else videoUri?.lastPathSegment ?: "Weli fiidyow lama dooran.",
                    style = MaterialTheme.typography.bodySmall
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (rightsConfirmed) {
                            videoPicker.launch(arrayOf("video/*"))
                        } else showRights = true
                    }) { Text("Dooro fiidyow") }
                    OutlinedButton(
                        enabled = youtubeId != null || videoUri != null,
                        onClick = { subtitlePicker.launch(arrayOf("text/*", "application/*")) }
                    ) { Text("Ku dar SRT/VTT") }
                }

                if (cues.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Captions: ${cues.size} sadar")
                        TextButton(onClick = { subtitlesVisible = !subtitlesVisible }) {
                            Text(if (subtitlesVisible) "Qari subtitles" else "Muuji subtitles")
                        }
                    }
                }
                subtitleError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                if (youtubeId != null) {
                    Text("Codka asalka ah: ${originalVolume.toInt()}%")
                    Slider(
                        value = originalVolume,
                        onValueChange = { value ->
                            originalVolume = value
                            youtubeWebView?.evaluateJavascript(
                                "window.tubeSomaliSetVolume(${value.toInt()})",
                                null
                            )
                        },
                        valueRange = 0f..100f
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    "Hadda: YouTube player + saacadda muuqaalka + SRT/VTT subtitles la waafajiyey.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Captions-ka YouTube si toos ah looma soo saaro. Turjumaadda Soomaaliga iyo Somali TTS weli lama darin.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (showRights) {
        AlertDialog(
            onDismissRequest = { showRights = false },
            title = { Text("Xaqa isticmaalka fiidyowga") },
            text = {
                Text("Waxaan xaqiijinayaa in fiidyowgani yahay mid aan leeyahay ama aan fasax u haysto inaan farsameeyo.")
            },
            confirmButton = {
                TextButton(onClick = {
                    rightsConfirmed = true
                    showRights = false
                    videoPicker.launch(arrayOf("video/*"))
                }) { Text("Waan xaq u leeyahay") }
            },
            dismissButton = {
                TextButton(onClick = { showRights = false }) { Text("Ka noqo") }
            }
        )
    }
}
