package com.zion830.threedollars.ui.feed.model

import com.threedollar.common.sdui.model.element.SDTextModel
import java.text.BreakIterator

object FeedBadgeText {

    data class Parts(val leadingEmoji: String?, val text: SDTextModel)

    fun split(model: SDTextModel): Parts {
        val raw = model.text.orEmpty()
        if (raw.isBlank()) return Parts(null, model)
        if (model.isHtml == true) return splitHtml(model, raw)

        val (emoji, rest) = splitLeadingEmoji(raw) ?: return Parts(null, model)
        return Parts(leadingEmoji = emoji, text = model.copy(text = rest))
    }

    private fun splitHtml(model: SDTextModel, raw: String): Parts {
        val openTag = LEADING_SPAN.find(raw)?.value ?: return Parts(null, model)
        val (emoji, rest) = splitLeadingEmoji(raw.substring(openTag.length)) ?: return Parts(null, model)
        if (rest.startsWith("<")) return Parts(null, model)
        return Parts(leadingEmoji = emoji, text = model.copy(text = openTag + rest))
    }

    private fun splitLeadingEmoji(raw: String): Pair<String, String>? {
        val iterator = BreakIterator.getCharacterInstance().apply { setText(raw) }
        val end = iterator.next().takeIf { it != BreakIterator.DONE } ?: return null
        val first = raw.substring(0, end)
        if (!first.isEmoji()) return null
        val rest = raw.substring(end).trimStart()
        if (rest.isEmpty()) return null
        return first to rest
    }

    private fun String.isEmoji(): Boolean {
        val codePoint = codePointAt(0)
        return codePoint in EMOJI_SUPPLEMENTARY || codePoint in EMOJI_MISC_SYMBOLS ||
            Character.getType(codePoint) == Character.OTHER_SYMBOL.toInt() && codePoint > ASCII_MAX
    }

    private val LEADING_SPAN = Regex("^<span\\b[^>]*>")
    private val EMOJI_SUPPLEMENTARY = 0x1F000..0x1FAFF
    private val EMOJI_MISC_SYMBOLS = 0x2600..0x27BF
    private const val ASCII_MAX = 0x7F
}
