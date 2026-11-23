package com.joel.dilo.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class AndroidSpeaker(context: Context) : Speaker {

    private val _state = MutableStateFlow<SpeechState>(SpeechState.Preparing)
    override val state: StateFlow<SpeechState> = _state.asStateFlow()

    private lateinit var engine: TextToSpeech

    init {
        engine = TextToSpeech(context.applicationContext) { status -> onInit(status) }
    }

    private fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS || !::engine.isInitialized) {
            _state.value = SpeechState.Unavailable(SpeechProblem.NO_ENGINE)
            return
        }
        val locale = candidateLocales().firstOrNull { engine.setLanguage(it) >= TextToSpeech.LANG_AVAILABLE }
        if (locale == null) {
            _state.value = SpeechState.Unavailable(SpeechProblem.NO_VOICE)
            return
        }
        engine.setSpeechRate(SPEECH_RATE)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.value = SpeechState.Speaking
            }

            override fun onDone(utteranceId: String?) {
                _state.value = SpeechState.Ready
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = SpeechState.Ready
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                _state.value = SpeechState.Ready
            }
        })
        _state.value = SpeechState.Ready
    }

    private fun candidateLocales(): List<Locale> {
        val device = Locale.getDefault()
        val spanish = listOf(device, Locale.forLanguageTag("es-ES"), Locale.forLanguageTag("es-US"), Locale.forLanguageTag("es"))
            .filter { it.language == "es" }
        return (spanish + device).distinct()
    }

    override fun speak(text: String) {
        if (_state.value !is SpeechState.Ready && _state.value !is SpeechState.Speaking) return
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    override fun stop() {
        if (::engine.isInitialized) engine.stop()
        if (_state.value == SpeechState.Speaking) _state.value = SpeechState.Ready
    }

    override fun release() {
        if (::engine.isInitialized) {
            engine.stop()
            engine.shutdown()
        }
    }

    private companion object {
        const val UTTERANCE_ID = "dilo-phrase"
        const val SPEECH_RATE = 0.9f
    }
}
