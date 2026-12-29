/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Expander
import io.github.composefluent.component.Text
import io.github.xiaotong6666.uihelper.fluent.FluentContent

/** A standalone Fluent setting with a caption and a native expandable content slot. */
@Composable
fun FluentSettingsExpander(
    title: String,
    caption: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    toggleLabel: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    FluentContent {
        Expander(
            expanded = expanded,
            onExpandedChanged = onExpandedChange,
            heading = {
                Text(
                    text = title,
                    style = FluentTheme.typography.bodyStrong,
                    // The native clickable header merges this label with its existing action.
                    modifier = Modifier.semantics { onClick(label = toggleLabel, action = null) },
                )
            },
            caption = { Text(text = caption, style = FluentTheme.typography.caption) },
            modifier = modifier.fillMaxWidth(),
            shape = FluentTheme.shapes.overlay,
            icon = icon,
            expandContent = content,
        )
    }
}
