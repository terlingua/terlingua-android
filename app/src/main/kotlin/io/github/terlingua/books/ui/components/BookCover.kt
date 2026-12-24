package io.github.terlingua.books.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.domain.BookSummary

/** The book's own image when it has one, otherwise procedural artwork seeded from its slug. Always decorative. */
@Composable
fun BookCover(
    book: BookSummary,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    monogramStyle: TextStyle = MaterialTheme.typography.titleLarge,
    inset: Dp = 12.dp,
) {
    val scheme = MaterialTheme.colorScheme
    val design = remember(book.slug) { CoverDesign.of(book.slug) }
    val colors = remember(design, scheme) {
        when (design.role) {
            0 -> coverColors(design, scheme.primary, scheme.primaryContainer)
            1 -> coverColors(design, scheme.secondary, scheme.secondaryContainer)
            else -> coverColors(design, scheme.tertiary, scheme.tertiaryContainer)
        }
    }
    val bitmap = rememberAssetBitmap(book.imageAsset, maxPixels = COVER_PIXELS)
    Box(
        modifier.clip(shape).drawBehind { drawCover(design, colors) }.clearAndSetSemantics {},
        contentAlignment = Alignment.BottomStart,
    ) {
        if (bitmap != null) {
            Image(bitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Text(
                remember(book.title) { monogram(book.title) },
                style = monogramStyle,
                fontWeight = FontWeight.Bold,
                color = colors.monogram,
                maxLines = 1,
                modifier = Modifier
                    .padding(inset)
                    .background(colors.ink, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

private const val COVER_PIXELS = 960
