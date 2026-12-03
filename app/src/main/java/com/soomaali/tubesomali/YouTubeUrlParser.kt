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

object YouTubeEmbed {
    fun html(videoId: String): String {
        require(Regex("^[A-Za-z0-9_-]{11}$").matches(videoId))
        return """
            <!doctype html>
            <html><head>
            <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
            <style>html,body{margin:0;padding:0;background:#000;width:100%;height:100%;overflow:hidden}
            iframe{border:0;width:100%;height:100%}</style>
            </head><body>
            <iframe
              src="https://www.youtube-nocookie.com/embed/$videoId?playsinline=1&rel=0"
              title="YouTube video player"
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
              referrerpolicy="strict-origin-when-cross-origin"
              allowfullscreen></iframe>
            </body></html>
        """.trimIndent()
    }
}
