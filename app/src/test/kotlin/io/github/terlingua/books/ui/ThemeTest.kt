package io.github.terlingua.books.ui

import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.ui.reader.readingFraction
import io.github.terlingua.books.ui.theme.paletteFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {

    @Test
    fun calloutAndVerdictTextMeetsAaContrastInEveryTheme() {
        ThemeMode.entries.forEach { mode ->
            val reader = paletteFor(mode, systemDark = true).reader
            listOf(reader.success, reader.warning, reader.info, reader.tip).forEach { tone ->
                assertTrue("$mode container", contrast(tone.onContainer, tone.container) >= 4.5f)
                assertTrue("$mode accent", contrast(tone.onAccent, tone.accent) >= 4.5f)
            }
        }
    }

    @Test
    fun systemThemeFollowsTheDevice() {
        assertEquals(paletteFor(ThemeMode.Dark, systemDark = false), paletteFor(ThemeMode.System, systemDark = true))
        assertEquals(paletteFor(ThemeMode.Light, systemDark = true), paletteFor(ThemeMode.System, systemDark = false))
    }

    @Test
    fun readingFractionRunsFromStartToEnd() {
        assertEquals(0f, readingFraction(top = 0f, bottom = 4f, total = 10), 0f)
        assertEquals(0.5f, readingFraction(top = 3f, bottom = 7f, total = 10), 0f)
        assertEquals(1f, readingFraction(top = 6f, bottom = 10f, total = 10), 0f)
        assertEquals(1f, readingFraction(top = 0f, bottom = 3f, total = 3), 0f)
    }
}
