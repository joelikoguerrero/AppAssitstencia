package com.joel.domia.ui.writer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joel.domia.R
import com.joel.domia.suggestion.Suggestion
import com.joel.domia.suggestion.SuggestionRequest
import com.joel.domia.ui.theme.LocalWordKindPalette

private const val COLUMNS = 2
private val TILE_HEIGHT = 48.dp
private val GAP = 8.dp
private val GRID_HEIGHT = TILE_HEIGHT * (SuggestionRequest.DEFAULT_LIMIT / COLUMNS) + GAP * (SuggestionRequest.DEFAULT_LIMIT / COLUMNS - 1)

@Composable
fun SuggestionPanel(state: WriterUiState, onPick: (Suggestion) -> Unit, modifier: Modifier = Modifier) {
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
                    style = MaterialTheme.typography.labelMedium,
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
            .height(GRID_HEIGHT)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.no_matches, word),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SuggestionGrid(suggestions: List<Suggestion>, onPick: (Suggestion) -> Unit) {
    val rows = SuggestionRequest.DEFAULT_LIMIT / COLUMNS
    Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
        repeat(rows) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                repeat(COLUMNS) { column ->
                    val rank = row * COLUMNS + column
                    SuggestionTile(
                        suggestion = suggestions.getOrNull(rank),
                        rank = rank,
                        onPick = onPick,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestionTile(suggestion: Suggestion?, rank: Int, onPick: (Suggestion) -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalWordKindPalette.current
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tileScale",
    )

    val featured = rank == 0
    val container = when {
        suggestion == null -> scheme.surface.copy(alpha = 0.4f)
        featured -> scheme.primary
        rank < 3 -> scheme.primaryContainer
        else -> scheme.surface
    }
    val content = when {
        featured -> scheme.onPrimary
        rank < 3 -> scheme.onPrimaryContainer
        else -> scheme.onSurface
    }

    Surface(
        onClick = {
            suggestion?.let {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPick(it)
            }
        },
        enabled = suggestion != null,
        shape = RoundedCornerShape(14.dp),
        color = container,
        contentColor = content,
        border = if (rank >= 3) BorderStroke(1.dp, scheme.outlineVariant) else null,
        interactionSource = interaction,
        modifier = modifier
            .height(TILE_HEIGHT)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        AnimatedContent(
            targetState = suggestion,
            contentKey = { it?.word },
            transitionSpec = {
                val delay = rank * 18
                (fadeIn(tween(220, delayMillis = delay)) + slideInVertically(tween(260, delayMillis = delay)) { it / 3 }) togetherWith
                    fadeOut(tween(90))
            },
            label = "suggestion",
        ) { item ->
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (item != null) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(
                                color = if (featured) content.copy(alpha = 0.75f) else palette.colorFor(item.kind),
                                shape = CircleShape,
                            ),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = item.word,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (featured) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
