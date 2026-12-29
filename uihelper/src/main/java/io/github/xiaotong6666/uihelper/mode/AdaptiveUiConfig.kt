/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */
package io.github.xiaotong6666.uihelper.mode

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.GlassAppearance

/** Unspecified colors preserve the native component defaults. */
@Immutable
data class GlasmioConfig(
    val appearance: GlassAppearance = GlassAppearance(),
    val switchOnTintColor: Color = Color.Unspecified,
    val settingsIconTint: Color = Color.Unspecified,
    val monochromeSettingsIcons: Boolean = false,
    val autoCompactNavigationBar: Boolean = true,
    val sheetFitContent: Boolean = true,
)

@Immutable
data class MiuixConfig(
    val blurEnabled: Boolean = false,
    val blurRadius: Float = 25f,
    val blurSurfaceAlpha: Float = 0.87f,
    val floatingBottomBar: Boolean = false,
    val cardPressTransformEnabled: Boolean = true,
) {
    init {
        require(blurRadius.isFinite() && blurRadius >= 0f)
        require(blurSurfaceAlpha in 0f..1f)
    }
}

@Immutable
data class FluentConfig(
    val accentColor: Color = Color.Unspecified,
    val useAcrylicPopup: Boolean = true,
    val coolMicaSurface: Boolean = false,
)

/** Controls UIHelper feedback and Compose locals; upstream-owned effects may have their own policy. */
@Immutable
data class InteractionConfig(
    val hapticFeedbackEnabled: Boolean = true,
    val overscrollEnabled: Boolean = true,
)

@Immutable
data class ResponsiveConfig(
    val navigationRailWidth: Dp = 840.dp,
    val landscapeNavigationRailWidth: Dp = 600.dp,
    val landscapeAspectRatio: Float = 1.2f,
) {
    init {
        require(navigationRailWidth.value.isFinite() && navigationRailWidth > 0.dp)
        require(landscapeNavigationRailWidth.value.isFinite() && landscapeNavigationRailWidth > 0.dp)
        require(landscapeAspectRatio.isFinite() && landscapeAspectRatio > 0f)
    }
}

/** Page-level spacing presets, not native control geometry. */
@Immutable
data class ContentSpacingConfig(
    val miuixHorizontal: Dp = 12.dp,
    val materialHorizontal: Dp = 16.dp,
    val pageTop: Dp = 12.dp,
    val dashboardItemGapMiuix: Dp = 12.dp,
    val dashboardItemGapMaterial: Dp = 16.dp,
    val dashboardBottom: Dp = 16.dp,
    val settingsItemGap: Dp = 6.dp,
    val settingsBottom: Dp = 24.dp,
    val detailItemGap: Dp = 12.dp,
    val detailBottom: Dp = 20.dp,
    val detailHorizontal: Dp = 16.dp,
    val dashboardItemGapGlasmio: Dp = 12.dp,
    val dashboardStandaloneBottom: Dp = 96.dp,
    val settingsMaterialVertical: Dp = 20.dp,
    val settingsMaterialSectionGap: Dp = 24.dp,
    val settingsGlasmioSectionGap: Dp = 20.dp,
    val settingsContentEnd: Dp = 20.dp,
    val sheetHorizontal: Dp = 16.dp,
    val sheetVertical: Dp = 8.dp,
    val sheetBodyGap: Dp = 14.dp,
    val sheetActionGap: Dp = 8.dp,
)

val LocalGlasmioConfig = staticCompositionLocalOf { GlasmioConfig() }
val LocalMiuixConfig = staticCompositionLocalOf { MiuixConfig() }
val LocalFluentConfig = staticCompositionLocalOf { FluentConfig() }
val LocalInteractionConfig = staticCompositionLocalOf { InteractionConfig() }
val LocalResponsiveConfig = staticCompositionLocalOf { ResponsiveConfig() }
val LocalContentSpacingConfig = staticCompositionLocalOf { ContentSpacingConfig() }
