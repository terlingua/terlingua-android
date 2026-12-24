package io.github.terlingua.books.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.terlingua.books.domain.Block
import io.github.terlingua.books.domain.CodeToken
import io.github.terlingua.books.domain.Inline
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.text
import io.github.terlingua.books.ui.reader.BlocksColumn
import io.github.terlingua.books.ui.theme.ReadingTheme
import io.github.terlingua.books.ui.theme.TerlinguaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class MarkdownContentTest {

    @get:Rule val compose = createComposeRule()

    private fun show(vararg blocks: Block) = compose.setContent {
        TerlinguaTheme(ThemeMode.Sepia) {
            ReadingTheme { Column(Modifier.verticalScroll(rememberScrollState())) { BlocksColumn(blocks.toList()) } }
        }
    }

    private fun quote(label: String, body: String) =
        Block.Quote(listOf(Block.Paragraph(listOf(Inline.Strong(text(label)), Inline.Text(" $body")))))

    @Test
    fun calloutsShowTheirLabelApartFromTheBody() {
        show(quote("Tip:", "Use spans."), Block.Quote(listOf(Block.Paragraph(text("Just a quote.")))))
        compose.onNodeWithTag("callout-Tip").assertIsDisplayed()
        compose.onNodeWithText("Tip").assertIsDisplayed()
        compose.onNodeWithText("Use spans.").assertIsDisplayed()
        compose.onNodeWithText("Just a quote.").assertIsDisplayed()
    }

    @Test
    fun codeCopyConfirmsThenResets() {
        show(Block.Code("kotlin", listOf(CodeToken("kw", "val"), CodeToken("", " x = 1"))))
        compose.onNodeWithText("kotlin").assertIsDisplayed()
        compose.onNodeWithTag("code-wrap").assertIsOff().performClick().assertIsOn()

        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("code-copy").performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.onNodeWithText("Copied!", useUnmergedTree = true).assertExists()
        compose.mainClock.advanceTimeBy(2_500)
        compose.onNodeWithText("Copy", useUnmergedTree = true).assertExists()
    }

    @Test
    fun tablesRenderHeadersAndRaggedRows() {
        show(
            Block.Table(
                align = listOf("l", "r"),
                head = listOf(text("Name"), text("Value")),
                rows = listOf(listOf(text("alpha"), text("1")), listOf(text("beta"))),
            ),
        )
        listOf("Name", "Value", "alpha", "1", "beta").forEach { compose.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun missingImagesAreSkipped() {
        show(Block.Image("terlingua/images/none.png", "Alt"), Block.Paragraph(text("After")))
        compose.onNodeWithText("After").assertIsDisplayed()
        compose.onAllNodesWithTag("image-block").assertCountEquals(0)
    }
}
