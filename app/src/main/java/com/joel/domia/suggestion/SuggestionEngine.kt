package com.joel.domia.suggestion

enum class WordKind { NOUN, ADJECTIVE, VERB, LINK }

data class Suggestion(val word: String, val kind: WordKind)

data class SuggestionRequest(
    val context: List<String>,
    val prefix: String = "",
    val limit: Int = DEFAULT_LIMIT,
) {
    companion object {
        const val DEFAULT_LIMIT = 10
    }
}

interface SuggestionEngine {
    suspend fun suggest(request: SuggestionRequest): List<Suggestion>
}

fun interface CorpusSource {
    fun lines(): List<String>
}
