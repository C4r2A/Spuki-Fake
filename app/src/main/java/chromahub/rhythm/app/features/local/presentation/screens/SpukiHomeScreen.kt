package chromahub.rhythm.app.features.local.presentation.screens

import chromahub.rhythm.app.util.shortTitle
import chromahub.rhythm.app.util.shortArtist
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.data.model.Album
import chromahub.rhythm.app.shared.data.model.Playlist
import chromahub.rhythm.app.shared.data.model.Song
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons
import chromahub.rhythm.app.ui.LocalMiniPlayerPadding
import coil.compose.AsyncImage
import java.util.Calendar

private val Card = Color(0xFF2A2A2A)
private val Muted = Color(0xFFB3B3B3)

@Composable
fun SpukiHomeScreen(
    playlists: List<Playlist>,
    albums: List<Album>,
    recentlyPlayed: List<Song>,
    onPlaylistClick: (Playlist) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onSongClick: (Song) -> Unit,
    onSettings: () -> Unit
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Buenos días"
            in 12..18 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }
    val topPlaylists = remember(playlists) {
        playlists.sortedWith(compareByDescending<Playlist> { it.songs.isNotEmpty() }.thenByDescending { it.dateModified }).take(8)
    }
    val newAlbums = remember(albums) {
        albums.sortedByDescending { album -> album.songs.maxOfOrNull { it.dateAdded } ?: 0L }.take(12)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        contentPadding = PaddingValues(bottom = LocalMiniPlayerPadding.current.calculateBottomPadding() + 16.dp)
    ) {
        item {
            Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(greeting, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onSettings) {
                    Icon(RhythmIcons.Settings, contentDescription = "Ajustes", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }
        items(topPlaylists.chunked(2)) { pair ->
            Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { playlist ->
                    Row(
                        Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Card)
                            .clickable { onPlaylistClick(playlist) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlaylistThumb(playlist, 56.dp)
                        Text(
                            playlist.spukiName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (recentlyPlayed.isNotEmpty()) {
            item { SectionTitle("Escuchado hace poco") }
            item {
                val recent = recentlyPlayed.distinctBy { it.id }.take(12)
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recent) { song -> Tile(song.artworkUri, song.shortTitle, song.shortArtist) { onSongClick(song) } }
                }
            }
        }
        if (newAlbums.isNotEmpty()) {
            item { SectionTitle("Agregado recientemente") }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(newAlbums) { album -> Tile(album.artworkUri, album.title, album.artist) { onAlbumClick(album) } }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp)
    )
}

@Composable
private fun Tile(model: Any?, title: String, subtitle: String, onClick: () -> Unit) {
    Column(Modifier.width(140.dp).clickable(onClick = onClick)) {
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(140.dp).clip(RoundedCornerShape(6.dp)).background(Card)
        )
        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
        Text(subtitle, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
    }
}
