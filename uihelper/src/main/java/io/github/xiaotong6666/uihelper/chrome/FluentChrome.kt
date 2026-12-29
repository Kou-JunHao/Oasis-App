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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.composefluent.FluentTheme
import io.github.composefluent.animation.FluentDuration
import io.github.composefluent.animation.FluentEasing
import io.github.composefluent.background.MaterialContainer
import io.github.composefluent.background.MaterialDefaults
import io.github.composefluent.component.Icon
import io.github.composefluent.component.NavigationDisplayMode
import io.github.composefluent.component.NavigationView
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.component.menuItem
import io.github.composefluent.component.rememberNavigationState
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.fluent.fluentMicaPageColor
import io.github.xiaotong6666.uihelper.fluent.resolveFluentIcon
import io.github.xiaotong6666.uihelper.mode.LocalFluentConfig

private val FluentTopBarHeight = 64.dp
private val FluentBottomBarHeight = 64.dp
private val LocalFluentCoolNavigationMica = staticCompositionLocalOf { false }

internal fun fluentMicaNavGradientStops(
    colors: io.github.composefluent.Colors,
    overlayAlpha: Float = 1f,
): List<Color> {
    val base = if (colors.darkMode) colors.background.mica.base else colors.background.acrylic.default
    val accent = colors.fillAccent.default
    val alphas = if (colors.darkMode) {
        listOf(0.10f, 0.05f, 0.02f)
    } else {
        listOf(0.08f, 0.045f, 0.025f)
    }
    return alphas.map { tintAlpha ->
        accent.copy(alpha = tintAlpha).compositeOver(base).copy(alpha = overlayAlpha)
    }
}

private fun fluentMicaNavBrush(
    colors: io.github.composefluent.Colors,
    overlayAlpha: Float = 1f,
): Brush = Brush.linearGradient(colors = fluentMicaNavGradientStops(colors, overlayAlpha))

/**
 * Opts the wide Fluent navigation rail into the Gallery's cool backdrop preview.
 * Other skins, phone navigation, and content surfaces retain their normal palettes.
 */
@Composable
fun ProvideFluentCoolNavigationMica(
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalFluentCoolNavigationMica provides enabled, content = content)
}

/**
 * Fluent 2 (Windows 11) navigation shell: uses [NavigationView] in compact rail mode on wide
 * screens, and edge-to-edge scrolling underneath frosted Acrylic top and bottom bars on phones.
 */
@Composable
fun FluentPageScaffold(
    title: String,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    FluentContent {
        val colors = FluentTheme.colors
        val coolMicaSurface = LocalFluentConfig.current.coolMicaSurface
        val pageBg = remember(colors, coolMicaSurface) { fluentMicaPageColor(colors, coolMicaSurface) }
        val systemInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        val safeTop = systemInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        val safeBottom = systemInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        val layoutDirection = LocalLayoutDirection.current
        val topInsetPadding = safeTop.asPaddingValues()
        val bottomInsetPadding = safeBottom.asPaddingValues()
        val contentPadding = PaddingValues(
            start = maxOf(
                topInsetPadding.calculateStartPadding(layoutDirection),
                bottomInsetPadding.calculateStartPadding(layoutDirection),
            ),
            end = maxOf(
                topInsetPadding.calculateEndPadding(layoutDirection),
                bottomInsetPadding.calculateEndPadding(layoutDirection),
            ),
            top = topInsetPadding.calculateTopPadding() + FluentTopBarHeight,
            bottom = bottomInsetPadding.calculateBottomPadding(),
        )

        MaterialContainer(
            modifier = modifier
                .fillMaxSize()
                .background(pageBg),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .behindMaterial(),
            ) {
                content(contentPadding)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(pageBg)
                    .windowInsetsPadding(safeTop),
            ) {
                FluentTopBarRow(
                    title = title,
                    leadingContent = leadingContent,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun FluentShellChrome(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    hideBottomBar: Boolean,
    useNavigationRail: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    FluentContent {
        val colors = FluentTheme.colors
        val coolMicaSurface = LocalFluentConfig.current.coolMicaSurface
        val pageBg = remember(colors, coolMicaSurface) { fluentMicaPageColor(colors, coolMicaSurface) }
        val tabMicaBrush = remember(colors) { fluentMicaNavBrush(colors) }
        val activeItem = items.getOrNull(selectedIndex) ?: items.first()
        val safeTop = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        val safeBottom = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)

        if (useNavigationRail && !hideBottomBar) {
            val navState = rememberNavigationState(initialExpanded = false)
            val chromeBackdrop = if (LocalFluentCoolNavigationMica.current || coolMicaSurface) {
                Modifier.background(tabMicaBrush)
            } else {
                Modifier.background(pageBg)
            }
            NavigationView(
                modifier = modifier
                    .fillMaxSize()
                    .then(chromeBackdrop)
                    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)),
                displayMode = NavigationDisplayMode.LeftCompact,
                state = navState,
                color = pageBg,
                menuItems = {
                    items.forEachIndexed { index, item ->
                        val isSelected = index == selectedIndex
                        menuItem(
                            selected = isSelected,
                            onClick = { onSelected(index) },
                            text = {
                                Text(
                                    text = item.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = FluentTheme.typography.body,
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = resolveFluentIcon(
                                        icon = if (isSelected) item.selectedIcon else item.icon,
                                        filled = isSelected,
                                    ),
                                    contentDescription = item.title,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                    }
                },
            ) {
                // The top header belongs to the same content surface as the destination.
                Column(modifier = Modifier.fillMaxSize()) {
                    FluentTopHeader(item = activeItem, modifier = Modifier.fillMaxWidth())
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        content(PaddingValues(0.dp))
                    }
                }
            }
        } else {
            val layoutDirection = LocalLayoutDirection.current
            val topInsetPadding = safeTop.asPaddingValues()
            val bottomInsetPadding = safeBottom.asPaddingValues()
            val contentPadding = PaddingValues(
                start = maxOf(
                    topInsetPadding.calculateStartPadding(layoutDirection),
                    bottomInsetPadding.calculateStartPadding(layoutDirection),
                ),
                end = maxOf(
                    topInsetPadding.calculateEndPadding(layoutDirection),
                    bottomInsetPadding.calculateEndPadding(layoutDirection),
                ),
                top = topInsetPadding.calculateTopPadding() + FluentTopBarHeight,
                bottom = bottomInsetPadding.calculateBottomPadding() +
                    if (hideBottomBar) 0.dp else FluentBottomBarHeight,
            )

            MaterialContainer(
                modifier = modifier
                    .fillMaxSize()
                    .background(pageBg),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .behindMaterial(),
                ) {
                    content(contentPadding)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(pageBg)
                        .windowInsetsPadding(safeTop),
                ) {
                    FluentTopHeader(item = activeItem, modifier = Modifier.fillMaxWidth())
                }

                if (!hideBottomBar) {
                    val bottomBarBackground = if (LocalFluentCoolNavigationMica.current || coolMicaSurface) {
                        val bottomBarBrush = remember(colors) { fluentMicaNavBrush(colors, overlayAlpha = 0.92f) }
                        Modifier.background(bottomBarBrush)
                    } else {
                        Modifier.background(colors.background.layerOnAcrylic.default)
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .materialOverlay(MaterialDefaults.acrylicDefault())
                            .then(bottomBarBackground),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(colors.stroke.divider.default),
                        )
                        FluentBottomNavigationBar(
                            items = items,
                            selectedIndex = selectedIndex,
                            onSelected = onSelected,
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(safeBottom),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FluentTopHeader(
    item: NavigationShellItem,
    modifier: Modifier = Modifier,
) {
    FluentTopBarRow(
        title = item.topBarTitle,
        leadingContent = item.leadingContent,
        modifier = modifier,
        trailingContent = if (item.trailingContent != null) {
            {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item.trailingContent.invoke(this)
                }
            }
        } else if (item.action != null) {
            {
                val action = item.action
                SubtleButton(
                    onClick = action.onClick,
                    iconOnly = true,
                ) {
                    Icon(
                        imageVector = resolveFluentIcon(action.icon),
                        contentDescription = action.contentDescription,
                        modifier = Modifier.size(18.dp),
                        tint = FluentTheme.colors.fillAccent.default,
                    )
                }
            }
        } else {
            null
        },
    )
}

@Composable
private fun FluentTopBarRow(
    title: String,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = FluentTheme.colors
    Row(
        modifier = modifier
            .height(FluentTopBarHeight)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = FluentTheme.typography.titleLarge.copy(
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
            ),
            color = colors.text.text.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        trailingContent?.invoke()
    }
}

@Composable
private fun FluentBottomNavigationBar(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FluentTheme.colors
    Row(
        modifier = modifier
            .height(FluentBottomBarHeight)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val spec = tween<Color>(
                durationMillis = FluentDuration.QuickDuration,
                easing = FluentEasing.FastInvokeEasing,
            )
            val accentColor = colors.fillAccent.default
            val iconColor by animateColorAsState(
                targetValue = if (isSelected) accentColor else colors.text.text.secondary,
                animationSpec = spec,
                label = "FluentNavIcon",
            )
            val labelColor by animateColorAsState(
                targetValue = if (isSelected) accentColor else colors.text.text.secondary,
                animationSpec = spec,
                label = "FluentNavLabel",
            )
            val pressOverlay = if (pressed) colors.subtleFill.secondary else Color.Transparent

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(FluentTheme.shapes.control)
                    .background(pressOverlay)
                    .selectable(
                        selected = isSelected,
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelected(index) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = resolveFluentIcon(
                            icon = if (isSelected) item.selectedIcon else item.icon,
                            filled = isSelected,
                        ),
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(21.dp),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.title,
                        style = FluentTheme.typography.caption.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
