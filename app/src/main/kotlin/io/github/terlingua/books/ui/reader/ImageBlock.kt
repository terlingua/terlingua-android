package io.github.terlingua.books.ui.reader

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.Block
import io.github.terlingua.books.feedback.FeedbackIconButton
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.components.rememberAssetBitmap

private const val MAX_ZOOM = 6f
private const val TAP_ZOOM = 2.5f

@Composable
internal fun ImageBlock(block: Block.Image, modifier: Modifier) {
    val bitmap = rememberAssetBitmap(block.src) ?: return
    var zoomed by rememberSaveable { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Column(modifier.widthIn(max = 640.dp)) {
        Box(
            Modifier
                .focusRing(shape)
                .clip(shape)
                .background(scheme.surfaceContainerLow)
                .border(1.dp, scheme.outlineVariant, shape)
                .clickable(onClickLabel = stringResource(R.string.image_zoom), onClick = rememberFeedbackClick { zoomed = true })
                .testTag("image-block"),
        ) {
            Image(
                bitmap,
                contentDescription = block.alt.ifBlank { null },
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(8.dp).clip(RoundedCornerShape(10.dp)),
            )
            Surface(
                Modifier.align(Alignment.BottomEnd).padding(14.dp),
                shape = CircleShape,
                color = scheme.surface.copy(alpha = 0.85f),
                contentColor = scheme.onSurface,
            ) { Icon(AppIcons.Zoom, contentDescription = null, modifier = Modifier.padding(6.dp)) }
        }
        if (block.alt.isNotBlank()) {
            Text(
                block.alt,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
    if (zoomed) Lightbox(bitmap, block.alt) { zoomed = false }
}

@Composable
private fun Lightbox(bitmap: ImageBitmap, description: String, onClose: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var viewport by remember { mutableStateOf(IntSize.Zero) }

    fun moveTo(target: Offset) {
        val x = viewport.width * (scale - 1) / 2
        val y = viewport.height * (scale - 1) / 2
        offset = Offset(target.x.coerceIn(-x, x), target.y.coerceIn(-y, y))
    }

    fun zoomTo(target: Float, around: Offset) {
        val center = Offset(viewport.width / 2f, viewport.height / 2f)
        val next = target.coerceIn(1f, MAX_ZOOM)
        val pull = (around - center - offset) * (next / scale - 1)
        scale = next
        moveTo(offset - pull)
    }

    val gestures = rememberTransformableState { centroid, zoom, pan, _ ->
        zoomTo(scale * zoom, centroid)
        moveTo(offset + pan)
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black).testTag("lightbox")) {
            Image(
                bitmap,
                contentDescription = description.ifBlank { null },
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { viewport = it }
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { if (scale > 1f) zoomTo(1f, it) else zoomTo(TAP_ZOOM, it) })
                    }
                    .transformable(gestures)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    },
            )
            FeedbackIconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
                    .padding(12.dp)
                    .focusRing(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .testTag("lightbox-close"),
            ) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close), tint = Color.White) }
        }
    }
}
