package io.github.terlingua.books.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.terlingua.books.FakeBooks
import io.github.terlingua.books.FakeProgress
import io.github.terlingua.books.FakeSettings
import io.github.terlingua.books.data.ProgressFiles
import io.github.terlingua.books.domain.LineSpacing
import io.github.terlingua.books.domain.ReaderFont
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.ui.settings.SettingsScreen
import io.github.terlingua.books.ui.settings.SettingsViewModel
import io.github.terlingua.books.ui.theme.TerlinguaTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class SettingsScreenTest {

    @get:Rule val compose = createComposeRule()

    private val settings = FakeSettings()
    private val stored get() = settings.settings.value

    @Before
    fun setUp() {
        val vm = SettingsViewModel(
            settings,
            FakeProgress(),
            ProgressFiles(ApplicationProvider.getApplicationContext()),
            MutableStateFlow(null),
            FakeBooks(),
        )
        compose.setContent {
            TerlinguaTheme(ThemeMode.Light, reduceMotion = true) { SettingsScreen(vm, {}, {}, {}, {}) }
        }
    }

    private fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()

    @Test
    fun themeSwatchesSelectEveryTheme() {
        compose.onNodeWithTag("theme-System").assertIsDisplayed().assertIsSelected()
        ThemeMode.entries.reversed().forEach { mode ->
            tap("theme-${mode.name}").assertIsSelected()
            assertEquals(mode, stored.theme)
        }
    }

    @Test
    fun readingPreferencesAreStored() {
        tap("font-Serif")
        tap("spacing-Airy")
        assertEquals(ReaderFont.Serif, stored.readerFont)
        assertEquals(LineSpacing.Airy, stored.lineSpacing)

        compose.onNodeWithTag("font-size").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(1.2f) }
        compose.waitForIdle()
        assertEquals(1.2f, stored.fontScale, 0.001f)
        compose.onNodeWithText("120%").assertExists()
    }

    @Test
    fun togglesReduceMotion() {
        tap("reduce-motion").assertIsOn()
        assertTrue(stored.reduceMotion)
    }

    @Test
    fun summarisesTheBundledLibrary() {
        compose.onNodeWithTag("settings").performScrollToNode(hasTestTag("library-counts"))
        listOf("1 book", "3 sections", "4 quiz questions").forEach { compose.onNodeWithText(it).assertIsDisplayed() }
    }
}
