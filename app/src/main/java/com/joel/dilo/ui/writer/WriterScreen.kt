package com.joel.dilo.ui.writer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joel.dilo.R
import com.joel.dilo.speech.SpeechProblem
import com.joel.dilo.speech.SpeechState
import com.joel.dilo.ui.history.HistoryActions
import com.joel.dilo.ui.history.HistoryScreen
import kotlinx.coroutines.launch

class WriterActions(
    val onPick: (WordChoice) -> Unit,
    val onRemove: (Int) -> Unit,
    val onSelectCategory: (String?) -> Unit,
    val onInputChange: (String) -> Unit,
    val onSubmitInput: () -> Unit,
    val onUndo: () -> Unit,
    val onClear: () -> Unit,
    val onSpeak: () -> Unit,
    val onOpenHistory: () -> Unit,
)

@Composable
fun WriterRoute(viewModel: WriterViewModel = viewModel(factory = WriterViewModel.Factory)) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showHistory by rememberSaveable { mutableStateOf(false) }

    fun notify(message: String, action: String? = null, onAction: () -> Unit = {}) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val duration = if (action == null) SnackbarDuration.Short else SnackbarDuration.Long
            if (snackbar.showSnackbar(message, action, duration = duration) == SnackbarResult.ActionPerformed) onAction()
        }
    }

    val actions = remember(viewModel) {
        WriterActions(
            onPick = viewModel::pick,
            onRemove = viewModel::removeAt,
            onSelectCategory = viewModel::selectCategory,
            onInputChange = viewModel::onInputChange,
            onSubmitInput = viewModel::submitInput,
            onUndo = viewModel::undo,
            onClear = {
                val previous = viewModel.clear()
                notify(context.getString(R.string.cleared), context.getString(R.string.restore)) { viewModel.restore(previous) }
            },
            onSpeak = {
                if (!viewModel.state.hasText && viewModel.state.speech != SpeechState.Speaking) {
                    notify(context.getString(R.string.speak_empty))
                } else {
                    speechProblem(viewModel.toggleSpeech())?.let { notify(context.getString(it)) }
                }
            },
            onOpenHistory = { showHistory = true },
        )
    }

    val historyActions = remember(viewModel) {
        HistoryActions(
            onBack = { showHistory = false },
            onUse = {
                viewModel.useSaved(it)
                showHistory = false
            },
            onSpeak = { saved -> speechProblem(viewModel.speakSaved(saved))?.let { notify(context.getString(it)) } },
            onRemove = viewModel::removeSaved,
            onClear = viewModel::clearHistory,
        )
    }

    BackHandler(enabled = showHistory) { showHistory = false }

    AnimatedContent(
        targetState = showHistory,
        transitionSpec = {
            val direction = if (targetState) 1 else -1
            (slideInHorizontally { it * direction / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it * direction / 4 } + fadeOut())
        },
        label = "screen",
    ) { history ->
        if (history) {
            HistoryScreen(viewModel.state.history, historyActions, snackbar)
        } else {
            WriterScreen(state = viewModel.state, actions = actions, snackbarHostState = snackbar)
        }
    }
}

private fun speechProblem(speech: SpeechState): Int? = when (speech) {
    SpeechState.Preparing -> R.string.speak_preparing
    is SpeechState.Unavailable -> if (speech.problem == SpeechProblem.NO_ENGINE) R.string.speak_no_engine else R.string.speak_no_voice
    else -> null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WriterScreen(state: WriterUiState, actions: WriterActions, snackbarHostState: SnackbarHostState) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            val typing = WindowInsets.isImeVisible
            if (maxWidth >= 720.dp) WideLayout(state, actions) else CompactLayout(state, actions, typing)
        }
    }
}

@Composable
private fun CompactLayout(state: WriterUiState, actions: WriterActions, typing: Boolean) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        AnimatedVisibility(
            visible = !typing,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Header(actions.onOpenHistory, Modifier.padding(top = 8.dp, bottom = 12.dp))
        }
        PhraseCard(state, actions, Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        SuggestionPanel(state, actions.onPick, actions.onSelectCategory, Modifier.weight(1f))
        Spacer(Modifier.height(8.dp))
        WordInput(state.input, actions.onInputChange, actions.onSubmitInput, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun WideLayout(state: WriterUiState, actions: WriterActions) {
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        Column(Modifier.weight(0.9f)) {
            Header(actions.onOpenHistory, Modifier.padding(top = 20.dp, bottom = 20.dp))
            PhraseCard(state, actions, Modifier.fillMaxWidth())
            Spacer(Modifier.weight(1f))
            WordInput(state.input, actions.onInputChange, actions.onSubmitInput, Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
        }
        SuggestionPanel(
            state = state,
            onPick = actions.onPick,
            onSelectCategory = actions.onSelectCategory,
            modifier = Modifier
                .weight(1.3f)
                .padding(top = 24.dp),
        )
    }
}

@Composable
private fun Header(onOpenHistory: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_mark),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FilledTonalIconButton(onClick = onOpenHistory, modifier = Modifier.size(52.dp)) {
            Icon(Icons.Rounded.History, contentDescription = stringResource(R.string.history), modifier = Modifier.size(28.dp))
        }
    }
}
