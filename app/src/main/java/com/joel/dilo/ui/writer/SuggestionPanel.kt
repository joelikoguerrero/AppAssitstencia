package com.joel.dilo.ui.writer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joel.dilo.R
import com.joel.dilo.ui.theme.PictoLabelStyle
import com.joel.dilo.ui.theme.tileColors

private val TILE_MIN = 96.dp
private val TILE_HEIGHT = 104.dp

@Composable
fun SuggestionPanel(
    state: WriterUiState,
    onPick: (WordChoice) -> Unit,
    onSelectCategory: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        CategoryTabs(state, onSelectCategory)
        Spacer(Modifier.height(12.dp))
        val category = state.categories.firstOrNull { it.id == state.selectedCategory }
        val words = category?.entries?.map { WordChoice(it.text, it.emoji, category.id) } ?: state.suggestions
        AnimatedContent(
            targetState = (category?.id ?: "") to words,
            contentKey = { it.first },
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(90)) },
            modifier = Modifier.weight(1f),
            label = "board",
        ) { (_, items) ->
            if (items.isEmpty() && state.input.isNotBlank()) {
                NoMatches(state.input.trim())
            } else {
                PictoGrid(items, onPick)
            }
        }
    }
}

@Composable
private fun CategoryTabs(state: WriterUiState, onSelect: (String?) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        item(key = "next") {
            TabPill("✨", stringResource(R.string.suggestions), null, state.selectedCategory == null) { onSelect(null) }
        }
        items(state.categories, key = { it.id }) { category ->
            TabPill(category.emoji, category.name, category.id, state.selectedCategory == category.id) { onSelect(category.id) }
        }
    }
}

@Composable
private fun TabPill(emoji: String, label: String, category: String?, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val accent = if (category == null) scheme.primary else tileColors(category).accent
    val container by animateColorAsState(if (selected) accent else scheme.surface, label = "tabColor")
    val content by animateColorAsState(if (selected) scheme.surface else scheme.onSurface, label = "tabContent")
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = BorderStroke(1.5.dp, if (selected) accent else scheme.outlineVariant),
        modifier = Modifier.height(44.dp),
    ) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 18.sp, modifier = Modifier.clearAndSetSemantics { })
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
private fun PictoGrid(words: List<WordChoice>, onPick: (WordChoice) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(TILE_MIN),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(words, key = { it.text }) { word ->
            PictoTile(word, onClick = { onPick(word) }, modifier = Modifier.animateItem())
        }
    }
}

@Composable
private fun NoMatches(word: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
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
fun PictoTile(word: WordChoice, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tile = tileColors(word.category)
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tileScale",
    )
    val border by animateColorAsState(if (pressed) tile.accent else tile.accent.copy(alpha = 0.35f), label = "tileBorder")

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        shape = RoundedCornerShape(22.dp),
        color = tile.container,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(2.dp, border),
        interactionSource = interaction,
        modifier = modifier
            .height(TILE_HEIGHT)
            .semantics { contentDescription = word.text }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = word.emoji ?: word.text.take(1).uppercase(),
                    fontSize = 38.sp,
                    lineHeight = 44.sp,
                    modifier = Modifier.clearAndSetSemantics { },
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = word.text,
                    style = PictoLabelStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(tile.accent),
            )
        }
    }
}
