package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveLabelChip
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisOrder
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun OrdersScreen(
    state: OasisUiState,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onRefresh: () -> Unit,
    onFilterChange: (Int?) -> Unit,
) {
    var showFilter by remember { mutableStateOf(false) }
    val filter = state.orderFilterStatus
    val orders = remember(state.orders, filter) {
        if (filter == null) state.orders else state.orders.filter { it.status == filter }
    }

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
                AdaptiveText(
                    text = when {
                        state.loading && state.orders.isEmpty() -> "正在加载…"
                        filter == null -> "共 ${state.orders.size} 条"
                        else -> "${orders.size} / ${state.orders.size} 条"
                    },
                    modifier = Modifier.weight(1f),
                    style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
                if (state.loading || state.refreshing) {
                    AdaptiveCircularProgressIndicator(modifier = Modifier.size(22.dp))
                    Spacer(Modifier.size(8.dp))
                }
                AdaptiveFilledIconButton(
                    onClick = { showFilter = true },
                    modifier = Modifier.size(40.dp),
                ) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = "筛选订单",
                        modifier = Modifier.size(20.dp),
                        tint = if (filter != null) adaptivePrimaryColor() else adaptiveOnSurfaceColor(),
                    )
                }
            }
        }

        if (state.error != null) {
            InfoBanner(message = state.error, onClick = onRefresh)
        }

        if (state.loading && state.orders.isEmpty()) {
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

        if (!state.loading && state.orders.isEmpty()) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "暂无订单",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        if (!state.loading && state.orders.isNotEmpty() && orders.isEmpty()) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "没有匹配的订单",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        orders.forEach { order ->
            OrderCard(order)
        }
    }

    if (showFilter) {
        Dialog(onDismissRequest = { showFilter = false }) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                AdaptiveText(
                    text = "筛选订单",
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                val options = listOf<Pair<Int?, String>>(
                    null to "全部",
                    1 to "未付款",
                    2 to "待确认",
                    3 to "已付款",
                    4 to "订单失败",
                    9 to "已取消",
                )
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    options.forEach { (status, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onFilterChange(status)
                                    showFilter = false
                                }
                                .padding(horizontal = 4.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AdaptiveText(
                                text = label,
                                modifier = Modifier.weight(1f),
                                style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                                color = adaptiveOnSurfaceColor(),
                            )
                            if (status == filter) {
                                AdaptiveIcon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "当前筛选",
                                    modifier = Modifier.size(20.dp),
                                    tint = adaptivePrimaryColor(),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    AdaptiveButton(onClick = { showFilter = false }) {
                        AdaptiveText(
                            text = "取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: OasisOrder) {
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
                    text = order.message.ifBlank { "订单" },
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                AdaptiveText(
                    text = formatDateTime(order.ctime),
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AdaptiveText(
                    text = formatMoney(order.payment),
                    style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                    color = adaptivePrimaryColor(),
                    maxLines = 1,
                )
                AdaptiveLabelChip(
                    label = orderStatusText(order.status),
                    contentColor = orderStatusColor(order.status),
                )
            }
        }
    }
}

private fun orderStatusText(status: Int): String = when (status) {
    1 -> "未付款"
    2 -> "待确认"
    3 -> "已付款"
    4 -> "订单失败"
    9 -> "已取消"
    else -> "$status"
}

@Composable
private fun orderStatusColor(status: Int): Color = when (status) {
    1 -> OasisThemeTokens.palette.caution
    2 -> adaptivePrimaryColor()
    3 -> OasisThemeTokens.palette.positive
    4 -> OasisThemeTokens.palette.critical
    else -> OasisThemeTokens.palette.neutral
}
