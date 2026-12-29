/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults.flingBehavior
import androidx.compose.foundation.pager.PagerDefaults.pageNestedScrollConnection
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.xiaotong6666.uihelper.adaptive.shouldShowSplitPane
import io.github.xiaotong6666.uihelper.dialog.LocalMiuixShellGlassDetailsAvailable
import io.github.xiaotong6666.uihelper.material.materialChromeIconButtonColors
import io.github.xiaotong6666.uihelper.material.materialSurfaceLadder
import io.github.xiaotong6666.uihelper.material.scaffold.ExpressiveScaffold
import io.github.xiaotong6666.uihelper.material.scaffold.expressiveTopAppBarColors
import io.github.xiaotong6666.uihelper.material.scaffold.materialScaffoldEdgeToEdgeInsets
import io.github.xiaotong6666.uihelper.material.scaffold.materialTopBarEdgeToEdgeInsets
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurActive
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurEnabled
import io.github.xiaotong6666.uihelper.miuix.effect.MiuixBlurredChrome
import io.github.xiaotong6666.uihelper.miuix.effect.miuixChromeColor
import io.github.xiaotong6666.uihelper.miuix.effect.rememberMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.miuix.primitive.LocalMiuixGlassCascadeHost
import io.github.xiaotong6666.uihelper.miuix.primitive.MiuixGlassCascadeHost
import io.github.xiaotong6666.uihelper.miuix.primitive.resolveMiuixIcon
import io.github.xiaotong6666.uihelper.mode.LocalGlasmioConfig
import io.github.xiaotong6666.uihelper.mode.LocalMiuixConfig
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4Active
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4ChromeActive
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationRailValue
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.MiuixPopupHost
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.pagerGestureOverride
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar as MiuixFloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem as MiuixFloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail as MiuixNavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem as MiuixNavigationRailItem

@Stable
data class NavigationShellAction(
    val icon: ImageVector,
    val contentDescription: String? = null,
    val onClick: () -> Unit,
)

@Stable
data class NavigationShellItem(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val topBarTitle: String = title,
    val action: NavigationShellAction? = null,
    /** Optional short MIUIX collapsed title; expanded and Material titles stay [topBarTitle]. */
    val compactTopBarTitle: String = topBarTitle,
    /** Optional app-owned leading content in the native top bar (e.g. a brand glyph). */
    val leadingContent: (@Composable () -> Unit)? = null,
    /** Optional glyph next to expanded MIUIX title; pair with [leadingContent] for collapsed state. */
    val largeTitleLeadingContent: (@Composable () -> Unit)? = null,
    /** Optional app-owned action(s). Overrides [action] when supplied. */
    val trailingContent: (@Composable RowScope.() -> Unit)? = null,
    /** Custom Material title slot, e.g. a brand icon next to the title text. */
    val materialTitleContent: (@Composable () -> Unit)? = null,
    /**
     * Selects how horizontal page gestures are owned for this page. Region-aware pages keep one
     * stable parent recognizer for their whole lifetime and delegate gestures that start inside a
     * [pagerSwipeExclusion] region to that child.
     */
    val pagerGesturePolicy: NavigationShellPagerGesturePolicy = NavigationShellPagerGesturePolicy.Default,
    /** Optional Glasmio semantic symbol names; other skins keep their caller-owned vectors. */
    val glasmioSymbol: String? = null,
    val glasmioSelectedSymbol: String? = null,
)

enum class NavigationShellPagerGesturePolicy {
    Default,
    RegionAware,
}

enum class NavigationShellTopBarMode {
    Scrollable,
    Collapsed,
}

/**
 * Chooses which pager state drives shell chrome during page transitions.
 *
 * [SelectedPage] updates the top bar and navigation selection immediately when a destination is
 * requested, while the pager animates to that page. [VisiblePage] preserves the physical-page
 * mode, where shell chrome follows the page currently occupying most of the viewport.
 */
enum class NavigationShellPageSyncMode {
    SelectedPage,
    VisiblePage,
}

/** Controls which tab, if any, handles Back. Disabled lets the parent route host handle it. */
enum class NavigationShellBackBehavior { FirstPage, PreviousPage, Disabled }

private class NavigationShellPagerState(
    val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
    private val animatePageChanges: Boolean,
) {
    var selectedPage by mutableIntStateOf(pagerState.currentPage)
        private set

    var isNavigating by mutableStateOf(false)
        private set

    private var navJob: Job? = null

    fun animateToPage(targetIndex: Int) {
        if (targetIndex == selectedPage) return

        navJob?.cancel()
        selectedPage = targetIndex
        isNavigating = true

        navJob = coroutineScope.launch {
            val myJob = coroutineContext.job
            try {
                if (animatePageChanges) {
                    pagerState.springAnimateToPage(targetIndex)
                } else {
                    pagerState.scrollToPage(targetIndex)
                }
            } finally {
                if (navJob == myJob) {
                    isNavigating = false
                    if (pagerState.settledPage != targetIndex) {
                        selectedPage = pagerState.settledPage
                    }
                }
            }
        }
    }

    fun syncPage() {
        if (!isNavigating && selectedPage != pagerState.currentPage) {
            selectedPage = pagerState.currentPage
        }
    }

    suspend fun cancelNavigation() {
        navJob?.cancelAndJoin()
        navJob = null
        isNavigating = false
        selectedPage = pagerState.settledPage
    }
}

@Composable
private fun rememberNavigationShellPagerState(
    pagerState: PagerState,
    animatePageChanges: Boolean,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
): NavigationShellPagerState = remember(pagerState, coroutineScope, animatePageChanges) {
    NavigationShellPagerState(pagerState, coroutineScope, animatePageChanges)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdaptiveNavigationShell(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    topBarMode: NavigationShellTopBarMode = NavigationShellTopBarMode.Scrollable,
    enableMiuixBlur: Boolean = LocalMiuixBlurEnabled.current,
    enableMiuixFloatingBottomBar: Boolean = LocalMiuixConfig.current.floatingBottomBar,
    navigationRail: Boolean? = null,
    swipeNavigationEnabled: Boolean = true,
    backBehavior: NavigationShellBackBehavior = NavigationShellBackBehavior.FirstPage,
    onBackRequested: ((currentPage: Int) -> Unit)? = null,
    pageSyncMode: NavigationShellPageSyncMode = NavigationShellPageSyncMode.SelectedPage,
    autoCompactGlasmioNavigationBar: Boolean = LocalGlasmioConfig.current.autoCompactNavigationBar,
    content: @Composable (pageIndex: Int, contentPadding: PaddingValues, isCurrentPage: Boolean, pageModifier: Modifier) -> Unit,
) {
    if (items.isEmpty()) return

    val coercedSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val useNavigationRail = navigationRail ?: shouldShowSplitPane()
    val pagerMode = PagerInterceptionMode.CrossAxis
    val pagerState = rememberPagerState(initialPage = coercedSelectedIndex, pageCount = { items.size })
    val pagerFlingBehavior = flingBehavior(pagerState, snapAnimationSpec = PagerNavigationSpringSpec)
    val pagerSwipeExclusions = remember { PagerSwipeExclusionRegistry() }
    val shellPagerState = rememberNavigationShellPagerState(
        pagerState = pagerState,
        animatePageChanges = !useNavigationRail,
    )
    val settledPage = pagerState.settledPage
    val pageUsesRegionAwarePager = usesRegionAwarePager(
        uiMode = LocalUiMode.current,
        policies = items.map { it.pagerGesturePolicy },
        settledPage = settledPage,
    )
    val useCustomPagerGestures = swipeNavigationEnabled && !pageUsesRegionAwarePager
    val interceptPagerGestures = useCustomPagerGestures && pagerMode == PagerInterceptionMode.CrossAxis
    // Keep the physical-page behavior available for consumers that explicitly want chrome to
    // follow the viewport during a transition. By default, shellPagerState.selectedPage is updated
    // immediately by animateToPage(), so navigation chrome reacts to the requested destination
    // before the pager animation completes.
    val visiblePageIndex by remember(pagerState, items.size) {
        derivedStateOf {
            visiblePagerPage(
                currentPage = pagerState.currentPage,
                currentPageOffsetFraction = pagerState.currentPageOffsetFraction,
                settledPage = pagerState.settledPage,
                isScrollInProgress = pagerState.isScrollInProgress,
                pageCount = items.size,
            )
        }
    }
    val activePageIndex = when (pageSyncMode) {
        NavigationShellPageSyncMode.SelectedPage ->
            shellPagerState.selectedPage.coerceIn(0, items.lastIndex)

        NavigationShellPageSyncMode.VisiblePage -> visiblePageIndex
    }
    val currentContentPageIndex = when (pageSyncMode) {
        NavigationShellPageSyncMode.SelectedPage -> settledPage.coerceIn(0, items.lastIndex)
        NavigationShellPageSyncMode.VisiblePage -> visiblePageIndex
    }
    val activeItem = items[activePageIndex]
    val appChromeState = rememberAppChromeState()
    val chromeSpec = appChromeState.spec
    // Vertical events from the outgoing and incoming page must not compete for
    // the one shared title while the gesture belongs to the horizontal pager.
    val canScrollMiuixChrome = remember(pagerState) { { !pagerState.isScrollInProgress } }
    val miuixScrollBehavior = MiuixScrollBehavior(canScroll = canScrollMiuixChrome)
    val isTopBarScrollable = topBarMode == NavigationShellTopBarMode.Scrollable
    var contentReady by remember { mutableStateOf(false) }
    var navigationRailExpanded by rememberSaveable { mutableStateOf(false) }
    val onPageSelected: (Int) -> Unit = { index ->
        val shouldNavigate = when (pageSyncMode) {
            NavigationShellPageSyncMode.SelectedPage -> shellPagerState.selectedPage != index

            NavigationShellPageSyncMode.VisiblePage ->
                pagerState.isScrollInProgress || settledPage != index
        }
        if (shouldNavigate) {
            shellPagerState.animateToPage(index)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        shellPagerState.syncPage()
    }

    LaunchedEffect(settledPage) {
        if (selectedIndex != settledPage) {
            onSelectedIndexChange(settledPage)
        }
    }

    LaunchedEffect(selectedIndex) {
        val targetIndex = selectedIndex.coerceIn(0, items.lastIndex)
        if (!shellPagerState.isNavigating && targetIndex != shellPagerState.selectedPage) {
            shellPagerState.animateToPage(targetIndex)
        }
    }

    LaunchedEffect(pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress && shellPagerState.isNavigating) {
            shellPagerState.cancelNavigation()
        }
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        contentReady = true
    }

    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = activePageIndex != 0 && (backBehavior != NavigationShellBackBehavior.Disabled || onBackRequested != null),
        onBackCompleted = {
            if (onBackRequested != null) {
                onBackRequested(activePageIndex)
            } else {
                when (backBehavior) {
                    NavigationShellBackBehavior.FirstPage -> onPageSelected(0)
                    NavigationShellBackBehavior.PreviousPage -> onPageSelected(activePageIndex - 1)
                    NavigationShellBackBehavior.Disabled -> Unit
                }
            }
        },
    )

    when (LocalUiMode.current) {
        UiMode.Miuix -> {
            val glass = isMiuixOs4ChromeActive()
            val glassEffects = isMiuixOs4Active()
            val blurBackdrop = rememberMiuixBlurBackdrop(glassEffects || enableMiuixBlur)
            val glassCascadeHost = if (glass) {
                // The native cascade can animate on Android 12 with a static surface.
                val cascadeBackdrop = rememberUpdatedState(
                    blurBackdrop.takeIf { glassEffects && !chromeSpec.consumeOuterScroll },
                )
                remember { MiuixGlassCascadeHost(cascadeBackdrop) }
            } else {
                null
            }
            val blurActive = blurBackdrop != null
            val glassRailState = if (glass) rememberResponsiveMiuixGlassRailState() else null
            val visibleGlassRail = glassRailState?.takeIf { useNavigationRail && !chromeSpec.hideBottomBar }
            val popupHost: ComposableContent = chromeSpec.miuixPopupHost ?: { MiuixPopupHost() }
            val pageHostHandle = remember(miuixScrollBehavior, isTopBarScrollable) {
                if (isTopBarScrollable) {
                    PageHostHandle(
                        nestedScrollConnection = miuixScrollBehavior.nestedScrollConnection,
                        collapsedFractionProvider = { miuixScrollBehavior.state.collapsedFraction },
                    )
                } else {
                    PageHostHandle(collapsedFractionProvider = { 1f })
                }
            }
            top.yukonga.miuix.kmp.basic.Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .then(modifier),
                topBar = {
                    CompositionLocalProvider(LocalMiuixBlurActive provides blurActive) {
                        val defaultTopBar: ComposableContent = {
                            if (glass) {
                                MiuixGlassShellTopBar(
                                    item = activeItem,
                                    backdrop = blurBackdrop,
                                    scrollBehavior = miuixScrollBehavior.takeIf { isTopBarScrollable },
                                    railState = visibleGlassRail,
                                )
                            } else {
                                if (isTopBarScrollable) {
                                    val largeLeading = activeItem.largeTitleLeadingContent
                                    MiuixLargeTitleTopBar(
                                        title = activeItem.topBarTitle,
                                        compactTitle = activeItem.compactTopBarTitle,
                                        color = miuixChromeColor(blurActive),
                                        titleColor = MiuixTheme.colorScheme.onSurface,
                                        expandedLeadingContent = largeLeading,
                                        compactLeadingContent = activeItem.leadingContent,
                                        actions = {
                                            if (activeItem.trailingContent != null) {
                                                activeItem.trailingContent.invoke(this)
                                            } else {
                                                activeItem.action?.let { item ->
                                                    top.yukonga.miuix.kmp.basic.IconButton(onClick = item.onClick) {
                                                        Icon(
                                                            imageVector = resolveMiuixIcon(item.icon),
                                                            contentDescription = item.contentDescription,
                                                            tint = MiuixTheme.colorScheme.onSurface,
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        scrollBehavior = miuixScrollBehavior,
                                    )
                                } else {
                                    top.yukonga.miuix.kmp.basic.SmallTopAppBar(
                                        title = activeItem.topBarTitle,
                                        color = miuixChromeColor(blurActive),
                                        navigationIcon = { activeItem.leadingContent?.invoke() },
                                        actions = {
                                            if (activeItem.trailingContent != null) {
                                                activeItem.trailingContent.invoke(this)
                                            } else {
                                                activeItem.action?.let { item ->
                                                    top.yukonga.miuix.kmp.basic.IconButton(
                                                        onClick = item.onClick,
                                                    ) {
                                                        Icon(
                                                            imageVector = resolveMiuixIcon(item.icon),
                                                            contentDescription = item.contentDescription,
                                                            tint = MiuixTheme.colorScheme.onSurface,
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                        val topBar: ComposableContent = {
                            val miuixTopBar = chromeSpec.miuixTopBar
                            val miuixTopBarWrapper = chromeSpec.miuixTopBarWrapper
                            when {
                                miuixTopBar != null -> miuixTopBar()
                                miuixTopBarWrapper != null -> miuixTopBarWrapper(defaultTopBar)
                                else -> defaultTopBar()
                            }
                        }
                        if (glass) topBar() else MiuixBlurredChrome(backdrop = blurBackdrop, content = topBar)
                    }
                },
                popupHost = {
                    // Native scaffold draws this layer above the top bar. Actual popups
                    // stay above the rail, and the rail stays outside the recording.
                    if (visibleGlassRail != null) {
                        MiuixGlassShellRail(
                            items = items,
                            selectedIndex = activePageIndex,
                            onSelectedIndexChange = onPageSelected,
                            backdrop = blurBackdrop.takeUnless { chromeSpec.consumeOuterScroll },
                            state = visibleGlassRail,
                        )
                    }
                    glassCascadeHost?.Content()
                    popupHost()
                },
                bottomBar = if (chromeSpec.hideBottomBar || useNavigationRail) {
                    {}
                } else {
                    {
                        if (glass) {
                            MiuixGlassShellBottomBar(
                                items = items,
                                selectedIndex = activePageIndex,
                                onSelectedIndexChange = onPageSelected,
                                backdrop = blurBackdrop,
                            )
                        } else if (enableMiuixFloatingBottomBar) {
                            MiuixFloatingNavigationBar {
                                items.forEachIndexed { index, item ->
                                    MiuixFloatingNavigationBarItem(
                                        selected = activePageIndex == index,
                                        onClick = { onPageSelected(index) },
                                        icon = resolveMiuixIcon(item.icon),
                                        label = item.title,
                                    )
                                }
                            }
                        } else {
                            MiuixBlurredChrome(backdrop = blurBackdrop) {
                                MiuixNavigationBar(
                                    color = miuixChromeColor(blurActive),
                                ) {
                                    items.forEachIndexed { index, item ->
                                        MiuixNavigationBarItem(
                                            selected = activePageIndex == index,
                                            onClick = { onPageSelected(index) },
                                            icon = resolveMiuixIcon(item.icon),
                                            label = item.title,
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
            ) { paddingValues ->
                val pagePadding = miuixGlassRailPadding(paddingValues, visibleGlassRail)
                CompositionLocalProvider(
                    LocalAppChromeState provides appChromeState,
                    LocalPageHostHandle provides pageHostHandle,
                    LocalPagerSwipeExclusionRegistry provides pagerSwipeExclusions,
                    LocalMiuixBlurActive provides blurActive,
                    LocalMiuixBlurBackdrop provides blurBackdrop,
                    LocalMiuixGlassCascadeHost provides glassCascadeHost,
                    LocalMiuixShellGlassDetailsAvailable provides (glass && chromeSpec.miuixPopupHost == null),
                    LocalMiuixNestedScrollConnection provides miuixScrollBehavior.nestedScrollConnection.takeIf { isTopBarScrollable },
                    LocalMiuixCollapsedFractionProvider provides {
                        if (isTopBarScrollable) miuixScrollBehavior.state.collapsedFraction else 1f
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                // Pager neighbours can draw together. Keep one backdrop owner
                                // even when a page handles its own nested scrolling.
                                if (blurBackdrop != null) {
                                    Modifier.layerBackdrop(blurBackdrop)
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        if (useNavigationRail && !chromeSpec.hideBottomBar && visibleGlassRail == null) {
                            val railState = rememberNavigationRailState(
                                initialValue = if (navigationRailExpanded) {
                                    NavigationRailValue.Expanded
                                } else {
                                    NavigationRailValue.Collapsed
                                },
                            )
                            LaunchedEffect(railState.currentValue) {
                                navigationRailExpanded = railState.isExpanded
                            }
                            MiuixNavigationRail(
                                modifier = Modifier.fillMaxHeight(),
                                state = railState,
                                color = MiuixTheme.colorScheme.surface,
                                expandContentDescription = stringResource(io.github.xiaotong6666.uihelper.R.string.uihelper_expand_navigation),
                                collapseContentDescription = stringResource(io.github.xiaotong6666.uihelper.R.string.uihelper_collapse_navigation),
                            ) {
                                items.forEachIndexed { index, item ->
                                    MiuixNavigationRailItem(
                                        selected = activePageIndex == index,
                                        onClick = { onPageSelected(index) },
                                        icon = resolveMiuixIcon(item.icon),
                                        label = item.title,
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .pagerSwipeExclusionHost(
                                    registry = pagerSwipeExclusions,
                                    page = settledPage,
                                    pagerState = pagerState,
                                    enabled = swipeNavigationEnabled && pageUsesRegionAwarePager,
                                    settleAnimationSpec = PagerNavigationSpringSpec,
                                ),
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pagerGestureOverride(
                                        pagerState = pagerState,
                                        flingBehavior = pagerFlingBehavior,
                                        mode = pagerMode,
                                        enabled = useCustomPagerGestures,
                                    ),
                                beyondViewportPageCount = if (contentReady) minOf(3, items.lastIndex) else 0,
                                overscrollEffect = null,
                                userScrollEnabled = swipeNavigationEnabled && !pageUsesRegionAwarePager && !interceptPagerGestures,
                                pageNestedScrollConnection = if (interceptPagerGestures) {
                                    PagerGestureNestedScrollConnection
                                } else {
                                    pageNestedScrollConnection(
                                        state = pagerState,
                                        orientation = Orientation.Horizontal,
                                    )
                                },
                                flingBehavior = pagerFlingBehavior,
                            ) { page ->
                                if (!contentReady && page != settledPage) {
                                    return@HorizontalPager
                                }
                                val pageConnection = remember(page, pagerState, miuixScrollBehavior, items.size) {
                                    ActivePageNestedScrollConnection(miuixScrollBehavior.nestedScrollConnection) {
                                        isActivePageScrollOwner(
                                            page = page,
                                            visiblePage = visiblePagerPage(
                                                currentPage = pagerState.currentPage,
                                                currentPageOffsetFraction = pagerState.currentPageOffsetFraction,
                                                settledPage = pagerState.settledPage,
                                                isScrollInProgress = pagerState.isScrollInProgress,
                                                pageCount = items.size,
                                            ),
                                            isPagerScrolling = pagerState.isScrollInProgress,
                                        )
                                    }
                                }
                                val pageHost = remember(pageConnection, isTopBarScrollable) {
                                    if (isTopBarScrollable) {
                                        PageHostHandle(
                                            nestedScrollConnection = pageConnection,
                                            collapsedFractionProvider = { miuixScrollBehavior.state.collapsedFraction },
                                        )
                                    } else {
                                        PageHostHandle(collapsedFractionProvider = { 1f })
                                    }
                                }
                                val pageModifier = if (chromeSpec.consumeOuterScroll || !isTopBarScrollable) {
                                    Modifier
                                } else {
                                    Modifier.nestedScroll(pageConnection)
                                }
                                CompositionLocalProvider(
                                    LocalMiuixNestedScrollConnection provides pageConnection.takeIf { isTopBarScrollable },
                                    LocalPageHostHandle provides pageHost,
                                    LocalPagerSwipeExclusionPage provides page,
                                ) {
                                    content(
                                        page,
                                        pagePadding,
                                        page == currentContentPageIndex,
                                        pageModifier,
                                    )
                                }
                            }
                            chromeSpec.overlayContent?.invoke(pagePadding)
                        }
                    }
                }
            }
        }

        UiMode.Glasmio -> {
            GlasmioShellChrome(
                items = items,
                selectedIndex = activePageIndex,
                settledIndex = settledPage,
                pagerScrolling = pagerState.isScrollInProgress,
                onSelected = onPageSelected,
                hideBottomBar = chromeSpec.hideBottomBar,
                observeScroll = !chromeSpec.consumeOuterScroll && !pagerState.isScrollInProgress,
                autoCompactNavigationBar = autoCompactGlasmioNavigationBar,
                useNavigationRail = useNavigationRail,
                topBar = chromeSpec.glasmioTopBar,
                modifier = Modifier.fillMaxSize().then(modifier),
            ) { padding, pageHandle ->
                CompositionLocalProvider(
                    LocalAppChromeState provides appChromeState,
                    LocalPagerSwipeExclusionRegistry provides pagerSwipeExclusions,
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().pagerSwipeExclusionHost(
                            registry = pagerSwipeExclusions,
                            page = settledPage,
                            pagerState = pagerState,
                            enabled = swipeNavigationEnabled && pageUsesRegionAwarePager,
                            settleAnimationSpec = PagerNavigationSpringSpec,
                        ),
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize().pagerGestureOverride(
                                pagerState = pagerState,
                                flingBehavior = pagerFlingBehavior,
                                mode = pagerMode,
                                enabled = useCustomPagerGestures,
                            ),
                            beyondViewportPageCount = if (contentReady) minOf(3, items.lastIndex) else 0,
                            overscrollEffect = null,
                            userScrollEnabled = swipeNavigationEnabled && !pageUsesRegionAwarePager && !interceptPagerGestures,
                            pageNestedScrollConnection = if (interceptPagerGestures) {
                                PagerGestureNestedScrollConnection
                            } else {
                                pageNestedScrollConnection(pagerState, Orientation.Horizontal)
                            },
                            flingBehavior = pagerFlingBehavior,
                        ) { page ->
                            if (!contentReady && page != settledPage) return@HorizontalPager
                            val current = page == currentContentPageIndex
                            CompositionLocalProvider(
                                LocalPagerSwipeExclusionPage provides page,
                                LocalGlasmioPageIndex provides page,
                            ) {
                                // Only the active vertical scroller drives the native glass bar.
                                Box(if (current) pageHandle.nestedScroll(Modifier.fillMaxSize()) else Modifier.fillMaxSize()) {
                                    GlasmioShellPage(items[page], page, padding) { bodyPadding ->
                                        content(page, bodyPadding, current, Modifier)
                                    }
                                }
                            }
                        }
                        chromeSpec.overlayContent?.invoke(padding)
                    }
                }
            }
        }

        UiMode.Fluent -> {
            val pageHostHandle = remember { PageHostHandle(collapsedFractionProvider = { 1f }) }
            FluentShellChrome(
                items = items,
                selectedIndex = activePageIndex,
                onSelected = onPageSelected,
                hideBottomBar = chromeSpec.hideBottomBar,
                useNavigationRail = useNavigationRail,
                modifier = Modifier.fillMaxSize().then(modifier),
            ) { paddingValues ->
                CompositionLocalProvider(
                    LocalAppChromeState provides appChromeState,
                    LocalPageHostHandle provides pageHostHandle,
                    LocalPagerSwipeExclusionRegistry provides pagerSwipeExclusions,
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().pagerSwipeExclusionHost(
                            registry = pagerSwipeExclusions,
                            page = settledPage,
                            pagerState = pagerState,
                            enabled = swipeNavigationEnabled && pageUsesRegionAwarePager,
                            settleAnimationSpec = PagerNavigationSpringSpec,
                        ),
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize().pagerGestureOverride(
                                pagerState = pagerState,
                                flingBehavior = pagerFlingBehavior,
                                mode = pagerMode,
                                enabled = useCustomPagerGestures,
                            ),
                            beyondViewportPageCount = if (contentReady) minOf(3, items.lastIndex) else 0,
                            userScrollEnabled = swipeNavigationEnabled && !pageUsesRegionAwarePager && !interceptPagerGestures,
                            pageNestedScrollConnection = if (interceptPagerGestures) {
                                PagerGestureNestedScrollConnection
                            } else {
                                pageNestedScrollConnection(pagerState, Orientation.Horizontal)
                            },
                            flingBehavior = pagerFlingBehavior,
                        ) { page ->
                            if (!contentReady && page != settledPage) return@HorizontalPager
                            val current = page == currentContentPageIndex
                            CompositionLocalProvider(LocalPagerSwipeExclusionPage provides page) {
                                content(page, paddingValues, current, Modifier)
                            }
                        }
                        chromeSpec.overlayContent?.invoke(paddingValues)
                    }
                }
            }
        }

        UiMode.Material -> {
            val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
            val surfaces = materialSurfaceLadder()
            val pageHostHandle = remember(scrollBehavior, isTopBarScrollable) {
                if (isTopBarScrollable) {
                    PageHostHandle(
                        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
                        collapsedFractionProvider = { scrollBehavior.state.collapsedFraction },
                    )
                } else {
                    PageHostHandle(collapsedFractionProvider = { 1f })
                }
            }
            ExpressiveScaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .then(modifier)
                    .then(
                        if (chromeSpec.consumeOuterScroll || !isTopBarScrollable) {
                            Modifier
                        } else {
                            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        },
                    ),
                contentWindowInsets = materialScaffoldEdgeToEdgeInsets(),
                topBar = chromeSpec.materialTopBar ?: {
                    if (isTopBarScrollable) {
                        LargeFlexibleTopAppBar(
                            title = { activeItem.materialTitleContent?.invoke() ?: Text(text = activeItem.topBarTitle) },
                            navigationIcon = { if (activeItem.materialTitleContent == null) activeItem.leadingContent?.invoke() },
                            actions = {
                                if (activeItem.trailingContent != null) {
                                    activeItem.trailingContent.invoke(this)
                                } else {
                                    activeItem.action?.let { item ->
                                        IconButton(
                                            onClick = item.onClick,
                                            colors = materialChromeIconButtonColors(),
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.contentDescription,
                                            )
                                        }
                                    }
                                }
                            },
                            colors = expressiveTopAppBarColors(),
                            scrollBehavior = scrollBehavior,
                            windowInsets = materialTopBarEdgeToEdgeInsets(),
                        )
                    } else {
                        TopAppBar(
                            title = { activeItem.materialTitleContent?.invoke() ?: Text(text = activeItem.topBarTitle) },
                            navigationIcon = { if (activeItem.materialTitleContent == null) activeItem.leadingContent?.invoke() },
                            actions = {
                                if (activeItem.trailingContent != null) {
                                    activeItem.trailingContent.invoke(this)
                                } else {
                                    activeItem.action?.let { item ->
                                        IconButton(
                                            onClick = item.onClick,
                                            colors = materialChromeIconButtonColors(),
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.contentDescription,
                                            )
                                        }
                                    }
                                }
                            },
                            colors = expressiveTopAppBarColors(),
                            windowInsets = materialTopBarEdgeToEdgeInsets(),
                        )
                    }
                },
                bottomBar = if (chromeSpec.hideBottomBar || useNavigationRail) {
                    {}
                } else {
                    {
                        ShortNavigationBar(
                            containerColor = surfaces.page,
                            windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(
                                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                            ),
                        ) {
                            items.forEachIndexed { index, item ->
                                val selected = activePageIndex == index
                                ShortNavigationBarItem(
                                    selected = selected,
                                    onClick = { onPageSelected(index) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.icon,
                                            contentDescription = item.title,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                )
                            }
                        }
                    }
                },
            ) { paddingValues ->
                CompositionLocalProvider(
                    LocalAppChromeState provides appChromeState,
                    LocalPageHostHandle provides pageHostHandle,
                    LocalPagerSwipeExclusionRegistry provides pagerSwipeExclusions,
                    LocalMaterialNestedScrollConnection provides scrollBehavior.nestedScrollConnection.takeIf { isTopBarScrollable },
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavigationRail && !chromeSpec.hideBottomBar) {
                            val railState = rememberWideNavigationRailState(
                                initialValue = if (navigationRailExpanded) {
                                    WideNavigationRailValue.Expanded
                                } else {
                                    WideNavigationRailValue.Collapsed
                                },
                            )
                            val railScope = rememberCoroutineScope()
                            val railExpanded = railState.targetValue == WideNavigationRailValue.Expanded
                            LaunchedEffect(railState.targetValue) {
                                navigationRailExpanded =
                                    railState.targetValue == WideNavigationRailValue.Expanded
                            }
                            WideNavigationRail(
                                modifier = Modifier.fillMaxHeight(),
                                state = railState,
                                colors = WideNavigationRailDefaults.colors().copy(
                                    containerColor = surfaces.page,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                                windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(
                                    WindowInsetsSides.Start + WindowInsetsSides.Vertical,
                                ),
                                contentPadding = PaddingValues(vertical = 20.dp),
                                header = {
                                    IconButton(
                                        modifier = Modifier.padding(start = 24.dp),
                                        onClick = {
                                            railScope.launch {
                                                if (railExpanded) {
                                                    railState.collapse()
                                                } else {
                                                    railState.expand()
                                                }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (railExpanded) {
                                                Icons.AutoMirrored.Filled.MenuOpen
                                            } else {
                                                Icons.Filled.Menu
                                            },
                                            contentDescription = null,
                                        )
                                    }
                                },
                            ) {
                                items.forEachIndexed { index, item ->
                                    val selected = activePageIndex == index
                                    WideNavigationRailItem(
                                        railExpanded = railExpanded,
                                        selected = selected,
                                        onClick = { onPageSelected(index) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.icon,
                                                contentDescription = item.title,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .pagerSwipeExclusionHost(
                                    registry = pagerSwipeExclusions,
                                    page = settledPage,
                                    pagerState = pagerState,
                                    enabled = swipeNavigationEnabled && pageUsesRegionAwarePager,
                                    settleAnimationSpec = PagerNavigationSpringSpec,
                                ),
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pagerGestureOverride(
                                        pagerState = pagerState,
                                        flingBehavior = pagerFlingBehavior,
                                        mode = pagerMode,
                                        enabled = useCustomPagerGestures,
                                    ),
                                beyondViewportPageCount = if (contentReady) minOf(3, items.lastIndex) else 0,
                                overscrollEffect = null,
                                userScrollEnabled = swipeNavigationEnabled && !pageUsesRegionAwarePager && !interceptPagerGestures,
                                pageNestedScrollConnection = if (interceptPagerGestures) {
                                    PagerGestureNestedScrollConnection
                                } else {
                                    pageNestedScrollConnection(
                                        state = pagerState,
                                        orientation = Orientation.Horizontal,
                                    )
                                },
                                flingBehavior = pagerFlingBehavior,
                            ) { page ->
                                if (!contentReady && page != settledPage) {
                                    return@HorizontalPager
                                }
                                CompositionLocalProvider(LocalPagerSwipeExclusionPage provides page) {
                                    content(
                                        page,
                                        paddingValues,
                                        page == currentContentPageIndex,
                                        Modifier,
                                    )
                                }
                            }
                            chromeSpec.overlayContent?.invoke(paddingValues)
                        }
                    }
                }
            }
        }
    }
}
