package com.masud.uniqueisland.lyrics

/**
 * Where lyrics are looked up. The order and the on/off switches are user settings
 * ([com.masud.uniqueisland.data.IslandSettings.lyricsSources] / [com.masud.uniqueisland.data.IslandSettings.lyricsSourcesOff]);
 * sources are asked one after another until one returns synced lyrics.
 */
enum class LyricsSource(val id: String, val title: String, val subtitle: String) {
    LRCLIB("lrclib", "LRCLIB", "lrclib.net — community synced lyrics"),
    LRC_RED("lrcred", "BiniLyrics (lrc.red)", "Apple Music timings, word-synced where available"),
    KUGOU("kugou", "KuGou", "Synced LRC, strong for Hindi / Bollywood and Asian music"),
    NETEASE("netease", "NetEase", "Lots of Russian and Asian music");

    companion object {
        /** Default lookup order for new installs and for sources a saved order does not know yet. */
        val DEFAULT_ORDER: List<String> = listOf(LRCLIB.id, LRC_RED.id, KUGOU.id, NETEASE.id)

        fun byId(id: String): LyricsSource? = values().firstOrNull { it.id == id }

        /** The saved order with unknown ids dropped, duplicates removed and new sources appended. */
        fun ordered(saved: List<String>): List<LyricsSource> {
            val known = saved.mapNotNull(::byId).distinct()
            return known + DEFAULT_ORDER.mapNotNull(::byId).filterNot { it in known }
        }

        /** Sources to ask, in order. */
        fun active(saved: List<String>, off: List<String>): List<LyricsSource> =
            ordered(saved).filterNot { it.id in off }
    }
}
