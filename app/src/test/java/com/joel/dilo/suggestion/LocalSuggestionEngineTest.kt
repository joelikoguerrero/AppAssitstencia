package com.joel.dilo.suggestion

import com.joel.dilo.text.TextComposer
import com.joel.dilo.text.Tokenizer
import com.joel.dilo.vocabulary.VocabularyRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LocalSuggestionEngineTest {

    private val vocabulary = VocabularyRepository { File("src/main/assets/vocabulario.txt").readLines(Charsets.UTF_8) }
    private val engine = LocalSuggestionEngine(
        corpus = { File("src/main/assets/corpus.txt").readLines(Charsets.UTF_8) },
        extraWords = { vocabulary.singleWords },
    )

    private fun suggest(text: String, prefix: String = "") = runBlocking {
        engine.suggest(SuggestionRequest(TextComposer.contextTokens(text), prefix)).map { it.word }
    }

    private fun assertSuggests(text: String, expected: List<String>, minimum: Int = expected.size) {
        val words = suggest(text)
        val hits = expected.count { it in words }
        assertTrue("Tras «$text» se esperaban al menos $minimum de $expected y salió $words", hits >= minimum)
    }

    @Test
    fun alwaysReturnsTenWordsWithoutPunctuation() {
        listOf("", "Quiero", "Quiero ir", "Tengo hambre,", "Palabrainventada", "Mi abuela").forEach { text ->
            val words = suggest(text)
            assertEquals(text, 10, words.size)
            assertEquals(text, words.size, words.distinct().size)
            assertTrue(text, words.all(Tokenizer::isWord))
        }
    }

    @Test
    fun sentenceStartMatchesClientExample() {
        assertSuggests("", listOf("hola", "quiero", "necesito", "tengo", "estoy", "voy", "me", "no", "sí", "gracias"))
    }

    @Test
    fun afterQuieroComesActions() {
        assertSuggests("Quiero", listOf("comer", "beber", "ir", "dormir", "comprar", "jugar", "hablar", "descansar", "salir", "volver"), minimum = 9)
    }

    @Test
    fun afterIrComesDestinations() {
        assertSuggests("Quiero ir", listOf("a", "al", "contigo", "solo", "ahora"))
    }

    @Test
    fun afterTengoComesSensations() {
        assertSuggests("Tengo", listOf("hambre", "sed", "sueño", "frío", "calor", "dolor", "miedo", "tiempo", "que", "una"), minimum = 9)
    }

    @Test
    fun afterEstoyComesStates() {
        assertSuggests("Estoy", listOf("bien", "mal", "cansado", "feliz", "triste", "enfermo", "contento", "enfadado", "aquí", "solo"), minimum = 9)
    }

    @Test
    fun suggestionsChangeWithContext() {
        val contexts = listOf("", "Quiero", "Tengo", "Estoy", "Quiero ir").map(::suggest)
        assertEquals(contexts.size, contexts.distinct().size)
    }

    @Test
    fun exampleSentenceCanBeBuiltFromSuggestions() {
        listOf("Quiero ir a comprar comida.", "Quiero beber agua.", "Tengo dolor de cabeza.").forEach { target ->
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
    }

    @Test
    fun prefixFiltersIgnoringAccents() {
        assertEquals("comida", suggest("Quiero ir a comprar", "com").first())
        assertTrue(suggest("", "manan").contains("mañana"))
    }
}
