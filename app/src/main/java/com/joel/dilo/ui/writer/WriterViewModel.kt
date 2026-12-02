package com.joel.dilo.ui.writer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.joel.dilo.data.AssetTextSource
import com.joel.dilo.history.FileHistoryStore
import com.joel.dilo.history.HistoryEntry
import com.joel.dilo.history.PhraseHistory
import com.joel.dilo.speech.AndroidSpeaker
import com.joel.dilo.speech.Speaker
import com.joel.dilo.speech.SpeechState
import com.joel.dilo.suggestion.LocalSuggestionEngine
import com.joel.dilo.suggestion.SuggestionEngine
import com.joel.dilo.suggestion.SuggestionRequest
import com.joel.dilo.text.TextComposer.capitalizeFirst
import com.joel.dilo.text.Tokenizer
import com.joel.dilo.vocabulary.Category
import com.joel.dilo.vocabulary.VocabularyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class WordChoice(val text: String, val emoji: String?, val category: String?)

data class SavedPhrase(val entry: HistoryEntry, val words: List<WordChoice>) {
    val text: String get() = entry.words.joinToString(" ").capitalizeFirst()
}

data class WriterUiState(
    val phrase: List<WordChoice> = emptyList(),
    val input: String = "",
    val suggestions: List<WordChoice> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategory: String? = null,
    val speech: SpeechState = SpeechState.Preparing,
    val history: List<SavedPhrase> = emptyList(),
) {
    val hasText: Boolean get() = phrase.isNotEmpty()
    val spokenText: String get() = phrase.joinToString(" ") { it.text }.capitalizeFirst()
    val contextWord: String? get() = phrase.lastOrNull()?.text
}

class WriterViewModel(
    private val engine: SuggestionEngine,
    private val vocabulary: VocabularyRepository,
    private val speaker: Speaker,
    private val history: PhraseHistory,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    var state by mutableStateOf(WriterUiState())
        private set

    private var suggestionJob: Job? = null

    init {
        viewModelScope.launch {
            speaker.state.collect { state = state.copy(speech = it) }
        }
        viewModelScope.launch {
            val categories = withContext(Dispatchers.IO) { vocabulary.categories }
            state = state.copy(categories = categories)
            val saved = withContext(historyDispatcher) { history.load() }
            showHistory(saved)
        }
        refreshSuggestions()
    }

    fun pick(choice: WordChoice) = updatePhrase(state.phrase + choice)

    fun pickText(value: String) {
        val clean = value.trim().lowercase().replace(Regex("""\s+"""), " ")
        if (clean.isNotEmpty()) pick(choiceFor(clean))
    }

    fun onInputChange(value: String) {
        when {
            value.isBlank() -> state = state.copy(input = "")
            value.endsWith(' ') -> return pickText(value)
            else -> state = state.copy(input = value, selectedCategory = null)
        }
        refreshSuggestions()
    }

    fun submitInput() = pickText(state.input)

    fun selectCategory(id: String?) {
        state = state.copy(selectedCategory = id)
    }

    fun undo() = updatePhrase(state.phrase.dropLast(1))

    fun removeAt(index: Int) = updatePhrase(state.phrase.filterIndexed { i, _ -> i != index })

    fun clear(): List<WordChoice> {
        val previous = state.phrase
        speaker.stop()
        updatePhrase(emptyList())
        return previous
    }

    fun restore(phrase: List<WordChoice>) = updatePhrase(phrase)

    fun toggleSpeech(): SpeechState {
        val speech = speaker.state.value
        when (speech) {
            SpeechState.Speaking -> speaker.stop()
            SpeechState.Ready -> if (state.hasText) {
                speaker.speak(state.spokenText)
                record(state.phrase.map { it.text })
            }
            else -> Unit
        }
        return speech
    }

    fun speakSaved(saved: SavedPhrase): SpeechState {
        val speech = speaker.state.value
        if (speech == SpeechState.Ready || speech == SpeechState.Speaking) {
            speaker.speak(saved.text)
            record(saved.entry.words)
        }
        return speech
    }

    fun useSaved(saved: SavedPhrase) = updatePhrase(saved.words)

    fun removeSaved(saved: SavedPhrase) = editHistory { history.remove(saved.entry) }

    fun clearHistory() = editHistory { history.clear() }

    override fun onCleared() {
        speaker.release()
    }

    private fun record(words: List<String>) {
        val time = clock()
        editHistory { history.add(words, time) }
    }

    private fun editHistory(change: () -> List<HistoryEntry>) {
        viewModelScope.launch {
            showHistory(withContext(historyDispatcher) { change() })
        }
    }

    private fun showHistory(entries: List<HistoryEntry>) {
        state = state.copy(history = entries.map { entry -> SavedPhrase(entry, entry.words.map(::choiceFor)) })
    }

    private fun choiceFor(word: String) = WordChoice(word, vocabulary.emojiFor(word), vocabulary.categoryOf(word))

    private fun updatePhrase(phrase: List<WordChoice>) {
        state = state.copy(phrase = phrase, input = "", selectedCategory = null)
        refreshSuggestions()
    }

    private fun refreshSuggestions() {
        val context = state.phrase.flatMap { Tokenizer.tokenize(it.text) }
        val prefix = state.input.trim()
        suggestionJob?.cancel()
        suggestionJob = viewModelScope.launch {
            val choices = withContext(Dispatchers.Default) {
                engine.suggest(SuggestionRequest(context = context, prefix = prefix)).map { choiceFor(it.word) }
            }
            state = state.copy(suggestions = choices)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                val vocabulary = VocabularyRepository(AssetTextSource(application, "vocabulario.txt"))
                WriterViewModel(
                    engine = LocalSuggestionEngine(
                        corpus = AssetTextSource(application, "corpus.txt"),
                        extraWords = { vocabulary.singleWords },
                    ),
                    vocabulary = vocabulary,
                    speaker = AndroidSpeaker(application),
                    history = PhraseHistory(FileHistoryStore(File(application.filesDir, "historial.txt"))),
                )
            }
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        private val historyDispatcher = Dispatchers.IO.limitedParallelism(1)
    }
}
