/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 *
 * Aether Island (2026) — masudur0411 — https://github.com/masudur0411/AetherIsland (GPL-3.0)
 *
 * Ported into Unique Island 2.2.0 from Aether Island's util/Lyrics.kt (its TTML parser, itself
 * ported from MH Music's TtmlLyrics): DOM parse with external entities disabled, background /
 * translation / romanisation spans skipped, syllable spans glued back into words, TTML clock
 * values. Changed for Unique Island: the result is the app's line model ([LyricLine]); a blank
 * line is inserted where the singing pauses so the island shows "• • •" during instrumentals.
 */

package com.masud.uniqueisland.lyrics

import com.masud.uniqueisland.core.LyricLine
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

internal object TtmlLyrics {
    /** A pause between two sung lines longer than this gets its own empty line. */
    private const val GAP_MS = 4_000L

    private val SKIPPED_ROLES = setOf("x-translation", "x-roman", "x-bg")

    private sealed interface Piece {
        data class Text(val text: String) : Piece
        data class Timed(val text: String, val start: Long, val end: Long) : Piece
    }

    private data class Word(val start: Long, val end: Long, val text: String)
    private data class Line(val start: Long, val end: Long?, val text: String)

    fun looksLikeTtml(text: String): Boolean =
        text.contains(Regex("""<tt(?:\s|>)""", RegexOption.IGNORE_CASE)) || text.contains("http://www.w3.org/ns/ttml", ignoreCase = true)

    /** Lines of the TTML document in time order; empty when it has no timed lines. */
    fun parse(ttml: String): List<LyricLine> {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
            runCatching { isExpandEntityReferences = false }
        }
        val document = factory.newDocumentBuilder().parse(InputSource(StringReader(ttml)))
        val paragraphs = document.getElementsByTagName("p")
        val lines = ArrayList<Line>()
        for (i in 0 until paragraphs.length) {
            val paragraph = paragraphs.item(i) as? Element ?: continue
            val pieces = ArrayList<Piece>()
            collect(paragraph, pieces)
            val words = mergeWords(pieces)
            val pBegin = time(paragraph.getAttribute("begin"))
            val pEnd = time(paragraph.getAttribute("end"))
            if (words.isEmpty()) {
                val text = paragraph.textContent?.trim().orEmpty()
                val begin = pBegin ?: continue
                if (text.isEmpty()) continue
                lines += Line(begin, pEnd?.takeIf { it > begin }, text.replace(Regex("""\s+"""), " "))
            } else {
                val begin = minOf(pBegin ?: words.first().start, words.first().start)
                val end = maxOf(pEnd ?: words.last().end, words.last().end)
                lines += Line(begin, end, words.joinToString(" ") { it.text })
            }
        }
        lines.sortBy { it.start }
        val out = ArrayList<LyricLine>()
        lines.forEachIndexed { index, line ->
            out += LyricLine(line.start, line.text)
            val end = line.end ?: return@forEachIndexed
            val next = lines.getOrNull(index + 1)?.start
            if (next == null || next - end > GAP_MS) out += LyricLine(end, "")
        }
        return out
    }

    private fun collect(node: Node, out: MutableList<Piece>) {
        val children = node.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i) ?: continue
            if (child is Element) {
                if (child.attr("ttm:role") in SKIPPED_ROLES) continue
                val begin = time(child.getAttribute("begin"))
                val end = time(child.getAttribute("end"))
                if (begin != null && end != null && !hasTimedChild(child)) {
                    out += Piece.Timed(child.textContent.orEmpty(), begin, end)
                } else {
                    collect(child, out)
                }
            } else if (child.nodeType == Node.TEXT_NODE) {
                val text = child.textContent.orEmpty()
                if (text.isNotEmpty()) out += Piece.Text(text)
            }
        }
    }

    private fun hasTimedChild(element: Element): Boolean {
        val children = element.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i) as? Element ?: continue
            if (child.getAttribute("begin").isNotEmpty() || hasTimedChild(child)) return true
        }
        return false
    }

    /** Android's DOM can file prefixed attributes under their local name: ask for both. */
    private fun Element.attr(name: String): String {
        getAttribute(name).takeIf { it.isNotEmpty() }?.let { return it }
        val local = name.substringAfter(':')
        val attrs = attributes ?: return ""
        for (i in 0 until attrs.length) {
            val attribute = attrs.item(i) ?: continue
            if (attribute.nodeName == name || attribute.nodeName == local || attribute.localName == local) {
                return attribute.nodeValue.orEmpty()
            }
        }
        return ""
    }

    /** Glues syllable spans back into words: whitespace, not the span edge, ends a word. */
    private fun mergeWords(pieces: List<Piece>): List<Word> {
        val words = ArrayList<Word>()
        val current = StringBuilder()
        var start = 0L
        var end = 0L
        var timed = false

        fun flush() {
            val text = current.toString().trim()
            current.setLength(0)
            if (text.isNotEmpty() && timed) words += Word(start, end, text)
            timed = false
        }

        pieces.forEach { piece ->
            when (piece) {
                is Piece.Text -> when {
                    piece.text.isBlank() -> flush()
                    timed -> current.append(piece.text)
                    else -> Unit
                }
                is Piece.Timed -> {
                    if (piece.text.isBlank()) return@forEach
                    if (piece.text.first().isWhitespace()) flush()
                    if (current.isEmpty()) start = piece.start
                    current.append(piece.text.trim())
                    end = piece.end
                    timed = true
                    if (piece.text.last().isWhitespace()) flush()
                }
            }
        }
        flush()
        return words
    }

    /** TTML clock values: "27.395", "1:05.20", "1:02:03.4", "12s", "500ms" → ms. */
    fun time(value: String?): Long? {
        val raw = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (raw.endsWith("ms")) return raw.dropLast(2).toDoubleOrNull()?.toLong()
        val parts = raw.removeSuffix("s").split(':')
        val seconds = when (parts.size) {
            1 -> parts[0].toDoubleOrNull()
            2 -> {
                val m = parts[0].toDoubleOrNull()
                val s = parts[1].toDoubleOrNull()
                if (m != null && s != null) m * 60 + s else null
            }
            3 -> {
                val h = parts[0].toDoubleOrNull()
                val m = parts[1].toDoubleOrNull()
                val s = parts[2].toDoubleOrNull()
                if (h != null && m != null && s != null) h * 3600 + m * 60 + s else null
            }
            else -> null
        } ?: return null
        if (seconds < 0) return null
        return (seconds * 1000).toLong()
    }
}
