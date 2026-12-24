package io.github.terlingua.books.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.ui.theme.LocalReduceMotion

/** Visible keyboard focus indicator. Place before the clickable/focusable it decorates. */
fun Modifier.focusRing(shape: Shape = RoundedCornerShape(12.dp)): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.primary
    onFocusChanged { focused = it.isFocused }
        .border(width = if (focused) 3.dp else 0.dp, color = if (focused) color else Color.Transparent, shape = shape)
}

/** Subtle shrink while pressed; static when motion is reduced. */
fun Modifier.pressScale(interactions: InteractionSource, pressed: Float = 0.98f): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val isPressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed && !reduceMotion) pressed else 1f, label = "press")
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Fades the edges of a horizontally scrolling area while more content lies beyond them. */
fun Modifier.horizontalFade(state: ScrollState, color: Color, width: Dp = 28.dp): Modifier = drawWithContent {
    drawContent()
    val extent = width.toPx().coerceAtMost(size.width / 3)
    val ltr = layoutDirection == LayoutDirection.Ltr
    val clear = color.copy(alpha = 0f)
    if (if (ltr) state.canScrollBackward else state.canScrollForward) {
        drawRect(Brush.horizontalGradient(listOf(color, clear), 0f, extent), size = Size(extent, size.height))
    }
    if (if (ltr) state.canScrollForward else state.canScrollBackward) {
        val start = size.width - extent
        drawRect(Brush.horizontalGradient(listOf(clear, color), start, size.width), Offset(start, 0f), Size(extent, size.height))
    }
}
