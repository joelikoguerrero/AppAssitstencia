package com.joel.dilo.history

import java.io.File

data class HistoryEntry(val words: List<String>, val time: Long)

interface HistoryStore {
    fun load(): List<String>
    fun save(lines: List<String>)
}

class FileHistoryStore(private val file: File) : HistoryStore {
    override fun load(): List<String> = if (file.exists()) file.readLines(Charsets.UTF_8) else emptyList()

    override fun save(lines: List<String>) = file.writeText(lines.joinToString("\n"), Charsets.UTF_8)
}

class PhraseHistory(private val store: HistoryStore, private val limit: Int = LIMIT) {

    var entries: List<HistoryEntry> = emptyList()
        private set

    fun load(): List<HistoryEntry> {
        entries = store.load().mapNotNull(::decode).sortedByDescending { it.time }.take(limit)
        return entries
    }

    fun add(words: List<String>, time: Long): List<HistoryEntry> {
        if (words.isEmpty()) return entries
        return persist(listOf(HistoryEntry(words, time)) + entries.filterNot { it.words == words })
    }

    fun remove(entry: HistoryEntry): List<HistoryEntry> = persist(entries - entry)

    fun clear(): List<HistoryEntry> = persist(emptyList())

    private fun persist(updated: List<HistoryEntry>): List<HistoryEntry> {
        entries = updated.take(limit)
        store.save(entries.map(::encode))
        return entries
    }

    companion object {
        const val LIMIT = 50
        private const val SEPARATOR = '\t'

        fun encode(entry: HistoryEntry): String = (listOf(entry.time.toString()) + entry.words).joinToString(SEPARATOR.toString())

        fun decode(line: String): HistoryEntry? {
            val parts = line.split(SEPARATOR)
            val time = parts.first().toLongOrNull() ?: return null
            val words = parts.drop(1).map(String::trim).filter(String::isNotEmpty)
            return if (words.isEmpty()) null else HistoryEntry(words, time)
        }
    }
}
