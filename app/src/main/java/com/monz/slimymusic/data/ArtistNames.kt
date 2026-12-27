package com.monz.slimymusic.data

const val UNKNOWN_ARTIST = "Unknown artist"

private val ARTIST_SEPARATOR = Regex(
    """\u0000|\s*;\s*|\s+/\s+|\s+(?:feat\.?|ft\.?|featuring)\s+""",
    RegexOption.IGNORE_CASE,
)

/**
 * Splits a raw metadata artist string into individual artist names using common
 * MusicBrainz Picard conventions (null byte, semicolon, spaced slash for ID3v2.3,
 * and featuring join phrases) without splitting names like "AC/DC" or "Simon & Garfunkel".
 */
fun splitArtists(raw: String): List<String> =
    raw.split(ARTIST_SEPARATOR)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
        .ifEmpty { listOf(raw.trim().ifEmpty { UNKNOWN_ARTIST }) }
