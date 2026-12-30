package uno.skkk.oasis.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun WaterCardsScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onOpenWalletDetail: (OasisWallet) -> Unit,
    onOpenRecharge: (OasisWallet) -> Unit,
    onMoveWallet: (String, Int) -> Unit,
    onResetWalletOrder: () -> Unit,
) {
    val wallets = state.wallets.ifEmpty { listOfNotNull(state.wallet) }
    val total = wallets.sumOf { it.total }
    var showWalletOrder by remember { mutableStateOf(false) }

    ComplianceScreen(title = "水卡", onBack = onBack) {
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AdaptiveText(
                        text = "水卡总余额",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.labelMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                    Spacer(Modifier.height(2.dp))
                    AdaptiveText(
                        text = formatMoney(total),
                        style = adaptiveTitleStyle(MaterialTheme.typography.headlineMedium),
                        color = adaptivePrimaryColor(),
                    )
                }
                if (wallets.size > 1) {
                    AdaptiveText(
                        text = "排序",
                        modifier = Modifier
                            .clickable { showWalletOrder = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = adaptivePrimaryColor(),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            AdaptiveText(
                text = "共 ${wallets.size} 张水卡，点击卡片查看线上/线下余额构成",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
            )
        }

        if (wallets.isEmpty()) {
            OasisPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                AdaptiveText(
                    text = "暂无绑定的水卡",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
            }
        } else {
            SectionHeading("我的水卡")
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                wallets.forEachIndexed { index, wallet ->
                    WalletRow(
                        wallet = wallet,
                        onOpenDetail = { onOpenWalletDetail(wallet) },
                        onRecharge = { onOpenRecharge(wallet) },
                    )
                    if (index < wallets.lastIndex) {
                        OasisRowDivider(startInset = 68)
                    }
                }
            }
        }
    }

    if (showWalletOrder) {
        WalletOrderDialog(
            wallets = wallets,
            onMove = onMoveWallet,
            onReset = onResetWalletOrder,
            onDismiss = { showWalletOrder = false },
        )
    }
}

@Composable
private fun WalletRow(
    wallet: OasisWallet,
    onOpenDetail: () -> Unit,
    onRecharge: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "水卡明细", onClick = onOpenDetail)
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
                modifier = Modifier.size(21.dp),
                tint = adaptivePrimaryColor(),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = wallet.name.ifBlank { "水卡" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            AdaptiveText(
                text = "现金 ${formatMoney(wallet.cash)} · 赠送 ${formatMoney(wallet.gift)}",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            AdaptiveText(
                text = formatMoney(wallet.total),
                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                color = if (wallet.total > 0.0) palette.positive else adaptiveOnSurfaceColor(),
                maxLines = 1,
            )
            AdaptiveText(
                text = "充值",
                modifier = Modifier
                    .clickable(onClick = onRecharge)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = adaptivePrimaryColor(),
            )
        }
    }
}
