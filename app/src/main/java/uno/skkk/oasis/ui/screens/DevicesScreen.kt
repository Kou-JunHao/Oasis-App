package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveLabelChip
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisUiState

@Composable
fun DevicesScreen(
    state: OasisUiState,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onRefresh: () -> Unit,
    onStart: (OasisDevice) -> Unit,
    onStop: (OasisDevice) -> Unit,
) {
    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        verticalSpacing = 12.dp,
    ) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val online = state.devices.count { it.online == true }
                val running = state.devices.count { it.running == true }
                AdaptiveText(
                    text = if (state.loading && state.devices.isEmpty()) {
                        "正在加载…"
                    } else {
                        "${state.devices.size} 台 · 在线 $online · 运行中 $running"
                    },
                    modifier = Modifier.weight(1f),
                    style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
                if (state.loading || state.refreshing) {
                    AdaptiveCircularProgressIndicator(modifier = Modifier.size(22.dp))
                }
            }
        }

        if (state.error != null) {
            InfoBanner(message = state.error, onClick = onRefresh)
        }
        if (state.actionMessage != null) {
            InfoBanner(message = state.actionMessage)
        }

        if (state.loading && state.devices.isEmpty()) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AdaptiveCircularProgressIndicator()
                    AdaptiveText(
                        text = "正在加载…",
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
            }
        }

        if (!state.loading && state.devices.isEmpty()) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "暂无设备",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        state.devices.forEach { device ->
            DeviceCard(
                device = device,
                isBusy = state.busyDeviceId == device.id,
                busyAny = state.busyDeviceId != null,
                onStart = { onStart(device) },
                onStop = { onStop(device) },
            )
        }
    }
}

@Composable
private fun DeviceCard(
    device: OasisDevice,
    isBusy: Boolean,
    busyAny: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    val running = device.running
    val online = device.online
    val statusText = when {
        running == true && online == true -> "运行中"
        running == true -> "运行中 · 离线"
        running == false && online == true -> "在线 · 已停止"
        running == false -> "离线 · 已停止"
        online == true -> "在线"
        online == false -> "离线"
        else -> "状态未知"
    }
    val statusColor = when {
        running == true -> adaptivePrimaryColor()
        online == true -> adaptiveOnSurfaceColor()
        else -> adaptiveSecondaryTextColor()
    }
    val knownStatus = running != null && online != null
    val endpoint = device.endpointName.ifBlank { device.endpointId }.ifBlank { "未绑定端点" }
    val meta = listOf(endpoint, device.address)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(" · ")

    AdaptiveCardSurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                AdaptiveText(
                    text = device.name.ifBlank { "未命名设备" },
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    AdaptiveText(
                        text = meta,
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AdaptiveLabelChip(
                label = statusText,
                contentColor = statusColor,
            )
        }

        Spacer(Modifier.height(12.dp))
        AdaptiveButton(
            onClick = { if (running == true) onStop() else onStart() },
            enabled = knownStatus && !busyAny,
            prominent = running != true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            AdaptiveIcon(
                imageVector = if (running == true) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = LocalContentColor.current,
            )
            Spacer(Modifier.width(8.dp))
            AdaptiveText(
                text = when {
                    isBusy -> "处理中…"
                    !knownStatus -> "状态未知"
                    running == true -> "停止设备"
                    else -> "启动设备"
                },
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = LocalContentColor.current,
            )
        }
    }
}
