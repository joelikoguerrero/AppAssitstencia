package com.joel.dilo.vocabulary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class VocabularyRepositoryTest {

    private val repository = VocabularyRepository { File("src/main/assets/vocabulario.txt").readLines(Charsets.UTF_8) }

    @Test
    fun loadsEveryCategoryWithWords() {
        val ids = repository.categories.map { it.id }
        assertTrue(ids.containsAll(listOf("personas", "necesidades", "comida", "emociones", "acciones", "lugares", "tiempo", "frases")))
        assertTrue(repository.categories.all { it.entries.isNotEmpty() && it.name.isNotBlank() })
    }

    @Test
    fun keepsMultiWordExpressionsAndEmoji() {
        val phrases = repository.categories.first { it.id == "frases" }.entries.map { it.text }
        assertTrue(phrases.contains("quiero decir algo"))
        assertEquals("💧", repository.emojiFor("Agua"))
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
