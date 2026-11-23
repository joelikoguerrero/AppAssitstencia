package com.joel.dilo.speech

import kotlinx.coroutines.flow.StateFlow

enum class SpeechProblem { NO_ENGINE, NO_VOICE }

sealed interface SpeechState {
    data object Preparing : SpeechState
    data object Ready : SpeechState
    data object Speaking : SpeechState
    data class Unavailable(val problem: SpeechProblem) : SpeechState
}

interface Speaker {
    val state: StateFlow<SpeechState>
    fun speak(text: String)
    fun stop()
    fun release()
}
