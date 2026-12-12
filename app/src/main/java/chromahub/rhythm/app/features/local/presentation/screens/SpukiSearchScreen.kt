package chromahub.rhythm.app.features.local.presentation.screens

import androidx.compose.runtime.saveable.rememberSaveable
import chromahub.rhythm.app.util.shortTitle
import chromahub.rhythm.app.util.shortArtist
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.data.model.Album
import chromahub.rhythm.app.shared.data.model.Artist
import chromahub.rhythm.app.shared.data.model.Playlist
import chromahub.rhythm.app.shared.data.model.Song
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons
import chromahub.rhythm.app.ui.LocalMiniPlayerPadding
import coil.compose.AsyncImage

private val Muted = Color(0xFFB3B3B3)
private val Placeholder = Color(0xFF2A2A2A)
private val CardColors = listOf(
    Color(0xFFDC148C), Color(0xFF006450), Color(0xFF2D46B9), Color(0xFF8400E7),
    Color(0xFF8D67AB), Color(0xFF777777), Color(0xFFBA5D07), Color(0xFF1E3264)
)

private data class SearchCard(val title: String, val cover: Any?, val onClick: () -> Unit)

@Composable
fun SpukiSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    songs: List<Song>,
    playlists: List<Playlist>,
    albums: List<Album>,
    artists: List<Artist>,
    onSongClick: (Song, List<Song>) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onOpenLibrary: (LibraryTab) -> Unit
) {
    var text0 by rememberSaveable { mutableStateOf(query) }
    fun update(value: String) {
        text0 = value
        onQueryChange(value)
    }
    var genre by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = genre != null || text0.isNotEmpty()) {
        genre = null
        update("")
    }

    val genres = remember(songs) {
        songs.filter { !it.genre.isNullOrBlank() && !it.genre.trim().endsWith(":") }
            .groupBy { it.genre!!.trim() }
            .entries.sortedByDescending { it.value.size }
            .take(12)
    }
    val liked = playlists.firstOrNull { it.id == "1" }
    val cards = buildList {
        liked?.let { add(SearchCard("Me gusta", it.songs.firstOrNull()?.artworkUri) { onPlaylistClick(it) }) }
        add(SearchCard("Playlists", playlists.firstNotNullOfOrNull { it.songs.firstOrNull()?.artworkUri }) { onOpenLibrary(LibraryTab.PLAYLISTS) })
        add(SearchCard("Álbumes", albums.firstNotNullOfOrNull { it.artworkUri }) { onOpenLibrary(LibraryTab.ALBUMS) })
        add(SearchCard("Artistas", artists.firstNotNullOfOrNull { it.artworkUri ?: it.songs.firstOrNull()?.artworkUri }) { onOpenLibrary(LibraryTab.ARTISTS) })
        add(SearchCard("Carpetas", null) { onOpenLibrary(LibraryTab.EXPLORER) })
        genres.forEach { entry ->
            add(SearchCard(entry.key, entry.value.firstNotNullOfOrNull { it.artworkUri }) { genre = entry.key })
        }
    }

    val text = text0.trim()
    val searching = text.isNotEmpty() || genre != null
    val songResults = remember(songs, text, genre) {
        when {
            text.isNotEmpty() -> songs.filter {
                it.title.contains(text, true) || it.artist.contains(text, true) || it.album.contains(text, true)
            }
            genre != null -> songs.filter { it.genre?.trim() == genre }
            else -> emptyList()
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Text(
            "Buscar",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        Row(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(RhythmIcons.Search, contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
            Box(Modifier.weight(1f).padding(start = 10.dp)) {
                if (text0.isEmpty()) Text("¿Qué quieres escuchar?", color = Color(0xFF555555))
                BasicTextField(
                    value = text0,
                    onValueChange = { genre = null; update(it) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black),
                    cursorBrush = SolidColor(Color.Black),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searching) {
                Icon(
                    RhythmIcons.Close,
                    contentDescription = "Borrar búsqueda",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp).clickable { genre = null; update("") }
                )
            }
        }

        val padding = PaddingValues(top = 12.dp, bottom = LocalMiniPlayerPadding.current.calculateBottomPadding() + 16.dp)
        if (!searching) {
            LazyColumn(contentPadding = padding) {
                items(cards.chunked(2).withIndex().toList()) { (row, pair) ->
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEachIndexed { column, card ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CardColors[(row * 2 + column) % CardColors.size])
                                    .clickable(onClick = card.onClick)
                            ) {
                                if (card.cover != null) {
                                    AsyncImage(
                                        model = card.cover,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .offset(x = 12.dp, y = 6.dp)
                                            .rotate(25f)
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                }
                                Text(
                                    card.title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 40.dp)
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            val artistResults = if (text.isEmpty()) emptyList() else artists.filter { it.name.contains(text, true) }.take(5)
            val albumResults = if (text.isEmpty()) emptyList() else albums.filter { it.title.contains(text, true) }.take(5)
            val playlistResults = if (text.isEmpty()) emptyList() else playlists.filter { it.name.contains(text, true) }.take(5)
            LazyColumn(contentPadding = padding) {
                if (songResults.isEmpty() && artistResults.isEmpty() && albumResults.isEmpty() && playlistResults.isEmpty()) {
                    item { Text("No hay resultados", color = Muted, modifier = Modifier.padding(24.dp)) }
                }
                items(artistResults) { ResultRow(it.artworkUri ?: it.songs.firstOrNull()?.artworkUri, it.name, "Artista") { onArtistClick(it) } }
                items(albumResults) { ResultRow(it.artworkUri, it.title, "Álbum • ${it.artist}") { onAlbumClick(it) } }
                items(playlistResults) { ResultRow(it.artworkUri ?: it.songs.firstOrNull()?.artworkUri, it.name, "Playlist") { onPlaylistClick(it) } }
                items(songResults) { ResultRow(it.artworkUri, it.shortTitle, "Canción • ${it.shortArtist}") { onSongClick(it, songResults) } }
            }
        }
    }
}

@Composable
private fun ResultRow(cover: Any?, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = cover,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(50.dp).clip(RoundedCornerShape(6.dp)).background(Placeholder)
        )
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
