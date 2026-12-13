package chromahub.rhythm.app.features.local.presentation.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import chromahub.rhythm.app.shared.data.model.AppSettings
import chromahub.rhythm.app.util.shortTitle
import chromahub.rhythm.app.util.shortArtist
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.data.model.Album
import chromahub.rhythm.app.shared.data.model.Artist
import chromahub.rhythm.app.shared.data.model.Playlist
import chromahub.rhythm.app.shared.data.model.Song
import chromahub.rhythm.app.shared.presentation.components.dialogs.CreatePlaylistDialog
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.MaterialSymbolIcon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons
import chromahub.rhythm.app.ui.LocalMiniPlayerPadding
import chromahub.rhythm.app.ui.theme.SpukiGreen
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Muted = Color(0xFFB3B3B3)
private val Placeholder = Color(0xFF2A2A2A)
private val TABS = listOf("Playlists", "Álbumes", "Artistas", "Carpetas")

/** Display name; the liked-songs playlist is always "Tus me gusta". */
internal val Playlist.spukiName: String get() = if (id == "1") "Tus me gusta" else name

private data class MusicFolder(val path: String, val songs: List<Song>) {
    val name: String get() = path.substringAfterLast('/')
}

private fun List<Song>.newest(): Long = maxOfOrNull { it.dateAdded } ?: 0L

private fun songCount(n: Int) = if (n == 1) "1 canción" else "$n canciones"

@Composable
fun SpukiLibraryScreen(
    initialTab: LibraryTab,
    songs: List<Song>,
    playlists: List<Playlist>,
    albums: List<Album>,
    artists: List<Artist>,
    currentSongId: String?,
    onPlaylistClick: (Playlist) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onPlayFrom: (List<Song>, Int) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onSearch: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onImportFolders: (List<Pair<String, List<Song>>>) -> Unit
) {
    val context = LocalContext.current
    var tab by rememberSaveable(initialTab) {
        mutableStateOf(
            when (initialTab) {
                LibraryTab.ALBUMS -> 1
                LibraryTab.ARTISTS, LibraryTab.ALBUM_ARTISTS -> 2
                LibraryTab.EXPLORER -> 3
                else -> 0
            }
        )
    }
    var byName by rememberSaveable { mutableStateOf(false) }
    var openFolder by rememberSaveable { mutableStateOf<String?>(null) }
    var allSongs by rememberSaveable { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var hiding by remember { mutableStateOf<String?>(null) }

    val folders by produceState(emptyList<MusicFolder>(), songs) {
        value = withContext(Dispatchers.IO) {
            songs.mapNotNull { song ->
                val path = song.path ?: song.getSongPath(context)
                path?.substringBeforeLast('/')?.let { it to song }
            }
                .groupBy({ it.first }, { it.second })
                .map { MusicFolder(it.key, it.value) }
        }
    }

    BackHandler(enabled = allSongs || openFolder != null) {
        allSongs = false
        openFolder = null
    }

    val bottom = PaddingValues(bottom = LocalMiniPlayerPadding.current.calculateBottomPadding() + 16.dp)
    val folder = folders.firstOrNull { it.path == openFolder }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
    ) {
        if (allSongs || folder != null) {
            val list = remember(allSongs, folder, songs, byName) {
                val source = folder?.songs ?: songs
                if (byName) source.sortedBy { it.title.lowercase() } else source.sortedByDescending { it.dateAdded }
            }
            Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { allSongs = false; openFolder = null }) {
                    Icon(RhythmIcons.Back, contentDescription = "Volver", tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Text(
                    folder?.name ?: "Todas las canciones",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SortRow(byName) { byName = !byName }
            LazyColumn(contentPadding = bottom) {
                itemsIndexed(list) { index, song ->
                    SwipeSongRow(song, song.id == currentSongId, { onPlayFrom(list, index) }, { onAddToQueue(song) })
                }
            }
        } else {
            Row(
                Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Tu biblioteca",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onSearch) {
                    Icon(RhythmIcons.Search, contentDescription = "Buscar", tint = Color.White, modifier = Modifier.size(24.dp))
                }
                IconButton(onClick = { creating = true }) {
                    Icon(RhythmIcons.Add, contentDescription = "Crear playlist", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(TABS) { index, title ->
                    val selected = tab == index
                    Text(
                        title,
                        color = if (selected) Color.Black else Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) SpukiGreen else Placeholder)
                            .clickable { tab = index }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            SortRow(byName) { byName = !byName }

            LazyColumn(contentPadding = bottom) {
                when (tab) {
                    0 -> {
                        playlists.firstOrNull { it.id == "1" }?.let { liked ->
                            item {
                                LibraryRow(liked.spukiName, "Playlist • ${songCount(liked.songs.size)}", { onPlaylistClick(liked) }) {
                                    PlaylistThumb(liked)
                                }
                            }
                        }
                        item {
                            LibraryRow("Todas las canciones", songCount(songs.size), onClick = { allSongs = true }) {
                                IconThumb(MaterialSymbolIcon("music_note"), SpukiGreen, Color.Black)
                            }
                        }
                        item {
                            LibraryRow(
                                "Crear playlists desde carpetas",
                                "Una playlist por cada carpeta de música",
                                onClick = { importing = true }
                            ) {
                                IconThumb(RhythmIcons.Folder, Placeholder, SpukiGreen)
                            }
                        }
                        val others = playlists.filter { it.id != "1" }
                        val sorted = if (byName) others.sortedBy { it.name.lowercase() }
                        else others.sortedByDescending { it.dateModified }
                        items(sorted) { playlist ->
                            LibraryRow(playlist.spukiName, "Playlist • ${songCount(playlist.songs.size)}", { onPlaylistClick(playlist) }) {
                                PlaylistThumb(playlist)
                            }
                        }
                    }
                    1 -> {
                        val sorted = if (byName) albums.sortedBy { it.title.lowercase() }
                        else albums.sortedByDescending { it.songs.newest() }
                        items(sorted) { album ->
                            LibraryRow(album.title, "Álbum • ${album.artist}", { onAlbumClick(album) }) {
                                Thumb(album.artworkUri, RoundedCornerShape(8.dp))
                            }
                        }
                    }
                    2 -> {
                        val sorted = if (byName) artists.sortedBy { it.name.lowercase() }
                        else artists.sortedByDescending { it.songs.newest() }
                        items(sorted) { artist ->
                            LibraryRow(artist.name, "Artista", { onArtistClick(artist) }) {
                                Thumb(artist.artworkUri ?: artist.songs.firstOrNull()?.artworkUri, CircleShape)
                            }
                        }
                    }
                    else -> {
                        val sorted = if (byName) folders.sortedBy { it.name.lowercase() }
                        else folders.sortedByDescending { it.songs.newest() }
                        items(sorted) { item ->
                            LibraryRow(item.name, "Carpeta • ${songCount(item.songs.size)}", { openFolder = item.path }, onLongClick = { hiding = item.path }) {
                                IconThumb(RhythmIcons.Folder, Placeholder, Muted)
                            }
                        }
                    }
                }
            }
        }
    }

    hiding?.let { path ->
        AlertDialog(
            onDismissRequest = { hiding = null },
            title = { Text("¿Ocultar carpeta?") },
            text = { Text("Sus audios dejarán de aparecer. No se borra nada del teléfono.\n\n$path") },
            confirmButton = {
                TextButton(onClick = {
                    AppSettings.getInstance(context).addFolderToBlacklist(path)
                    hiding = null
                }) { Text("Ocultar") }
            },
            dismissButton = { TextButton(onClick = { hiding = null }) { Text("Cancelar") } }
        )
    }

    if (importing) {
        FolderImportDialog(
            folders = folders,
            onDismiss = { importing = false },
            onImport = { chosen ->
                onImportFolders(chosen.map { it.name to it.songs.sortedBy { song -> song.dateAdded } })
                importing = false
            }
        )
    }

    if (creating) {
        CreatePlaylistDialog(
            onDismiss = { creating = false },
            onConfirm = {
                onCreatePlaylist(it)
                creating = false
            }
        )
    }
}

private val GENERIC_FOLDERS = setOf("music", "música", "download", "downloads", "descargas", "0")

@Composable
private fun FolderImportDialog(
    folders: List<MusicFolder>,
    onDismiss: () -> Unit,
    onImport: (List<MusicFolder>) -> Unit
) {
    val sorted = remember(folders) { folders.sortedBy { it.name.lowercase() } }
    var chosen by remember(folders) {
        mutableStateOf(
            folders.filter { it.songs.size > 1 && it.name.lowercase() !in GENERIC_FOLDERS }.map { it.path }.toSet()
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elige las carpetas") },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(sorted) { folder ->
                    val checked = folder.path in chosen
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { chosen = if (checked) chosen - folder.path else chosen + folder.path },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Column(Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp)) {
                            Text(folder.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(songCount(folder.songs.size), color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = chosen.isNotEmpty(), onClick = { onImport(folders.filter { it.path in chosen }) }) {
                Text("Crear")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun SortRow(byName: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.clickable(onClick = onToggle).fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(MaterialSymbolIcon("swap_vert"), contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Text(
            if (byName) "Nombre" else "Recientes",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryRow(title: String, subtitle: String, onClick: () -> Unit, onLongClick: (() -> Unit)? = null, thumb: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        thumb()
        Column(Modifier.padding(start = 14.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun Thumb(model: Any?, shape: Shape) {
    AsyncImage(
        model = model,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(64.dp).clip(shape).background(Placeholder)
    )
}

@Composable
private fun IconThumb(icon: MaterialSymbolIcon, background: Color, tint: Color) {
    Box(
        Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(30.dp))
    }
}

@Composable
internal fun PlaylistThumb(playlist: Playlist, size: androidx.compose.ui.unit.Dp = 64.dp) {
    val covers = remember(playlist.songs) { playlist.songs.mapNotNull { it.artworkUri }.distinct().take(4) }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(8.dp)).background(Placeholder),
        contentAlignment = Alignment.Center
    ) {
        @Composable
        fun image(model: Any?, modifier: Modifier) {
            AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
        }
        when {
            playlist.id == "1" -> Box(
                Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF450AF5), Color(0xFFC4EFD9)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(RhythmIcons.FavoriteFilled, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.45f))
            }
            playlist.artworkUri != null -> image(playlist.artworkUri, Modifier.fillMaxSize())
            covers.size == 4 -> Column {
                covers.chunked(2).forEach { pair ->
                    Row(Modifier.weight(1f)) { pair.forEach { image(it, Modifier.weight(1f).fillMaxHeight()) } }
                }
            }
            covers.isNotEmpty() -> image(covers.first(), Modifier.fillMaxSize())
            else -> Icon(RhythmIcons.MusicNote, contentDescription = null, tint = Muted, modifier = Modifier.size(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeSongRow(song: Song, current: Boolean, onClick: () -> Unit, onQueue: () -> Unit) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.StartToEnd) onQueue()
            false
        }
    )
    SwipeToDismissBox(
        state = state,
        enableDismissFromEndToStart = false,
        backgroundContent = {
            Box(Modifier.fillMaxSize().background(SpukiGreen).padding(start = 20.dp), contentAlignment = Alignment.CenterStart) {
                Icon(MaterialSymbolIcon("queue_music"), contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
            }
        }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = song.artworkUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(6.dp)).background(Placeholder)
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text(song.shortTitle, color = if (current) SpukiGreen else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.shortArtist, color = Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
