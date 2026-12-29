/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurEnabled
import io.github.xiaotong6666.uihelper.miuix.effect.rememberMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.miuix.primitive.resolveMiuixIcon
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4Active
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRailState
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun miuixGlassStyle(): GlassStyle = GlassDefaults.style(MiuixTheme.colorScheme.background.luminance() < 0.5f)

/**
 * Hosts the backdrop recording for a standalone MIUIX page.
 *
 * Apply [content]'s modifier to the page viewport, outside its scrolling content but
 * below the scaffold chrome. Unsupported devices and OS3 without blur use a no-op modifier.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun MiuixGlassBackdropHost(content: @Composable (Modifier) -> Unit) {
    val useOs3Blur = LocalUiMode.current == UiMode.Miuix && LocalMiuixBlurEnabled.current
    val backdrop = rememberMiuixBlurBackdrop(enabled = isMiuixOs4Active() || useOs3Blur)
    CompositionLocalProvider(LocalMiuixBlurBackdrop provides backdrop) {
        content(backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
internal fun MiuixGlassTopBar(
    title: String,
    largeTitle: String,
    backdrop: LayerBackdrop?,
    scrollBehavior: ScrollBehavior?,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    titleAlpha: () -> Float = { 1f },
    centerObstructionStart: Dp = Dp.Unspecified,
    expandedLeadingContent: (@Composable () -> Unit)? = null,
    expandedBackdropEnabled: Boolean = false,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    val contentScrolled by remember(scrollBehavior) {
        derivedStateOf { (scrollBehavior?.state?.contentOffset ?: 0f) < 0f }
    }
    val hasExpandedLeading = scrollBehavior != null && expandedLeadingContent != null
    // Keep the native bar in the same composition slot when a page gains or loses a brand row.
    val barModifier = if (scrollBehavior == null) {
        modifier.background(top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.surface)
    } else {
        modifier
    }
    Box(modifier = barModifier, propagateMinConstraints = true) {
        if (expandedBackdropEnabled && backdrop != null && scrollBehavior != null) {
            MiuixExpandedHeaderBackdrop(backdrop, scrollBehavior, Modifier.matchParentSize())
        }
        GlassTopAppBar(
            title = title,
            largeTitle = if (hasExpandedLeading) STABLE_LARGE_TITLE_MEASURE_TEXT else largeTitle,
            isContentScrolled = contentScrolled,
            contentModifier = contentModifier,
            expandable = scrollBehavior != null,
            progressiveBlur = backdrop != null,
            backdrop = backdrop,
            style = miuixGlassStyle(),
            scrollBehavior = scrollBehavior,
            titleAlpha = titleAlpha,
            centerObstructionStart = centerObstructionStart,
            navigationIcon = {
                if (hasExpandedLeading && scrollBehavior != null) {
                    val visible by remember(scrollBehavior) {
                        derivedStateOf { scrollBehavior.state.collapsedFraction * 3f >= 1f }
                    }
                    AnimatedCompactLeading(visible, titleAlpha, navigationIcon)
                } else {
                    navigationIcon()
                }
            },
            actions = actions,
        )
        if (scrollBehavior != null && expandedLeadingContent != null) {
            // The native text placeholder preserves scroll geometry; the foreground slot adds no height.
            MiuixExpandedTitleRow(
                title = largeTitle,
                titleColor = MiuixTheme.colorScheme.onSurface,
                leadingContent = expandedLeadingContent,
                modifier = Modifier
                    .matchParentSize()
                    .clipToBounds()
                    .then(contentModifier)
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                    .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top))
                    .miuixExpandedTitleMotion(scrollBehavior, titleAlpha, GlassTopAppBarDefaults.TitleBlurRadius),
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun MiuixExpandedHeaderBackdrop(
    backdrop: LayerBackdrop,
    scrollBehavior: ScrollBehavior,
    modifier: Modifier,
) {
    val expanded by remember(scrollBehavior) {
        derivedStateOf { scrollBehavior.state.collapsedFraction < 1f }
    }
    if (!expanded) return

    val overhangPx = with(LocalDensity.current) { GlassTopAppBarDefaults.BandOverhang.roundToPx() }
    // MIUIX 0.9.5-rc06's live GlassTopAppBar band uses a full fade without a bottom slot.
    // Its public bandBrush is the stronger static fallback, not the live scrim.
    val gradient = remember { ProgressiveBlur.Top.copy(startFraction = 0f, curve = 0.6f) }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val scrim = remember(surfaceColor) {
        Brush.verticalGradient(
            0f to surfaceColor.copy(alpha = 0.56f),
            0.25f to surfaceColor.copy(alpha = 0.48f),
            0.5f to surfaceColor.copy(alpha = 0.34f),
            0.75f to surfaceColor.copy(alpha = 0.16f),
            0.9f to surfaceColor.copy(alpha = 0.05f),
            1f to Color.Transparent,
        )
    }

    Box(
        modifier
            // Sample below the measured bar for the soft edge, without adding scaffold height.
            .layout { measurable, constraints ->
                val bandHeight = constraints.maxHeight + overhangPx
                val band = measurable.measure(constraints.copy(minHeight = bandHeight, maxHeight = bandHeight))
                layout(band.width, constraints.maxHeight) { band.placeRelative(0, 0) }
            }
            .graphicsLayer { alpha = (1f - scrollBehavior.state.collapsedFraction).coerceIn(0f, 1f) }
            .progressiveTextureBlur(
                backdrop = backdrop,
                shape = RectangleShape,
                blurRadius = GlassTopAppBarDefaults.ProgressiveBlurRadius.value,
                gradient = gradient,
            )
            .drawWithContent {
                drawContent()
                drawRect(brush = scrim)
            },
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
internal fun MiuixGlassShellTopBar(
    item: NavigationShellItem,
    backdrop: LayerBackdrop?,
    scrollBehavior: ScrollBehavior?,
    railState: GlassNavigationRailState? = null,
) {
    val horizontalInset = if (railState != null) {
        Modifier.padding(miuixGlassRailPadding(PaddingValues(0.dp), railState))
    } else {
        Modifier
    }
    val titleAlpha: () -> Float = remember(railState) { { railState?.progress ?: 1f } }
    val centerObstructionStart = if (railState != null && !railState.expanded && railState.collapsedWidth > 0.dp) {
        railState.collapsedStart
    } else {
        Dp.Unspecified
    }
    MiuixGlassTopBar(
        title = if (scrollBehavior != null) item.compactTopBarTitle else item.topBarTitle,
        largeTitle = item.topBarTitle,
        backdrop = backdrop,
        scrollBehavior = scrollBehavior,
        contentModifier = horizontalInset,
        titleAlpha = titleAlpha,
        centerObstructionStart = centerObstructionStart,
        expandedLeadingContent = item.largeTitleLeadingContent,
        expandedBackdropEnabled = true,
        navigationIcon = {
            val content = if (scrollBehavior != null) {
                item.leadingContent
            } else {
                item.leadingContent ?: item.largeTitleLeadingContent
            }
            content?.invoke()
        },
        actions = {
            if (item.trailingContent != null) {
                item.trailingContent.invoke(this)
            } else {
                item.action?.let { action ->
                    GlassIconButton(onClick = action.onClick) {
                        Icon(
                            imageVector = resolveMiuixIcon(action.icon),
                            contentDescription = action.contentDescription,
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
internal fun MiuixGlassShellBottomBar(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    backdrop: LayerBackdrop?,
) {
    val glassItems = remember(items) {
        items.map { item ->
            GlassNavigationItem(
                icon = resolveMiuixIcon(item.icon),
                label = item.title,
                contentDescription = item.title,
            )
        }
    }
    GlassNavigationBar(
        items = glassItems,
        selectedIndex = selectedIndex,
        onSelect = onSelectedIndexChange,
        backdrop = backdrop,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        style = miuixGlassStyle(),
    )
}
