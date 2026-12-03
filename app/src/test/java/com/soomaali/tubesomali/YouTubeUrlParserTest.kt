package com.soomaali.tubesomali

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YouTubeUrlParserTest {
    @Test fun parsesWatchUrl() {
        assertEquals("abcdefghijk", YouTubeUrlParser.videoId("https://www.youtube.com/watch?v=abcdefghijk"))
    }

    @Test fun parsesShortUrlAndShorts() {
        assertEquals("abcdefghijk", YouTubeUrlParser.videoId("https://youtu.be/abcdefghijk?t=20"))
        assertEquals("abcdefghijk", YouTubeUrlParser.videoId("https://youtube.com/shorts/abcdefghijk"))
    }

    @Test fun rejectsNonYoutubeAndMalformedIds() {
        assertNull(YouTubeUrlParser.videoId("https://example.com/watch?v=abcdefghijk"))
        assertNull(YouTubeUrlParser.videoId("https://youtube.com/watch?v=short"))
    }
}
