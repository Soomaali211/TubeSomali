package com.soomaali.tubesomali

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

object SubtitleParser {
    private val timestamp = Regex(
        """(?:(\d{1,2}):)?(\d{2}):(\d{2})[,.](\d{3})"""
    )

    fun parse(input: String): List<SubtitleCue> {
        val normalized = input.removePrefix("\uFEFF")
            .replace("\r\n", "\n")
            .replace('\r', '\n')
        val blocks = normalized.split(Regex("""\n\s*\n"""))
        val cues = blocks.mapNotNull { block ->
            val lines = block.lines().map { it.trimEnd() }
            val timeIndex = lines.indexOfFirst { it.contains("-->") }
            if (timeIndex < 0) return@mapNotNull null
            val times = lines[timeIndex].split("-->")
            if (times.size != 2) return@mapNotNull null
            val start = parseTime(times[0].trim()) ?: return@mapNotNull null
            val endToken = times[1].trim().split(Regex("\\s+")).firstOrNull()
                ?: return@mapNotNull null
            val end = parseTime(endToken) ?: return@mapNotNull null
            val text = lines.drop(timeIndex + 1)
                .joinToString("\n").trim()
            if (text.isBlank() || end <= start) null
            else SubtitleCue(start, end, text)
        }
        return cues.sortedBy { it.startMs }
    }

    private fun parseTime(value: String): Long? {
        val match = timestamp.find(value) ?: return null
        val hours = match.groupValues[1].takeIf { it.isNotEmpty() }?.toLong() ?: 0L
        val minutes = match.groupValues[2].toLongOrNull() ?: return null
        val seconds = match.groupValues[3].toLongOrNull() ?: return null
        val millis = match.groupValues[4].toLongOrNull() ?: return null
        return (((hours * 60 + minutes) * 60 + seconds) * 1000) + millis
    }
}
