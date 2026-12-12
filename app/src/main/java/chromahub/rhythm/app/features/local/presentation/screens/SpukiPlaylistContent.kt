package chromahub.rhythm.app.features.local.presentation.screens

import chromahub.rhythm.app.util.shortTitle
import chromahub.rhythm.app.util.shortArtist
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.data.model.Song
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.MaterialSymbolIcon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons
import chromahub.rhythm.app.shared.presentation.components.player.rememberCoverColor
import chromahub.rhythm.app.ui.LocalMiniPlayerPadding
import chromahub.rhythm.app.ui.theme.SpukiGreen
import coil.compose.AsyncImage

private val Muted = Color(0xFFB3B3B3)
private val Placeholder = Color(0xFF2A2A2A)

/** One entry of the "more" menu. */
data class SpukiAction(val label: String, val onClick: () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpukiPlaylistContent(
    name: String,
    artworkUri: Any?,
    songs: List<Song>,
    currentSongId: String?,
    isPlaying: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMore: (Song) -> Unit,
    onSwipeToQueue: (Song) -> Unit,
    onAddSongs: (() -> Unit)?,
    actions: List<SpukiAction>
) {
    var showActions by remember { mutableStateOf(false) }
    val covers = remember(songs) { songs.mapNotNull { it.artworkUri }.distinct().take(4) }
    val tint = rememberCoverColor(artworkUri ?: covers.firstOrNull())

    val visible = remember(songs, searchQuery) {
        if (searchQuery.isBlank()) songs else songs.filter {
            it.title.contains(searchQuery, true) || it.artist.contains(searchQuery, true) ||
                it.album.contains(searchQuery, true)
        }
    }
    val minutes = remember(songs) { songs.sumOf { it.duration } / 60000 }
    val length = if (minutes >= 60) "${minutes / 60} h ${minutes % 60} min" else "$minutes min"
    val count = if (songs.size == 1) "1 canción" else "${songs.size} canciones"
    val playingHere = isPlaying && songs.any { it.id == currentSongId }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            bottom = LocalMiniPlayerPadding.current.calculateBottomPadding() + 16.dp
        )
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(tint, MaterialTheme.colorScheme.background)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(RhythmIcons.Back, contentDescription = "Volver", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(RhythmIcons.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Box(Modifier.weight(1f).padding(start = 8.dp)) {
                            if (searchQuery.isEmpty()) {
                                Text("Buscar en la playlist", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                cursorBrush = SolidColor(SpukiGreen),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                RhythmIcons.Close,
                                contentDescription = "Borrar búsqueda",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp).clickable { onSearchQueryChange("") }
                            )
                        }
                    }
                    IconButton(onClick = { showActions = true }) {
                        Icon(RhythmIcons.More, contentDescription = "Más opciones", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(top = 16.dp, bottom = 20.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(232.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Placeholder),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        artworkUri != null -> Cover(artworkUri, Modifier.fillMaxSize())
                        covers.size == 4 -> Column {
                            covers.chunked(2).forEach { pair ->
                                Row(Modifier.weight(1f)) {
                                    pair.forEach { Cover(it, Modifier.weight(1f).fillMaxHeight()) }
                                }
                            }
                        }
                        covers.isNotEmpty() -> Cover(covers.first(), Modifier.fillMaxSize())
                        else -> Icon(RhythmIcons.MusicNote, contentDescription = null, tint = Muted, modifier = Modifier.size(64.dp))
                    }
                }

                Text(name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("$count • $length", color = Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    if (onAddSongs != null) {
                        OutlinedButton(onClick = onAddSongs) {
                            Icon(RhythmIcons.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("Agregar", color = Color.White, modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onShuffle, enabled = songs.isNotEmpty()) {
                        Icon(RhythmIcons.Shuffle, contentDescription = "Aleatorio", tint = SpukiGreen, modifier = Modifier.size(30.dp))
                    }
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(SpukiGreen)
                            .clickable(enabled = songs.isNotEmpty(), onClick = onPlay),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (playingHere) RhythmIcons.Pause else RhythmIcons.Play,
                            contentDescription = if (playingHere) "Pausar" else "Reproducir",
                            tint = Color.Black,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }

        if (visible.isEmpty()) {
            item(key = "empty") {
                Text(
                    if (searchQuery.isBlank()) "Esta playlist está vacía" else "No hay resultados",
                    color = Muted,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }

        items(visible) { song ->
            val dismissState = rememberSwipeToDismissBoxState(
                confirmValueChange = { value ->
                    if (value == SwipeToDismissBoxValue.StartToEnd) onSwipeToQueue(song)
                    false
                }
            )
            SwipeToDismissBox(
                state = dismissState,
                enableDismissFromEndToStart = false,
                backgroundContent = {
                    Box(
                        Modifier.fillMaxSize().background(SpukiGreen).padding(start = 20.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Icon(MaterialSymbolIcon("queue_music"), contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
                    }
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { onSongClick(song) }
                        .padding(start = 16.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Cover(song.artworkUri, Modifier.size(50.dp).clip(RoundedCornerShape(6.dp)).background(Placeholder))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(
                            song.shortTitle,
                            color = if (song.id == currentSongId) SpukiGreen else Color.White,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(song.shortArtist, color = Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onSongMore(song) }) {
                        Icon(RhythmIcons.More, contentDescription = "Opciones de la canción", tint = Muted, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }

    if (showActions) {
        ModalBottomSheet(onDismissRequest = { showActions = false }) {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                items(actions) { action ->
                    Text(
                        action.label,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showActions = false
                                action.onClick()
                            }
                            .padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Cover(model: Any?, modifier: Modifier) {
    AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
}
