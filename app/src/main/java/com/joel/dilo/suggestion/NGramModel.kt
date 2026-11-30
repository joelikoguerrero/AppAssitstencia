package com.joel.dilo.suggestion

import com.joel.dilo.text.Tokenizer

class NGramModel private constructor(
    private val unigrams: Map<String, Int>,
    private val bigrams: Map<String, Map<String, Int>>,
    private val trigrams: Map<Pair<String, String>, Map<String, Int>>,
) {
    private val totalWords = unigrams.values.sum().coerceAtLeast(1)

    val vocabulary: List<String> = unigrams.entries
        .filter { Tokenizer.isWord(it.key) }
        .sortedByDescending { it.value }
        .map { it.key }

    fun probability(word: String): Double = (unigrams[word] ?: 0).toDouble() / totalWords

    fun followers(previous: String): Map<String, Double> = normalized(bigrams[previous])

    fun followers(beforePrevious: String, previous: String): Map<String, Double> =
        normalized(trigrams[beforePrevious to previous])

    private fun normalized(counts: Map<String, Int>?): Map<String, Double> {
        if (counts.isNullOrEmpty()) return emptyMap()
        val total = counts.values.sum().toDouble()
        return counts.mapValues { it.value / total }
    }

    companion object {
        const val START = "<s>"

        fun build(
            lines: List<String>,
            extraWords: Collection<String> = emptyList(),
            skip: (String) -> Boolean = { false },
        ): NGramModel {
            val unigrams = HashMap<String, Int>()
            val bigrams = HashMap<String, HashMap<String, Int>>()
            val trigrams = HashMap<Pair<String, String>, HashMap<String, Int>>()

            lines.asSequence()
                .map(String::trim)
                .filter { it.isNotEmpty() && !it.startsWith("#") }
                .forEach { line ->
                    var beforePrevious = START
                    var previous = START
                    Tokenizer.tokenize(line).filterNot(skip).forEach { token ->
                        if (previous == START) unigrams.putIfAbsent(token, 0) else unigrams.increment(token)
                        bigrams.getOrPut(previous) { HashMap() }.increment(token)
                        trigrams.getOrPut(beforePrevious to previous) { HashMap() }.increment(token)
                        if (Tokenizer.isSentenceEnd(token)) {
                            beforePrevious = START
                            previous = START
                        } else {
                            beforePrevious = previous
                            previous = token
                        }
                    }
                }
            extraWords.forEach { unigrams.putIfAbsent(it.lowercase(), 1) }
            return NGramModel(unigrams, bigrams, trigrams)
        }

        private fun HashMap<String, Int>.increment(key: String) {
            this[key] = (this[key] ?: 0) + 1
        }
    }
}
