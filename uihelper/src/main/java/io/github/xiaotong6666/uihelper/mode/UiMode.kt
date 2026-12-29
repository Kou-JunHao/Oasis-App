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

package io.github.xiaotong6666.uihelper.mode

import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf

enum class UiMode(val value: String) {
    Miuix("miuix"),
    Material("material"),
    Glasmio("glasmio"),
    Fluent("fluent"),
    ;

    fun isSupported(sdk: Int = Build.VERSION.SDK_INT): Boolean = this != Glasmio || sdk >= 31

    fun supportedOrFallback(sdk: Int = Build.VERSION.SDK_INT): UiMode = if (isSupported(sdk)) this else Material

    companion object {
        fun available(sdk: Int = Build.VERSION.SDK_INT): List<UiMode> = entries.filter { it.isSupported(sdk) }

        fun fromValue(value: String): UiMode = when (value) {
            Glasmio.value -> Glasmio
            Fluent.value -> Fluent
            Material.value -> Material
            else -> Miuix
        }
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Miuix }
