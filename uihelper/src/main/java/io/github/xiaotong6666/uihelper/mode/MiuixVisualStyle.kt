/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.mode

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import top.yukonga.miuix.kmp.material.isRenderEffectSupported

/** Visual variants of the same MIUIX theme; callers own selection and persistence. */
enum class MiuixVisualStyle {
    Os3,
    Os4,
}

val LocalMiuixVisualStyle = staticCompositionLocalOf { MiuixVisualStyle.Os3 }

/** Live glass backdrop sampling requires RenderEffect and the Android 13 shader path. */
@Composable
@ReadOnlyComposable
fun isMiuixOs4Supported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isRenderEffectSupported()

@Composable
@ReadOnlyComposable
private fun isMiuixOs4Selected(): Boolean = LocalUiMode.current == UiMode.Miuix &&
    LocalMiuixVisualStyle.current == MiuixVisualStyle.Os4

@Composable
@ReadOnlyComposable
internal fun isMiuixOs4Active(): Boolean = isMiuixOs4Selected() && isMiuixOs4Supported()

/** Android 12/12L can use the native glass chrome without a live backdrop. */
@Composable
@ReadOnlyComposable
internal fun isMiuixOs4ChromeActive(): Boolean = isMiuixOs4Selected() && supportsMiuixOs4Chrome(Build.VERSION.SDK_INT)

internal fun supportsMiuixOs4Chrome(sdk: Int): Boolean = sdk >= Build.VERSION_CODES.S
