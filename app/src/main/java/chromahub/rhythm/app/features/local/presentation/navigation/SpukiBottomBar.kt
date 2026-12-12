package chromahub.rhythm.app.features.local.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.presentation.components.dialogs.CreatePlaylistDialog
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.MaterialSymbolIcon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons

private val Inactive = Color(0xFFB3B3B3)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpukiBottomBar(
    homeSelected: Boolean,
    searchSelected: Boolean,
    librarySelected: Boolean,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onLibrary: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateMenu by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xF2000000))
            .navigationBarsPadding()
            .height(64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SpukiBarItem("Inicio", if (homeSelected) RhythmIcons.HomeFilled else RhythmIcons.Home, homeSelected, onHome)
        SpukiBarItem("Buscar", if (searchSelected) RhythmIcons.SearchFilled else RhythmIcons.Search, searchSelected, onSearch)
        SpukiBarItem("Tu biblioteca", RhythmIcons.Library, librarySelected, onLibrary)
        SpukiBarItem("Crear", RhythmIcons.Add, showCreateMenu) { showCreateMenu = true }
    }

    if (showCreateMenu) {
        ModalBottomSheet(onDismissRequest = { showCreateMenu = false }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        showCreateMenu = false
                        showNameDialog = true
                    }
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = RhythmIcons.MusicNote, contentDescription = null, tint = Inactive, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text("Playlist", style = MaterialTheme.typography.titleMedium)
                    Text("Crea una playlist con tus canciones", style = MaterialTheme.typography.bodySmall, color = Inactive)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showNameDialog) {
        CreatePlaylistDialog(
            onDismiss = { showNameDialog = false },
            onConfirm = { name ->
                onCreatePlaylist(name)
                showNameDialog = false
            }
        )
    }
}

@Composable
private fun RowScope.SpukiBarItem(label: String, icon: MaterialSymbolIcon, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) Color.White else Inactive
    Column(
        modifier = Modifier.weight(1f).fillMaxHeight().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
        Text(label, color = color, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
