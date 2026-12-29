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

package io.github.xiaotong6666.uihelper.mode

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.foundation.rememberPlatformOverscrollFactory
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.neoruaa.glasmio.core.GlasmioShapes
import io.github.neoruaa.glasmio.core.glasmioColorScheme
import io.github.neoruaa.glasmio.core.glasmioTypography
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.fluent.fluentMaterialShapes
import io.github.xiaotong6666.uihelper.fluent.fluentMaterialTypography
import io.github.xiaotong6666.uihelper.fluent.fluentToMaterialColorScheme
import io.github.xiaotong6666.uihelper.fluent.resolveFluentColors
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.utils.MiuixIndication
import top.yukonga.miuix.kmp.utils.MiuixOverscrollFactory

private data class AdaptiveOverscrollBaseline(
    val platform: OverscrollFactory?,
)

private val LocalAdaptiveOverscrollBaseline = staticCompositionLocalOf<AdaptiveOverscrollBaseline?> { null }
private object DisabledHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

/** Installs consumer-owned appearance, interaction and layout defaults. */
@Composable
fun AdaptiveTheme(
    uiMode: UiMode,
    darkTheme: Boolean,
    materialColorScheme: ColorScheme? = null,
    themeController: ThemeController? = null,
    glassTypography: Typography? = null,
    glasmioConfig: GlasmioConfig = GlasmioConfig(),
    miuixConfig: MiuixConfig = MiuixConfig(),
    interactionConfig: InteractionConfig = InteractionConfig(),
    responsiveConfig: ResponsiveConfig = ResponsiveConfig(),
    contentSpacing: ContentSpacingConfig = ContentSpacingConfig(),
    content: @Composable () -> Unit,
) {
    AdaptiveTheme(
        uiMode = uiMode,
        darkTheme = darkTheme,
        materialColorScheme = materialColorScheme,
        themeController = themeController,
        glassTypography = glassTypography,
        glasmioConfig = glasmioConfig,
        miuixConfig = miuixConfig,
        fluentConfig = FluentConfig(),
        interactionConfig = interactionConfig,
        responsiveConfig = responsiveConfig,
        contentSpacing = contentSpacing,
        content = content,
    )
}

@Composable
fun AdaptiveTheme(
    uiMode: UiMode,
    darkTheme: Boolean,
    materialColorScheme: ColorScheme? = null,
    themeController: ThemeController? = null,
    glassTypography: Typography? = null,
    glasmioConfig: GlasmioConfig = GlasmioConfig(),
    miuixConfig: MiuixConfig = MiuixConfig(),
    fluentConfig: FluentConfig,
    interactionConfig: InteractionConfig = InteractionConfig(),
    responsiveConfig: ResponsiveConfig = ResponsiveConfig(),
    contentSpacing: ContentSpacingConfig = ContentSpacingConfig(),
    content: @Composable () -> Unit,
) {
    val colorSchemeMode = remember(darkTheme) {
        if (darkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light
    }
    val defaultMiuixController = remember(colorSchemeMode) {
        ThemeController(colorSchemeMode = colorSchemeMode)
    }

    val overscrollBaseline = AdaptiveOverscrollBaseline(
        platform = rememberPlatformOverscrollFactory(),
    )

    val mode = uiMode.supportedOrFallback()
    val glass = mode == UiMode.Glasmio
    val fluent = mode == UiMode.Fluent
    val fluentColors = if (fluent) {
        remember(darkTheme, fluentConfig.accentColor) {
            resolveFluentColors(darkTheme = darkTheme, accentColor = fluentConfig.accentColor)
        }
    } else {
        null
    }
    val scheme = materialColorScheme ?: when {
        glass -> remember(darkTheme) { glasmioColorScheme(darkTheme) }

        fluent -> remember(fluentColors, darkTheme, fluentConfig.coolMicaSurface) {
            fluentToMaterialColorScheme(
                fluent = requireNotNull(fluentColors),
                baseScheme = if (darkTheme) darkColorScheme() else lightColorScheme(),
                coolMicaSurface = fluentConfig.coolMicaSurface,
            )
        }

        darkTheme -> darkColorScheme()

        else -> lightColorScheme()
    }
    val typography = when {
        glass -> glassTypography ?: remember { glasmioTypography() }
        fluent -> remember { fluentMaterialTypography() }
        else -> MaterialTheme.typography
    }
    val shapes = when {
        glass -> remember { GlasmioShapes().materialShapes() }
        fluent -> remember { fluentMaterialShapes() }
        else -> MaterialTheme.shapes
    }
    CompositionLocalProvider(
        LocalUiMode provides mode,
        LocalAdaptiveOverscrollBaseline provides overscrollBaseline,
        LocalGlasmioConfig provides glasmioConfig,
        LocalMiuixConfig provides miuixConfig,
        LocalFluentConfig provides fluentConfig,
        LocalInteractionConfig provides interactionConfig,
        LocalResponsiveConfig provides responsiveConfig,
        LocalContentSpacingConfig provides contentSpacing,
        LocalHapticFeedback provides if (interactionConfig.hapticFeedbackEnabled) LocalHapticFeedback.current else DisabledHapticFeedback,
        LocalOverscrollFactory provides if (interactionConfig.overscrollEnabled) LocalOverscrollFactory.current else null,
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, shapes = shapes) {
            MiuixTheme(controller = themeController ?: defaultMiuixController) {
                CompositionLocalProvider(
                    LocalContentColor provides MiuixTheme.colorScheme.onBackground,
                    content = {
                        when {
                            glass -> GlasmioContent(content)

                            fluent -> FluentContent(
                                darkTheme = darkTheme,
                                accentColor = fluentConfig.accentColor,
                                useAcrylicPopup = fluentConfig.useAcrylicPopup,
                                content = content,
                            )

                            else -> content()
                        }
                    },
                )
            }
        }
    }
}

/**
 * Maps the active MIUIX palette into Material color roles while preserving caller-owned fallback
 * roles from [baseScheme]. This is a compatibility bridge for shared Material components rendered
 * inside a MIUIX skin; it does not define an app's Material branding.
 */
@Composable
fun materialCompatibilityColorSchemeFromMiuix(baseScheme: ColorScheme): ColorScheme {
    val miuix = MiuixTheme.colorScheme
    return baseScheme.copy(
        primary = miuix.primary,
        onPrimary = miuix.onPrimary,
        primaryContainer = miuix.primaryContainer,
        onPrimaryContainer = miuix.onPrimaryContainer,
        inversePrimary = miuix.primaryVariant,
        secondary = miuix.secondary,
        onSecondary = miuix.onSecondary,
        secondaryContainer = miuix.secondaryContainer,
        onSecondaryContainer = miuix.onSecondaryContainer,
        tertiary = miuix.onTertiaryContainer,
        onTertiary = miuix.tertiaryContainer,
        tertiaryContainer = miuix.tertiaryContainer,
        onTertiaryContainer = miuix.onTertiaryContainer,
        error = miuix.error,
        onError = miuix.onError,
        errorContainer = miuix.errorContainer,
        onErrorContainer = miuix.onErrorContainer,
        background = miuix.background,
        onBackground = miuix.onBackground,
        surface = miuix.surface,
        onSurface = miuix.onSurface,
        surfaceVariant = miuix.surfaceVariant,
        onSurfaceVariant = miuix.onSurfaceVariantSummary,
        surfaceTint = miuix.primary,
        inverseSurface = miuix.onSurface,
        inverseOnSurface = miuix.surface,
        outline = miuix.outline,
        outlineVariant = miuix.dividerLine,
        scrim = miuix.windowDimming,
        surfaceBright = miuix.surfaceContainer,
        surfaceDim = miuix.surface,
        surfaceContainerLowest = miuix.surface,
        surfaceContainerLow = miuix.surfaceContainer,
        surfaceContainer = miuix.surfaceContainer,
        surfaceContainerHigh = miuix.surfaceContainerHigh,
        surfaceContainerHighest = miuix.surfaceContainerHighest,
    )
}

/**
 * Maps the active Fluent palette into Material color roles while preserving caller-owned fallback
 * roles from [baseScheme]. This allows consumers and shared Material fallbacks to render with
 * Fluent colors without depending directly on upstream Compose Fluent types.
 */
@Composable
fun materialCompatibilityColorSchemeFromFluent(
    baseScheme: ColorScheme,
    darkTheme: Boolean,
    accentColor: Color = LocalFluentConfig.current.accentColor,
    coolMicaSurface: Boolean = LocalFluentConfig.current.coolMicaSurface,
): ColorScheme {
    val fluent = remember(darkTheme, accentColor) {
        resolveFluentColors(darkTheme = darkTheme, accentColor = accentColor)
    }
    return remember(fluent, baseScheme, coolMicaSurface) {
        fluentToMaterialColorScheme(
            fluent = fluent,
            baseScheme = baseScheme,
            coolMicaSurface = coolMicaSurface,
        )
    }
}

/**
 * Installs the skin-specific interaction locals at the final app-theme layer.
 *
 * Call this inside a consumer theme that may itself provide Material locals. This keeps MIUIX
 * indication and Material platform overscroll from being replaced by an app-owned Material theme.
 */
@Composable
fun AdaptiveInteractionRuntime(content: @Composable () -> Unit) {
    val uiMode = LocalUiMode.current
    val materialIndication = LocalIndication.current
    val fallbackPlatformOverscrollFactory = rememberPlatformOverscrollFactory()
    val baseline = LocalAdaptiveOverscrollBaseline.current
    val platformOverscrollFactory = if (baseline != null) baseline.platform else fallbackPlatformOverscrollFactory
    val indicationColor = MiuixTheme.colorScheme.onBackground
    val miuixIndication = remember(indicationColor) {
        MiuixIndication(color = indicationColor)
    }

    CompositionLocalProvider(
        LocalIndication provides if (uiMode == UiMode.Miuix) miuixIndication else materialIndication,
        LocalOverscrollFactory provides if (!LocalInteractionConfig.current.overscrollEnabled) {
            null
        } else {
            adaptiveOverscrollFactory(
                uiMode = uiMode,
                platformOverscrollFactory = platformOverscrollFactory,
            )
        },
        content = content,
    )
}

internal fun adaptiveOverscrollFactory(
    uiMode: UiMode,
    platformOverscrollFactory: OverscrollFactory?,
): OverscrollFactory? = if (uiMode != UiMode.Miuix) {
    platformOverscrollFactory
} else {
    MiuixOverscrollFactory
}
