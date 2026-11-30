package com.joel.dilo.vocabulary

import com.joel.dilo.suggestion.Lexicon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class VocabularyRepositoryTest {

    private val repository = VocabularyRepository { File("src/main/assets/vocabulario.txt").readLines(Charsets.UTF_8) }

    @Test
    fun loadsEveryCategoryWithWords() {
        val ids = repository.categories.map { it.id }
        assertTrue(ids.containsAll(listOf("social", "personas", "acciones", "sentir", "cuerpo", "comida", "cosas", "lugares", "tiempo", "preguntas")))
        assertTrue(repository.categories.all { it.entries.isNotEmpty() && it.name.isNotBlank() && it.emoji.isNotBlank() })
    }

    @Test
    fun everyWordHasEmojiAndNoFillers() {
        val entries = repository.categories.flatMap { it.entries }
        assertTrue(entries.filter { it.emoji == null }.toString(), entries.all { it.emoji != null })
        assertTrue(entries.none { Lexicon.isFiller(it.text) })
    }

    @Test
    fun keepsMultiWordExpressionsAndCategory() {
        val social = repository.categories.first { it.id == "social" }.entries.map { it.text }
        assertTrue(social.contains("por favor"))
        assertEquals("💧", repository.emojiFor("Agua"))
        assertEquals("comida", repository.categoryOf("agua"))
        assertTrue("no entiendo" !in repository.singleWords)
    }

    @Test
    fun parsesFormat() {
        val categories = VocabularyRepository.parse(listOf("# comentario", "@a | Uno | 1", "hola | 👋", "sin emoji", "@b | Dos"))
        assertEquals(2, categories.size)
        assertEquals(listOf(VocabularyEntry("hola", "👋"), VocabularyEntry("sin emoji", null)), categories[0].entries)
        assertEquals("", categories[1].emoji)
    }
}
