package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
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
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.data.OasisWalletDetail

@Composable
fun WalletDetailDialog(
    wallet: OasisWallet,
    onDismiss: () -> Unit,
    onRecharge: () -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    var detail by remember(wallet.id) { mutableStateOf<OasisWalletDetail?>(null) }
    var loading by remember(wallet.id) { mutableStateOf(true) }
    var error by remember(wallet.id) { mutableStateOf<String?>(null) }
    var reloadTick by remember(wallet.id) { mutableIntStateOf(0) }

    LaunchedEffect(wallet.id, reloadTick) {
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) { runCatching { api.fetchWalletDetail(wallet.id) } }
        detail = result.getOrNull()
        loading = false
        if (result.isFailure) error = result.exceptionOrNull()?.message ?: "加载失败"
    }

    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = wallet.name.ifBlank { "水卡" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(8.dp))
            AdaptiveText(
                text = "总余额",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.labelMedium),
                color = adaptiveSecondaryTextColor(),
            )
            Spacer(Modifier.height(2.dp))
            AdaptiveText(
                text = formatMoney(detail?.total ?: wallet.total),
                style = adaptiveTitleStyle(MaterialTheme.typography.headlineMedium),
                color = adaptivePrimaryColor(),
            )

            if (loading && detail == null) {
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
                InfoBanner(message = errorMessage, onClick = { reloadTick++ })
            }
            val shown = detail
            if (shown != null) {
                Spacer(Modifier.height(14.dp))
                OasisPanel(modifier = Modifier.fillMaxWidth()) {
                    WalletBalanceRow("线上现金", shown.onlineCash)
                    OasisRowDivider(startInset = 16)
                    WalletBalanceRow("线上赠送", shown.onlineGift)
                    OasisRowDivider(startInset = 16)
                    WalletBalanceRow("线下现金", shown.offlineCash)
                    OasisRowDivider(startInset = 16)
                    WalletBalanceRow("线下赠送", shown.offlineGift)
                }
                if (shown.updateTime > 0) {
                    Spacer(Modifier.height(8.dp))
                    AdaptiveText(
                        text = "更新于 ${formatDateTime(shown.updateTime)}",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveButton(onClick = onDismiss) {
                    AdaptiveText(
                        text = "关闭",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.size(8.dp))
                AdaptiveButton(onClick = onRecharge, prominent = true) {
                    AdaptiveText(
                        text = "充值",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletBalanceRow(label: String, amount: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AdaptiveText(
            text = label,
            modifier = Modifier.weight(1f),
            style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
            color = adaptiveOnSurfaceColor(),
        )
        AdaptiveText(
            text = formatMoney(amount),
            style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
            color = adaptiveOnSurfaceColor(),
        )
    }
}
