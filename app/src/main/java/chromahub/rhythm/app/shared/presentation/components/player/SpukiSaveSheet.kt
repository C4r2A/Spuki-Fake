package chromahub.rhythm.app.shared.presentation.components.player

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.features.local.presentation.screens.PlaylistThumb
import chromahub.rhythm.app.features.local.presentation.screens.spukiName
import chromahub.rhythm.app.shared.data.model.Playlist
import chromahub.rhythm.app.shared.data.model.Song
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.MaterialSymbolIcon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons
import chromahub.rhythm.app.ui.theme.SpukiGreen

private const val LIKED_ID = "1"

/** "Guardado en": pick the playlists a song belongs to. Changes apply on "Listo". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpukiSaveSheet(
    song: Song,
    playlists: List<Playlist>,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onNewPlaylist: () -> Unit,
    onDismiss: () -> Unit
) {
    val choices = remember(playlists) {
        playlists.filter { it.id == LIKED_ID } + playlists.filter { !it.isDefault }.sortedByDescending { it.dateModified }
    }
    val initial = remember(song.id) {
        choices.filter { p -> p.songs.any { it.id == song.id } }.map { it.id }.toSet()
            .let { if (isFavorite) it + LIKED_ID else it - LIKED_ID }
    }
    var selected by remember(song.id) { mutableStateOf(initial) }
    var query by remember { mutableStateOf("") }
    val visible = if (query.isBlank()) choices else choices.filter { it.spukiName.contains(query.trim(), true) }

    fun apply() {
        if ((LIKED_ID in selected) != (LIKED_ID in initial)) onToggleFavorite()
        (selected - initial - LIKED_ID).forEach(onAdd)
        (initial - selected - LIKED_ID).forEach(onRemove)
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.fillMaxHeight(0.92f)) {
            Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text("Cancelar", color = Color.White) }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = ::apply) { Text("Listo", color = Color.White, fontWeight = FontWeight.Bold) }
            }
            Row(Modifier.padding(start = 24.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Guardado en", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { onDismiss(); onNewPlaylist() }) { Text("Nueva playlist", color = SpukiGreen) }
            }
            Row(
                Modifier
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(RhythmIcons.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Box(Modifier.weight(1f).padding(start = 10.dp)) {
                    if (query.isEmpty()) Text("Buscar playlist")
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        cursorBrush = SolidColor(SpukiGreen),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            LazyColumn(Modifier.weight(1f)) {
                items(visible) { playlist ->
                    val checked = playlist.id in selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { selected = if (checked) selected - playlist.id else selected + playlist.id }
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlaylistThumb(playlist, 56.dp)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text(playlist.spukiName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                if (playlist.songs.size == 1) "1 canción" else "${playlist.songs.size} canciones",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB3B3B3)
                            )
                        }
                        Box(
                            Modifier.size(28.dp).clip(CircleShape).background(if (checked) SpukiGreen else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                MaterialSymbolIcon(if (checked) "check" else "add_circle"),
                                contentDescription = if (checked) "Guardada" else "Agregar",
                                tint = if (checked) Color.Black else Color(0xFFB3B3B3),
                                modifier = Modifier.size(if (checked) 20.dp else 28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
