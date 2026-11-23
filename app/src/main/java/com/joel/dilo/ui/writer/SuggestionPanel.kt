package com.joel.dilo.ui.writer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joel.dilo.R
import com.joel.dilo.suggestion.SuggestionRequest
import com.joel.dilo.ui.theme.TileTextStyle

private const val COLUMNS = 2
private val TILE_HEIGHT = 60.dp
private val GAP = 8.dp
private val ROWS = SuggestionRequest.DEFAULT_LIMIT / COLUMNS

@Composable
fun SuggestionPanel(state: WriterUiState, onPick: (WordChoice) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.suggestions),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.width(8.dp))
            val context = when {
                state.input.isNotBlank() -> stringResource(R.string.context_prefix, state.input.trim())
                state.sentenceStart || state.contextWord == null -> stringResource(R.string.context_start)
                else -> stringResource(R.string.context_after, state.contextWord)
            }
            AnimatedContent(
                targetState = context,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "context",
            ) {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        if (state.suggestions.isEmpty() && state.input.isNotBlank()) {
            NoMatches(state.input.trim())
        } else {
            SuggestionGrid(state.suggestions, onPick)
        }
    }
}

@Composable
private fun NoMatches(word: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(TILE_HEIGHT * 2 + GAP)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.no_matches, word),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SuggestionGrid(suggestions: List<WordChoice>, onPick: (WordChoice) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
        repeat(ROWS) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                repeat(COLUMNS) { column ->
                    val index = row * COLUMNS + column
                    val choice = suggestions.getOrNull(index)
                    AnimatedContent(
                        targetState = choice,
                        contentKey = { it?.text },
                        transitionSpec = {
                            val delay = index * 18
                            (fadeIn(tween(200, delayMillis = delay)) + slideInVertically(tween(240, delayMillis = delay)) { it / 4 }) togetherWith
                                fadeOut(tween(80))
                        },
                        modifier = Modifier.weight(1f),
                        label = "suggestion",
                    ) { item ->
                        if (item == null) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(TILE_HEIGHT)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                            )
                        } else {
                            WordTile(
                                text = item.text,
                                emoji = item.emoji,
                                onClick = { onPick(item) },
                                height = TILE_HEIGHT,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WordTile(
    text: String,
    emoji: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = TILE_HEIGHT,
) {
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tileScale",
    )
    val container by animateColorAsState(if (pressed) scheme.primaryContainer else scheme.surface, label = "tileColor")
    val border by animateColorAsState(if (pressed) scheme.primary else scheme.outline, label = "tileBorder")

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.5.dp, border),
        interactionSource = interaction,
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (emoji != null) {
                Text(
                    text = emoji,
                    fontSize = 24.sp,
                    modifier = Modifier.clearAndSetSemantics { },
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = TileTextStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
