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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.background.BackgroundSizing
import io.github.composefluent.background.Layer
import io.github.composefluent.component.ExpanderItemSeparator
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.DetailMetric
import io.github.xiaotong6666.uihelper.adaptive.DetailSection
import io.github.xiaotong6666.uihelper.adaptive.DetailTextRow
import io.github.xiaotong6666.uihelper.adaptive.WrapSafeText

@Composable
internal fun FluentCardLayer(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    cornerRadius: Dp = 8.dp,
    content: @Composable () -> Unit,
) {
    Layer(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = color,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        clipContent = true,
        // The native 1.dp card border matches Layer's rounded fill inset.
        backgroundSizing = BackgroundSizing.InnerBorderEdge,
        content = content,
    )
}

@Composable
internal fun FluentDetailSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    topPadding: Dp = 8.dp,
    bottomPadding: Dp = 6.dp,
) {
    FluentContent {
        Text(
            text = text,
            modifier = modifier
                .padding(start = 4.dp, top = topPadding, bottom = bottomPadding)
                .semantics { heading() },
            style = FluentTheme.typography.bodyStrong,
            color = FluentTheme.colors.text.text.primary,
        )
    }
}

@Composable
internal fun FluentMetricSummaryCard(
    metrics: List<DetailMetric>,
    modifier: Modifier = Modifier,
) {
    if (metrics.isEmpty()) return
    FluentContent {
        val colors = FluentTheme.colors
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            metrics.forEach { metric ->
                FluentCardLayer(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = metric.value,
                            style = FluentTheme.typography.subtitle.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.text.text.primary,
                        )
                        Text(
                            text = metric.label,
                            style = FluentTheme.typography.caption,
                            color = colors.text.text.secondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun FluentTextRowsCard(
    rows: List<DetailTextRow>,
    modifier: Modifier = Modifier,
) {
    if (rows.isEmpty()) return
    FluentContent {
        val colors = FluentTheme.colors
        FluentCardLayer(modifier = modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                rows.forEachIndexed { index, row ->
                    if (index > 0) {
                        ExpanderItemSeparator()
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        WrapSafeText(
                            text = row.title,
                            style = FluentTheme.typography.body,
                            color = colors.text.text.primary,
                        )
                        row.summary?.let { summary ->
                            WrapSafeText(
                                text = summary,
                                style = FluentTheme.typography.caption,
                                color = colors.text.text.secondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FluentDetailSectionsCard(
    sections: List<DetailSection>,
    modifier: Modifier = Modifier,
    labelWidth: Dp = 96.dp,
) {
    if (sections.isEmpty()) return
    FluentContent {
        val colors = FluentTheme.colors
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sections.forEach { section ->
                FluentCardLayer(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AdaptiveIcon(
                                imageVector = section.icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = colors.fillAccent.default,
                            )
                            Text(
                                text = section.title,
                                style = FluentTheme.typography.bodyStrong,
                                color = colors.text.text.primary,
                            )
                        }
                        section.fields.forEach { field ->
                            ExpanderItemSeparator()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = field.label,
                                    modifier = Modifier.width(labelWidth),
                                    style = FluentTheme.typography.caption,
                                    color = colors.text.text.secondary,
                                )
                                Spacer(Modifier.width(12.dp))
                                SelectionContainer(modifier = Modifier.weight(1f)) {
                                    WrapSafeText(
                                        text = field.value,
                                        style = FluentTheme.typography.body,
                                        color = colors.text.text.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FluentHeaderContentCard(
    title: String,
    summary: String?,
    modifier: Modifier = Modifier,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    FluentContent {
        val colors = FluentTheme.colors
        FluentCardLayer(modifier = modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = FluentTheme.typography.bodyStrong,
                    color = colors.text.text.primary,
                )
                if (!summary.isNullOrBlank()) {
                    WrapSafeText(
                        text = summary,
                        style = FluentTheme.typography.caption,
                        color = colors.text.text.secondary,
                    )
                }
                if (content != null) {
                    Spacer(Modifier.height(2.dp))
                    content()
                }
            }
        }
    }
}

@Composable
internal fun FluentInsetTextPanel(
    text: String,
    modifier: Modifier = Modifier,
    monospace: Boolean = false,
) {
    FluentContent {
        val colors = FluentTheme.colors
        Layer(
            modifier = modifier.fillMaxWidth(),
            shape = FluentTheme.shapes.control,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = null,
            backgroundSizing = BackgroundSizing.InnerBorderEdge,
        ) {
            SelectionContainer {
                WrapSafeText(
                    text = text,
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    style = FluentTheme.typography.body.copy(
                        fontFamily = if (monospace) FontFamily.Monospace else null,
                    ),
                    color = colors.text.text.primary,
                )
            }
        }
    }
}

@Composable
internal fun DetailGroupFluent(
    title: String,
    description: String?,
    modifier: Modifier,
    items: List<@Composable () -> Unit>,
) {
    FluentContent {
        val colors = FluentTheme.colors
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (title.isNotBlank()) {
                FluentDetailSectionTitle(text = title)
            }
            if (items.isNotEmpty()) {
                FluentCardLayer(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        items.forEachIndexed { index, item ->
                            if (index > 0) {
                                ExpanderItemSeparator()
                            }
                            item()
                        }
                    }
                }
            }
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    modifier = Modifier.padding(start = 4.dp),
                    style = FluentTheme.typography.caption,
                    color = colors.text.text.secondary,
                )
            }
        }
    }
}

@Composable
internal fun GroupedSurfaceFluent(
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    FluentContent {
        FluentCardLayer(modifier = modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth()) { content() }
        }
    }
}

@Composable
internal fun SettingsTextAreaItemFluent(
    value: String,
    onValueChange: (String) -> Unit,
    title: String,
    description: String,
    modifier: Modifier,
    maxLines: Int,
) {
    FluentContent {
        val colors = FluentTheme.colors
        FluentCardLayer(modifier = modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = maxLines,
                    header = {
                        Text(
                            text = title,
                            style = FluentTheme.typography.bodyStrong,
                            color = colors.text.text.primary,
                        )
                    },
                    placeholder = {
                        Text(
                            text = description,
                            style = FluentTheme.typography.body,
                            color = colors.text.text.secondary,
                        )
                    },
                )
            }
        }
    }
}
