package com.masud.uniqueisland.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NewLyricsSourcesTest {
    @Test fun `ttml word spans become lines and syllables are glued`() {
        val ttml = """<tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata"><body><div>""" +
            """<p begin="27.395" end="28.960"><span begin="27.395" end="27.549">I</span> <span begin="27.549" end="28.960">been</span></p>""" +
            """<p begin="30.189" end="32.529"><span begin="30.189" end="31.0">long</span> <span begin="31.0" end="31.9">e</span><span begin="31.9" end="32.529">nough</span>""" +
            """<span ttm:role="x-bg"><span begin="32.0" end="32.5">(ooh)</span></span></p>""" +
            """<p begin="1:00.000" end="1:02.000">Line timed only</p></div></body></tt>"""
        val lines = TtmlLyrics.parse(ttml)
        val sung = lines.filter { it.text.isNotBlank() }
        assertEquals(listOf("I been", "long enough", "Line timed only"), sung.map { it.text })
        assertEquals(listOf(27_395L, 30_189L, 60_000L), sung.map { it.timeMs })
        // Pause after 32.5 s until 60 s gets an empty line; so does the end of the last line
        assertTrue(lines.any { it.timeMs == 32_529L && it.text.isEmpty() })
        assertEquals("", lines.last().text)
    }

    @Test fun `ttml clock values`() {
        assertEquals(65_200L, TtmlLyrics.time("1:05.20"))
        assertEquals(3_723_400L, TtmlLyrics.time("1:02:03.4"))
        assertEquals(12_000L, TtmlLyrics.time("12s"))
        assertEquals(500L, TtmlLyrics.time("500ms"))
    }

    @Test fun `saved source order keeps user order and appends new sources`() {
        assertEquals(LyricsSource.DEFAULT_ORDER, LyricsSource.ordered(emptyList()).map { it.id })
        assertEquals(listOf("kugou", "lrclib", "lrcred", "netease"),
            LyricsSource.ordered(listOf("kugou", "unknown", "kugou", "lrclib")).map { it.id })
        assertEquals(listOf(LyricsSource.KUGOU, LyricsSource.NETEASE),
            LyricsSource.active(listOf("kugou"), listOf("lrclib", "lrcred")))
    }
}
