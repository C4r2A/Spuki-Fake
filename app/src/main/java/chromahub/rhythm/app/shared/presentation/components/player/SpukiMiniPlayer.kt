package chromahub.rhythm.app.shared.presentation.components.player

import chromahub.rhythm.app.shared.presentation.components.icons.MaterialSymbolIcon
import chromahub.rhythm.app.util.shortTitle
import chromahub.rhythm.app.util.shortArtist
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.data.model.Song
import chromahub.rhythm.app.shared.presentation.components.icons.Icon
import chromahub.rhythm.app.shared.presentation.components.icons.RhythmIcons
import chromahub.rhythm.app.ui.theme.SpukiGreen
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val DefaultCardColor = Color(0xFF2A2A2A)

/** Average color of the cover, darkened so that white text stays readable. */
@Composable
internal fun rememberCoverColor(model: Any?): Color {
    val context = LocalContext.current
    var color by remember { mutableStateOf(DefaultCardColor) }
    LaunchedEffect(model) {
        color = withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context).data(model).size(32).allowHardware(false).build()
                val result = context.imageLoader.execute(request) as? SuccessResult
                val bitmap = (result?.drawable as? BitmapDrawable)?.bitmap ?: return@runCatching null
                var r = 0L
                var g = 0L
                var b = 0L
                for (x in 0 until bitmap.width) for (y in 0 until bitmap.height) {
                    val pixel = bitmap.getPixel(x, y)
                    r += android.graphics.Color.red(pixel)
                    g += android.graphics.Color.green(pixel)
                    b += android.graphics.Color.blue(pixel)
                }
                val n = bitmap.width * bitmap.height
                val hsv = FloatArray(3)
                android.graphics.Color.RGBToHSV((r / n).toInt(), (g / n).toInt(), (b / n).toInt(), hsv)
                hsv[1] = (hsv[1] * 1.3f).coerceAtMost(0.85f)
                hsv[2] = 0.30f
                Color(android.graphics.Color.HSVToColor(hsv))
            }.getOrNull() ?: DefaultCardColor
        }
    }
    return animateColorAsState(color, label = "cover_color").value
}

@Composable
fun SpukiMiniPlayer(
    song: Song?,
    isPlaying: Boolean,
    progress: () -> Float,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier,
    deviceName: String? = null,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {}
) {
    if (song == null) return
    val cardColor = rememberCoverColor(song.artworkUri)
    val next by rememberUpdatedState(onSkipNext)
    val previous by rememberUpdatedState(onSkipPrevious)

    Box(modifier = modifier.padding(horizontal = 8.dp, vertical = 3.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(cardColor)
                .pointerInput(Unit) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onDragEnd = {
                            if (total < -100f) next() else if (total > 100f) previous()
                        }
                    ) { _, amount -> total += amount }
                }
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(start = 9.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = song.artworkUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)).background(DefaultCardColor)
                )
                Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(
                        text = "${song.shortTitle} • ${song.shortArtist}",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!deviceName.isNullOrBlank()) {
                        Text(
                            text = deviceName,
                            color = SpukiGreen,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = MaterialSymbolIcon(if (isFavorite) "check_circle" else "add_circle", filled = isFavorite),
                        contentDescription = "Guardar en playlist",
                        tint = if (isFavorite) SpukiGreen else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(onClick = onPlayPause) {
                    Icon(
                        imageVector = if (isPlaying) RhythmIcons.Pause else RhythmIcons.Play,
                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                        tint = Color.White, modifier = Modifier.size(24.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(2.dp)
                    .drawBehind {
                        drawRect(Color.White.copy(alpha = 0.25f))
                        drawRect(Color.White, size = Size(size.width * progress().coerceIn(0f, 1f), size.height))
                    }
            )
        }
    }
}
