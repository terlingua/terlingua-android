package io.github.terlingua.books.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalloutTest {

    private fun quote(vararg content: Inline, more: List<Block> = emptyList()) =
        Block.Quote(listOf(Block.Paragraph(content.toList())) + more)

    private fun strong(text: String) = Inline.Strong(listOf(Inline.Text(text)))

    @Test
    fun recognisesEveryLabel() {
        val expected = mapOf(
            "Note:" to Callout.Kind.Note,
            "Tip:" to Callout.Kind.Tip,
            "Warning:" to Callout.Kind.Warning,
            "Important:" to Callout.Kind.Important,
            "Key takeaway:" to Callout.Kind.Takeaway,
            "Rule of thumb:" to Callout.Kind.Tip,
        )
        expected.forEach { (label, kind) ->
            val callout = Callout.of(quote(strong(label), Inline.Text(" Read this.")))!!
            assertEquals(kind, callout.kind)
            assertEquals(label.removeSuffix(":"), callout.label)
            assertEquals(listOf(Block.Paragraph(listOf(Inline.Text("Read this.")))), callout.blocks)
        }
    }

    @Test
    fun acceptsAColonOutsideTheBoldLabelAndIgnoresCase() {
        val callout = Callout.of(quote(strong("WARNING"), Inline.Text(": hot "), Inline.Code("path")))!!
        assertEquals(Callout.Kind.Warning, callout.kind)
        assertEquals(listOf(Block.Paragraph(listOf(Inline.Text("hot "), Inline.Code("path")))), callout.blocks)
    }

    @Test
    fun keepsFollowingBlocksWhenTheLabelStandsAlone() {
        val body = Block.BulletList(listOf(listOf(Block.Paragraph(listOf(Inline.Text("Item"))))))
        assertEquals(listOf(body), Callout.of(quote(strong("Tip:"), more = listOf(body)))!!.blocks)
        assertEquals(
            listOf(Block.Paragraph(listOf(Inline.Text("Next line")))),
            Callout.of(quote(strong("Note:"), Inline.Break, Inline.Text("Next line")))!!.blocks,
        )
    }

    @Test
    fun leavesOrdinaryQuotesAlone() {
        assertNull(Callout.of(quote(Inline.Text("Note: plain text"))))
        assertNull(Callout.of(quote(strong("Note"), Inline.Text(" without a colon"))))
        assertNull(Callout.of(quote(strong("Lincoln:"), Inline.Text(" Four score"))))
        assertNull(Callout.of(Block.Quote(emptyList())))
        assertNull(Callout.of(Block.Quote(listOf(Block.Rule))))
    }
}
