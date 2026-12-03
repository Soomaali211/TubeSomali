package com.soomaali.tubesomali

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleParserTest {
    @Test
    fun parsesSrtCueAndTimestamp() {
        val input = "1\n00:00:01,250 --> 00:00:03,500\nHello\n"
        val result = SubtitleParser.parse(input)
        assertEquals(1, result.size)
        assertEquals(1250L, result.first().startMs)
        assertEquals(3500L, result.first().endMs)
        assertEquals("Hello", result.first().text)
    }

    @Test
    fun parsesWebVttCueAndIgnoresHeader() {
        val input = "WEBVTT\n\n00:00:02.000 --> 00:00:04.000\nSalaan\n"
        val result = SubtitleParser.parse(input)
        assertEquals(1, result.size)
        assertEquals("Salaan", result.first().text)
    }

    @Test
    fun rejectsInvalidOrEmptyCue() {
        val input = "1\n00:00:03,000 --> 00:00:01,000\nInvalid\n"
        assertTrue(SubtitleParser.parse(input).isEmpty())
    }
}
