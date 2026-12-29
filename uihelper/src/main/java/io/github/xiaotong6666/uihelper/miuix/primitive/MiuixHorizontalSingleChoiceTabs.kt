/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License");
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.miuix.primitive

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** An enabled, native MIUIX contour tab row. The upstream component owns tab semantics and scrolling. */
@Composable
internal fun MiuixHorizontalSingleChoiceTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (labels.isEmpty()) return

    val textStyles = MiuixTheme.textStyles
    val tabTextStyle = textStyles.main.copy(fontSize = textStyles.body2.fontSize)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labelSizes = labels.flatMap { label ->
        listOf(FontWeight.Normal, FontWeight.Bold).map { weight ->
            measurer.measure(
                text = label,
                style = tabTextStyle.copy(fontWeight = weight),
                softWrap = false,
                maxLines = 1,
            ).size
        }
    }
    // Let the native TabRow scroll instead of squeezing longer labels at large font sizes.
    val minTabWidth = maxOf(
        TabRowDefaults.TabRowWithContourMinWidth,
        with(density) { labelSizes.maxOf { it.width }.toDp() } + 8.dp,
    )
    val tabHeight = maxOf(
        TabRowDefaults.TabRowWithContourHeight,
        with(density) { labelSizes.maxOf { it.height }.toDp() } + 16.dp,
    )
    TabRowWithContour(
        tabs = labels,
        selectedTabIndex = selectedIndex.coerceIn(labels.indices),
        onTabSelected = { index ->
            if (index != selectedIndex) onSelectedIndexChange(index)
        },
        modifier = modifier,
        minWidth = minTabWidth,
        maxWidth = maxOf(TabRowDefaults.TabRowWithContourMaxWidth, minTabWidth),
        height = tabHeight,
    )
}
