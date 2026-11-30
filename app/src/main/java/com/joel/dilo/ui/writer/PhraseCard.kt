package com.joel.dilo.ui.writer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joel.dilo.R
import com.joel.dilo.ui.theme.tileColors

@Composable
fun PhraseCard(state: WriterUiState, actions: WriterActions, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(12.dp)) {
            AnimatedContent(
                targetState = state.hasText,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(90)) },
                label = "phrase",
            ) { hasText ->
                if (hasText) PhraseStrip(state.phrase, actions.onRemove) else EmptyPhrase()
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ToolButton(Icons.AutoMirrored.Rounded.Backspace, stringResource(R.string.undo), state.hasText, actions.onUndo, Modifier.width(76.dp))
                ToolButton(Icons.Rounded.DeleteOutline, stringResource(R.string.clear), state.hasText, actions.onClear, Modifier.width(76.dp))
                SpeakButton(state.hasText, state.speech, actions.onSpeak, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PhraseStrip(phrase: List<WordChoice>, onRemove: (Int) -> Unit) {
    val listState = rememberLazyListState()
    LaunchedEffect(phrase.size) {
        if (phrase.isNotEmpty()) listState.animateScrollToItem(phrase.lastIndex)
    }
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(STRIP_HEIGHT),
    ) {
        itemsIndexed(phrase) { index, word ->
            PhraseChip(word, onClick = { onRemove(index) }, modifier = Modifier.animateItem())
        }
    }
}

@Composable
private fun PhraseChip(word: WordChoice, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tile = tileColors(word.category)
    val description = stringResource(R.string.remove_word, word.text)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = tile.container,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(2.dp, tile.accent),
        modifier = modifier
            .width(80.dp)
            .height(STRIP_HEIGHT)
            .semantics { contentDescription = description },
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = word.emoji ?: word.text.take(1).uppercase(),
                fontSize = 30.sp,
                lineHeight = 36.sp,
                modifier = Modifier.clearAndSetSemantics { },
            )
            Text(
                text = word.text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EmptyPhrase() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(STRIP_HEIGHT),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.phrase_hint),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private val STRIP_HEIGHT = 88.dp
