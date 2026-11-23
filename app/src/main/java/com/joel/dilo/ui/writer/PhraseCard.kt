package com.joel.dilo.ui.writer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.joel.dilo.R
import com.joel.dilo.speech.SpeechState
import com.joel.dilo.text.TextComposer
import com.joel.dilo.ui.theme.PhraseTextStyle

private const val CARET_ID = "caret"

@Composable
fun PhraseCard(
    state: WriterUiState,
    actions: WriterActions,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val speaking = state.speech == SpeechState.Speaking
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (speaking) 2.dp else 1.dp,
            color = if (speaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(Modifier.padding(start = 20.dp, end = 8.dp, top = if (compact) 14.dp else 6.dp, bottom = 14.dp)) {
            if (!compact) {
                PhraseHeader(
                    state = state,
                    onCopy = actions.onCopy,
                    onClear = actions.onClear,
                    onEdit = actions.onStartEditing,
                    onDone = actions.onFinishEditing,
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(end = 12.dp),
            ) {
                if (state.isEditing) {
                    EditableText(state.text, actions.onTextEdited)
                } else {
                    ComposedText(state.text, onClick = actions.onStartEditing)
                }
            }
        }
    }
}

@Composable
private fun PhraseHeader(
    state: WriterUiState,
    onCopy: () -> Unit,
    onClear: () -> Unit,
    onEdit: () -> Unit,
    onDone: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.phrase_label).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            Modifier
                .padding(horizontal = 8.dp)
                .size(4.dp)
                .background(MaterialTheme.colorScheme.outline, CircleShape),
        )
        AnimatedContent(
            targetState = state.wordCount,
            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
            label = "wordCount",
        ) { count ->
            Text(
                text = pluralStringResource(R.plurals.word_count, count, count),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.weight(1f))
        if (state.isEditing) {
            FilledTonalButton(onClick = onDone, modifier = Modifier.padding(end = 4.dp)) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.done), style = MaterialTheme.typography.labelLarge)
            }
        } else {
            HeaderIcon(Icons.Rounded.ContentCopy, stringResource(R.string.copy), state.hasText, onCopy)
            HeaderIcon(Icons.Rounded.Edit, stringResource(R.string.edit_text), true, onEdit)
            HeaderIcon(Icons.Rounded.DeleteOutline, stringResource(R.string.clear), state.hasText, onClear)
        }
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(24.dp)
                .alpha(if (enabled) 1f else 0.38f),
        )
    }
}

@Composable
private fun ComposedText(text: String, onClick: () -> Unit) {
    val scroll = rememberScrollState()
    val highlight = remember { Animatable(0f) }
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(Unit) {
        snapshotFlow { scroll.maxValue }.collect { scroll.animateScrollTo(it) }
    }
    LaunchedEffect(text) {
        if (text.isNotEmpty()) {
            highlight.snapTo(1f)
            highlight.animateTo(0f, tween(durationMillis = 1100, delayMillis = 250))
        }
    }

    val wordRange = remember(text) { TextComposer.trailingWordRange(text) }
    val annotated = buildAnnotatedString {
        if (text.isEmpty()) {
            appendInlineContent(CARET_ID, "|")
            withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                append(stringResource(R.string.phrase_hint))
            }
        } else {
            append(text)
            if (wordRange != null) {
                addStyle(
                    SpanStyle(color = lerp(scheme.onSurface, scheme.primary, highlight.value)),
                    wordRange.first,
                    wordRange.last + 1,
                )
            }
            appendInlineContent(CARET_ID, "|")
        }
    }

    val caret = remember {
        mapOf(
            CARET_ID to InlineTextContent(
                Placeholder(width = 0.3.em, height = 1.05.em, placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter),
            ) { Caret() },
        )
    }

    Box(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
    ) {
        Text(
            text = annotated,
            inlineContent = caret,
            style = PhraseTextStyle,
            color = scheme.onSurface,
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }
}

@Composable
private fun Caret() {
    val transition = rememberInfiniteTransition(label = "caret")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1100
                1f at 0 using LinearEasing
                1f at 500 using LinearEasing
                0f at 600 using LinearEasing
                0f at 1000 using LinearEasing
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "caretAlpha",
    )
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
        Box(
            Modifier
                .padding(start = 2.dp)
                .width(3.dp)
                .fillMaxHeight()
                .alpha(alpha)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.5.dp)),
        )
    }
}

@Composable
private fun EditableText(text: String, onTextEdited: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    var field by remember { mutableStateOf(TextFieldValue(text, TextRange(text.length))) }

    LaunchedEffect(Unit) { focus.requestFocus() }

    BasicTextField(
        value = field,
        onValueChange = {
            field = it
            onTextEdited(it.text)
        },
        textStyle = PhraseTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp)
            .focusRequester(focus),
    )
}
