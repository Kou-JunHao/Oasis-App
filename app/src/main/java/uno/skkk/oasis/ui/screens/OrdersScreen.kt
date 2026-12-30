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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.alipay.sdk.app.PayTask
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisApiException
import uno.skkk.oasis.data.OasisOrder
import uno.skkk.oasis.data.OasisOrderDetail
import uno.skkk.oasis.data.OasisOrderPolicy
import uno.skkk.oasis.data.OasisPayChannel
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
    onOpenOrderDetail: (OasisOrder) -> Unit,
    onClearOrderCancelMessage: () -> Unit,
) {
    var showFilter by remember { mutableStateOf(false) }
    val filter = state.orderFilterStatus
    val palette = OasisThemeTokens.palette
    val orders = remember(state.orders, filter) {
        if (filter == null) state.orders else state.orders.filter { it.status == filter }
    }
    val loadingFirstPage = (state.loading || state.refreshing) && state.orders.isEmpty()
    val totalCount = state.ordersTotal.takeIf { it > 0 } ?: orders.size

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
                    loadingFirstPage -> "正在加载…"
                    filter == null -> "共 $totalCount 条"
                    else -> "${OasisOrderPolicy.displayStatusText(filter)} · 共 $totalCount 条"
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

        if (loadingFirstPage) {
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

        if (!loadingFirstPage && state.orders.isEmpty()) {
            OasisPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = if (filter == null) "暂无订单" else "没有${OasisOrderPolicy.displayStatusText(filter)}订单",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        if (!loadingFirstPage && state.orders.isNotEmpty() && orders.isEmpty()) {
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
                            onOpenOrderDetail(order)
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
                    1 to OasisOrderPolicy.displayStatusText(1),
                    2 to OasisOrderPolicy.displayStatusText(2),
                    3 to OasisOrderPolicy.displayStatusText(3),
                    4 to OasisOrderPolicy.displayStatusText(4),
                    5 to OasisOrderPolicy.displayStatusText(5),
                    9 to OasisOrderPolicy.displayStatusText(9),
                )
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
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
private fun OrderRow(
    order: OasisOrder,
    onClick: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    val meta = buildList {
        add(formatDateTime(if (order.utime > 0L) order.utime else order.ctime))
        if (order.type > 0) add(OasisOrderPolicy.paymentTypeLabel(order.type))
    }.joinToString(" · ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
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
                imageVector = orderIcon(order),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (order.direction == 2) adaptivePrimaryColor() else adaptiveSecondaryTextColor(),
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = order.message.ifBlank { OasisOrderPolicy.productCategoryLabel(order.category) },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            AdaptiveText(
                text = meta,
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
                label = OasisOrderPolicy.displayStatusText(order.status, order.direction),
                color = orderStatusColor(order.status, order.direction),
            )
        }
    }
}

private fun orderIcon(order: OasisOrder): ImageVector = when {
    order.direction == 2 -> Icons.Rounded.Refresh
    order.category == 6 -> Icons.Rounded.WaterDrop
    order.category == 1 || order.category == 7 -> Icons.Rounded.AccountBalanceWallet
    else -> Icons.Rounded.ReceiptLong
}

@Composable
private fun orderStatusColor(status: Int, direction: Int): Color {
    val palette = OasisThemeTokens.palette
    if (direction == 2) {
        return if (status == 3) adaptivePrimaryColor() else palette.caution
    }
    return when (status) {
        1 -> palette.caution
        2 -> adaptivePrimaryColor()
        3 -> palette.positive
        4 -> palette.critical
        5 -> palette.caution
        else -> palette.neutral
    }
}

@Composable
internal fun OrderDetailScreen(
    order: OasisOrder,
    cancelling: Boolean,
    cancelMessage: String?,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onClearCancelMessage: () -> Unit,
    onOrderChanged: () -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    val scope = rememberCoroutineScope()
    var detail by remember(order.id) { mutableStateOf<OasisOrderDetail?>(null) }
    var loading by remember(order.id) { mutableStateOf(true) }
    var error by remember(order.id) { mutableStateOf<String?>(null) }
    var confirmCancel by remember(order.id) { mutableStateOf(false) }
    var reloadTick by remember(order.id) { mutableIntStateOf(0) }
    var paying by remember(order.id) { mutableStateOf(false) }
    var payMessage by remember(order.id) { mutableStateOf<String?>(null) }
    var payError by remember(order.id) { mutableStateOf<String?>(null) }
    var payChannels by remember(order.id) { mutableStateOf<List<OasisPayChannel>>(emptyList()) }

    LaunchedEffect(order.id, reloadTick) {
        loading = true
        val result = withContext(Dispatchers.IO) { runCatching { api.fetchOrderDetail(order.id) } }
        val loaded = result.getOrNull()
        detail = loaded
        error = result.exceptionOrNull()?.message
        payChannels = if (loaded != null && OasisOrderPolicy.canPay(loaded.status, loaded.direction)) {
            withContext(Dispatchers.IO) {
                runCatching { api.fetchPayChannels(order.id) }.getOrDefault(emptyList())
            }
        } else {
            emptyList()
        }
        loading = false
    }

    val shown = detail
    val status = shown?.status ?: order.status
    val direction = shown?.direction ?: order.direction
    val payment = shown?.payment ?: order.payment
    val message = shown?.message?.ifBlank { order.message } ?: order.message
    val category = shown?.category ?: order.category
    val payType = shown?.type ?: order.type
    val ctime = shown?.ctime ?: order.ctime
    val utime = shown?.utime ?: order.utime
    val orderId = shown?.id?.takeIf { it.isNotBlank() } ?: order.id
    val canPay = OasisOrderPolicy.canPay(status, direction)
    val canConfirm = OasisOrderPolicy.canConfirmPayment(status, direction)
    val canCancel = OasisOrderPolicy.canCancel(status, direction)
    val alipayAvailable = payChannels.isEmpty() || payChannels.any { it.type == 21 }

    ComplianceScreen(
        title = "订单详情",
        onBack = { if (!cancelling && !paying) onBack() },
    ) {
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = message.ifBlank { "订单" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(8.dp))
            AdaptiveText(
                text = formatMoney(payment),
                style = adaptiveTitleStyle(MaterialTheme.typography.headlineMedium),
                color = adaptivePrimaryColor(),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusChip(
                    label = OasisOrderPolicy.displayStatusText(status, direction),
                    color = orderStatusColor(status, direction),
                )
                AdaptiveText(
                    text = formatDateTime(ctime),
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
            payError?.let {
                Spacer(Modifier.height(10.dp))
                InfoBanner(message = it)
            }
            payMessage?.let {
                Spacer(Modifier.height(10.dp))
                InfoBanner(message = it)
            }
            if (!loading && canPay && !alipayAvailable) {
                Spacer(Modifier.height(10.dp))
                InfoBanner(message = "当前订单支付渠道暂不支持应用内支付宝：${payChannels.joinToString(" / ") { it.name }}")
            }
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
        }

        if (!loading && shown != null) {
            val products = shown.products
            val discount = shown.discount
            val hasDetails = products.isNotEmpty() ||
                discount > 0.0 ||
                category != 0 ||
                payType != 0 ||
                shown.endpointName.isNotBlank() ||
                shown.deviceName.isNotBlank() ||
                shown.note.isNotBlank() ||
                utime > 0L ||
                shown.ownerName.isNotBlank()
            if (hasDetails) {
                SectionHeading("订单明细")
                OasisPanel(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        products.forEach { product ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    AdaptiveText(
                                        text = product.name,
                                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                                        color = adaptiveOnSurfaceColor(),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (product.count != 1) {
                                        AdaptiveText(
                                            text = "×${product.count}",
                                            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                            color = adaptiveSecondaryTextColor(),
                                        )
                                    }
                                }
                                Spacer(Modifier.size(8.dp))
                                AdaptiveText(
                                    text = formatMoney(product.price * product.count),
                                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                                    color = adaptiveOnSurfaceColor(),
                                )
                            }
                        }
                        if (discount > 0.0) {
                            OrderInfoRow("优惠", "-${formatMoney(discount)}", valueColor = OasisThemeTokens.palette.positive)
                        }
                        if (products.isNotEmpty()) {
                            OasisRowDivider(startInset = 0)
                            OrderInfoRow("实付", formatMoney(payment), emphasize = true)
                        }
                        if (category != 0) OrderInfoRow("订单类型", OasisOrderPolicy.productCategoryLabel(category))
                        if (payType != 0) OrderInfoRow("支付方式", OasisOrderPolicy.paymentTypeLabel(payType))
                        if (shown.endpointName.isNotBlank()) OrderInfoRow("商户", shown.endpointName)
                        if (shown.deviceName.isNotBlank()) OrderInfoRow("设备", shown.deviceName)
                        if (shown.note.isNotBlank()) OrderInfoRow("备注", shown.note)
                        if (ctime > 0L) OrderInfoRow("创建时间", formatDateTime(ctime))
                        if (utime > 0L && utime != ctime) OrderInfoRow("更新时间", formatDateTime(utime))
                    }
                }
            }
            if (canPay && payChannels.isNotEmpty()) {
                AdaptiveText(
                    text = "官方渠道支付方式：${payChannels.joinToString("、") { it.name }}",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (canCancel && cancelMessage != "订单已取消") {
                AdaptiveButton(
                    onClick = { confirmCancel = true },
                    enabled = !cancelling && !loading && !paying,
                ) {
                    AdaptiveText(
                        text = if (cancelling) "取消中…" else "取消订单",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
            if (canPay) {
                AdaptiveButton(
                    onClick = {
                        if (paying || cancelling) return@AdaptiveButton
                        paying = true
                        payError = null
                        payMessage = null
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    if (orderId.isBlank()) throw OasisApiException("订单号为空")
                                    val channels = api.fetchPayChannels(orderId)
                                    val alipay = channels.firstOrNull { it.type == 21 }
                                    if (channels.isNotEmpty() && alipay == null) {
                                        throw OasisApiException(
                                            "官方支付渠道未提供支付宝：${channels.joinToString(" / ") { it.name }}",
                                        )
                                    }
                                    val payInfo = api.initiatePayment(orderId, alipay?.type ?: 21)
                                    val activity = context.findActivity()
                                        ?: throw OasisApiException("无法启动支付宝")
                                    val raw = PayTask(activity).payV2(payInfo, true)
                                    raw["resultStatus"].orEmpty() to raw["memo"].orEmpty()
                                }
                            }
                            paying = false
                            val value = result.getOrNull()
                            if (value == null) {
                                payError = result.exceptionOrNull()?.message ?: "支付失败"
                            } else {
                                val (resultStatus, memo) = value
                                when (resultStatus) {
                                    "9000" -> {
                                        val paid = withContext(Dispatchers.IO) {
                                            runCatching { api.isOrderPaid(orderId) }.getOrNull() ?: true
                                        }
                                        payMessage = if (paid) "支付成功" else "支付完成，账单稍后同步"
                                        onOrderChanged()
                                        reloadTick++
                                    }
                                    "6001" -> payMessage = "已取消支付"
                                    "8000", "6004" -> {
                                        payMessage = "支付结果确认中，请稍后核对订单"
                                        onOrderChanged()
                                        reloadTick++
                                    }
                                    else -> payError = memo.ifBlank { "支付失败（$resultStatus）" }
                                }
                            }
                        }
                    },
                    enabled = !loading && !paying && !cancelling && alipayAvailable,
                    prominent = true,
                ) {
                    AdaptiveText(
                        text = if (paying) "处理中…" else "去支付 ${formatMoney(payment)}",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            } else if (canConfirm) {
                AdaptiveButton(
                    onClick = {
                        if (paying) return@AdaptiveButton
                        paying = true
                        payError = null
                        payMessage = null
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching { api.fetchOrderDetail(orderId) }
                            }
                            paying = false
                            val latest = result.getOrNull()
                            if (latest != null) {
                                detail = latest
                                error = null
                                payMessage = if (latest.status == 3) {
                                    "支付成功"
                                } else {
                                    "当前状态：${OasisOrderPolicy.displayStatusText(latest.status, latest.direction)}"
                                }
                                onOrderChanged()
                            } else {
                                payError = "查询订单状态失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
                            }
                        }
                    },
                    enabled = !loading && !paying && !cancelling,
                    prominent = true,
                ) {
                    AdaptiveText(
                        text = if (paying) "查询中…" else "确认支付状态",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
            AdaptiveButton(
                onClick = onBack,
                enabled = !cancelling && !paying,
                prominent = !canPay && !canConfirm,
            ) {
                AdaptiveText(
                    text = "返回",
                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                    color = LocalContentColor.current,
                )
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
                    text = "订单「${message.ifBlank { "订单" }}」将被取消，操作不可恢复。",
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

@Composable
private fun OrderInfoRow(
    label: String,
    value: String,
    valueColor: Color = adaptiveOnSurfaceColor(),
    emphasize: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        AdaptiveText(
            text = label,
            modifier = Modifier.weight(0.32f),
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )
        Spacer(Modifier.size(8.dp))
        AdaptiveText(
            text = value,
            modifier = Modifier.weight(0.68f),
            style = if (emphasize) {
                adaptiveTitleStyle(MaterialTheme.typography.titleMedium).copy(textAlign = TextAlign.End)
            } else {
                adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall).copy(textAlign = TextAlign.End)
            },
            color = valueColor,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
