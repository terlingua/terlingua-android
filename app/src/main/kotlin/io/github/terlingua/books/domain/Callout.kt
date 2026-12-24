package io.github.terlingua.books.domain

data class Callout(val kind: Kind, val label: String, val blocks: List<Block>) {
    enum class Kind { Note, Tip, Warning, Important, Takeaway }

    companion object {
        private val LABELS = mapOf(
            "note" to Kind.Note,
            "info" to Kind.Note,
            "tip" to Kind.Tip,
            "rule of thumb" to Kind.Tip,
            "warning" to Kind.Warning,
            "caution" to Kind.Warning,
            "important" to Kind.Important,
            "key takeaway" to Kind.Takeaway,
            "key takeaways" to Kind.Takeaway,
        )

        /** Recognises a quote that opens with a bold label such as `**Note:**`; null for ordinary quotes. */
        fun of(quote: Block.Quote): Callout? {
            val lead = quote.blocks.firstOrNull() as? Block.Paragraph ?: return null
            val strong = (lead.content.firstOrNull() as? Inline.Strong)?.c?.plainText()?.trim() ?: return null
            val next = (lead.content.getOrNull(1) as? Inline.Text)?.v.orEmpty()
            if (!strong.endsWith(':') && !next.startsWith(':')) return null
            val label = strong.removeSuffix(":").trim()
            val kind = LABELS[label.lowercase()] ?: return null
            val rest = trimStart(lead.content.drop(1), dropColon = !strong.endsWith(':'))
            val body = if (rest.isEmpty()) quote.blocks.drop(1) else listOf(Block.Paragraph(rest)) + quote.blocks.drop(1)
            return Callout(kind, label, body)
        }

        private fun trimStart(content: List<Inline>, dropColon: Boolean): List<Inline> = when (val first = content.firstOrNull()) {
            Inline.Break -> trimStart(content.drop(1), dropColon)
            is Inline.Text -> {
                val text = (if (dropColon) first.v.removePrefix(":") else first.v).trimStart()
                if (text.isEmpty()) trimStart(content.drop(1), dropColon = false) else listOf(Inline.Text(text)) + content.drop(1)
            }
            else -> content
        }
    }
}
