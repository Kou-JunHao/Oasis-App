package uno.skkk.oasis.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.alipay.sdk.app.PayTask
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoiceButtonGroup
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoicePresentation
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
import uno.skkk.oasis.data.OasisRechargeProduct
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.util.Locale

@Composable
fun RechargeScreen(
    wallets: List<OasisWallet>,
    initialWallet: OasisWallet,
    ownerId: String,
    onBack: () -> Unit,
    onPaid: () -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    val scope = rememberCoroutineScope()
    val palette = OasisThemeTokens.palette

    var walletIndex by remember(wallets, initialWallet.id) {
        mutableIntStateOf(wallets.indexOfFirst { it.id == initialWallet.id }.coerceAtLeast(0))
    }
    val wallet = wallets.getOrElse(walletIndex) { initialWallet }
    var products by remember { mutableStateOf<List<OasisRechargeProduct>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var confirmProduct by remember { mutableStateOf<OasisRechargeProduct?>(null) }
    var paying by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(wallet.endpointId, reloadTick) {
        selectedId = null
        error = null
        loading = true
        val result = withContext(Dispatchers.IO) {
            runCatching {
                if (wallet.endpointId.isBlank()) emptyList() else api.fetchRechargeProducts(wallet.endpointId)
            }
        }
        products = result.getOrNull().orEmpty()
        loading = false
        if (result.isFailure) error = result.exceptionOrNull()?.message ?: "加载失败"
    }

    val selectedProduct = products.firstOrNull { it.id == selectedId }

    ComplianceScreen(title = "钱包充值", onBack = onBack) {
        if (wallets.size > 1) {
            AdaptiveSingleChoiceButtonGroup(
                labels = wallets.map { it.name.ifBlank { "水卡" } },
                selectedIndex = walletIndex,
                onSelectedIndexChange = { index ->
                    if (index in wallets.indices) {
                        walletIndex = index
                        message = null
                    }
                },
                presentation = AdaptiveSingleChoicePresentation.Tabs,
            )
        }

        val errorMessage = error
        if (errorMessage != null && !loading) {
            InfoBanner(message = errorMessage, onClick = { reloadTick++ })
        }

        if (loading) {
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

        if (!loading && error == null && products.isEmpty()) {
            OasisPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "暂无充值产品",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        if (products.isNotEmpty()) {
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                products.forEachIndexed { index, product ->
                    val selected = product.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !paying) {
                                selectedId = if (selected) null else product.id
                            }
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
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = if (selected) adaptivePrimaryColor() else adaptiveSecondaryTextColor(),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            AdaptiveText(
                                text = product.name.ifBlank { "充值" },
                                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                                color = adaptiveOnSurfaceColor(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (product.description.isNotBlank() && product.description != product.name) {
                                Spacer(Modifier.height(2.dp))
                                AdaptiveText(
                                    text = product.description,
                                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                    color = adaptiveSecondaryTextColor(),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            AdaptiveText(
                                text = "¥${formatPrice(product.price)}",
                                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                                color = adaptivePrimaryColor(),
                                maxLines = 1,
                            )
                            if (product.originPrice != null && product.originPrice > product.price) {
                                AdaptiveText(
                                    text = "¥${formatPrice(product.originPrice)}",
                                    style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                                    color = adaptiveSecondaryTextColor(),
                                    maxLines = 1,
                                )
                            }
                        }
                        if (selected) {
                            Spacer(Modifier.width(8.dp))
                            AdaptiveIcon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "已选择",
                                modifier = Modifier.size(20.dp),
                                tint = adaptivePrimaryColor(),
                            )
                        }
                    }
                    if (index < products.lastIndex) {
                        OasisRowDivider(startInset = 68)
                    }
                }
            }
        }

        if (selectedProduct != null) {
            AdaptiveButton(
                onClick = { confirmProduct = selectedProduct },
                enabled = !paying,
                modifier = Modifier.fillMaxWidth(),
                prominent = true,
            ) {
                AdaptiveText(
                    text = if (paying) "处理中…" else "去支付 ¥${formatPrice(selectedProduct.price)}",
                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                    color = LocalContentColor.current,
                )
            }
        }

        val currentMessage = message
        if (currentMessage != null) {
            InfoBanner(message = currentMessage, onClick = { message = null })
        }
    }

    confirmProduct?.let { product ->
        Dialog(onDismissRequest = { if (!paying) confirmProduct = null }) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "确认充值",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "将为「${wallet.name.ifBlank { "水卡" }}」充值 ${product.name}，支付 ¥${formatPrice(product.price)}",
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
                        onClick = { confirmProduct = null },
                        enabled = !paying,
                    ) {
                        AdaptiveText(
                            text = "取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    AdaptiveButton(
                        onClick = {
                            if (paying) return@AdaptiveButton
                            confirmProduct = null
                            paying = true
                            message = null
                            error = null
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    runCatching {
                                        if (wallet.endpointId.isBlank()) throw OasisApiException("该钱包不支持充值")
                                        if (ownerId.isBlank()) throw OasisApiException("无法获取账号信息")
                                        val orderId = api.createRechargeOrder(
                                            endpointId = wallet.endpointId,
                                            ownerId = ownerId,
                                            productId = product.id,
                                            count = 1,
                                        )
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
                                        Triple(
                                            orderId,
                                            raw["resultStatus"].orEmpty(),
                                            raw["memo"].orEmpty(),
                                        )
                                    }
                                }
                                paying = false
                                val value = result.getOrNull()
                                if (value == null) {
                                    message = result.exceptionOrNull()?.message ?: "充值失败"
                                } else {
                                    val (orderId, status, memo) = value
                                    when (status) {
                                        "9000" -> {
                                            val paid = withContext(Dispatchers.IO) {
                                                runCatching { api.isOrderPaid(orderId) }.getOrNull() ?: true
                                            }
                                            message = if (paid) "充值成功" else "支付完成，账单稍后同步"
                                            onPaid()
                                        }
                                        "6001" -> message = "已取消支付"
                                        "8000", "6004" -> {
                                            onPaid()
                                            message = "支付结果确认中，请稍后核对订单"
                                        }
                                        else -> message = memo.ifBlank { "支付失败（$status）" }
                                    }
                                }
                            }
                        },
                        enabled = !paying,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = if (paying) "处理中…" else "确认支付",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}

internal fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

private fun formatPrice(value: Double): String = String.format(Locale.US, "%.2f", value)
