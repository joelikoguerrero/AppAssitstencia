package com.joel.domia.suggestion

import com.joel.domia.text.Tokenizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalSuggestionEngine(corpus: CorpusSource) : SuggestionEngine {
    private val model by lazy { NGramModel.build(corpus.lines()) }

    override suspend fun suggest(request: SuggestionRequest): List<Suggestion> =
        withContext(Dispatchers.Default) {
            rank(request).take(request.limit).map { Suggestion(it, Lexicon.kindOf(it)) }
        }

    private fun rank(request: SuggestionRequest): List<String> {
        val history = listOf(NGramModel.START, NGramModel.START) + request.context
        val beforePrevious = history[history.size - 2]
        val previous = history.last()
        val recent = request.context.takeLast(RECENT_WINDOW).toSet()
        val prefix = Tokenizer.normalize(request.prefix.trim())
        val scores = HashMap<String, Double>()

        fun offer(word: String, score: Double) {
            if (!Tokenizer.isWord(word) || word == previous) return
            if (prefix.isNotEmpty() && !Tokenizer.normalize(word).startsWith(prefix)) return
            var adjusted = if (word in recent) score * REPEAT_PENALTY else score
            if (previous == NGramModel.START && Lexicon.kindOf(word) == WordKind.LINK) adjusted *= OPENING_LINK_PENALTY
            scores.merge(word, adjusted, ::maxOf)
        }

        model.followers(beforePrevious, previous).forEach { (word, p) -> offer(word, p) }
        model.followers(previous).forEach { (word, p) -> offer(word, BACKOFF * p) }

        val expected = Lexicon.expectedAfter(previous)
        model.vocabulary
            .filter { Lexicon.kindOf(it) in expected }
            .forEach { offer(it, BACKOFF * BACKOFF * model.probability(it)) }
        model.vocabulary.forEach { offer(it, BACKOFF * BACKOFF * BACKOFF * model.probability(it)) }

        return scores.entries.sortedByDescending { it.value }.map { it.key }
    }

    private companion object {
        const val BACKOFF = 0.4
        const val REPEAT_PENALTY = 0.15
        const val RECENT_WINDOW = 4
        const val OPENING_LINK_PENALTY = 0.35
    }
}
