package io.github.terlingua.books.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.domain.Block
import io.github.terlingua.books.domain.Callout
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.theme.LocalReaderColors

@Composable
internal fun QuoteBlock(quote: Block.Quote, modifier: Modifier) {
    val callout = remember(quote) { Callout.of(quote) }
    val scheme = MaterialTheme.colorScheme
    if (callout == null) {
        AccentBox(scheme.outline, scheme.surfaceContainerLow, scheme.onSurface, modifier) { BlocksColumn(quote.blocks) }
        return
    }
    val reader = LocalReaderColors.current
    val (icon: ImageVector, tone) = when (callout.kind) {
        Callout.Kind.Note -> AppIcons.Note to reader.info
        Callout.Kind.Tip -> AppIcons.Tip to reader.tip
        Callout.Kind.Warning -> AppIcons.Warning to reader.warning
        Callout.Kind.Important -> AppIcons.Important to reader.warning
        Callout.Kind.Takeaway -> AppIcons.Key to reader.success
    }
    AccentBox(tone.accent, tone.container, tone.onContainer, modifier.testTag("callout-${callout.kind.name}")) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = tone.accent, modifier = Modifier.size(20.dp))
                Text(callout.label, style = MaterialTheme.typography.titleSmall)
            }
            BlocksColumn(callout.blocks)
        }
    }
}

@Composable
private fun AccentBox(accent: Color, container: Color, content: Color, modifier: Modifier, body: @Composable () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .drawBehind {
                drawRect(container)
                val bar = 4.dp.toPx()
                drawRect(accent, Offset(if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - bar, 0f), Size(bar, size.height))
            }
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides content, content = body)
    }
}
