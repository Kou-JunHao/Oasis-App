package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisOrder
import uno.skkk.oasis.data.OasisOrderDetail
import uno.skkk.oasis.data.OasisOrderPolicy
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun OrdersScreen(
    state: OasisUiState,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onRefresh: () -> Unit,
    onFilterChange: (Int?) -> Unit,
    onLoadMore: () -> Unit,
    onCancelOrder: (OasisOrder) -> Unit,
    onClearOrderCancelMessage: () -> Unit,
) {
    var showFilter by remember { mutableStateOf(false) }
    var detailOrder by remember { mutableStateOf<OasisOrder?>(null) }
    val filter = state.orderFilterStatus
    val palette = OasisThemeTokens.palette
    val orders = remember(state.orders, filter) {
        if (filter == null) state.orders else state.orders.filter { it.status == filter }
    }
    LaunchedEffect(state.orderCancelMessage) {
        if (state.orderCancelMessage == "订单已取消") detailOrder = null
    }

    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        verticalSpacing = 10.dp,
    ) {
        val cancelMessage = state.orderCancelMessage
        if (cancelMessage != null) {
            InfoBanner(message = cancelMessage, onClick = onClearOrderCancelMessage)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveText(
                text = when {
                    state.loading && state.orders.isEmpty() -> "正在加载…"
                    filter == null -> "共 ${state.orders.size} 条"
                    else -> "${orders.size} / ${state.orders.size} 条"
                },
                modifier = Modifier.weight(1f),
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
            )
            if (state.loading || state.refreshing) {
                AdaptiveCircularProgressIndicator(modifier = Modifier.size(20.dp))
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
                    tint = if (filter != null) palette.caution else adaptiveOnSurfaceColor(),
                )
            }
        }

        if (state.error != null) {
            InfoBanner(message = state.error, onClick = onRefresh)
        }

        if (state.loading && state.orders.isEmpty()) {
            OasisPanel(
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
            OasisPanel(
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
            OasisPanel(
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

        if (orders.isNotEmpty()) {
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                orders.forEachIndexed { index, order ->
                    OrderRow(
                        order = order,
                        onClick = {
                            onClearOrderCancelMessage()
                            detailOrder = order
                        },
                    )
                    if (index < orders.lastIndex) {
                        OasisRowDivider(startInset = 68)
                    }
                }
            }
        }

        if (state.orders.isNotEmpty() && state.orders.size < state.ordersTotal) {
            AdaptiveButton(
                onClick = onLoadMore,
                enabled = !state.ordersLoadingMore,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AdaptiveText(
                    text = if (state.ordersLoadingMore) "加载中…" else "加载更多",
                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                    color = LocalContentColor.current,
                )
            }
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

    detailOrder?.let { order ->
        OrderDetailDialog(
            order = order,
            cancelling = state.cancellingOrderId == order.id,
            cancelMessage = state.orderCancelMessage,
            onDismiss = {
                detailOrder = null
                onClearOrderCancelMessage()
            },
            onCancel = { onCancelOrder(order) },
            onClearCancelMessage = onClearOrderCancelMessage,
        )
    }
}

@Composable
private fun OrderRow(
    order: OasisOrder,
    onClick: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(palette.groupedInset),
            contentAlignment = Alignment.Center,
        ) {
            AdaptiveIcon(
                imageVector = Icons.Rounded.ReceiptLong,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = adaptiveSecondaryTextColor(),
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = order.message.ifBlank { "订单" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            AdaptiveText(
                text = formatDateTime(order.ctime),
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
            )
        }
        Spacer(Modifier.size(8.dp))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AdaptiveText(
                text = formatMoney(order.payment),
                style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 1,
            )
            StatusChip(
                label = orderStatusText(order.status),
                color = orderStatusColor(order.status),
            )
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

@Composable
private fun OrderDetailDialog(
    order: OasisOrder,
    cancelling: Boolean,
    cancelMessage: String?,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onClearCancelMessage: () -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    var detail by remember(order.id) { mutableStateOf<OasisOrderDetail?>(null) }
    var loading by remember(order.id) { mutableStateOf(true) }
    var error by remember(order.id) { mutableStateOf<String?>(null) }
    var confirmCancel by remember(order.id) { mutableStateOf(false) }

    LaunchedEffect(order.id) {
        val result = withContext(Dispatchers.IO) { runCatching { api.fetchOrderDetail(order.id) } }
        detail = result.getOrNull()
        loading = false
        error = result.exceptionOrNull()?.message
    }

    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            val shown = detail
            AdaptiveText(
                text = order.message.ifBlank { "订单" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(8.dp))
            AdaptiveText(
                text = formatMoney(shown?.payment ?: order.payment),
                style = adaptiveTitleStyle(MaterialTheme.typography.headlineMedium),
                color = adaptivePrimaryColor(),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val status = shown?.status ?: order.status
                StatusChip(
                    label = orderStatusText(status),
                    color = orderStatusColor(status),
                )
                AdaptiveText(
                    text = formatDateTime(shown?.ctime ?: order.ctime),
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            if (loading) {
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdaptiveCircularProgressIndicator(modifier = Modifier.size(18.dp))
                    AdaptiveText(
                        text = "正在加载…",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
            }
            val errorMessage = error
            if (errorMessage != null) {
                Spacer(Modifier.height(10.dp))
                InfoBanner(message = errorMessage)
            }
            val cancelError = cancelMessage?.takeIf { it.isNotBlank() && it != "订单已取消" }
            if (cancelError != null) {
                Spacer(Modifier.height(10.dp))
                InfoBanner(message = cancelError, onClick = onClearCancelMessage)
            }
            val orderId = shown?.id?.takeIf { it.isNotBlank() } ?: order.id
            if (orderId.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                AdaptiveText(
                    text = "单号 $orderId",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            if (shown != null && shown.ownerName.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                AdaptiveText(
                    text = listOf(shown.ownerName, shown.ownerPhone).filter { it.isNotBlank() }.joinToString(" · "),
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val status = shown?.status ?: order.status
                if (OasisOrderPolicy.canCancel(status) && cancelMessage != "订单已取消") {
                    AdaptiveButton(
                        onClick = { confirmCancel = true },
                        enabled = !cancelling && !loading,
                    ) {
                        AdaptiveText(
                            text = if (cancelling) "取消中…" else "取消订单",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                }
                AdaptiveButton(
                    onClick = onDismiss,
                    enabled = !cancelling,
                    prominent = true,
                ) {
                    AdaptiveText(
                        text = "关闭",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }

    if (confirmCancel) {
        Dialog(onDismissRequest = { if (!cancelling) confirmCancel = false }) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "确认取消订单",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "订单「${order.message.ifBlank { "订单" }}」将被取消，操作不可恢复。",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(
                        onClick = { confirmCancel = false },
                        enabled = !cancelling,
                    ) {
                        AdaptiveText(
                            text = "暂不",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    AdaptiveButton(
                        onClick = {
                            confirmCancel = false
                            onCancel()
                        },
                        enabled = !cancelling,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "确认取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}
