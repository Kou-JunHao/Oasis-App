package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSurfaceTone
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveTonalSurface
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisScoreRecord
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisWaterEstimate
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import uno.skkk.oasis.widget.WidgetPrefs
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

@Composable
fun ScoreRecordsScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
) {
    val context = LocalContext.current
    var estimate by remember { mutableStateOf(WidgetPrefs.estimateSettings(context)) }
    var editingEstimate by remember { mutableStateOf(false) }

    ComplianceScreen(title = "积分明细", onBack = onBack) {
        val records = state.scoreRecords
        WaterEstimateCard(
            records = records,
            estimate = estimate,
            onEdit = { editingEstimate = true },
        )

        if (state.recordsError != null) {
            InfoBanner(message = state.recordsError, onClick = onRefresh)
        }
        if (state.recordsLoading && records.isEmpty()) {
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
        if (!state.recordsLoading && records.isEmpty() && state.recordsError == null) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "暂无积分记录",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }
        if (records.isNotEmpty()) {
            SectionHeading("积分流水")
            records.forEach { record ->
                AdaptiveCardSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AdaptiveText(
                                text = record.title,
                                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                                color = adaptiveOnSurfaceColor(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            AdaptiveText(
                                text = formatDateTime(record.ctime),
                                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                color = adaptiveSecondaryTextColor(),
                            )
                        }
                        AdaptiveText(
                            text = if (record.score > 0) "+${record.score}" else record.score.toString(),
                            style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                            color = if (record.score >= 0) OasisThemeTokens.palette.positive else OasisThemeTokens.palette.critical,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    if (editingEstimate) {
        WaterEstimateSettingsDialog(
            initial = estimate,
            onDismiss = { editingEstimate = false },
            onSave = { updated ->
                if (WidgetPrefs.saveEstimateSettings(context, updated)) {
                    estimate = updated
                }
                editingEstimate = false
            },
        )
    }
}

@Composable
private fun WaterEstimateCard(
    records: List<OasisScoreRecord>,
    estimate: OasisWaterEstimate,
    onEdit: () -> Unit,
) {
    AdaptiveCardSurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveText(
                text = "估算用水",
                modifier = Modifier.weight(1f),
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
            )
            AdaptiveButton(
                onClick = onEdit,
                materialContentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            ) {
                AdaptiveText(
                    text = "设置",
                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                    color = LocalContentColor.current,
                )
            }
        }

        if (!estimate.visible) {
            Spacer(Modifier.height(6.dp))
            AdaptiveText(
                text = "估算用水已隐藏，可在设置中重新开启",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                color = adaptiveSecondaryTextColor(),
            )
            return@AdaptiveCardSurface
        }

        Spacer(Modifier.height(8.dp))
        val now = LocalDate.now()
        val zone = ZoneId.systemDefault()
        var todayYuan = 0.0
        var monthYuan = 0.0
        var yearYuan = 0.0
        records.forEach { record ->
            val consumption = record.type == 105 || record.type == 107 || record.score < 0
            if (consumption && record.score < 0 && record.ctime > 0) {
                val millis = if (record.ctime < 100_000_000_000L) record.ctime * 1000L else record.ctime
                val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
                val yuan = abs(record.score) / 1000.0
                if (date == now) todayYuan += yuan
                if (date.year == now.year && date.month == now.month) monthYuan += yuan
                if (date.year == now.year) yearYuan += yuan
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WaterTile("今日", estimate.waterTextForYuan(todayYuan), Modifier.weight(1f), emphasized = true)
            WaterTile("本月", estimate.waterTextForYuan(monthYuan), Modifier.weight(1f))
            WaterTile("今年", estimate.waterTextForYuan(yearYuan), Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        AdaptiveText(
            text = "按 ¥${OasisWaterEstimate.formatNumber(estimate.amountYuan)} ≈ ${OasisWaterEstimate.formatNumber(estimate.volumeMl)} ml 估算",
            style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
            color = adaptiveSecondaryTextColor(),
        )
    }
}

@Composable
private fun WaterEstimateSettingsDialog(
    initial: OasisWaterEstimate,
    onDismiss: () -> Unit,
    onSave: (OasisWaterEstimate) -> Unit,
) {
    var visible by remember(initial) { mutableStateOf(initial.visible) }
    var amountText by remember(initial) { mutableStateOf(OasisWaterEstimate.formatNumber(initial.amountYuan)) }
    var volumeText by remember(initial) { mutableStateOf(OasisWaterEstimate.formatNumber(initial.volumeMl)) }
    var error by remember(initial) { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = "用水估算设置",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AdaptiveText(
                        text = "显示估算水量",
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    AdaptiveText(
                        text = "关闭后积分明细不显示估算结果",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
                Switch(
                    checked = visible,
                    onCheckedChange = { visible = it },
                )
            }
            Spacer(Modifier.height(12.dp))
            AppTextField(
                value = amountText,
                onValueChange = {
                    amountText = filterDecimalInput(it)
                    error = null
                },
                label = "基准金额（元）",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            AppTextField(
                value = volumeText,
                onValueChange = {
                    volumeText = filterDecimalInput(it)
                    error = null
                },
                label = "基准水量（毫升）",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(6.dp))
            AdaptiveText(
                text = "默认 0.16 元 ≈ 500 毫升，可改为自己的水价",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
            )
            val errorMessage = error
            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                InfoBanner(message = errorMessage, onClick = { error = null })
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveButton(
                    onClick = {
                        amountText = OasisWaterEstimate.formatNumber(OasisWaterEstimate.DEFAULT_AMOUNT_YUAN)
                        volumeText = OasisWaterEstimate.formatNumber(OasisWaterEstimate.DEFAULT_VOLUME_ML)
                        visible = true
                        error = null
                    },
                    materialContentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    AdaptiveText(
                        text = "恢复默认",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.weight(1f))
                AdaptiveButton(onClick = onDismiss) {
                    AdaptiveText(
                        text = "取消",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.width(8.dp))
                AdaptiveButton(
                    onClick = {
                        val amount = amountText.trim().toDoubleOrNull()
                        val volume = volumeText.trim().toDoubleOrNull()
                        when {
                            amount == null || !amount.isFinite() || amount <= 0.0 ||
                                volume == null || !volume.isFinite() || volume <= 0.0 ->
                                error = "请输入大于 0 的金额和水量"
                            amount > 1_000_000.0 || volume > 1_000_000_000.0 ->
                                error = "数值过大，请检查换算比例"
                            else -> {
                                val updated = OasisWaterEstimate(
                                    visible = visible,
                                    amountYuan = amount,
                                    volumeMl = volume,
                                )
                                if (updated.isValid) {
                                    onSave(updated)
                                } else {
                                    error = "换算比例无效"
                                }
                            }
                        }
                    },
                    prominent = true,
                ) {
                    AdaptiveText(
                        text = "保存",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}

@Composable
private fun WaterTile(
    label: String,
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    AdaptiveTonalSurface(
        tone = if (emphasized) AdaptiveSurfaceTone.Highest else AdaptiveSurfaceTone.High,
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
    ) {
        Column {
            AdaptiveText(
                text = label,
                style = adaptiveFootnoteStyle(MaterialTheme.typography.labelMedium),
                color = adaptiveSecondaryTextColor(),
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            AdaptiveText(
                text = text,
                style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                color = if (emphasized) adaptivePrimaryColor() else adaptiveOnSurfaceColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun filterDecimalInput(input: String): String {
    val filtered = input.filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    val normalized = if (firstDot < 0) {
        filtered
    } else {
        filtered.substring(0, firstDot + 1) +
            filtered.substring(firstDot + 1).replace(".", "")
    }
    val dot = normalized.indexOf('.')
    return if (dot < 0) {
        normalized.take(8)
    } else {
        normalized.take(dot + 1) + normalized.substring(dot + 1).take(6)
    }
}
