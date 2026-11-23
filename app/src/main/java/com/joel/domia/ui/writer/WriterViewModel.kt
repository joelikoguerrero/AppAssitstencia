package com.joel.domia.ui.writer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.joel.domia.suggestion.AssetCorpusSource
import com.joel.domia.suggestion.LocalSuggestionEngine
import com.joel.domia.suggestion.Suggestion
import com.joel.domia.suggestion.SuggestionEngine
import com.joel.domia.suggestion.SuggestionRequest
import com.joel.domia.text.TextComposer
import com.joel.domia.text.TextComposer.capitalizeFirst
import com.joel.domia.text.Tokenizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class WriterUiState(
    val text: String = "",
    val input: String = "",
    val suggestions: List<Suggestion> = emptyList(),
    val isEditing: Boolean = false,
    val sentenceStart: Boolean = true,
    val contextWord: String? = null,
) {
    val hasText: Boolean get() = text.isNotBlank()
    val wordCount: Int get() = TextComposer.wordCount(text)
}

class WriterViewModel(private val engine: SuggestionEngine) : ViewModel() {

    var state by mutableStateOf(WriterUiState())
        private set

    private var suggestionJob: Job? = null

    init {
        refreshSuggestions()
    }

    fun pick(suggestion: Suggestion) = updateText(TextComposer.appendWord(state.text, suggestion.word), clearInput = true)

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
            val result = engine.suggest(SuggestionRequest(context = context, prefix = prefix))
            state = state.copy(
                suggestions = if (sentenceStart) result.map { it.copy(word = it.word.capitalizeFirst()) } else result,
                sentenceStart = sentenceStart,
                contextWord = context.lastOrNull(Tokenizer::isWord),
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                WriterViewModel(LocalSuggestionEngine(AssetCorpusSource(application)))
            }
        }
    }
}
