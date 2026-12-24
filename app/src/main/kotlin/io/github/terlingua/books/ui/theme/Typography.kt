package io.github.terlingua.books.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import io.github.terlingua.books.domain.LineSpacing
import io.github.terlingua.books.domain.ReaderFont
import io.github.terlingua.books.domain.Settings

private val Base = Typography()

/** Default Material 3 type scale with roomier line height and firmer titles for long-form reading. */
val TerlinguaTypography = Base.copy(
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = Base.bodyLarge.copy(lineHeight = 1.6.em),
    bodyMedium = Base.bodyMedium.copy(lineHeight = 1.55.em),
)

@Immutable
data class ReadingStyle(
    val font: ReaderFont = ReaderFont.Sans,
    val fontScale: Float = 1f,
    val lineSpacing: LineSpacing = LineSpacing.Comfortable,
)

val Settings.readingStyle: ReadingStyle get() = ReadingStyle(readerFont, fontScale, lineSpacing)

val LocalReadingStyle = staticCompositionLocalOf { ReadingStyle() }

/** Applies the reader's font family, size and line spacing to [content]; the rest of the app keeps the base scale. */
@Composable
fun ReadingTheme(style: ReadingStyle = LocalReadingStyle.current, content: @Composable () -> Unit) {
    val typography = remember(style) { readingTypography(style) }
    MaterialTheme(typography = typography, content = content)
}

fun readingTypography(style: ReadingStyle): Typography {
    val family = when (style.font) {
        ReaderFont.Sans -> FontFamily.SansSerif
        ReaderFont.Serif -> FontFamily.Serif
    }
    val body = when (style.lineSpacing) {
        LineSpacing.Compact -> 1.4.em
        LineSpacing.Comfortable -> 1.6.em
        LineSpacing.Airy -> 1.85.em
    }

    fun TextStyle.reading(lineHeight: TextUnit = this.lineHeight) = copy(
        fontFamily = family,
        fontSize = fontSize * style.fontScale,
        lineHeight = if (lineHeight.isSp) lineHeight * style.fontScale else lineHeight,
    )
    return TerlinguaTypography.run {
        copy(
            headlineMedium = headlineMedium.reading(),
            headlineSmall = headlineSmall.reading(),
            titleLarge = titleLarge.reading(),
            titleMedium = titleMedium.reading(),
            titleSmall = titleSmall.reading(),
            bodyLarge = bodyLarge.reading(body),
            bodyMedium = bodyMedium.reading(body),
            bodySmall = bodySmall.reading(),
        )
    }
}
