/*
 * Aether Island v1.2 — offline lyrics: every lyric that loaded once is saved as a small
 * JSON file, so the same song shows its lyrics again with no internet.
 *
 * Aether Island (2026) — masudur0411 — https://github.com/masudur0411/AetherIsland
 * Based on Smart Island © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 *
 * Ported into Unique Island 2.2.0 (package renamed; stores Unique Island's line model and the
 * synced flag; keyed on the same track identity as the in-memory cache; can be switched off
 * and cleared from Settings → Lyrics).
 */

package com.masud.uniqueisland.lyrics

import com.masud.uniqueisland.core.LyricLine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

internal object LyricsDiskCache {
    private const val MAX_FILES = 300

    @Volatile
    private var dir: File? = null

    /** Called once with a folder inside the app's private storage. */
    fun init(folder: File) {
        if (dir == null) {
            runCatching { folder.mkdirs() }
            dir = folder
        }
    }

    private fun fileFor(key: String): File? {
        val d = dir ?: return null
        val hash = MessageDigest.getInstance("SHA-1").digest(key.toByteArray()).joinToString("") { "%02x".format(it) }
        return File(d, "$hash.json")
    }

    fun read(key: String): FoundLyrics? = runCatching {
        val f = fileFor(key)?.takeIf { it.isFile && it.length() in 1..1_000_000 } ?: return null
        decode(f.readText())
    }.getOrNull()

    fun write(key: String, lyrics: FoundLyrics) {
        runCatching {
            val f = fileFor(key) ?: return
            val tmp = File(f.parentFile, f.name + ".tmp")
            tmp.writeText(encode(lyrics))
            if (!tmp.renameTo(f)) {
                f.delete()
                tmp.renameTo(f)
            }
            trim()
        }
    }

    /** Removes every saved lyric. Returns how many files were deleted. */
    fun clear(): Int = dir?.listFiles()?.count { it.isFile && it.delete() } ?: 0

    fun count(): Int = dir?.listFiles { x -> x.extension == "json" }?.size ?: 0

    private fun trim() {
        val files = dir?.listFiles { x -> x.extension == "json" } ?: return
        if (files.size <= MAX_FILES) return
        files.sortedBy { it.lastModified() }.take(files.size - MAX_FILES).forEach { it.delete() }
    }

    fun encode(lyrics: FoundLyrics): String {
        val lines = JSONArray()
        lyrics.lines.forEach { lines.put(JSONObject().put("t", it.timeMs).put("x", it.text)) }
        return JSONObject().put("v", 1).put("synced", lyrics.synced).put("lines", lines).toString()
    }

    fun decode(raw: String): FoundLyrics? {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("lines") ?: return null
        val lines = ArrayList<LyricLine>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            lines += LyricLine(o.optLong("t").coerceAtLeast(0), o.optString("x"))
        }
        if (lines.none { it.text.isNotBlank() }) return null
        return FoundLyrics(lines, root.optBoolean("synced", false))
    }
}
