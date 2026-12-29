/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A hosted list of sections; the host provides chrome insets and owns the large title. */
@Composable
fun GlasmioLazyPage(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    sectionSpacing: Dp = 20.dp,
    content: LazyListScope.() -> Unit,
) {
    BindAdaptivePageScroll(state)
    val nativeTitle = hasAdaptiveGlasmioLargeTitle()
    LazyColumn(
        modifier = modifier.fillMaxSize().consumeWindowInsets(contentPadding),
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(sectionSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (nativeTitle) item(key = "glass-large-title") { AdaptiveGlasmioLargeTitle() }
        content()
    }
}
