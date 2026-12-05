package com.threedollar.common.sdui.text

data class SDTextRun(
    val text: String,
    val fontSize: Float? = null,
    val fontWeight: Int? = null,
    val color: String? = null
)

object SDHtmlText {

    fun parse(html: String?): List<SDTextRun> {
        if (html.isNullOrEmpty()) return emptyList()
        val runs = mutableListOf<SDTextRun>()
        val styleStack = ArrayDeque<StackEntry>()
        var cursor = 0

        fun currentStyle(): SDTextRun = styleStack.lastOrNull()?.style ?: SDTextRun(text = "")

        fun appendText(raw: String) {
            if (raw.isEmpty()) return
            val decoded = decodeEntities(raw)
            val style = currentStyle()
            val last = runs.lastOrNull()
            if (last != null && last.copy(text = "") == style.copy(text = "")) {
                runs[runs.lastIndex] = last.copy(text = last.text + decoded)
            } else {
                runs += style.copy(text = decoded)
            }
        }

        TAG_REGEX.findAll(html).forEach { match ->
            appendText(html.substring(cursor, match.range.first))
            cursor = match.range.last + 1

            val isClosing = match.groupValues[1] == "/"
            val tagName = match.groupValues[2].lowercase()
            val attributes = match.groupValues[3]
            when {
                tagName == "br" -> appendText("\n")
                isClosing -> {
                    val index = styleStack.indexOfLast { it.tagName == tagName }
                    if (index >= 0) {
                        while (styleStack.size > index) styleStack.removeLast()
                    }
                }
                attributes.trimEnd().endsWith("/") -> Unit
                else -> styleStack.addLast(StackEntry(tagName, currentStyle().merge(tagName, attributes)))
            }
        }
        appendText(html.substring(cursor))
        return runs
    }

    fun plainText(html: String?): String = parse(html).joinToString(separator = "") { it.text }

    private fun SDTextRun.merge(tagName: String, attributes: String): SDTextRun {
        var result = this
        if (tagName == "b" || tagName == "strong") {
            result = result.copy(fontWeight = BOLD_WEIGHT)
        }
        COLOR_ATTRIBUTE_REGEX.find(attributes)?.let { result = result.copy(color = it.groupValues[1].trim()) }
        val style = STYLE_ATTRIBUTE_REGEX.find(attributes)?.groupValues?.get(1) ?: return result
        style.split(';').forEach { declaration ->
            val key = declaration.substringBefore(':', "").trim().lowercase()
            val value = declaration.substringAfter(':', "").trim()
            when (key) {
                "font-size" -> value.removeSuffix("px").trim().toFloatOrNull()?.let { result = result.copy(fontSize = it) }
                "font-weight" -> parseWeight(value)?.let { result = result.copy(fontWeight = it) }
                "color" -> if (value.isNotEmpty()) result = result.copy(color = value)
            }
        }
        return result
    }

    private fun parseWeight(value: String): Int? = when (value.lowercase()) {
        "bold", "bolder" -> BOLD_WEIGHT
        "normal" -> NORMAL_WEIGHT
        else -> value.toIntOrNull()
    }

    private fun decodeEntities(text: String): String = text
        .replace(DECIMAL_ENTITY_REGEX) { it.groupValues[1].toIntOrNull()?.toCodePointString() ?: it.value }
        .replace(HEX_ENTITY_REGEX) { it.groupValues[1].toIntOrNull(16)?.toCodePointString() ?: it.value }
        .replace("&nbsp;", " ")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&amp;", "&")

    private fun Int.toCodePointString(): String? = runCatching { String(Character.toChars(this)) }.getOrNull()

    private data class StackEntry(val tagName: String, val style: SDTextRun)

    private const val BOLD_WEIGHT = 700
    private const val NORMAL_WEIGHT = 400
    private val TAG_REGEX = Regex("<(/?)([a-zA-Z][a-zA-Z0-9]*)([^>]*)>")
    private val STYLE_ATTRIBUTE_REGEX = Regex("style\\s*=\\s*[\"']([^\"']*)[\"']", RegexOption.IGNORE_CASE)
    private val COLOR_ATTRIBUTE_REGEX = Regex("\\scolor\\s*=\\s*[\"']([^\"']*)[\"']", RegexOption.IGNORE_CASE)
    private val DECIMAL_ENTITY_REGEX = Regex("&#(\\d+);")
    private val HEX_ENTITY_REGEX = Regex("&#[xX]([0-9a-fA-F]+);")
}
