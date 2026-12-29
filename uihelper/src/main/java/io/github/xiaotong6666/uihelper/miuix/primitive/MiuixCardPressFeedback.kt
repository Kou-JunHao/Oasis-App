/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */
package io.github.xiaotong6666.uihelper.miuix.primitive

import androidx.compose.runtime.Composable
import io.github.xiaotong6666.uihelper.mode.LocalMiuixConfig
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
internal fun miuixCardPressFeedback(
    enabled: Boolean = LocalMiuixConfig.current.cardPressTransformEnabled,
    clickable: Boolean = true,
): PressFeedbackType = if (enabled && clickable) PressFeedbackType.Tilt else PressFeedbackType.None
