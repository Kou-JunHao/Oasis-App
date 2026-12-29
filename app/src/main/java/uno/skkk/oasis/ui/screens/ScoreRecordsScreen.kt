package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSurfaceTone
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveTonalSurface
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
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs

@Composable
fun ScoreRecordsScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
) {
    ComplianceScreen(title = "积分明细", onBack = onBack) {
        val records = state.scoreRecords
        WaterEstimateCard(records)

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
}

@Composable
private fun WaterEstimateCard(records: List<OasisScoreRecord>) {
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

    AdaptiveCardSurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        AdaptiveText(
            text = "估算用水",
            style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
            color = adaptiveOnSurfaceColor(),
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WaterTile("今日", waterMl(todayYuan), Modifier.weight(1f), emphasized = true)
            WaterTile("本月", waterMl(monthYuan), Modifier.weight(1f))
            WaterTile("今年", waterMl(yearYuan), Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        AdaptiveText(
            text = "按 0.16 元 / 500 ml 估算",
            style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
            color = adaptiveSecondaryTextColor(),
        )
    }
}

@Composable
private fun WaterTile(
    label: String,
    ml: Double,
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
                text = formatWater(ml),
                style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                color = if (emphasized) adaptivePrimaryColor() else adaptiveOnSurfaceColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun waterMl(yuan: Double): Double = yuan / 0.16 * 500.0

private fun formatWater(ml: Double): String = if (ml >= 1000.0) {
    String.format(Locale.US, "%.2f L", ml / 1000.0)
} else {
    String.format(Locale.US, "%.0f ml", ml)
}
