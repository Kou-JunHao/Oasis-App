/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.IosPageHorizontalPadding
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.glass.LocalBlurBackdrop
import io.github.neoruaa.glasmio.glass.createAnimatedBlurComposeRenderEffect
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.scaffold.GlasmioAdaptiveNavigationScaffold
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderAction
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderCollapseDefaults
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderGroup
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderScrollState
import io.github.neoruaa.glasmio.scaffold.GlasmioHeaderSpec
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationLayout
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationOperation
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationScaffold
import io.github.neoruaa.glasmio.scaffold.GlasmioPageBody
import io.github.neoruaa.glasmio.scaffold.GlasmioPageTitle
import io.github.neoruaa.glasmio.scaffold.GlasmioScaffold
import io.github.neoruaa.glasmio.scaffold.glasmioAdaptiveContent
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationScrollHint
import io.github.neoruaa.glasmio.scaffold.navigation.GlasmioNavHeaderMotion
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioAdaptiveNavigationState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderCollapseState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderScrollEdgeState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioNavigationScrollState
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioSidebarRow
import io.github.neoruaa.glasmio.ui.GlasmioSidebarToggleIcon
import io.github.neoruaa.glasmio.ui.GlasmioTabItem
import io.github.neoruaa.glasmio.ui.GlasmioToolbarDefaults
import io.github.neoruaa.glasmio.ui.GlasmioTopBar
import io.github.neoruaa.glasmio.ui.GlasmioTopBarStyle
import io.github.neoruaa.glasmio.ui.NavigationBarSurfaceHeight
import io.github.xiaotong6666.uihelper.R
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.glasmio.LocalGlasmioNavigationBackdrop

internal class GlasmioPageScrollRegistry {
    val states = mutableStateMapOf<Int, ScrollableState>()
    val headers = mutableStateMapOf<Int, GlasmioHeaderScrollState>()
}

internal val LocalGlasmioPageScrollRegistry = staticCompositionLocalOf<GlasmioPageScrollRegistry?> { null }
internal val LocalGlasmioPageIndex = staticCompositionLocalOf { -1 }
private val LocalGlasmioLargeTitle = staticCompositionLocalOf<GlasmioLargeTitle?> { null }
private val LocalGlasmioSidebarAction = staticCompositionLocalOf { false }

private data class GlasmioLargeTitle(val title: String, val leading: ComposableContent?, val collapse: () -> Float)

@Composable
fun AdaptiveGlasmioLargeTitle() {
    val spec = LocalGlasmioLargeTitle.current ?: return
    Row(
        Modifier.fillMaxWidth().graphicsLayer {
            val fraction = spec.collapse().coerceIn(0f, 1f)
            alpha = 1f - fraction
            scaleX = 1f - .04f * fraction
            scaleY = scaleX
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, .5f)
            val blurPx = 6.dp.toPx() * fraction
            clip = blurPx >= 0.5f
            renderEffect = if (clip) {
                createAnimatedBlurComposeRenderEffect(blurPx, android.graphics.Shader.TileMode.CLAMP, size)
            } else {
                null
            }
        }.offset(y = (-10).dp).padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        spec.leading?.invoke()
        Text(
            spec.title,
            style = IosTypography.largeTitle,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
fun hasAdaptiveGlasmioLargeTitle(): Boolean = LocalGlasmioLargeTitle.current != null

@Composable
private fun rememberHeaderState(state: ScrollableState?): GlasmioHeaderScrollState {
    val distance = with(LocalDensity.current) {
        GlasmioHeaderCollapseDefaults.EnterBreakpoint.toPx().coerceAtLeast(1f)
    }
    val edge: State<Float> = when (state) {
        is LazyListState -> rememberGlasmioHeaderScrollEdgeState(state)
        is ScrollState -> remember(state, distance) { derivedStateOf { (state.value / distance).coerceIn(0f, 1f) } }
        else -> remember { mutableFloatStateOf(0f) }
    }
    val collapse = when (state) {
        is LazyListState -> rememberGlasmioHeaderCollapseState(state)

        is ScrollState -> {
            // v0.1.6 exposes the native breakpoint animation for lazy lists and grids only.
            val exit = with(LocalDensity.current) { GlasmioHeaderCollapseDefaults.ExitBreakpoint.toPx() }
            var collapsed by remember(state, distance, exit) { mutableStateOf(state.value >= distance) }
            LaunchedEffect(state, distance, exit) {
                snapshotFlow { state.value }.collect { offset ->
                    collapsed = if (collapsed) offset > exit else offset >= distance
                }
            }
            animateFloatAsState(
                targetValue = if (collapsed) 1f else 0f,
                animationSpec = GlasmioHeaderCollapseDefaults.Spring,
                label = "GlasmioHeaderCollapse",
            )
        }

        else -> edge
    }
    return remember(collapse, edge) { GlasmioHeaderScrollState({ collapse.value }, { edge.value }) }
}

@Composable
internal fun GlasmioShellPage(
    item: NavigationShellItem,
    page: Int,
    padding: PaddingValues,
    content: @Composable (PaddingValues) -> Unit,
) {
    val registry = LocalGlasmioPageScrollRegistry.current ?: return content(padding)
    val scroll = registry.states[page]
    val header = rememberHeaderState(scroll)
    SideEffect { registry.headers[page] = header }
    DisposableEffect(registry, page) { onDispose { registry.headers.remove(page) } }
    GlasmioCollapsingPageBody(
        page = page,
        title = item.topBarTitle,
        leading = item.leadingContent,
        largeTitleLeading = item.largeTitleLeadingContent,
        scroll = scroll,
        header = header,
        padding = padding,
        content = content,
    )
}

/** A standalone page with the same native header motion as a navigation-shell page. */
@Composable
fun GlasmioCollapsingLazyPage(
    title: String,
    modifier: Modifier = Modifier,
    compactTitle: String = title,
    leadingContent: ComposableContent? = null,
    largeTitleLeadingContent: ComposableContent? = leadingContent,
    state: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    GlasmioCollapsingPage(
        title = title,
        modifier = modifier,
        compactTitle = compactTitle,
        leadingContent = leadingContent,
        largeTitleLeadingContent = largeTitleLeadingContent,
        state = state,
    ) { bodyPadding ->
        GlasmioLazyPage(contentPadding = bodyPadding, state = state, sectionSpacing = 16.dp, content = content)
    }
}

/** Native collapsing header with a caller-owned scroller and an optional fixed, measured footer. */
@Composable
fun GlasmioCollapsingPage(
    title: String,
    state: ScrollableState,
    modifier: Modifier = Modifier,
    compactTitle: String = title,
    leadingContent: ComposableContent? = null,
    largeTitleLeadingContent: ComposableContent? = leadingContent,
    bottomBar: ComposableContent? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    GlasmioContent {
        val backdrop = rememberLayerBackdrop()
        val motion = remember { GlasmioNavHeaderMotion(0) { _, _, _ -> GlasmioNavigationOperation.Tab } }
        val header = rememberHeaderState(state)
        Column(modifier.fillMaxSize()) {
            GlasmioNavigationScaffold(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentBackdrop = backdrop,
                motion = motion,
                header = {
                    GlasmioHeaderSpec(
                        title = compactTitle,
                        style = if (leadingContent != null) GlasmioTopBarStyle.TwoLineLeading else GlasmioTopBarStyle.Default,
                        scrollState = header,
                    )
                },
            ) { headerPadding ->
                val direction = LocalLayoutDirection.current
                val padding = PaddingValues(
                    start = headerPadding.calculateStartPadding(direction),
                    top = headerPadding.calculateTopPadding(),
                    end = headerPadding.calculateEndPadding(direction),
                    bottom = if (bottomBar == null) {
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
                    } else {
                        0.dp
                    },
                )
                CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
                    GlasmioCollapsingPageBody(
                        page = 0,
                        title = title,
                        leading = leadingContent,
                        largeTitleLeading = largeTitleLeadingContent,
                        scroll = state,
                        header = header,
                        padding = padding,
                        content = content,
                    )
                }
            }
            bottomBar?.invoke()
        }
    }
}

@Composable
private fun GlasmioCollapsingPageBody(
    page: Int,
    title: String,
    leading: ComposableContent?,
    largeTitleLeading: ComposableContent?,
    scroll: ScrollableState?,
    header: GlasmioHeaderScrollState,
    padding: PaddingValues,
    content: @Composable (PaddingValues) -> Unit,
) {
    val sharedBackdrop = LocalBlurBackdrop.current
    GlasmioBackdropHost(sampledColor = LocalGlassColors.current.groupedBackground, modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalBlurBackdrop provides sharedBackdrop,
            LocalGlasmioLargeTitle provides GlasmioLargeTitle(title, largeTitleLeading, header.collapseProgress),
        ) {
            GlasmioPageBody(
                contentPadding = padding,
                scrollBarState = scroll,
                topBarBlurProgress = header.scrollEdgeProgress,
            ) { bodyPadding ->
                content(bodyPadding)
            }
            GlasmioCompactPageTitle(leading, page, header)
        }
    }
}

/**
 * v0.1.6 exposes only a string title in HeaderSpec. Keep its measured title and reserve
 * a small decorative slot beside it instead of turning the logo into a toolbar action.
 */
@Composable
private fun GlasmioCompactPageTitle(
    leading: ComposableContent?,
    page: Int,
    header: GlasmioHeaderScrollState,
) {
    if (leading == null) {
        GlasmioPageTitle(page)
        return
    }
    val iconSize = 24.dp
    val gap = 8.dp
    val sidebarSpace = if (LocalGlasmioSidebarAction.current) {
        GlasmioToolbarDefaults.ControlHeight + gap
    } else {
        0.dp
    }
    GlasmioPageTitle(page, modifier = Modifier.padding(start = iconSize + gap))
    Box(
        Modifier.fillMaxWidth().glasmioAdaptiveContent()
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.captionBar.only(WindowInsetsSides.Top)))
            .height(GlasmioToolbarDefaults.Height)
            .padding(start = IosPageHorizontalPadding + sidebarSpace)
            .graphicsLayer { alpha = header.collapseProgress().coerceIn(0f, 1f) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.size(iconSize), propagateMinConstraints = true) {
            leading()
        }
    }
}

/** Register the actual page scroller so native navigation can follow it without consuming gestures. */
@Composable
fun BindAdaptivePageScroll(state: ScrollableState) {
    val registry = LocalGlasmioPageScrollRegistry.current ?: return
    val page = LocalGlasmioPageIndex.current
    if (page < 0) return
    DisposableEffect(registry, page, state) {
        registry.states[page] = state
        onDispose {
            if (registry.states[page] === state) registry.states.remove(page)
        }
    }
}

/**
 * Native measured scaffold for pages that expose arbitrary toolbar slots.
 * The full GlasmioNavigationScaffold instead requires structured header actions,
 * so using it here would turn decorative leading content into clickable actions.
 */
@Composable
fun GlasmioPageScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    GlasmioContent {
        GlasmioScaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            edgeBlur = true,
            content = content,
        )
    }
}

/** The caller supplies either a decorative leading slot or a genuine back action. */
@Composable
fun GlasmioPageTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    largeTitle: Boolean = false,
) {
    GlasmioContent {
        GlasmioTopBar(
            title = title,
            modifier = modifier.fillMaxWidth().windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
            navigation = navigation,
            actions = actions,
            style = when {
                navigation != null && largeTitle -> GlasmioTopBarStyle.LargeTitle
                navigation != null -> GlasmioTopBarStyle.Default
                largeTitle -> GlasmioTopBarStyle.CompactLargeTitle
                else -> GlasmioTopBarStyle.Default
            },
        )
    }
}

private fun NavigationShellItem.symbol(selected: Boolean): SfSymbol {
    val explicit = if (selected) glasmioSelectedSymbol ?: glasmioSymbol else glasmioSymbol
    SfSymbol.entries.firstOrNull { it.systemName == explicit }?.let { return it }
    val name = icon.name.lowercase()
    return when {
        "home" in name -> if (selected) SfSymbol.HouseFilled else SfSymbol.House
        "devices" in name -> if (selected) SfSymbol.SquareStackFilled else SfSymbol.SquareStack
        "wallet" in name -> SfSymbol.Layers
        "receipt" in name || "order" in name -> if (selected) SfSymbol.ClockFilled else SfSymbol.Clock
        "settings" in name -> SfSymbol.Gearshape
        "search" in name -> SfSymbol.Search
        "star" in name -> if (selected) SfSymbol.StarFilled else SfSymbol.Star
        "person" in name -> SfSymbol.PersonFilled
        "info" in name -> SfSymbol.InfoCircle
        else -> SfSymbol.SquareStack
    }
}

@Composable
internal fun GlasmioShellChrome(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    settledIndex: Int,
    pagerScrolling: Boolean,
    onSelected: (Int) -> Unit,
    hideBottomBar: Boolean,
    observeScroll: Boolean,
    autoCompactNavigationBar: Boolean,
    useNavigationRail: Boolean,
    modifier: Modifier = Modifier,
    topBar: ComposableContent? = null,
    content: @Composable (PaddingValues, PageHostHandle) -> Unit,
) {
    val registry = remember { GlasmioPageScrollRegistry() }
    GlasmioContent {
        val backdrop = LocalGlasmioNavigationBackdrop.current ?: rememberLayerBackdrop()
        val motion = remember { GlasmioNavHeaderMotion(selectedIndex) { _, _, _ -> GlasmioNavigationOperation.Tab } }
        LaunchedEffect(selectedIndex, settledIndex, pagerScrolling) {
            if (motion.interactionKey != selectedIndex) {
                motion.beginNavigation(motion.committedKey, selectedIndex, false)
            }
            if (!pagerScrolling && settledIndex == selectedIndex) motion.finish(selectedIndex)
        }
        val adaptive = rememberGlasmioAdaptiveNavigationState(initiallyExpanded = useNavigationRail)
        LaunchedEffect(useNavigationRail) { adaptive.sidebarExpanded = useNavigationRail }
        val showSidebar = useNavigationRail && !hideBottomBar && adaptive.sidebarExpanded
        val showBottom = !hideBottomBar && !showSidebar
        val navigationScroll = rememberGlasmioNavigationScrollState(
            scrollState = registry.states[selectedIndex],
            enabled = observeScroll && showBottom && autoCompactNavigationBar,
        )
        LaunchedEffect(navigationScroll, autoCompactNavigationBar) {
            if (!autoCompactNavigationBar) navigationScroll.expand()
        }
        val pageHandle = remember(navigationScroll) {
            PageHostHandle(nestedScrollConnection = navigationScroll.nestedScrollConnection)
        }
        val item = items[selectedIndex]
        val tabs = items.mapIndexed { index, entry ->
            GlasmioTabItem(index, entry.title, entry.symbol(index == selectedIndex))
        }
        GlasmioAdaptiveNavigationScaffold(
            state = adaptive,
            contentBackdrop = backdrop,
            modifier = modifier,
            layout = if (useNavigationRail) GlasmioNavigationLayout.TopTabs else GlasmioNavigationLayout.BottomBar,
            sidebarEnabled = !hideBottomBar,
            sidebar = {
                Column(
                    Modifier.fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items.forEachIndexed { index, entry ->
                        GlasmioSidebarRow(
                            title = entry.title,
                            selected = index == selectedIndex,
                            onClick = { onSelected(index) },
                            leading = {
                                AdaptiveIcon(
                                    if (index == selectedIndex) entry.selectedIcon else entry.icon,
                                    contentDescription = null,
                                )
                            },
                        )
                    }
                }
            },
        ) {
            val sidebarLabel = stringResource(if (showSidebar) R.string.uihelper_collapse_navigation else R.string.uihelper_expand_navigation)
            GlasmioNavigationScaffold(
                contentBackdrop = backdrop,
                motion = motion,
                modifier = Modifier.fillMaxSize(),
                header = { key ->
                    val index = key as Int
                    val entry = items[index]
                    val action = entry.action.takeIf { entry.trailingContent == null }
                    GlasmioHeaderSpec(
                        title = entry.compactTopBarTitle,
                        style = if (entry.leadingContent != null) {
                            GlasmioTopBarStyle.TwoLineLeading
                        } else {
                            GlasmioTopBarStyle.Default
                        },
                        scrollState = registry.headers[index] ?: GlasmioHeaderScrollState({ 0f }),
                        leading = if (useNavigationRail && !hideBottomBar) {
                            listOf(
                                GlasmioHeaderGroup(
                                    "sidebar",
                                    listOf(
                                        GlasmioHeaderAction("sidebar", showSidebar, sidebarLabel, adaptive::toggleSidebar) {
                                            GlasmioSidebarToggleIcon()
                                        },
                                    ),
                                ),
                            )
                        } else {
                            emptyList()
                        },
                        trailing = if (action == null) {
                            emptyList()
                        } else {
                            listOf(
                                GlasmioHeaderGroup(
                                    "action",
                                    listOf(
                                        GlasmioHeaderAction("action", action.icon.name, action.contentDescription ?: entry.title, action.onClick) {
                                            AdaptiveIcon(action.icon, action.contentDescription)
                                        },
                                    ),
                                ),
                            )
                        },
                    )
                },
                bottomBar = {
                    // This BoxScope overlays the header and shares its backdrop. App-owned
                    // buttons handle their own clicks and must not be wrapped in a HeaderAction.
                    item.trailingContent?.let { trailing ->
                        Row(
                            modifier = Modifier.fillMaxWidth().glasmioAdaptiveContent()
                                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.captionBar.only(WindowInsetsSides.Top)))
                                .height(GlasmioToolbarDefaults.Height)
                                .padding(horizontal = IosPageHorizontalPadding),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                            content = trailing,
                        )
                    }
                    if (showBottom) {
                        GlasmioNavigationBar(
                            items = tabs,
                            selectedKey = selectedIndex,
                            onSelected = onSelected,
                            onExpand = navigationScroll::expand,
                            compactProgress = navigationScroll.compactProgress,
                            compactSize = 48.dp,
                            backdrop = backdrop,
                            modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 360.dp)
                                .fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 8.dp)
                                .glasmioNavigationScrollHint(navigationScroll.scrollHintProgress)
                                .navigationBarsPadding(),
                        )
                    }
                },
            ) { headerPadding ->
                val direction = LocalLayoutDirection.current
                val padding = PaddingValues(
                    start = headerPadding.calculateStartPadding(direction),
                    top = headerPadding.calculateTopPadding(),
                    end = headerPadding.calculateEndPadding(direction),
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                        if (showBottom) NavigationBarSurfaceHeight + 32.dp else 24.dp,
                )
                CompositionLocalProvider(
                    LocalBlurBackdrop provides backdrop,
                    LocalGlasmioPageScrollRegistry provides registry,
                    LocalGlasmioSidebarAction provides (useNavigationRail && !hideBottomBar),
                    LocalPageHostHandle provides pageHandle,
                ) {
                    content(padding, pageHandle)
                }
            }
            // Preserve explicit app chrome overrides, without nesting another material scaffold.
            topBar?.invoke()
        }
    }
}
