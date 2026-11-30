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
    fun alwaysReturnsFullBoardWithoutPunctuation() {
        listOf("", "Quiero", "Quiero ir", "Tengo hambre,", "Palabrainventada", "Mi abuela").forEach { text ->
            val words = suggest(text)
            assertEquals(text, SuggestionRequest.DEFAULT_LIMIT, words.size)
            assertEquals(text, words.size, words.distinct().size)
            assertTrue(text, words.all(Tokenizer::isWord))
        }
    }

    @Test
    fun neverSuggestsFillerWords() {
        listOf("", "Quiero", "Quiero ir", "Tengo", "Estoy", "Necesito ir al", "Voy a la").forEach { text ->
            val words = suggest(text)
            assertTrue("Relleno tras «$text»: $words", words.none(Lexicon::isFiller))
        }
    }

    @Test
    fun everyCorpusWordHasEmoji() {
        val missing = File("src/main/assets/corpus.txt").readLines(Charsets.UTF_8)
            .filterNot { it.startsWith("#") }
            .flatMap(Tokenizer::tokenize)
            .filter { Tokenizer.isWord(it) && !Lexicon.isFiller(it) && vocabulary.emojiFor(it) == null }
            .distinct()
        assertTrue("Sin emoji: $missing", missing.isEmpty())
    }

    @Test
    fun sentenceStartOffersCoreWords() {
        assertSuggests("", listOf("hola", "quiero", "necesito", "tengo", "estoy", "voy", "no", "sí", "duele", "puedo"), minimum = 8)
    }

    @Test
    fun afterQuieroComesActions() {
        assertSuggests("Quiero", listOf("comer", "beber", "ir", "dormir", "jugar", "hablar", "ver", "salir", "agua", "más"), minimum = 9)
    }

    @Test
    fun afterIrComesPlacesDirectly() {
        assertSuggests("Quiero ir", listOf("casa", "baño", "parque", "colegio", "médico", "tienda"))
    }

    @Test
    fun articlesInContextAreIgnored() {
        assertEquals(suggest("Quiero ir"), suggest("Quiero ir a la"))
    }

    @Test
    fun afterTengoComesSensations() {
        assertSuggests("Tengo", listOf("hambre", "sed", "sueño", "frío", "calor", "dolor", "miedo"))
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
    fun keywordSentencesCanBeBuiltFromSuggestions() {
        listOf("quiero ir casa", "quiero beber agua", "tengo dolor cabeza", "duele barriga", "necesito ayuda").forEach { target ->
            var text = ""
            target.split(" ").forEach { word ->
                val words = suggest(text)
                assertTrue("«$word» tras «$text»: $words", word in words)
                text = "$text $word".trim()
            }
        }
    }

    @Test
    fun prefixFiltersIgnoringAccents() {
        assertEquals("comida", suggest("Quiero comprar", "com").first())
        assertTrue(suggest("", "manan").contains("mañana"))
    }
}
