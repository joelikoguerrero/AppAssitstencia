package com.joel.dilo.vocabulary

import com.joel.dilo.data.TextSource
import com.joel.dilo.text.Tokenizer

data class VocabularyEntry(val text: String, val emoji: String?)

data class Category(val id: String, val name: String, val emoji: String, val entries: List<VocabularyEntry>)

class VocabularyRepository(source: TextSource) {

    val categories: List<Category> by lazy { parse(source.lines()) }

    private val emojiByWord: Map<String, String> by lazy {
        buildMap {
            categories.flatMap { it.entries }.forEach { entry ->
                if (entry.emoji != null) putIfAbsent(entry.text.lowercase(), entry.emoji)
            }
        }
    }

    private val categoryByWord: Map<String, String> by lazy {
        buildMap {
            categories.forEach { category ->
                category.entries.forEach { putIfAbsent(it.text.lowercase(), category.id) }
            }
        }
    }

    val singleWords: List<String> by lazy {
        categories.flatMap { it.entries }
            .map { it.text.lowercase() }
            .filter { Tokenizer.tokenize(it).size == 1 }
            .distinct()
    }

    fun emojiFor(word: String): String? = emojiByWord[word.lowercase()]

    fun categoryOf(word: String): String? = categoryByWord[word.lowercase()]

    companion object {
        private const val SEPARATOR = "|"

        fun parse(lines: List<String>): List<Category> {
            val categories = mutableListOf<Category>()
            lines.map(String::trim)
                .filter { it.isNotEmpty() && !it.startsWith("#") }
                .forEach { line ->
                    val parts = line.split(SEPARATOR).map(String::trim)
                    if (line.startsWith("@")) {
                        categories += Category(
                            id = parts[0].removePrefix("@"),
                            name = parts.getOrElse(1) { parts[0] },
                            emoji = parts.getOrElse(2) { "" },
                            entries = emptyList(),
                        )
                    } else if (categories.isNotEmpty()) {
                        val entry = VocabularyEntry(parts[0], parts.getOrNull(1)?.takeIf(String::isNotEmpty))
                        val last = categories.removeAt(categories.lastIndex)
                        categories += last.copy(entries = last.entries + entry)
                    }
                }
            return categories
        }
    }
}
