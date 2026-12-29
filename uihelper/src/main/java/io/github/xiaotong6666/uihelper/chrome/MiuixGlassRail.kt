/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.R
import io.github.xiaotong6666.uihelper.miuix.primitive.resolveMiuixIcon
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationRailState
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState

/** Native demo defaults to its collapsed capsule until the window reaches the large layout. */
internal fun shouldDefaultToExpandedMiuixGlassRail(widthDp: Float): Boolean = widthDp >= 1200f

@Composable
internal fun rememberResponsiveMiuixGlassRailState(): GlassNavigationRailState {
    val widthDp = LocalWindowInfo.current.containerSize.width / LocalResources.current.displayMetrics.density
    val defaultExpanded = shouldDefaultToExpandedMiuixGlassRail(widthDp)
    val state = rememberGlassNavigationRailState(initialExpanded = defaultExpanded)
    var previousDefault by rememberSaveable { mutableStateOf(defaultExpanded) }
    LaunchedEffect(defaultExpanded) {
        if (previousDefault != defaultExpanded) {
            state.expanded = defaultExpanded
            previousDefault = defaultExpanded
        }
    }
    return state
}

/** Reserve only the panel's animated start inset; its collapsed capsule belongs to the top chrome. */
@Stable
internal class MiuixGlassRailPaddingValues(
    private val base: PaddingValues,
    private val progress: () -> Float,
) : PaddingValues {
    private fun railStart(): Dp = (GlassNavigationRailDefaults.Margin + GlassNavigationRailDefaults.ExpandedWidth) *
        progress().coerceIn(0f, 1f)

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = base.calculateLeftPadding(layoutDirection) +
        if (layoutDirection == LayoutDirection.Ltr) railStart() else 0.dp

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = base.calculateRightPadding(layoutDirection) +
        if (layoutDirection == LayoutDirection.Rtl) railStart() else 0.dp

    override fun calculateTopPadding(): Dp = base.calculateTopPadding()

    override fun calculateBottomPadding(): Dp = base.calculateBottomPadding()
}

@Composable
internal fun miuixGlassRailPadding(
    base: PaddingValues,
    state: GlassNavigationRailState?,
): PaddingValues = if (state == null) {
    base
} else {
    remember(base, state) {
        MiuixGlassRailPaddingValues(base) { state.progress }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
internal fun MiuixGlassShellRail(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    backdrop: LayerBackdrop?,
    state: GlassNavigationRailState,
) {
    val glassItems = remember(items) {
        items.map { item ->
            GlassNavigationItem(
                icon = resolveMiuixIcon(item.icon),
                label = item.title,
                contentDescription = item.title,
            )
        }
    }
    GlassNavigationRail(
        items = glassItems,
        selectedIndex = selectedIndex,
        onSelect = onSelectedIndexChange,
        backdrop = backdrop,
        state = state,
        style = miuixGlassStyle(),
        expandContentDescription = stringResource(R.string.uihelper_expand_navigation),
        collapseContentDescription = stringResource(R.string.uihelper_collapse_navigation),
    )
}
