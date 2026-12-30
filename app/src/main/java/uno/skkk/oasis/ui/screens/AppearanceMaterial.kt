package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Brightness7
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.materialkolor.material3.rememberDynamicColorScheme
import uno.skkk.oasis.ui.theme.oasisColorSpecVersion
import uno.skkk.oasis.ui.theme.oasisPaletteStyle

internal val OasisSeedSwatches: List<Pair<String, Long>> = listOf(
    "蓝" to 0xFF3482FF,
    "绿" to 0xFF2E9E5B,
    "橙" to 0xFFF57C00,
    "紫" to 0xFF7C4DFF,
    "红" to 0xFFE5484D,
    "粉" to 0xFFE91E63,
    "深紫" to 0xFF673AB7,
    "靛蓝" to 0xFF3F51B5,
    "青" to 0xFF00BCD4,
    "蓝绿" to 0xFF009688,
    "黄" to 0xFFFFC107,
    "棕" to 0xFF795548,
    "蓝灰" to 0xFF607D8B,
    "樱花" to 0xFFE8A0BF,
)

/** M3 Expressive phone preview, mirroring KernelSU's ColorPaletteScreenMaterial. */
@Composable
internal fun MaterialThemePreviewCard(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.38f)
                .aspectRatio(0.58f),
            color = scheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, scheme.outlineVariant),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 14.dp, end = 12.dp),
                ) {
                    Text(
                        text = "Oasis",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface,
                    )
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    val showInfoCard = maxHeight >= 72.dp
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = scheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                        ) {}
                        if (showInfoCard) {
                            Surface(
                                color = scheme.surfaceBright,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            ) {}
                        }
                    }
                }
                Surface(
                    color = scheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf("设备", "钱包", "订单", "设置").forEachIndexed { index, _ ->
                            Box(
                                modifier = Modifier
                                    .size(if (index == 3) 10.dp else 7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (index == 3) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MaterialThemeSwatchRow(
    dynamicColor: Boolean,
    seedColor: Long,
    darkTheme: Boolean,
    paletteStyle: String,
    colorSpec: String,
    onSelectDynamic: () -> Unit,
    onSelectSeed: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = remember(paletteStyle) { oasisPaletteStyle(paletteStyle) }
    val spec = remember(paletteStyle, colorSpec) { oasisColorSpecVersion(paletteStyle, colorSpec) }
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "dynamic") {
            MaterialSwatchTile(
                seed = null,
                label = "跟随系统取色",
                selected = dynamicColor,
                darkTheme = darkTheme,
                style = style,
                spec = spec,
                onClick = onSelectDynamic,
            )
        }
        items(items = OasisSeedSwatches, key = { it.second }) { (label, seed) ->
            MaterialSwatchTile(
                seed = seed,
                label = label,
                selected = !dynamicColor && seedColor == seed,
                darkTheme = darkTheme,
                style = style,
                spec = spec,
                onClick = { onSelectSeed(seed) },
            )
        }
    }
}

@Composable
private fun MaterialSwatchTile(
    seed: Long?,
    label: String,
    selected: Boolean,
    darkTheme: Boolean,
    style: com.materialkolor.PaletteStyle,
    spec: com.materialkolor.dynamiccolor.ColorSpec.SpecVersion,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val scheme = if (seed == null) {
        MaterialTheme.colorScheme
    } else {
        rememberDynamicColorScheme(
            seedColor = Color(seed),
            isDark = darkTheme,
            style = style,
            specVersion = spec,
        )
    }
    val container = if (selected) scheme.secondaryContainer else scheme.surfaceContainer
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(container)
            .semantics {
                contentDescription = label
                role = Role.RadioButton
                this.selected = selected
            }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val arcSize = 48.dp.toPx()
            val arcOffset = Offset((size.width - arcSize) / 2f, (size.height - arcSize) / 2f)
            val arcDim = Size(arcSize, arcSize)
            drawArc(
                color = scheme.primaryContainer,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = arcOffset,
                size = arcDim,
            )
            drawArc(
                color = scheme.tertiaryContainer,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = arcOffset,
                size = arcDim,
            )
            if (selected) {
                drawCircle(
                    color = scheme.primary,
                    radius = 27.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = scheme.primary,
                    radius = 12.dp.toPx(),
                )
            } else {
                drawCircle(
                    color = scheme.primary,
                    radius = 9.dp.toPx(),
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/** Connected Expressive ToggleButtons for System / Light / Dark. */
@Composable
internal fun MaterialThemeModeToggleRow(
    selectedMode: Int,
    onModeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val modes = listOf(
        Triple(0, "跟随系统", Icons.Rounded.Brightness4),
        Triple(1, "浅色", Icons.Rounded.Brightness7),
        Triple(2, "深色", Icons.Rounded.Brightness3),
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        modes.forEachIndexed { index, (mode, label, icon) ->
            ToggleButton(
                checked = selectedMode == mode,
                onCheckedChange = { checked -> if (checked) onModeChange(mode) },
                modifier = Modifier.weight(1f),
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}
