package com.joel.dilo.history

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhraseHistoryTest {

    private class MemoryStore(var lines: List<String> = emptyList()) : HistoryStore {
        override fun load() = lines
        override fun save(lines: List<String>) {
            this.lines = lines
        }
    }

    @Test
    fun newestFirstAndPersisted() {
        val store = MemoryStore()
        val history = PhraseHistory(store)
        history.add(listOf("quiero", "agua"), 1)
        history.add(listOf("hola"), 2)
        assertEquals(listOf(listOf("hola"), listOf("quiero", "agua")), history.entries.map { it.words })
        assertEquals(history.entries, PhraseHistory(store).load())
    }

    @Test
    fun repeatedPhraseMovesToTop() {
        val history = PhraseHistory(MemoryStore())
        history.add(listOf("quiero", "agua"), 1)
        history.add(listOf("hola"), 2)
        history.add(listOf("quiero", "agua"), 3)
        assertEquals(2, history.entries.size)
        assertEquals(HistoryEntry(listOf("quiero", "agua"), 3), history.entries.first())
    }

    @Test
    fun keepsLimit() {
        val history = PhraseHistory(MemoryStore(), limit = 3)
        (1..5).forEach { history.add(listOf("palabra$it"), it.toLong()) }
        assertEquals(listOf("palabra5", "palabra4", "palabra3"), history.entries.map { it.words.single() })
    }

    @Test
    fun removeAndClear() {
        val history = PhraseHistory(MemoryStore())
        history.add(listOf("hola"), 1)
        history.add(listOf("adiós"), 2)
        history.remove(history.entries.first())
        assertEquals(listOf(listOf("hola")), history.entries.map { it.words })
        assertTrue(history.clear().isEmpty())
    }

    @Test
    fun keepsMultiWordButtonsAndSkipsBrokenLines() {
        val entry = HistoryEntry(listOf("por favor", "agua"), 42)
        assertEquals(entry, PhraseHistory.decode(PhraseHistory.encode(entry)))
        assertNull(PhraseHistory.decode("abc\thola"))
        assertNull(PhraseHistory.decode("12"))
        assertTrue(PhraseHistory(MemoryStore(listOf("basura", "5\thola"))).load().size == 1)
    }
}
