package com.example.healthdiary.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridItemScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val MIN_COLUMN_WIDTH = 340.dp
private val SCREEN_PADDING = 16.dp

val LocalBottomInset = compositionLocalOf { 0.dp }

@Composable
fun AdaptiveGrid(
    modifier: Modifier = Modifier,
    spacing: Dp = 16.dp,
    state: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    content: LazyStaggeredGridScope.() -> Unit,
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(MIN_COLUMN_WIDTH),
        modifier = modifier,
        state = state,
        contentPadding =
            PaddingValues(
                SCREEN_PADDING,
                SCREEN_PADDING,
                SCREEN_PADDING,
                SCREEN_PADDING + LocalBottomInset.current,
            ),
        verticalItemSpacing = spacing,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

fun LazyStaggeredGridScope.fullWidthItem(
    content: @Composable LazyStaggeredGridItemScope.() -> Unit
) = item(span = StaggeredGridItemSpan.FullLine, content = content)
