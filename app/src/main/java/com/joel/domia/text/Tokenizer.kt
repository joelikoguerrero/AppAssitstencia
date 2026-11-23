package com.joel.domia.text

import java.text.Normalizer

object Tokenizer {
    private val tokenPattern = Regex("""[\p{L}\p{N}²ºª]+|\n|[^\s\p{L}\p{N}]""")
    private val diacritics = Regex("""\p{Mn}+""")
    private val sentenceEnds = setOf(".", "!", "?", "…", "\n")

    fun tokenize(text: String): List<String> =
        tokenPattern.findAll(text).map { it.value.lowercase() }.toList()

    fun isWord(token: String): Boolean = token.firstOrNull()?.isLetterOrDigit() == true

    fun isSentenceEnd(token: String): Boolean = token in sentenceEnds

    fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD).replace(diacritics, "")
}
