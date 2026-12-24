package io.github.terlingua.books.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.ui.components.CoverDesign
import io.github.terlingua.books.ui.components.coverColors
import io.github.terlingua.books.ui.components.monogram
import io.github.terlingua.books.ui.theme.paletteFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverArtTest {

    private val slugs = (1..60).map { "book-$it" }

    @Test
    fun sameSlugAlwaysYieldsTheSameCover() {
        slugs.forEach { assertEquals(CoverDesign.of(it), CoverDesign.of(it)) }
    }

    @Test
    fun differentSlugsUseEveryMotif() {
        assertEquals(CoverDesign.Motif.entries.toSet(), slugs.map { CoverDesign.of(it).motif }.toSet())
    }

    @Test
    fun monogramsUseAcronymsAndSignificantWords() {
        assertEquals("CC", monogram("Clean Code in C#"))
        assertEquals("SQL", monogram("SQL for the Curious"))
        assertEquals("Da", monogram("Dapper: Fast, Honest Data Access"))
        assertEquals("?", monogram("—"))
    }

    @Test
    fun monogramStaysLegibleInEveryTheme() {
        ThemeMode.entries.forEach { mode ->
            val scheme = paletteFor(mode, systemDark = false).scheme
            slugs.forEach { slug ->
                val colors = coverColors(CoverDesign.of(slug), scheme.primary, scheme.primaryContainer)
                assertTrue("$mode $slug", contrast(colors.monogram, colors.ink) >= 4.5f)
            }
        }
    }
}

internal fun contrast(a: Color, b: Color): Float {
    val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
    return (high + 0.05f) / (low + 0.05f)
}
