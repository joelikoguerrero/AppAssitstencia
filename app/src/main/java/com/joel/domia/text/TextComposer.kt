package com.joel.domia.text

object TextComposer {
    private val sentenceEndChars = setOf('.', '!', '?', '…', '\n')
    private val softPunctuation = setOf(',', ';', ':')
    private val lastToken = Regex("""[ \t]*([\p{L}\p{N}²ºª]+|[^\s\p{L}\p{N}])$""")
    private val trailingWord = Regex("""[\p{L}\p{N}²ºª]+$""")
    private val word = Regex("""[\p{L}\p{N}²ºª]+""")

    const val NEW_LINE = "\n"

    fun isSentenceStart(text: String): Boolean {
        val base = text.trimEnd(' ', '\t')
        return base.isEmpty() || base.last() in sentenceEndChars
    }

    fun appendWord(text: String, value: String): String {
        val clean = value.trim().replace(Regex("""\s+"""), " ")
        if (clean.isEmpty()) return text
        val formatted = if (isSentenceStart(text)) clean.capitalizeFirst() else clean
        val base = text.trimEnd(' ', '\t')
        return when {
            base.isEmpty() || base.endsWith('\n') -> base + formatted
            else -> "$base $formatted"
        }
    }

    fun appendPunctuation(text: String, mark: String): String {
        val base = text.trimEnd(' ', '\t')
        if (base.isEmpty()) return text
        if (mark == NEW_LINE) return if (base.endsWith('\n')) base else base + NEW_LINE
        if (base.endsWith('\n')) return base
        val last = base.last()
        return when {
            last in softPunctuation -> base.dropLast(1) + mark
            last in sentenceEndChars -> base
            else -> base + mark
        }
    }

    fun removeLastToken(text: String): String {
        val base = text.trimEnd(' ', '\t')
        if (base.isEmpty()) return ""
        if (base.endsWith('\n')) return base.dropLast(1)
        val match = lastToken.find(base) ?: return base.dropLast(1)
        return base.substring(0, match.range.first)
    }

    fun contextTokens(text: String): List<String> {
        val tokens = Tokenizer.tokenize(text)
        val start = tokens.indexOfLast(Tokenizer::isSentenceEnd) + 1
        return tokens.drop(start)
    }

    fun trailingWordRange(text: String): IntRange? = trailingWord.find(text)?.range

    fun wordCount(text: String): Int = word.findAll(text).count()

    fun String.capitalizeFirst(): String = replaceFirstChar { it.titlecase() }
}
