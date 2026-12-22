package com.zenoscripter.vyora.data

import android.util.Base64
import org.json.JSONObject

// Boidu, Unison and QQ Music providers. Same shape as NetEaseLyrics.kt:
// pure parsers here, network attempts in LyricsRepository.

internal const val BOIDU_API = "https://lyrics-api.boidu.dev/getLyrics"
internal const val UNISON_API = "https://unison.betterlyrics.org/lyrics"
internal const val QQ_SEARCH_API = "https://c.y.qq.com/splcloud/fcgi-bin/smartbox_new.fcg"
internal const val QQ_DETAIL_API = "https://c.y.qq.com/v8/fcg-bin/fcg_play_single_song.fcg"
internal const val QQ_LYRIC_API = "https://c.y.qq.com/lyric/fcgi-bin/fcg_query_lyric_new.fcg"
internal const val QQ_REFERER = "https://y.qq.com/"

private const val EXTRA_DURATION_TOLERANCE_SEC = 8L
private val EXTRA_TIMESTAMP = Regex("\\[\\d{1,3}:\\d{2}(?:[.:]\\d{1,3})?]")

internal fun extraDurationOk(songSec: Long, wantSec: Long): Boolean =
    wantSec <= 0L || songSec <= 0L || kotlin.math.abs(songSec - wantSec) <= EXTRA_DURATION_TOLERANCE_SEC

/** Boidu returns the lyric text in one of a few fields. */
internal fun parseBoiduLyricsText(body: String): String? {
    val json = JSONObject(body)
    return listOf("syncedLyrics", "lrc", "lyrics", "plainLyrics")
        .firstNotNullOfOrNull { key -> json.optString(key).takeIf { it.isNotBlank() } }
}

/** Unison wraps the lyrics in `data`. TTML is not supported yet, so it is skipped. */
internal fun parseUnisonLyricsText(body: String): String? {
    val json = JSONObject(body)
    val payload = json.optJSONObject("data") ?: json
    val text = payload.optString("lyrics").takeIf { it.isNotBlank() } ?: return null
    return text.takeUnless { it.trimStart().startsWith("<") }
}

internal fun parseQqSearchMids(body: String): List<String> {
    val items = JSONObject(body).optJSONObject("data")?.optJSONObject("song")?.optJSONArray("itemlist")
        ?: return emptyList()
    return (0 until items.length()).mapNotNull { i ->
        items.optJSONObject(i)?.optString("mid")?.takeIf { it.isNotBlank() }
    }
}

internal data class QqSongInfo(val mid: String, val durationSec: Long)

internal fun parseQqDetailSongs(body: String): List<QqSongInfo> {
    val data = JSONObject(body).optJSONArray("data") ?: return emptyList()
    return (0 until data.length()).mapNotNull { i ->
        val song = data.optJSONObject(i) ?: return@mapNotNull null
        val mid = song.optString("mid")
        if (mid.isBlank()) null else QqSongInfo(mid, song.optLong("interval"))
    }
}

/** QQ Music returns the lyric as base64 unless asked not to. Both are handled. */
internal fun parseQqLyricText(body: String): String? {
    val raw = JSONObject(body).optString("lyric").takeIf { it.isNotBlank() } ?: return null
    if (raw.contains('[')) return raw
    return runCatching { String(Base64.decode(raw, Base64.DEFAULT), Charsets.UTF_8) }.getOrNull()
}

/** Turns LRC or plain text into the same result type the other providers return. */
internal fun extraLyricsResult(raw: String, provider: String, confidence: Int): LyricsRepository.LyricsResult? {
    if (raw.isBlank()) return null
    val synced = EXTRA_TIMESTAMP.containsMatchIn(raw)
    val lines = if (synced) UnifiedLyricsParser.parse(raw) else UnifiedLyricsParser.parsePlain(raw)
    if (lines.none { it.text.isNotBlank() }) return null
    return LyricsRepository.LyricsResult(
        synced = synced,
        lines = lines,
        provider = provider,
        confidence = if (synced) confidence else confidence - 24,
        cached = false
    )
}
