package com.soomaali.tubesomali

import java.net.URI

object YouTubeUrlParser {
    private val videoIdPattern = Regex("^[A-Za-z0-9_-]{11}$")

    fun videoId(rawUrl: String): String? {
        val input = rawUrl.trim()
        if (input.isEmpty()) return null
        val normalized = if (input.startsWith("http://") || input.startsWith("https://")) {
            input
        } else {
            "https://$input"
        }
        val uri = runCatching { URI(normalized) }.getOrNull() ?: return null
        val host = uri.host?.lowercase()?.removePrefix("www.") ?: return null
        val path = uri.path.orEmpty().trim('/').split('/').filter { it.isNotBlank() }
        val candidate = when {
            host == "youtu.be" -> path.firstOrNull()
            host == "youtube.com" || host == "m.youtube.com" || host == "youtube-nocookie.com" -> {
                when {
                    path.firstOrNull() == "watch" ->
                        uri.rawQuery.orEmpty().split('&')
                            .firstOrNull { it.startsWith("v=") }
                            ?.substringAfter("v=")
                    path.firstOrNull() in listOf("shorts", "embed", "live") -> path.getOrNull(1)
                    else -> null
                }
            }
            else -> null
        }
        return candidate?.takeIf { videoIdPattern.matches(it) }
    }
}

/**
 * Official YouTube IFrame Player API embed. The app polls the player clock through
 * evaluateJavascript; no JavaScript interface is exposed to the remote iframe.
 */
object YouTubeEmbed {
    fun html(videoId: String): String {
        require(Regex("^[A-Za-z0-9_-]{11}$").matches(videoId))
        return """
            <!doctype html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
              <meta name="referrer" content="strict-origin-when-cross-origin">
              <style>
                html,body,#player{margin:0;padding:0;background:#000;width:100%;height:100%;overflow:hidden}
              </style>
            </head>
            <body>
              <div id="player"></div>
              <script>
                var tubeSomaliPlayer = null;
                window.tubeSomaliReady = false;
                window.tubeSomaliError = 0;
                window.tubeSomaliGetTime = function() {
                  try {
                    return tubeSomaliPlayer && window.tubeSomaliReady
                      ? tubeSomaliPlayer.getCurrentTime() : -1;
                  } catch (e) { return -1; }
                };
                window.tubeSomaliSetVolume = function(value) {
                  try {
                    if (tubeSomaliPlayer && window.tubeSomaliReady) {
                      tubeSomaliPlayer.setVolume(Math.max(0, Math.min(100, Number(value))));
                    }
                  } catch (e) {}
                };
                function onYouTubeIframeAPIReady() {
                  tubeSomaliPlayer = new YT.Player('player', {
                    width: '100%',
                    height: '100%',
                    videoId: '$videoId',
                    host: 'https://www.youtube-nocookie.com',
                    playerVars: {
                      playsinline: 1,
                      rel: 0,
                      enablejsapi: 1,
                      origin: 'https://www.youtube-nocookie.com'
                    },
                    events: {
                      onReady: function() { window.tubeSomaliReady = true; },
                      onError: function(event) { window.tubeSomaliError = event.data || -1; }
                    }
                  });
                }
                var tag = document.createElement('script');
                tag.src = 'https://www.youtube.com/iframe_api';
                document.head.appendChild(tag);
              </script>
            </body>
            </html>
        """.trimIndent()
    }
}
