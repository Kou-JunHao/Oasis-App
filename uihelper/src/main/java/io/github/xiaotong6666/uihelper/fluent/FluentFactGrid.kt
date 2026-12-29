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

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveVerticalDivider

/** Shared Fluent geometry for four facts. Each cell applies its supplied modifier to its root. */
@Suppress("ktlint:standard:function-naming")
@Composable
public fun FluentFactGrid(
    containerColor: Color,
    topStart: @Composable (Modifier) -> Unit,
    topEnd: @Composable (Modifier) -> Unit,
    bottomStart: @Composable (Modifier) -> Unit,
    bottomEnd: @Composable (Modifier) -> Unit,
    rowSeparator: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentContent {
        val shape = FluentTheme.shapes.overlay
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(containerColor, shape)
                .border(1.dp, FluentTheme.colors.stroke.card.default, shape),
        ) {
            FluentFactGridRow(start = topStart, end = topEnd)
            rowSeparator()
            FluentFactGridRow(start = bottomStart, end = bottomEnd)
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun FluentFactGridRow(
    start: @Composable (Modifier) -> Unit,
    end: @Composable (Modifier) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top,
    ) {
        start(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 10.dp))
        AdaptiveVerticalDivider()
        end(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 10.dp))
    }
}
