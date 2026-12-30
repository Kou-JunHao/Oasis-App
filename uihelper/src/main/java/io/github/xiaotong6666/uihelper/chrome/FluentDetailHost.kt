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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.background.MaterialContainer
import io.github.composefluent.background.MaterialDefaults
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.ExpanderItemSeparator
import io.github.composefluent.component.Icon
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.component.TooltipBox
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.xiaotong6666.uihelper.R
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.fluent.fluentMicaPageColor
import io.github.xiaotong6666.uihelper.mode.LocalFluentConfig
import io.github.xiaotong6666.uihelper.popup.PopupMenuGroup
import io.github.xiaotong6666.uihelper.popup.PopupMenuIconButton
import io.github.composefluent.icons.Icons as FluentIcons

private val FluentDetailBarHeight = 60.dp

@Composable
internal fun DetailPageHostFluent(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: List<DetailToolbarAction> = emptyList(),
    overflowGroups: List<PopupMenuGroup> = emptyList(),
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    contentWindowInsets: WindowInsets? = null,
    enableBlurBackdrop: Boolean = true,
    content: @Composable (PaddingValues, Modifier) -> Unit,
) {
    FluentContent {
        val colors = FluentTheme.colors
        val coolMicaSurface = LocalFluentConfig.current.coolMicaSurface
        val pageBg = remember(colors, coolMicaSurface) { fluentMicaPageColor(colors, coolMicaSurface) }
        val insets = contentWindowInsets ?: WindowInsets.systemBars.union(WindowInsets.displayCutout)
        val safeTop = insets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        val safeBottom = insets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        val layoutDirection = LocalLayoutDirection.current
        val topPad = safeTop.asPaddingValues()
        val bottomPad = safeBottom.asPaddingValues()
        val contentPadding = PaddingValues(
            start = maxOf(topPad.calculateStartPadding(layoutDirection), bottomPad.calculateStartPadding(layoutDirection)),
            end = maxOf(topPad.calculateEndPadding(layoutDirection), bottomPad.calculateEndPadding(layoutDirection)),
            top = topPad.calculateTopPadding() + FluentDetailBarHeight,
            bottom = bottomPad.calculateBottomPadding(),
        )

        MaterialContainer(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBg),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (enableBlurBackdrop) Modifier.behindMaterial() else Modifier),
            ) {
                content(contentPadding, Modifier)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .then(
                        if (enableBlurBackdrop) {
                            Modifier.materialOverlay(MaterialDefaults.thinAcrylic())
                        } else {
                            Modifier
                        },
                    )
                    .background(colors.background.layerOnAcrylic.default)
                    .windowInsetsPadding(safeTop),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FluentDetailBarHeight)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) {
                        FluentDetailBackButton(onClick = onBack)
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = title,
                            style = FluentTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.text.text.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = FluentTheme.typography.caption,
                                color = colors.text.text.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        actions.forEach { action ->
                            if (action.style == DetailToolbarActionStyle.Accent) {
                                AccentButton(onClick = action.onClick, iconOnly = true) {
                                    AdaptiveIcon(action.icon, action.contentDescription, Modifier.size(18.dp))
                                }
                            } else {
                                SubtleButton(onClick = action.onClick, iconOnly = true) {
                                    AdaptiveIcon(action.icon, action.contentDescription, Modifier.size(18.dp))
                                }
                            }
                        }
                        if (overflowGroups.any { it.items.isNotEmpty() }) {
                            PopupMenuIconButton(
                                icon = Icons.Rounded.MoreVert,
                                contentDescription = null,
                                groups = overflowGroups,
                            )
                        }
                    }
                }
                ExpanderItemSeparator()
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(safeBottom)
                    .padding(16.dp),
            ) {
                snackbarHost()
            }

            val fabAlignment = when (floatingActionButtonPosition) {
                FabPosition.Center -> Alignment.BottomCenter
                FabPosition.Start -> Alignment.BottomStart
                else -> Alignment.BottomEnd
            }
            Box(
                modifier = Modifier
                    .align(fabAlignment)
                    .windowInsetsPadding(safeBottom)
                    .padding(16.dp),
            ) {
                floatingActionButton()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FluentDetailBackButton(onClick: () -> Unit) {
    val label = stringResource(R.string.uihelper_navigate_back)
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    TooltipBox(tooltip = { Text(text = label) }) {
        SubtleButton(
            onClick = onClick,
            iconOnly = true,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = FluentIcons.Regular.ArrowLeft,
                contentDescription = label,
                modifier = Modifier.size(16.dp).graphicsLayer {
                    scaleX = if (mirrored) -1f else 1f
                },
            )
        }
    }
}

@Composable
internal fun DetailPageBodyFluent(
    contentPadding: PaddingValues,
    scrollModifier: Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(scrollModifier)
            .padding(contentPadding),
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FluentFilterableListHost(
    state: SearchPageState,
    onStateChange: (SearchPageState) -> Unit,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    isCurrentPage: Boolean,
    contentPadding: PaddingValues,
    mainContent: @Composable (Modifier) -> Unit,
    searchResultContent: @Composable (Modifier, closeSearch: () -> Unit) -> Unit,
) {
    FluentContent {
        val colors = FluentTheme.colors
        val layoutDirection = LocalLayoutDirection.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = contentPadding.calculateStartPadding(layoutDirection),
                    end = contentPadding.calculateEndPadding(layoutDirection),
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding(),
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                TextField(
                    value = state.query,
                    onValueChange = { next ->
                        val nextStatus = if (next.isEmpty()) SearchPageState.Status.COLLAPSED else SearchPageState.Status.EXPANDED
                        onStateChange(state.copy(query = next, current = nextStatus))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isClearable = true,
                    placeholder = {
                        Text(
                            text = state.placeholder,
                            style = FluentTheme.typography.body,
                            color = colors.text.text.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        AdaptiveIcon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colors.text.text.secondary,
                        )
                    },
                )
            }
            val searching = state.query.isNotEmpty() || state.isExpanded()
            val canPullToRefresh = isCurrentPage && !searching
            val latestCanPullToRefresh = rememberUpdatedState(canPullToRefresh)
            val latestOnRefresh = rememberUpdatedState(onRefresh)
            val pullState = rememberPullToRefreshState()
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().pullToRefresh(
                    isRefreshing = isRefreshing,
                    state = pullState,
                    enabled = canPullToRefresh,
                    // A pending nested-scroll release can arrive after the modifier is disabled.
                    onRefresh = {
                        if (latestCanPullToRefresh.value) latestOnRefresh.value()
                    },
                ),
            ) {
                if (searching) {
                    searchResultContent(Modifier.fillMaxSize()) {
                        onStateChange(state.copy(query = "", current = SearchPageState.Status.COLLAPSED))
                    }
                } else {
                    mainContent(Modifier.fillMaxSize())
                }
                val pullProgress = if (canPullToRefresh) pullState.distanceFraction.coerceIn(0f, 1f) else 0f
                if (isRefreshing || pullProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp),
                    ) {
                        if (isRefreshing) {
                            ProgressRing(size = 24.dp)
                        } else {
                            ProgressRing(progress = pullProgress, size = 24.dp)
                        }
                    }
                }
            }
        }
    }
}
