package chromahub.rhythm.app.shared.presentation.components.player

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.data.model.Playlist
import chromahub.rhythm.app.shared.data.model.Song
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.MaterialSymbolIcon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons
import chromahub.rhythm.app.ui.theme.SpukiGreen
import chromahub.rhythm.app.util.LyricsParser
import chromahub.rhythm.app.util.shortArtist
import chromahub.rhythm.app.util.shortTitle
import coil.compose.AsyncImage

private val Muted = Color(0xFFB3B3B3)

private fun time(ms: Long): String = "%d:%02d".format(ms / 60000, (ms / 1000) % 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpukiPlayerScreen(
    song: Song,
    isPlaying: Boolean,
    progress: () -> Float,
    deviceName: String?,
    isShuffleEnabled: Boolean,
    repeatMode: Int,
    isFavorite: Boolean,
    syncedLyrics: String?,
    plainLyrics: String?,
    playlists: List<Playlist>,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOutputClick: () -> Unit,
    onQueueClick: () -> Unit,
    onAddSongToPlaylist: (String) -> Unit,
    onRemoveSongFromPlaylist: (String) -> Unit,
    onNewPlaylist: () -> Unit,
    onGoToArtist: () -> Unit,
    onGoToAlbum: () -> Unit,
    onClassicPlayer: () -> Unit
) {
    val context = LocalContext.current
    val tint = rememberCoverColor(song.artworkUri)
    var dragging by remember { mutableStateOf<Float?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var showPlaylists by remember { mutableStateOf(false) }

    val fraction = (dragging ?: progress()).coerceIn(0f, 1f)
    val position = (fraction * song.duration).toLong()
    val lines = remember(syncedLyrics) {
        syncedLyrics?.let { runCatching { LyricsParser.parseLyrics(it) }.getOrNull() }
            ?.filter { it.text.isNotBlank() }.orEmpty()
    }
    val currentLine = lines.indexOfLast { it.timestamp <= position }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.55f), Color.Transparent)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(MaterialSymbolIcon("keyboard_arrow_down"), contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Reproduciendo desde", style = MaterialTheme.typography.labelSmall, color = Color.White)
                Text(song.album, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = { showMenu = true }) {
                Icon(RhythmIcons.More, contentDescription = "Más opciones", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }

        AsyncImage(
            model = song.artworkUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)).background(DefaultCardColor)
        )

        Text(
            lines.getOrNull(currentLine)?.text.orEmpty(),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 20.dp)
        )

        Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(song.shortTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.shortArtist, style = MaterialTheme.typography.bodyLarge, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val saved = isFavorite || playlists.any { p -> !p.isDefault && p.songs.any { it.id == song.id } }
            IconButton(onClick = { showPlaylists = true }) {
                Icon(
                    if (saved) MaterialSymbolIcon("check_circle", filled = true) else MaterialSymbolIcon("add_circle"),
                    contentDescription = "Guardar en playlist",
                    tint = if (saved) SpukiGreen else Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Slider(
            value = fraction,
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                dragging?.let(onSeek)
                dragging = null
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            )
        )
        Row(Modifier.fillMaxWidth()) {
            Text(time(position), style = MaterialTheme.typography.labelSmall, color = Muted)
            Spacer(Modifier.weight(1f))
            Text("-" + time((song.duration - position).coerceAtLeast(0)), style = MaterialTheme.typography.labelSmall, color = Muted)
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            PlayerButton(RhythmIcons.Shuffle, "Aleatorio", if (isShuffleEnabled) SpukiGreen else Color.White, 28, onToggleShuffle)
            PlayerButton(MaterialSymbolIcon("skip_previous", filled = true), "Anterior", Color.White, 44, onSkipPrevious)
            Box(
                Modifier.size(68.dp).clip(CircleShape).background(Color.White).clickable(onClick = onPlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(if (isPlaying) RhythmIcons.Pause else RhythmIcons.Play, contentDescription = if (isPlaying) "Pausar" else "Reproducir", tint = Color.Black, modifier = Modifier.size(40.dp))
            }
            PlayerButton(MaterialSymbolIcon("skip_next", filled = true), "Siguiente", Color.White, 44, onSkipNext)
            PlayerButton(
                MaterialSymbolIcon(if (repeatMode == 1) "repeat_one" else "repeat"),
                "Repetir", if (repeatMode != 0) SpukiGreen else Color.White, 28, onToggleRepeat
            )
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onOutputClick) {
                Icon(MaterialSymbolIcon("speaker_group"), contentDescription = "Dispositivo", tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Text(deviceName.orEmpty(), style = MaterialTheme.typography.labelSmall, color = SpukiGreen, maxLines = 1, modifier = Modifier.weight(1f))
            IconButton(onClick = {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "${song.shortTitle} - ${song.shortArtist}")
                context.startActivity(Intent.createChooser(send, null))
            }) {
                Icon(MaterialSymbolIcon("share"), contentDescription = "Compartir", tint = Color.White, modifier = Modifier.size(24.dp))
            }
            IconButton(onClick = onQueueClick) {
                Icon(MaterialSymbolIcon("queue_music"), contentDescription = "Fila de reproducción", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }

        val words = if (lines.isNotEmpty()) lines.drop(currentLine.coerceAtLeast(0)).take(6).map { it.text }
        else plainLyrics?.lines()?.filter { it.isNotBlank() }.orEmpty()
        if (words.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp).clip(RoundedCornerShape(16.dp)).background(tint).padding(16.dp)
            ) {
                Text("Letras", fontWeight = FontWeight.Bold, color = Color.White)
                words.forEachIndexed { index, line ->
                    Text(
                        line,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                        color = if (lines.isNotEmpty() && index == 0 && currentLine >= 0) Color.White else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showMenu) {
        ModalBottomSheet(onDismissRequest = { showMenu = false }) {
            MenuLine("Agregar a playlist") { showMenu = false; showPlaylists = true }
            MenuLine("Ver artista") { showMenu = false; onGoToArtist() }
            MenuLine("Ver álbum") { showMenu = false; onGoToAlbum() }
            MenuLine("Más herramientas (reproductor clásico)") { showMenu = false; onClassicPlayer() }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showPlaylists) {
        SpukiSaveSheet(
            song = song,
            playlists = playlists,
            isFavorite = isFavorite,
            onToggleFavorite = onToggleFavorite,
            onAdd = onAddSongToPlaylist,
            onRemove = onRemoveSongFromPlaylist,
            onNewPlaylist = onNewPlaylist,
            onDismiss = { showPlaylists = false }
        )
    }
}

@Composable
private fun PlayerButton(icon: MaterialSymbolIcon, label: String, color: Color, size: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(52.dp)) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(size.dp))
    }
}

@Composable
private fun MenuLine(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 24.dp, vertical = 14.dp)
    )
}
