/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4ChromeActive
import top.yukonga.miuix.kmp.glass.GlassDialog

internal enum class SceneDecisionAction { Confirm, Decline, Dismiss }
internal enum class SceneDecisionPresentation { MiuixGlass, Glasmio }

internal class SceneDecisionLatch {
    private var accepted by mutableStateOf(false)
    private var pending by mutableStateOf<SceneDecisionAction?>(null)

    val allowsChoice: Boolean get() = !accepted && pending == null

    fun choose(action: SceneDecisionAction, afterExit: Boolean): SceneDecisionAction? {
        if (!allowsChoice) return null
        accepted = true
        if (!afterExit) return action
        pending = action
        return null
    }

    fun finish(): SceneDecisionAction? = pending.also { pending = null }

    fun rearm() {
        accepted = false
    }

    fun cancelPending() {
        if (pending == null) return
        pending = null
        accepted = false
    }
}

@Stable
class AdaptiveSceneDecisionState internal constructor() {
    internal val latch = SceneDecisionLatch()
    internal var presentation by mutableStateOf<SceneDecisionPresentation?>(null)
    val isPresented: Boolean get() = presentation != null
}

@Composable
fun rememberAdaptiveSceneDecisionState(show: Boolean): AdaptiveSceneDecisionState {
    val state = remember { AdaptiveSceneDecisionState() }
    val glass = isMiuixOs4ChromeActive()
    LaunchedEffect(show, glass) {
        if (!glass && state.presentation == SceneDecisionPresentation.MiuixGlass) {
            // The original host is gone; do not treat losing its animation as user confirmation.
            state.presentation = null
            state.latch.cancelPending()
        }
        if (!show) state.latch.rearm()
    }
    return state
}

/**
 * A one-shot decision whose OS4 renderer is hosted by [AdaptiveSceneDialogHost].
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AdaptiveSceneDecisionDialog(
    show: Boolean,
    state: AdaptiveSceneDecisionState,
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismissButton: () -> Unit,
    onDismissRequest: () -> Unit,
    icon: ImageVector? = null,
    materialShape: Shape = MaterialTheme.shapes.extraLarge,
    materialContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    val glassHost = LocalMiuixSceneDialogHost.current
    val glasmio = LocalUiMode.current == UiMode.Glasmio
    val latch = state.latch
    val visible = show && latch.allowsChoice

    fun dispatch(action: SceneDecisionAction) {
        when (action) {
            SceneDecisionAction.Confirm -> onConfirm()
            SceneDecisionAction.Decline -> onDismissButton()
            SceneDecisionAction.Dismiss -> onDismissRequest()
        }
    }

    fun choose(action: SceneDecisionAction) {
        if (!show || !latch.allowsChoice) return
        latch.choose(action, afterExit = glassHost != null)?.let(::dispatch)
    }

    when {
        glassHost != null -> {
            LaunchedEffect(visible) {
                if (visible) state.presentation = SceneDecisionPresentation.MiuixGlass
            }
            GlassDialog(
                show = visible,
                backdrop = glassHost.backdrop,
                renderInRootScaffold = false,
                title = title,
                summary = message,
                onDismissRequest = { choose(SceneDecisionAction.Dismiss) },
                onDismissFinished = {
                    state.presentation = null
                    latch.finish()?.let(::dispatch)
                },
            ) {
                MiuixGlassDialogActionGroup(
                    labels = listOf(dismissLabel, confirmLabel),
                    modifier = Modifier.fillMaxWidth(),
                ) { index, actionModifier ->
                    if (index == 0) {
                        MiuixGlassDetailsAction(dismissLabel, { choose(SceneDecisionAction.Decline) }, actionModifier)
                    } else {
                        MiuixGlassDetailsAction(
                            label = confirmLabel,
                            onClick = { choose(SceneDecisionAction.Confirm) },
                            modifier = actionModifier,
                            primary = true,
                        )
                    }
                }
            }
        }

        glasmio -> GlasmioContent {
            GlasmioAlertDialog(
                visible = visible,
                title = title,
                message = message,
                onDismissRequest = { choose(SceneDecisionAction.Dismiss) },
                buttons = listOf(
                    GlasmioAlertButtonSpec(
                        label = dismissLabel,
                        onClick = { choose(SceneDecisionAction.Decline) },
                        role = GlasmioAlertButtonRole.Cancel,
                    ),
                    GlasmioAlertButtonSpec(confirmLabel, { choose(SceneDecisionAction.Confirm) }),
                ),
            ) {
                DisposableEffect(state) {
                    state.presentation = SceneDecisionPresentation.Glasmio
                    onDispose {
                        if (state.presentation == SceneDecisionPresentation.Glasmio) state.presentation = null
                    }
                }
            }
        }

        show -> AdaptiveDecisionDialog(
            show = true,
            title = title,
            message = message,
            confirmLabel = confirmLabel,
            dismissLabel = dismissLabel,
            onConfirm = onConfirm,
            onDismissButton = onDismissButton,
            onDismissRequest = onDismissRequest,
            icon = icon,
            materialShape = materialShape,
            materialContainerColor = materialContainerColor,
        )
    }
}
