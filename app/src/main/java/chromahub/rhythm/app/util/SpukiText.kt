package chromahub.rhythm.app.util

import chromahub.rhythm.app.shared.data.model.Song

/** Shorter names for display only; files and tags are never changed. */
private val extension = Regex("\\.(mp3|m4a|flac|wav|ogg|opus|aac)$", RegexOption.IGNORE_CASE)
private val noise = Regex(
    "\\s*[\\(\\[\\{][^\\)\\]\\}]*(official|oficial|video|v[ií]deo|audio|lyrics?|letra|visuali[sz]er|hd|4k|320|128|kbps|\\.com)[^\\)\\]\\}]*[\\)\\]\\}]",
    RegexOption.IGNORE_CASE
)
private val tail = Regex("\\s*(\\||//).*$")

private fun unknown(artist: String) = artist.isBlank() || artist.equals("<unknown>", true) || artist.equals("unknown", true)

private fun tidy(raw: String): String {
    var t = raw.replace(extension, "").replace('_', ' ')
    t = t.replace(noise, "").replace(tail, "").trim()
    return t.ifBlank { raw }
}

val Song.shortTitle: String
    get() {
        val t = tidy(title)
        val parts = t.split(" - ", " – ", limit = 2)
        if (parts.size < 2) return t
        val first = parts[0].trim()
        return if (unknown(artist) || first.contains(artist, true) || artist.contains(first, true)) parts[1].trim().ifBlank { t } else t
    }

val Song.shortArtist: String
    get() {
        if (!unknown(artist)) return artist
        val parts = tidy(title).split(" - ", " – ", limit = 2)
        return if (parts.size == 2) parts[0].trim() else "Artista desconocido"
    }
