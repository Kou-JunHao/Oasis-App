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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.component.ListItem
import io.github.composefluent.component.ListItemSeparator

/** A nonselecting row in a shared Fluent surface; informational rows are not controls. */
@Suppress("ktlint:standard:function-naming")
@Composable
public fun FluentGroupedListRow(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    FluentContent {
        if (onClick == null) {
            // Match ListItem's outer 5.dp and inner 12.dp horizontal padding.
            Box(modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                content()
            }
        } else {
            ListItem(
                onClick = onClick,
                modifier = modifier.fillMaxWidth(),
                // ListItem already contributes 2.dp of outer vertical padding.
                text = { Box(Modifier.padding(vertical = 13.dp)) { content() } },
            )
        }
    }
}

/** The native divider for adjacent rows sharing a Fluent surface. */
@Suppress("ktlint:standard:function-naming")
@Composable
public fun FluentGroupedListSeparator(modifier: Modifier = Modifier) {
    FluentContent { ListItemSeparator(modifier) }
}
