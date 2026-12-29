/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License");
 */

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp

@Suppress("ktlint:standard:function-naming")
@Composable
internal fun MaterialHorizontalSingleChoiceTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (labels.isEmpty()) return

    val selectedTab = selectedIndex.coerceIn(labels.indices)
    val textStyle = MaterialTheme.typography.titleSmall
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val widestLabel = labels.maxOf {
        measurer.measure(it, style = textStyle, softWrap = false, maxLines = 1).size.width
    }
    // Native text tabs reserve 16.dp on either side of the label.
    val requiredTabWidth = with(density) { widestLabel + 2 * 16.dp.roundToPx() }
    val tabs: @Composable () -> Unit = {
        labels.forEachIndexed { index, label ->
            Tab(
                selected = index == selectedTab,
                onClick = { if (index != selectedIndex) onSelectedIndexChange(index) },
                enabled = enabled,
                text = { Text(label, maxLines = 1) },
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (requiredTabWidth <= constraints.maxWidth / labels.size) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                tabs = tabs,
            )
        } else {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                minTabWidth = with(density) { requiredTabWidth.toDp() },
                tabs = tabs,
            )
        }
    }
}
