package com.joel.domia.suggestion

import com.joel.domia.text.TextComposer
import com.joel.domia.text.Tokenizer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LocalSuggestionEngineTest {

    private val engine = LocalSuggestionEngine(
        CorpusSource { File("src/main/assets/corpus_inmobiliario.txt").readLines(Charsets.UTF_8) },
    )

    private fun suggest(text: String, prefix: String = "") = runBlocking {
        engine.suggest(SuggestionRequest(TextComposer.contextTokens(text), prefix)).map { it.word }
    }

    @Test
    fun alwaysReturnsTenWordsWithoutPunctuation() {
        listOf("", "Casa", "Casa con", "Casa con jardín,", "Palabrainventada").forEach { text ->
            val words = suggest(text)
            assertEquals(text, 10, words.size)
            assertEquals(text, words.size, words.distinct().size)
            assertTrue(text, words.all(Tokenizer::isWord))
        }
    }

    @Test
    fun sentenceStartOffersPropertyTypes() {
        val words = suggest("")
        assertTrue(words.toString(), words.containsAll(listOf("casa", "piso")))
    }

    @Test
    fun suggestionsFollowContext() {
        assertTrue(suggest("Casa").contains("con"))
        assertTrue(suggest("Casa con").contains("jardín"))
        assertTrue(suggest("La vivienda dispone").first() == "de")
    }

    @Test
    fun exampleSentenceCanBeBuiltFromSuggestions() {
        val target = "Casa con jardín privado, situada en una zona tranquila, cerca de todos los servicios."
        var text = ""
        Tokenizer.tokenize(target).forEach { token ->
            text = if (Tokenizer.isWord(token)) {
                val words = suggest(text)
                assertTrue("«$token» tras «$text»: $words", token in words)
                TextComposer.appendWord(text, token)
            } else {
                TextComposer.appendPunctuation(text, token)
            }
        }
        assertEquals(target, text)
    }

    @Test
    fun prefixFiltersIgnoringAccents() {
        val words = suggest("Casa con", "jar")
        assertEquals("jardín", words.first())
        assertTrue(suggest("", "atic").contains("ático"))
    }
}
