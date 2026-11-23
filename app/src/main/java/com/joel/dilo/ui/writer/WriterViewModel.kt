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
import com.joel.dilo.speech.AndroidSpeaker
import com.joel.dilo.speech.Speaker
import com.joel.dilo.speech.SpeechState
import com.joel.dilo.suggestion.LocalSuggestionEngine
import com.joel.dilo.suggestion.SuggestionEngine
import com.joel.dilo.suggestion.SuggestionRequest
import com.joel.dilo.text.TextComposer
import com.joel.dilo.text.TextComposer.capitalizeFirst
import com.joel.dilo.text.Tokenizer
import com.joel.dilo.vocabulary.Category
import com.joel.dilo.vocabulary.VocabularyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WordChoice(val text: String, val emoji: String?)

data class WriterUiState(
    val text: String = "",
    val input: String = "",
    val suggestions: List<WordChoice> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isEditing: Boolean = false,
    val sentenceStart: Boolean = true,
    val contextWord: String? = null,
    val speech: SpeechState = SpeechState.Preparing,
) {
    val hasText: Boolean get() = text.isNotBlank()
    val wordCount: Int get() = TextComposer.wordCount(text)
}

class WriterViewModel(
    private val engine: SuggestionEngine,
    private val vocabulary: VocabularyRepository,
    private val speaker: Speaker,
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
        }
        refreshSuggestions()
    }

    fun pick(choice: WordChoice) = addText(choice.text)

    fun addText(value: String) = updateText(TextComposer.appendWord(state.text, value), clearInput = true)

    fun onInputChange(value: String) {
        when {
            value.isBlank() -> state = state.copy(input = "")
            value.endsWith(' ') -> commitInput(value)
            else -> state = state.copy(input = value)
        }
        refreshSuggestions()
    }

    fun submitInput() = commitInput(state.input)

    fun punctuate(mark: String) = updateText(TextComposer.appendPunctuation(state.text, mark))

    fun undo() = updateText(TextComposer.removeLastToken(state.text))

    fun clear(): String {
        val previous = state.text
        speaker.stop()
        updateText("", clearInput = true)
        return previous
    }

    fun restore(text: String) = updateText(text)

    fun startEditing() {
        state = state.copy(isEditing = true)
    }

    fun onTextEdited(text: String) {
        state = state.copy(text = text)
    }

    fun finishEditing() {
        state = state.copy(isEditing = false, text = state.text.trimEnd(' ', '\t'))
        refreshSuggestions()
    }

    fun toggleSpeech(): SpeechState {
        val speech = speaker.state.value
        when (speech) {
            SpeechState.Speaking -> speaker.stop()
            SpeechState.Ready -> if (state.hasText) speaker.speak(state.text)
            else -> Unit
        }
        return speech
    }

    override fun onCleared() {
        speaker.release()
    }

    private fun commitInput(raw: String) {
        if (raw.isBlank()) {
            state = state.copy(input = "")
            return
        }
        updateText(TextComposer.appendWord(state.text, raw), clearInput = true)
    }

    private fun updateText(text: String, clearInput: Boolean = false) {
        state = state.copy(
            text = text,
            input = if (clearInput) "" else state.input,
            isEditing = false,
        )
        refreshSuggestions()
    }

    private fun refreshSuggestions() {
        val text = state.text
        val prefix = state.input.trim()
        suggestionJob?.cancel()
        suggestionJob = viewModelScope.launch {
            val context = TextComposer.contextTokens(text)
            val sentenceStart = TextComposer.isSentenceStart(text)
            val choices = withContext(Dispatchers.Default) {
                engine.suggest(SuggestionRequest(context = context, prefix = prefix)).map {
                    WordChoice(
                        text = if (sentenceStart) it.word.capitalizeFirst() else it.word,
                        emoji = vocabulary.emojiFor(it.word),
                    )
                }
            }
            state = state.copy(
                suggestions = choices,
                sentenceStart = sentenceStart,
                contextWord = context.lastOrNull(Tokenizer::isWord),
            )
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
                )
            }
        }
    }
}
