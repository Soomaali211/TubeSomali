package com.soomaali.tubesomali

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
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
    var youtubeUrl by remember { mutableStateOf("") }
    var youtubeId by remember { mutableStateOf<String?>(null) }
    var youtubeError by remember { mutableStateOf<String?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var currentTimeMs by remember { mutableStateOf(0L) }

    DisposableEffect(Unit) {
        onDispose {
            webView?.stopLoading()
            webView?.destroy()
        }
    }

    // This clock is the synchronization reference for the future Somali TTS track.
    LaunchedEffect(youtubeId, webView) {
        val playerView = webView
        if (youtubeId != null && playerView != null) {
            while (youtubeId != null) {
                playerView.evaluateJavascript(
                    "window.tubeSomaliGetTime ? window.tubeSomaliGetTime() : -1"
                ) { result ->
                    val seconds = result?.trim()?.trim('"')?.toDoubleOrNull()
                    if (seconds != null && seconds >= 0.0) {
                        currentTimeMs = (seconds * 1000.0).toLong()
                    }
                }
                delay(200)
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("TubeSomali", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Ku dheji link-ga YouTube-ka si video-ga loogu turjumo Af-Soomaali.",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = youtubeUrl,
                    onValueChange = {
                        youtubeUrl = it
                        youtubeError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("YouTube link") },
                    placeholder = { Text("https://www.youtube.com/watch?v=...") }
                )

                Button(
                    onClick = {
                        val parsedId = YouTubeUrlParser.videoId(youtubeUrl)
                        if (parsedId == null) {
                            youtubeError = "Fadlan geli link YouTube oo sax ah."
                        } else {
                            youtubeId = parsedId
                            youtubeError = null
                            currentTimeMs = 0L
                            webView = null
                        }
                    },
                    enabled = youtubeUrl.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Fur YouTube video")
                }

                youtubeError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    val id = youtubeId
                    if (id == null) {
                        Text("YouTube video-ga halkan ayuu ka muuqanayaa", color = Color.White)
                    } else {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { viewContext ->
                                WebView(viewContext).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = true
                                    webViewClient = WebViewClient()
                                    val html = YouTubeEmbed.html(id)
                                    tag = html
                                    loadDataWithBaseURL(
                                        "https://www.youtube-nocookie.com",
                                        html,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                    webView = this
                                }
                            },
                            update = { view ->
                                webView = view
                                val html = YouTubeEmbed.html(id)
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
                    }
                }

                Text(
                    when {
                        youtubeId == null -> "Sug YouTube link."
                        else -> "Video-ga waa la furay. Nidaamka captions-ka, turjumaadda iyo Somali TTS weli lama xirin."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
