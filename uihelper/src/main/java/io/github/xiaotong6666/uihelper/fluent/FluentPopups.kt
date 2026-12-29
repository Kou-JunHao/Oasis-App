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

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.composefluent.FluentTheme
import io.github.composefluent.animation.FluentDuration
import io.github.composefluent.animation.FluentEasing
import io.github.composefluent.background.BackgroundSizing
import io.github.composefluent.background.Layer
import io.github.composefluent.component.Text
import io.github.xiaotong6666.uihelper.popup.PopupMenuGroup
import io.github.xiaotong6666.uihelper.popup.PopupMenuItem

@Composable
internal fun FluentPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<PopupMenuGroup>,
) {
    val nonEmpty = groups.filter { it.items.isNotEmpty() }
    val expandedState = remember { MutableTransitionState(false) }
    expandedState.targetState = expanded && nonEmpty.isNotEmpty()
    if (!expandedState.currentState && !expandedState.targetState) return

    val density = LocalDensity.current
    val statusBarTopPx = WindowInsets.statusBars.getTop(density)
    val positionProvider = remember(density, statusBarTopPx) {
        with(density) {
            ClampedBelowPopupPositionProvider(
                minTopPx = statusBarTopPx + 8.dp.roundToPx(),
                bottomMarginPx = 12.dp.roundToPx(),
                horizontalMarginPx = 8.dp.roundToPx(),
                gapPx = 4.dp.roundToPx(),
            )
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            clippingEnabled = true,
        ),
    ) {
        FluentContent {
            val colors = FluentTheme.colors
            val surfaceBg = colors.background.acrylic.default.compositeOver(colors.background.solid.base)
            AnimatedVisibility(
                visibleState = expandedState,
                enter = fadeIn(
                    tween(FluentDuration.ShortDuration, easing = FluentEasing.FastInvokeEasing),
                ) + slideInVertically(
                    tween(FluentDuration.ShortDuration, easing = FluentEasing.FastInvokeEasing),
                ),
                exit = fadeOut(
                    tween(FluentDuration.ShortDuration, easing = FluentEasing.FastDismissEasing),
                ),
            ) {
                Layer(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .widthIn(min = 156.dp, max = 260.dp),
                    shape = FluentTheme.shapes.overlay,
                    color = surfaceBg,
                    border = BorderStroke(1.dp, colors.stroke.surface.flyout),
                    elevation = 8.dp,
                    backgroundSizing = BackgroundSizing.InnerBorderEdge,
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        nonEmpty.forEachIndexed { groupIndex, group ->
                            if (groupIndex > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .height(1.dp)
                                        .background(colors.stroke.divider.default),
                                )
                            }
                            group.items.forEach { item ->
                                FluentPopupMenuItemRow(
                                    item = item,
                                    onDismissRequest = onDismissRequest,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FluentPopupMenuItemRow(
    item: PopupMenuItem,
    onDismissRequest: () -> Unit,
) {
    val colors = FluentTheme.colors
    val rowBg = if (item.selected) colors.subtleFill.secondary else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clip(FluentTheme.shapes.control)
            .background(rowBg)
            .semantics { selected = item.selected }
            .clickable(role = Role.Button) {
                onDismissRequest()
                item.onClick()
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item.selected) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.fillAccent.default),
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else {
            Spacer(modifier = Modifier.width(11.dp))
        }
        Text(
            text = item.label,
            style = FluentTheme.typography.body,
            color = colors.text.text.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal class ClampedBelowPopupPositionProvider(
    private val minTopPx: Int,
    private val bottomMarginPx: Int,
    private val horizontalMarginPx: Int,
    private val gapPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val minY = minTopPx.coerceAtLeast(0)
        val maxY = (windowSize.height - popupContentSize.height - bottomMarginPx).coerceAtLeast(minY)
        val belowY = anchorBounds.bottom + gapPx
        val minX = horizontalMarginPx.coerceAtLeast(0)
        val maxX = (windowSize.width - popupContentSize.width - horizontalMarginPx).coerceAtLeast(minX)
        val alignedX = if (layoutDirection == LayoutDirection.Rtl) {
            anchorBounds.left
        } else {
            anchorBounds.right - popupContentSize.width
        }
        return IntOffset(
            x = alignedX.coerceIn(minX, maxX),
            y = belowY.coerceIn(minY, maxY),
        )
    }
}
