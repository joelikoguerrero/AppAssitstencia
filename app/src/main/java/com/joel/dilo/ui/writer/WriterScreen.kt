package com.joel.dilo.ui.writer

import android.content.ClipData
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joel.dilo.R
import com.joel.dilo.speech.SpeechProblem
import com.joel.dilo.speech.SpeechState
import kotlinx.coroutines.launch

class WriterActions(
    val onPick: (WordChoice) -> Unit,
    val onInputChange: (String) -> Unit,
    val onSubmitInput: () -> Unit,
    val onPunctuation: (String) -> Unit,
    val onUndo: () -> Unit,
    val onClear: () -> Unit,
    val onCopy: () -> Unit,
    val onSpeak: () -> Unit,
    val onOpenCategories: () -> Unit,
    val onStartEditing: () -> Unit,
    val onTextEdited: (String) -> Unit,
    val onFinishEditing: () -> Unit,
)

@Composable
fun WriterRoute(viewModel: WriterViewModel = viewModel(factory = WriterViewModel.Factory)) {
    val state = viewModel.state
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showCategories by rememberSaveable { mutableStateOf(false) }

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
            onInputChange = viewModel::onInputChange,
            onSubmitInput = viewModel::submitInput,
            onPunctuation = viewModel::punctuate,
            onUndo = viewModel::undo,
            onClear = {
                val previous = viewModel.clear()
                notify(context.getString(R.string.cleared), context.getString(R.string.restore)) { viewModel.restore(previous) }
            },
            onCopy = {
                scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(context.getString(R.string.app_name), viewModel.state.text)))
                }
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) notify(context.getString(R.string.copied))
            },
            onSpeak = {
                if (!viewModel.state.hasText && viewModel.state.speech != SpeechState.Speaking) {
                    notify(context.getString(R.string.speak_empty))
                } else {
                    when (val speech = viewModel.toggleSpeech()) {
                        SpeechState.Preparing -> notify(context.getString(R.string.speak_preparing))
                        is SpeechState.Unavailable -> notify(
                            context.getString(
                                if (speech.problem == SpeechProblem.NO_ENGINE) R.string.speak_no_engine else R.string.speak_no_voice,
                            ),
                        )
                        else -> Unit
                    }
                }
            },
            onOpenCategories = { showCategories = true },
            onStartEditing = viewModel::startEditing,
            onTextEdited = viewModel::onTextEdited,
            onFinishEditing = viewModel::finishEditing,
        )
    }

    WriterScreen(state = state, actions = actions, snackbarHostState = snackbar)

    if (showCategories) {
        CategorySheet(
            categories = state.categories,
            phrase = state.text,
            onPick = viewModel::addText,
            onDismiss = { showCategories = false },
        )
    }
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
            if (maxWidth >= 720.dp) {
                WideLayout(state, actions)
            } else {
                CompactLayout(state, actions, typing = WindowInsets.isImeVisible && !state.isEditing)
            }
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
            Header(Modifier.padding(top = 8.dp, bottom = 12.dp))
        }
        Column(
            Modifier
                .weight(1f)
                .then(if (typing) Modifier.verticalScroll(rememberScrollState()) else Modifier),
        ) {
            if (typing) Spacer(Modifier.height(12.dp))
            PhraseCard(
                state = state,
                actions = actions,
                compact = typing,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (typing) Modifier.height(120.dp) else Modifier.weight(1f))
                    .padding(bottom = if (state.isEditing) 16.dp else 0.dp),
            )
            if (!state.isEditing) {
                Spacer(Modifier.height(14.dp))
                SuggestionPanel(state, actions.onPick)
            }
        }
        if (!state.isEditing) BottomControls(state, actions)
    }
}

@Composable
private fun WideLayout(state: WriterUiState, actions: WriterActions) {
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        Column(Modifier.weight(1.1f)) {
            Header(Modifier.padding(top = 20.dp, bottom = 20.dp))
            PhraseCard(
                state = state,
                actions = actions,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            Spacer(Modifier.height(16.dp))
            ActionBar(
                hasText = state.hasText,
                speech = state.speech,
                onCategories = actions.onOpenCategories,
                onUndo = actions.onUndo,
                onSpeak = actions.onSpeak,
            )
            Spacer(Modifier.height(24.dp))
        }
        Column(
            Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(top = 84.dp, bottom = 24.dp),
        ) {
            SuggestionPanel(state, actions.onPick)
            Spacer(Modifier.height(14.dp))
            PunctuationBar(enabled = state.hasText, onPunctuation = actions.onPunctuation)
            Spacer(Modifier.height(10.dp))
            WordInput(state.input, actions.onInputChange, actions.onSubmitInput, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun BottomControls(state: WriterUiState, actions: WriterActions) {
    Spacer(Modifier.height(12.dp))
    PunctuationBar(enabled = state.hasText, onPunctuation = actions.onPunctuation)
    Spacer(Modifier.height(10.dp))
    WordInput(state.input, actions.onInputChange, actions.onSubmitInput, Modifier.fillMaxWidth())
    Spacer(Modifier.height(10.dp))
    ActionBar(
        hasText = state.hasText,
        speech = state.speech,
        onCategories = actions.onOpenCategories,
        onUndo = actions.onUndo,
        onSpeak = actions.onSpeak,
    )
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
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
        Column {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
