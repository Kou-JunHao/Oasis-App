/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderScrollEdge
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.mode.LocalContentSpacingConfig
import io.github.xiaotong6666.uihelper.mode.LocalGlasmioConfig
import kotlinx.coroutines.flow.first

/** Native sheet with a fixed action area. [fitContent] controls the detent independently of [scrollContent]. */
@Composable
fun GlasmioDetailSheet(
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    actions: @Composable ColumnScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    scrollContent: Boolean = true,
    fitContent: Boolean = LocalGlasmioConfig.current.sheetFitContent,
    onDismissFinished: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    val blurDistance = with(LocalDensity.current) { 24.dp.toPx().coerceAtLeast(1f) }
    GlasmioDetailSheetHost(
        title = title,
        closeLabel = closeLabel,
        onDismiss = onDismiss,
        modifier = modifier,
        visible = visible,
        fitContent = fitContent,
        topBarBlurProgress = if (scrollContent) (scrollState.value / blurDistance).coerceIn(0f, 1f) else 0f,
        onDismissFinished = onDismissFinished,
    ) {
        val spacing = LocalContentSpacingConfig.current
        val padding = LocalGlasmioSheetContentPadding.current
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = !fitContent)
                .then(if (scrollContent) Modifier.verticalScroll(scrollState) else Modifier)
                .padding(top = padding.calculateTopPadding())
                .padding(horizontal = spacing.sheetHorizontal, vertical = spacing.sheetVertical),
            verticalArrangement = Arrangement.spacedBy(spacing.sheetBodyGap),
            content = content,
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.sheetHorizontal, vertical = spacing.sheetVertical)
                .padding(bottom = padding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.sheetActionGap),
            content = actions,
        )
    }
}

// A fitted sheet that reaches the full-height detent switches to an opaque material in Glasmio.
// Only lower the ceiling: short lists must still be measured at their natural height.
internal fun Constraints.fittedListConstraints(): Constraints = if (hasBoundedHeight) copy(maxHeight = (maxHeight * 0.9f).toInt().coerceAtLeast(minHeight)) else this

@Composable
internal fun GlasmioLazyDetailSheet(
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier,
    visible: Boolean,
    summary: @Composable () -> Unit,
    content: LazyListScope.() -> Unit,
) {
    val listState = rememberLazyListState()
    GlasmioDetailSheetHost(
        title = title,
        closeLabel = closeLabel,
        onDismiss = onDismiss,
        modifier = modifier,
        visible = visible,
        fitContent = true,
        edgeAttachedInCompactHeight = true,
        topBarBlurProgress = rememberGlasmioHeaderScrollEdge(listState, 24.dp),
        onDismissFinished = { listState.requestScrollToItem(0) },
    ) {
        val padding = LocalGlasmioSheetContentPadding.current
        val spacing = LocalContentSpacingConfig.current
        // Scroll behind the native toolbar instead of clipping the list below its backdrop.
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().layout { measurable, constraints ->
                val child = measurable.measure(constraints.fittedListConstraints())
                layout(child.width, child.height) { child.placeRelative(0, 0) }
            },
            contentPadding = PaddingValues(
                start = spacing.sheetHorizontal,
                end = spacing.sheetHorizontal,
                top = padding.calculateTopPadding() + spacing.sheetVertical,
                bottom = padding.calculateBottomPadding() + spacing.sheetVertical,
            ),
        ) {
            item {
                Column(Modifier.padding(bottom = spacing.sheetBodyGap)) { summary() }
            }
            content()
        }
    }
}

@Composable
private fun GlasmioDetailSheetHost(
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier,
    visible: Boolean,
    fitContent: Boolean,
    edgeAttachedInCompactHeight: Boolean = false,
    topBarBlurProgress: Float,
    onDismissFinished: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlasmioContent {
        val sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true)
        var wasVisible by remember { mutableStateOf(visible) }
        val finished by rememberUpdatedState(onDismissFinished)
        LaunchedEffect(visible) {
            if (visible) {
                wasVisible = true
            } else if (wasVisible) {
                snapshotFlow { !sheetState.isVisible && !sheetState.isAnimationRunning }.first { it }
                wasVisible = false
                finished()
            }
        }
        GlasmioBottomSheet(
            title = title,
            visible = visible,
            modifier = modifier,
            sheetState = sheetState,
            fitContent = fitContent,
            edgeAttachedInCompactHeight = edgeAttachedInCompactHeight,
            topBarBlurProgress = topBarBlurProgress,
            onDismissRequest = onDismiss,
            topBar = {
                GlasmioSheetTopToolbar(title, actions = {
                    GlasmioSheetToolbarButton(onClick = onDismiss) { SfIcon("xmark", closeLabel) }
                })
            },
            content = content,
        )
    }
}
