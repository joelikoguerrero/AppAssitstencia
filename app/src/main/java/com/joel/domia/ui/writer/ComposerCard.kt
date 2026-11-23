package com.joel.domia.ui.writer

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
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.joel.domia.R
import com.joel.domia.text.TextComposer
import com.joel.domia.ui.theme.ComposerTextStyle

private const val CARET_ID = "caret"

@Composable
fun ComposerCard(
    state: WriterUiState,
    actions: WriterActions,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(start = 20.dp, end = 12.dp, top = if (compact) 14.dp else 8.dp, bottom = 14.dp)) {
            if (!compact) {
                ComposerHeader(
                    wordCount = state.wordCount,
                    isEditing = state.isEditing,
                    onEdit = actions.onStartEditing,
                    onDone = actions.onFinishEditing,
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(end = 8.dp),
            ) {
                if (state.isEditing) {
                    EditableText(state.text, actions.onTextEdited)
                } else {
                    ComposedText(state.text, onClick = actions.onStartEditing)
                }
            }
            if (!compact && !state.isEditing) {
                Spacer(Modifier.height(12.dp))
                ComposerActions(
                    hasText = state.hasText,
                    onUndo = actions.onUndo,
                    onClear = actions.onClear,
                    onCopy = actions.onCopy,
                )
            }
        }
    }
}

@Composable
private fun ComposerHeader(wordCount: Int, isEditing: Boolean, onEdit: () -> Unit, onDone: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.draft_label).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            Modifier
                .padding(horizontal = 8.dp)
                .size(3.dp)
                .background(MaterialTheme.colorScheme.outline, CircleShape),
        )
        AnimatedContent(
            targetState = wordCount,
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
        if (isEditing) {
            TextButton(onClick = onDone) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.done), style = MaterialTheme.typography.labelLarge)
            }
        } else {
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.EditNote,
                    contentDescription = stringResource(R.string.edit_text),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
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
            highlight.animateTo(0f, tween(durationMillis = 900, delayMillis = 150))
        }
    }

    val wordRange = remember(text) { TextComposer.trailingWordRange(text) }
    val annotated = buildAnnotatedString {
        if (text.isEmpty()) {
            appendInlineContent(CARET_ID, "|")
            withStyle(SpanStyle(color = scheme.onSurfaceVariant.copy(alpha = 0.7f))) {
                append(stringResource(R.string.composer_hint))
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
                Placeholder(width = 0.32.em, height = 1.05.em, placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter),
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
            style = ComposerTextStyle,
            color = scheme.onSurface,
            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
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
                .width(2.dp)
                .fillMaxHeight()
                .alpha(alpha)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.dp)),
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
        textStyle = ComposerTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp)
            .focusRequester(focus),
    )
}

@Composable
private fun ComposerActions(hasText: Boolean, onUndo: () -> Unit, onClear: () -> Unit, onCopy: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QuietAction(Icons.AutoMirrored.Rounded.Undo, stringResource(R.string.undo), hasText, onUndo)
        QuietAction(Icons.Rounded.DeleteOutline, stringResource(R.string.clear), hasText, onClear)
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onCopy,
            enabled = hasText,
            shape = CircleShape,
            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            ),
            modifier = Modifier.height(40.dp),
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.copy), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun QuietAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .height(40.dp)
            .alpha(if (enabled) 1f else 0.45f),
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
