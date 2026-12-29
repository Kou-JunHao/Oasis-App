package uno.skkk.oasis.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveStatusHeroCard
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.StatusHeroTone
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveErrorColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisDeviceRuntime
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.util.Locale

@Composable
fun DeviceDetailScreen(
    device: OasisDevice,
    onBack: () -> Unit,
    onRemove: () -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }

    var runtime by remember(device.id) { mutableStateOf<OasisDeviceRuntime?>(null) }
    var loading by remember(device.id) { mutableStateOf(true) }
    var error by remember(device.id) { mutableStateOf<String?>(null) }
    var refreshTick by remember(device.id) { mutableIntStateOf(0) }
    var confirmRemove by remember(device.id) { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    LaunchedEffect(device.id, refreshTick) {
        while (true) {
            if (runtime == null) loading = true
            val result = withContext(Dispatchers.IO) {
                runCatching { api.fetchDeviceRuntime(device.id) }
            }
            result.onSuccess {
                runtime = it
                error = null
            }.onFailure {
                error = it.message ?: "加载失败"
            }
            loading = false
            delay(5_000)
        }
    }

    val online = runtime?.online ?: device.online
    val running = runtime?.gene?.running ?: device.running
    val palette = OasisThemeTokens.palette
    val endpoint = device.endpointName.ifBlank { device.endpointId }
    val meta = listOf(endpoint, device.address)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(" · ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.groupedBackground)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveFilledIconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp),
            ) {
                AdaptiveIcon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    modifier = Modifier.size(20.dp),
                    tint = adaptiveOnSurfaceColor(),
                )
            }
            AdaptiveText(
                text = device.name.ifBlank { "设备" },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AdaptiveFilledIconButton(
                onClick = { confirmRemove = true },
                modifier = Modifier.size(44.dp),
            ) {
                AdaptiveIcon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "移除设备",
                    modifier = Modifier.size(20.dp),
                    tint = adaptiveOnSurfaceColor(),
                )
            }
            if (loading && runtime == null) {
                AdaptiveCircularProgressIndicator(modifier = Modifier.size(22.dp))
            } else {
                AdaptiveFilledIconButton(
                    onClick = { refreshTick++ },
                    modifier = Modifier.size(44.dp),
                ) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新",
                        modifier = Modifier.size(20.dp),
                        tint = adaptiveOnSurfaceColor(),
                    )
                }
            }
        }

        AdaptiveScrollColumn(
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxSize(),
            verticalPadding = 8.dp,
            verticalSpacing = 12.dp,
        ) {
            val errorMessage = error
            if (errorMessage != null) {
                InfoBanner(message = errorMessage, onClick = { refreshTick++ })
            }

            val liters = runtime?.gene?.totalOut ?: 0.0
            val onlineText = when (online) {
                true -> "在线"
                false -> "离线"
                null -> "状态未知"
            }
            val runningText = when (running) {
                true -> "运行中"
                false -> "已停止"
                null -> "状态未知"
            }
            val heroSummary = if (liters >= 1000.0) {
                "累计出水量 · ≈ ${String.format(Locale.US, "%.2f", liters / 1000.0)} 吨 · $onlineText · $runningText"
            } else {
                "累计出水量 · $onlineText · $runningText"
            }
            AdaptiveStatusHeroCard(
                title = "${String.format(Locale.US, "%.1f", liters)} 升",
                summary = heroSummary,
                icon = Icons.Rounded.WaterDrop,
                tone = if (running == true) StatusHeroTone.Success else StatusHeroTone.Neutral,
                accentColor = if (running == true) palette.positive else adaptivePrimaryColor(),
                glasmioIcon = Icons.Rounded.WaterDrop,
                modifier = Modifier.fillMaxWidth(),
                metaContent = if (meta.isBlank()) {
                    null
                } else {
                    { contentColor ->
                        AdaptiveText(
                            text = meta,
                            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                            color = contentColor.copy(alpha = 0.82f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
            )

            val gene = runtime?.gene
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                DetailRow(
                    "实时流速",
                    gene?.let { String.format(Locale.US, "%.2f", it.velocity) } ?: "—",
                )
                OasisRowDivider(startInset = 16)
                DetailRow("脉冲计数", gene?.pulse?.toString() ?: "—")
                OasisRowDivider(startInset = 16)
                DetailRow("工作模式", gene?.let { modeText(it.mode) } ?: "—")
                OasisRowDivider(startInset = 16)
                DetailRow("开关机次数", gene?.offCount?.toString() ?: "—")
                OasisRowDivider(startInset = 16)
                DetailRow(
                    label = "错误码",
                    value = gene?.let { if (it.hasError) it.error.toString() else "正常" } ?: "—",
                    valueColor = if (gene?.hasError == true) adaptiveErrorColor() else adaptiveOnSurfaceColor(),
                )
                OasisRowDivider(startInset = 16)
                DetailRow(
                    label = "付费方式",
                    value = runtime?.let { if (it.prepay) "预付费" else "后付费" } ?: "—",
                )
            }

            val subs = runtime?.subs.orEmpty()
            if (subs.isNotEmpty()) {
                SectionHeading("分路")
                OasisPanel(modifier = Modifier.fillMaxWidth()) {
                    subs.forEachIndexed { index, sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                AdaptiveText(
                                    text = "分路 ${index + 1}",
                                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                                    color = adaptiveOnSurfaceColor(),
                                )
                                Spacer(Modifier.height(2.dp))
                                AdaptiveText(
                                    text = if (sub.active) "出水中" else "空闲",
                                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                                    color = adaptiveSecondaryTextColor(),
                                )
                            }
                            AdaptiveText(
                                text = String.format(Locale.US, "%.2f 升", sub.out),
                                style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                                color = adaptivePrimaryColor(),
                            )
                        }
                        if (index < subs.lastIndex) {
                            OasisRowDivider(startInset = 16)
                        }
                    }
                }
            }
        }
    }

    if (confirmRemove) {
        Dialog(onDismissRequest = { confirmRemove = false }) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "移除设备",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "将从收藏中移除「${device.name.ifBlank { "该设备" }}」",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(onClick = { confirmRemove = false }) {
                        AdaptiveText(
                            text = "取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = androidx.compose.material3.LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    AdaptiveButton(
                        onClick = {
                            confirmRemove = false
                            onRemove()
                        },
                        enabled = !loading || runtime != null,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "移除",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = androidx.compose.material3.LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = adaptiveOnSurfaceColor(),
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AdaptiveText(
            text = label,
            modifier = Modifier.weight(1f),
            style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
            color = adaptiveSecondaryTextColor(),
        )
        AdaptiveText(
            text = value,
            style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
            color = valueColor,
        )
    }
}

private fun modeText(mode: Int): String = when (mode) {
    0 -> "待机"
    1 -> "计费"
    2 -> "免费"
    else -> mode.toString()
}
