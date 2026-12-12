/*
 * SPDX-FileCopyrightText: 2024-2026 Anjishnu Nandi <https://github.com/cromaguy>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package chromahub.rhythm.app.shared.presentation.components.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import chromahub.rhythm.app.shared.data.model.Song

@Composable
fun MiniPlayer(
    song: Song?,
    isPlaying: Boolean,
    progress: () -> Float,
    onPlayPause: () -> Unit,
    onPlayerClick: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipPrevious: () -> Unit = {},
    onDismiss: () -> Unit = {},
    isMediaLoading: Boolean = false,
    verticalDragEnabled: Boolean = true,
    deviceName: String? = null,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {}
) {
    SpukiMiniPlayer(
        song = song,
        isPlaying = isPlaying,
        progress = progress,
        onPlayPause = onPlayPause,
        onSkipNext = onSkipNext,
        onSkipPrevious = onSkipPrevious,
        deviceName = deviceName,
        isFavorite = isFavorite,
        onToggleFavorite = onToggleFavorite,
        modifier = modifier
    )
}
