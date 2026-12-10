package com.masud.uniqueisland.lyrics

import com.masud.uniqueisland.core.LyricLine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.net.URI
import java.io.IOException
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import java.io.File
import com.masud.uniqueisland.data.SettingsRepo
import com.masud.uniqueisland.security.openTrustedHttps
import com.masud.uniqueisland.security.readUtf8Bounded
import kotlin.math.abs

/** Найденный текст: [synced] — с настоящими метками времени; иначе обычный текст без караоке. */
data class FoundLyrics(val lines: List<LyricLine>, val synced: Boolean)

/**
 * Текст песен: источники по порядку из настроек (по умолчанию LRCLIB, BiniLyrics / lrc.red, KuGou,
 * NetEase), пока один не вернёт синхронный текст. Найденный текст сохраняется на телефоне
 * (2.2.0, перенесено из Aether Island) и показывается снова без интернета.
 *
 * The KuGou chain (song search → lyrics candidates → base64 LRC, credit trimming) and the BiniLyrics
 * idea follow Aether Island's util/Lyrics.kt — Aether Island (2026) by masudur0411, based on
 * Smart Island © Animesh Gupta (github.com/agupta07505), GPL-3.0. See NOTICE.md.
 */
object LyricsRepo {
    private const val UA = "UniqueIsland/2.2.0 (https://github.com/sxftsumo/unique-island)"

    private val cache = LyricsCache()
    private val backoff = LyricsProviderBackoff()

    private val noise = Regex(
        """\s*[(\[][^)\]]*(official|video|lyric|audio|clip|visuali[sz]er|hd|4k|mv|prod\.?)[^)\]]*[)\]]""",
        RegexOption.IGNORE_CASE,
    )
    private val feat = Regex("""\s*[(\[]?\s*(feat\.?|ft\.?|при уч\.?)\s.*$""", RegexOption.IGNORE_CASE)

    /** Очищенные название и исполнитель для поиска и ключ кэша. */
    private fun lookup(title: String, artist: String, album: String?, durationMs: Long): Triple<String, String, String> {
        var t = title
        var a = artist
        // У видео из браузера исполнитель часто сидит в названии: «Исполнитель - Песня»
        if (a.isBlank() && " - " in t) {
            a = t.substringBefore(" - ").trim()
            t = t.substringAfter(" - ").trim()
        }
        t = t.replace(noise, "").replace(feat, "").trim()
        // «Исполнитель 1, Исполнитель 2» и «A & B» — для поиска хватит первого
        val mainArtist = a.split(",", "&", " x ", " feat", " ft.").first().trim()
        return Triple(t, mainArtist, LyricTiming.identity(t, mainArtist, album, durationMs))
    }

    /** Sources to ask, in the order chosen in Settings → Lyrics. */
    internal fun activeSources(): List<LyricsSource> = runCatching {
        val s = SettingsRepo.current
        LyricsSource.active(s.lyricsSources, s.lyricsSourcesOff)
    }.getOrDefault(LyricsSource.ordered(emptyList()))

    private fun offlineEnabled(): Boolean = runCatching { SettingsRepo.current.lyricsOffline }.getOrDefault(true)

    /** Folder for offline lyrics; called once from the Application. */
    fun initDiskCache(folder: File) = LyricsDiskCache.init(folder)

    /** Deletes every lyric saved on the phone. */
    fun clearSaved(): Int {
        cache.clear()
        return LyricsDiskCache.clear()
    }

    fun savedCount(): Int = LyricsDiskCache.count()

    /**
     * То, что уже лежит в кэше для этого трека, без сети: при возврате к недавнему треку текст
     * появляется сразу. null — ещё не искали (или устарело); Entry с lyrics null — искали, текста нет.
     * Synced lyrics saved on the phone count too, so they show at once even offline.
     */
    internal fun cached(title: String, artist: String, album: String?, durationMs: Long): LyricsCache.Entry? {
        val key = lookup(title, artist, album, durationMs).third
        cache.get(key)?.let { return it }
        if (!offlineEnabled()) return null
        val saved = LyricsDiskCache.read(key)?.takeIf { it.synced } ?: return null
        cache.put(key, saved)
        return cache.get(key)
    }

    suspend fun find(
        title: String, artist: String, album: String?, durationMs: Long, refreshUnsynced: Boolean = false,
        sources: List<LyricsSource> = activeSources(),
    ): FoundLyrics? =
        withContext(Dispatchers.IO) {
            val lookupContext = currentCoroutineContext()
            lookupContext.ensureActive()
            val (t, mainArtist, key) = lookup(title, artist, album, durationMs)
            cache.get(key, refreshUnsynced)?.let { return@withContext it.lyrics }

            val offline = offlineEnabled()
            val saved = if (offline) LyricsDiskCache.read(key) else null
            if (saved?.synced == true) {
                cache.put(key, saved)
                return@withContext saved
            }

            var failed = false
            var plain: String? = null
            var found: FoundLyrics? = null
            for (source in sources) {
                lookupContext.ensureActive()
                found = attempt({ failed = true }) {
                    when (source) {
                        LyricsSource.LRCLIB -> lrclib(t, mainArtist, album, durationMs,
                            onPlain = { plain = plain ?: it }, onError = { failed = true },
                            checkActive = { lookupContext.ensureActive() })
                        LyricsSource.LRC_RED -> lrcRed(t, mainArtist, durationMs)
                        LyricsSource.KUGOU -> kugou(t, mainArtist, durationMs)
                        LyricsSource.NETEASE -> netease(t, mainArtist, durationMs)
                    }
                }
                if (found != null) break
            }
            found = found ?: plain?.let { FoundLyrics(LyricTiming.plain(it), synced = false) } ?: saved
            currentCoroutineContext().ensureActive()
            // Сетевую ошибку не кешируем — попробуем при следующем включении трека
            if (found?.synced == true || !failed) cache.put(key, found)
            if (offline && found != null && found !== saved) LyricsDiskCache.write(key, found)
            found
        }

    private inline fun attempt(onError: () -> Unit, stopOnBackoff: Boolean = false, block: () -> FoundLyrics?): FoundLyrics? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ProviderBackoffException) {
            if (stopOnBackoff) throw e
            onError()
            null
        } catch (e: Exception) {
            onError()
            null
        }

    // LRCLIB

    private fun lrclib(
        title: String, artist: String, album: String?, durationMs: Long,
        onPlain: (String) -> Unit, onError: () -> Unit, checkActive: () -> Unit,
    ): FoundLyrics? {
        if (title.isBlank()) return null
        if (artist.isNotBlank() && durationMs > 0) {
            val params = buildMap {
                put("track_name", title)
                put("artist_name", artist)
                if (!album.isNullOrBlank()) put("album_name", album)
                put("duration", (durationMs / 1000).toString())
            }
            attempt(onError, stopOnBackoff = true) {
                checkActive()
                val body = get("https://lrclib.net/api/get?" + encode(params)) ?: return@attempt null
                val o = JSONObject(body)
                val lines = synced(o)?.let(::parse)?.takeIf { it.any { line -> line.text.isNotBlank() } }
                if (lines != null) FoundLyrics(lines, true) else {
                    plainOf(o)?.let(onPlain)
                    null
                }
            }?.let { return it }
        }
        val byFields = buildMap {
            put("track_name", title)
            if (artist.isNotBlank()) put("artist_name", artist)
        }
        attempt(onError, stopOnBackoff = true) {
            checkActive()
            pickLrclib(get("https://lrclib.net/api/search?" + encode(byFields)), title, artist, album, durationMs, onPlain)
        }?.let { return it }
        // Свободный поиск находит то, что не совпало по полям (другое написание, транслит)
        val q = mapOf("q" to "$artist $title".trim())
        return attempt(onError, stopOnBackoff = true) {
            checkActive()
            pickLrclib(get("https://lrclib.net/api/search?" + encode(q)), title, artist, album, durationMs, onPlain)
        }
    }

    private fun pickLrclib(body: String?, title: String, artist: String, album: String?, durationMs: Long, onPlain: (String) -> Unit): FoundLyrics? {
        body ?: return null
        val arr = JSONArray(body)
        var best: String? = null
        var bestScore = Double.MAX_VALUE
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (!LyricTiming.matchesTitle(title, o.optString("trackName"))) continue
            if (artist.isNotBlank() && !LyricTiming.normalized(o.optString("artistName")).contains(LyricTiming.normalized(artist))) continue
            val diff = if (durationMs > 0) abs(o.optDouble("duration", 0.0) - durationMs / 1000.0) else 0.0
            if (diff > MAX_DIFF_S) continue
            val lrc = synced(o)
            if (lrc == null) {
                plainOf(o)?.let(onPlain)
                continue
            }
            val albumPenalty = if (!album.isNullOrBlank() && LyricTiming.normalized(album) != LyricTiming.normalized(o.optString("albumName"))) 4.0 else 0.0
            val score = diff + albumPenalty
            if (score < bestScore) {
                best = lrc
                bestScore = score
            }
        }
        return best?.let { parse(it) }?.takeIf { it.any { line -> line.text.isNotBlank() } }?.let { FoundLyrics(it, true) }
    }

    private fun synced(o: JSONObject): String? =
        if (o.isNull("syncedLyrics")) null else o.optString("syncedLyrics").takeIf { it.isNotBlank() }

    private fun plainOf(o: JSONObject): String? =
        if (o.isNull("plainLyrics")) null else o.optString("plainLyrics").takeIf { it.isNotBlank() }

    // NetEase

    private fun netease(title: String, artist: String, durationMs: Long): FoundLyrics? {
        if (title.isBlank()) return null
        val q = URLEncoder.encode("$artist $title".trim(), "UTF-8")
        val body = get("https://music.163.com/api/search/get?s=$q&type=1&limit=10", netease = true) ?: return null
        val songs = JSONObject(body).optJSONObject("result")?.optJSONArray("songs") ?: return null
        val wanted = norm(title)
        for (i in 0 until songs.length()) {
            val song = songs.optJSONObject(i) ?: continue
            val name = norm(song.optString("name"))
            if (name.isEmpty() || name != wanted) continue
            val artists = song.optJSONArray("artists")
            if (artist.isNotBlank() && (artists == null || (0 until artists.length()).none {
                    norm(artists.optJSONObject(it)?.optString("name").orEmpty()).contains(norm(artist))
                })) continue
            val dur = song.optLong("duration", 0)
            if (durationMs > 0 && dur > 0 && abs(dur - durationMs) > MAX_DIFF_S * 1000) continue
            val lyric = get("https://music.163.com/api/song/lyric?id=${song.optLong("id")}&lv=1&kv=1&tv=-1", netease = true)
                ?: continue
            val lrc = JSONObject(lyric).optJSONObject("lrc")?.optString("lyric").orEmpty()
            val lines = parse(lrc).filterNot { isCredit(it.text) }
            if (lines.size >= 4) return FoundLyrics(lines, true)
        }
        return null
    }

    /** NetEase в начале пишет авторов: «作词 : …», «Composer: …» */
    private val credit = Regex("""^(作词|作曲|编曲|制作人|lyrics|composer|producer|arranger|автор|музыка|слова)\s*[:：]""", RegexOption.IGNORE_CASE)
    private fun isCredit(text: String): Boolean = credit.containsMatchIn(text)

    private fun norm(s: String) = s.lowercase().replace(noise, "").filter { it.isLetterOrDigit() }

    // BiniLyrics, now lrc.red (Apple Music TTML, word-synced where available)

    private val creditSuffix = Regex("""\s*[(\[]\s*(from|feat\.?|ft\.?|featuring|with)\b[^)\]]*[)\]]""", RegexOption.IGNORE_CASE)

    /** Title without "(From …)" / "(feat. …)" packaging, normalised; keeps "(Remix)", "(Live)". */
    private fun bareTitle(s: String) = LyricTiming.normalized(s.replace(creditSuffix, ""))

    private fun lrcRed(title: String, artist: String, durationMs: Long): FoundLyrics? {
        if (title.isBlank()) return null
        val body = get("https://lrc.red/api/v1?q=" + URLEncoder.encode("$title $artist".trim(), "UTF-8"), quick = true) ?: return null
        val results = JSONObject(body).optJSONArray("results") ?: return null
        val wanted = bareTitle(title)
        val picks = ArrayList<Pair<Double, String>>()
        for (i in 0 until results.length()) {
            val o = results.optJSONObject(i) ?: continue
            val timing = o.optString("timing_type")
            if (timing != "word" && timing != "line") continue
            if (wanted.isEmpty() || bareTitle(o.optString("track_name")) != wanted) continue
            if (artist.isNotBlank() && !LyricTiming.normalized(o.optString("artist_name")).contains(LyricTiming.normalized(artist))) continue
            val dur = o.optDouble("duration", 0.0)
            val diff = if (durationMs > 0 && dur > 0) abs(dur - durationMs / 1000.0) else 0.0
            if (diff > MAX_DIFF_S) continue
            val url = o.optString("lyricsUrl")
            val uri = runCatching { URI(url) }.getOrNull() ?: continue
            if (uri.scheme != "https" || uri.host != "lrc.red") continue
            picks += (diff + if (timing == "word") 0.0 else 0.5) to url
        }
        for ((_, url) in picks.sortedBy { it.first }.take(2)) {
            val ttml = get(url, quick = true) ?: continue
            if (!TtmlLyrics.looksLikeTtml(ttml)) continue
            val lines = runCatching { TtmlLyrics.parse(ttml) }.getOrNull() ?: continue
            if (lines.count { it.text.isNotBlank() } >= 2) return FoundLyrics(lines, true)
        }
        return null
    }

    // KuGou (synced LRC; strong for Hindi / Bollywood and Asian music)

    private val parens = Regex("""\s*[(（\[][^)）\]]*[)）\]]""")
    private fun stripParens(s: String) = s.replace(parens, "").trim().ifBlank { s }

    private fun kugou(title: String, artist: String, durationMs: Long): FoundLyrics? {
        if (title.isBlank()) return null
        val plainTitle = stripParens(title)
        val wanted = LyricTiming.normalized(plainTitle)
        if (wanted.isEmpty()) return null
        val wantedArtist = LyricTiming.normalized(artist)
        val seconds = durationMs / 1000
        val keyword = if (artist.isNotBlank()) "$artist - $plainTitle" else plainTitle

        fun songMatches(name: String, singer: String, durS: Long): Boolean {
            if (LyricTiming.normalized(stripParens(name)) != wanted) return false
            if (wantedArtist.isNotEmpty() && !LyricTiming.normalized(singer).contains(wantedArtist)) return false
            return seconds <= 0 || durS <= 0 || abs(durS - seconds) <= KUGOU_DIFF_S
        }

        // 1) song search → hashes of matching recordings, closest length first
        val hits = ArrayList<Pair<String, Long>>()
        val search = get("https://mobiles.kugou.com/api/v3/search/song?format=json&page=1&pagesize=10&showtype=1&keyword=" +
            URLEncoder.encode(keyword, "UTF-8"), quick = true)
        val info = search?.let { runCatching { JSONObject(it).optJSONObject("data")?.optJSONArray("info") }.getOrNull() }
        if (info != null) for (i in 0 until info.length()) {
            val o = info.optJSONObject(i) ?: continue
            val hash = o.optString("hash").takeIf { it.matches(Regex("[0-9A-Fa-f]{32}")) } ?: continue
            val d = o.optLong("duration", 0)
            if (songMatches(o.optString("songname"), o.optString("singername"), d)) hits += hash to d
        }
        hits.sortBy { if (seconds > 0 && it.second > 0) abs(it.second - seconds) else Long.MAX_VALUE }

        // 2) lyrics candidates for the recording, then 3) download
        for ((hash, d) in hits.take(3)) {
            val ms = if (d > 0) d * 1000 else durationMs
            val candidate = kugouCandidates("keyword=&duration=$ms&hash=$hash") { _, _, _ -> true } ?: continue
            kugouDownload(candidate.first, candidate.second, title)?.let { return it }
        }
        // Keyword search on the lyrics server finds songs the song search missed
        val candidate = kugouCandidates("keyword=" + URLEncoder.encode(keyword, "UTF-8") +
            (if (durationMs > 0) "&duration=$durationMs" else "") + "&hash=") { song, singer, durMs ->
            songMatches(song, singer, if (durMs > 0) durMs / 1000 else 0)
        } ?: return null
        return kugouDownload(candidate.first, candidate.second, title)
    }

    private fun kugouCandidates(query: String, accept: (String, String, Long) -> Boolean): Pair<String, String>? {
        val body = get("https://krcs.kugou.com/search?ver=1&man=yes&client=mobi&$query", quick = true) ?: return null
        val candidates = JSONObject(body).optJSONArray("candidates") ?: return null
        for (i in 0 until candidates.length()) {
            val o = candidates.optJSONObject(i) ?: continue
            val id = o.optString("id").takeIf { it.isNotBlank() && it.all(Char::isDigit) } ?: continue
            val key = o.optString("accesskey").takeIf { it.isNotBlank() && it.all(Char::isLetterOrDigit) } ?: continue
            if (accept(o.optString("song"), o.optString("singer"), o.optLong("duration", 0))) return id to key
        }
        return null
    }

    private fun kugouDownload(id: String, accessKey: String, title: String): FoundLyrics? {
        val body = get("https://lyrics.kugou.com/download?ver=1&client=pc&id=$id&accesskey=$accessKey&fmt=lrc&charset=utf8", quick = true)
            ?: return null
        val content = JSONObject(body).optString("content").takeIf { it.isNotBlank() } ?: return null
        val lrc = String(java.util.Base64.getDecoder().decode(content.trim()), Charsets.UTF_8)
        val lines = cleanKugou(parse(lrc), title)
        return if (lines.count { it.text.isNotBlank() } >= 4) FoundLyrics(lines, true) else null
    }

    private val kugouCreditLabel = Regex("""^([^:：]{1,40})[:：]""")
    private val creditWords = Regex("""\b(by|lyrics|lyricist|composer|composed|music|producer|produced|arranger|arranged|written|mixed|mastered|singer|label)\b""", RegexOption.IGNORE_CASE)

    private fun isKugouCredit(text: String): Boolean {
        if (isCredit(text)) return true
        val label = kugouCreditLabel.find(text)?.groupValues?.get(1) ?: return false
        return '：' in text || creditWords.containsMatchIn(label) || label.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }
    }

    /** KuGou opens with "Title - Artist" and songwriter credits stamped as lyric lines, and often closes with credits. */
    private fun cleanKugou(lines: List<LyricLine>, title: String): List<LyricLine> {
        val wanted = LyricTiming.normalized(stripParens(title))
        var start = 0
        while (start < lines.size && start < 10) {
            val text = lines[start].text
            val header = start < 2 && " - " in text && LyricTiming.normalized(text).contains(wanted)
            if (text.isBlank() || header || isKugouCredit(text)) start++ else break
        }
        var end = lines.size
        while (end > start && lines.size - end < 10 && (lines[end - 1].text.isBlank() || isKugouCredit(lines[end - 1].text))) end--
        return lines.subList(start, end)
    }

    // Общее

    private fun encode(params: Map<String, String>) =
        params.entries.joinToString("&") { (k, v) -> "$k=" + URLEncoder.encode(v, "UTF-8") }

    private fun get(url: String, netease: Boolean = false, quick: Boolean = false): String? {
        val provider = URI(url).host
        if (backoff.remainingMillis(provider) > 0) throw ProviderBackoffException()
        val headers = if (netease) mapOf("Referer" to "https://music.163.com",
            "User-Agent" to "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
        else mapOf("User-Agent" to UA)
        // Newer sources answer in well under a second; short timeouts keep a dead one from delaying the next
        val c = if (quick) openTrustedHttps(url, 4000, 6000, headers) else openTrustedHttps(url, 6000, 8000, headers)
        return try {
            val status = c.responseCode
            val retryAfter = c.getHeaderField("Retry-After")
            if (status == 429 || (status != 200 && retryAfter != null)) {
                backoff.defer(provider, lyricsRetryAfterMillis(retryAfter))
                throw ProviderBackoffException()
            }
            if (status == 404) return null
            if (status != 200) error("HTTP $status")
            c.inputStream.use { it.readUtf8Bounded(2_000_000) }
        } finally {
            c.disconnect()
        }
    }

    fun parse(lrc: String): List<LyricLine> = LyricTiming.parse(lrc)

    /** Насколько может отличаться длительность, чтобы это была та же песня, секунд. */
    private const val MAX_DIFF_S = 3.0

    /** KuGou lists whole seconds and often a second or two off. */
    private const val KUGOU_DIFF_S = 4L

    private class ProviderBackoffException : IOException("Lyrics provider temporarily unavailable")
}

/** Synced recordings keep their existing LRU lifetime; incomplete results can be revalidated. */
internal class LyricsCache(private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 }) {
    internal data class Entry(val lyrics: FoundLyrics?, val storedAt: Long)
    private val entries = object : LinkedHashMap<String, Entry>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>?) = size > 40
    }

    @Synchronized fun get(key: String, refreshUnsynced: Boolean = false): Entry? {
        val entry = entries[key] ?: return null
        if (entry.lyrics?.synced != true && (refreshUnsynced || nowMillis() - entry.storedAt >= 120_000)) {
            entries.remove(key)
            return null
        }
        return entry
    }

    @Synchronized fun clear() = entries.clear()

    @Synchronized fun put(key: String, lyrics: FoundLyrics?) {
        entries[key] = Entry(lyrics, nowMillis())
    }
}

/** Provider deadlines are shared across tracks, preventing a track change from bypassing 429. */
internal class LyricsProviderBackoff(private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 }) {
    private val deadlines = HashMap<String, Long>()

    @Synchronized fun remainingMillis(provider: String): Long {
        val deadline = deadlines[provider] ?: return 0
        val now = nowMillis()
        if (now >= deadline) {
            deadlines.remove(provider)
            return 0
        }
        return (deadline - now).takeIf { it >= 0 } ?: Long.MAX_VALUE
    }

    @Synchronized fun defer(provider: String, delayMillis: Long) {
        val now = nowMillis()
        val delay = delayMillis.coerceAtLeast(1_000)
        val deadline = if (now > Long.MAX_VALUE - delay) Long.MAX_VALUE else now + delay
        deadlines[provider] = maxOf(deadlines[provider] ?: Long.MIN_VALUE, deadline)
    }
}

internal fun lyricsRetryAfterMillis(value: String?, nowWallMillis: Long = System.currentTimeMillis()): Long {
    val header = value?.trim().orEmpty()
    header.toLongOrNull()?.takeIf { it >= 0 }?.let { return TimeUnit.SECONDS.toMillis(it).coerceAtLeast(1_000) }
    return runCatching {
        val date = ZonedDateTime.parse(header, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
        (date - nowWallMillis).coerceAtLeast(1_000)
    }.getOrDefault(60_000)
}
