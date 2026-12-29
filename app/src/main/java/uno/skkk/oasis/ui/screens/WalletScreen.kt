package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveLabelChip
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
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
import uno.skkk.oasis.data.OasisUiState

@Composable
fun WalletScreen(
    state: OasisUiState,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onRefresh: () -> Unit,
) {
    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        verticalSpacing = 12.dp,
    ) {
        val user = state.user
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(adaptivePrimaryColor(), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    AdaptiveText(
                        text = user?.name?.trim()?.take(1)?.ifBlank { "O" } ?: "O",
                        style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    AdaptiveText(
                        text = user?.name?.takeIf { it.isNotBlank() } ?: "Oasis",
                        style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    val meta = listOfNotNull(
                        user?.phone?.takeIf { it.isNotBlank() },
                        user?.id?.takeIf { it.isNotBlank() }?.let { "UID $it" },
                    ).joinToString(" · ")
                    if (meta.isNotBlank()) {
                        AdaptiveText(
                            text = meta,
                            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                            color = adaptiveSecondaryTextColor(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (state.error != null) {
            InfoBanner(message = state.error, onClick = onRefresh)
        }

        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AdaptiveText(
                    text = "积分",
                    modifier = Modifier.weight(1f),
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
                if (state.refreshing) {
                    AdaptiveCircularProgressIndicator(modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            val score = state.score
            if (score == null) {
                AdaptiveText(
                    text = if (state.loading) "正在加载…" else "暂无数据",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(
                        label = "可用",
                        value = score.validScore.toString(),
                        caption = score.moneyText,
                        modifier = Modifier.weight(1f),
                        emphasized = true,
                    )
                    MetricTile(
                        label = "累计",
                        value = score.totalScore.toString(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val wallet = state.wallet
        if (wallet != null) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                AdaptiveText(
                    text = "水卡",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile(
                        label = "总余额",
                        value = formatMoney(wallet.total),
                        modifier = Modifier.weight(1f),
                        emphasized = true,
                    )
                    MetricTile(
                        label = "现金",
                        value = formatMoney(wallet.cash),
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "赠送",
                        value = formatMoney(wallet.gift),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val missions = state.score?.missions.orEmpty()
        SectionHeading("任务")
        val activeScore = state.score
        if (activeScore == null || missions.isEmpty()) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                AdaptiveText(
                    text = if (state.loading) "正在加载…" else "暂无任务",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
            }
        } else {
            missions.forEach { mission ->
                val remaining = activeScore.remaining(mission)
                AdaptiveCardSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AdaptiveText(
                                text = mission.name.ifBlank { "任务" },
                                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                                color = adaptiveOnSurfaceColor(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            AdaptiveText(
                                text = "剩余 $remaining / ${mission.limit}",
                                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                                color = adaptiveSecondaryTextColor(),
                            )
                        }
                        AdaptiveLabelChip(
                            label = if (remaining > 0) "+${mission.score}" else "已完成",
                            contentColor = if (remaining > 0) adaptivePrimaryColor() else adaptiveSecondaryTextColor(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    caption: String = "",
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
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            AdaptiveText(
                text = value,
                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                color = if (emphasized) adaptivePrimaryColor() else adaptiveOnSurfaceColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (caption.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                AdaptiveText(
                    text = caption,
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                    color = adaptiveSecondaryTextColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
