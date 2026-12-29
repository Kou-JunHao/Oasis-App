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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun WalletOrderDialog(
    wallets: List<OasisWallet>,
    onMove: (String, Int) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            AdaptiveText(
                text = "钱包排序",
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Column {
                wallets.forEachIndexed { index, wallet ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdaptiveText(
                            text = wallet.name.ifBlank { "水卡" },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                            color = adaptiveOnSurfaceColor(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.groupedInset)
                                .clickable(enabled = index > 0) {
                                    onMove(wallet.id, -1)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            AdaptiveIcon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "上移",
                                modifier = Modifier.size(20.dp),
                                tint = if (index > 0) adaptiveOnSurfaceColor() else palette.neutral,
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.groupedInset)
                                .clickable(enabled = index < wallets.lastIndex) {
                                    onMove(wallet.id, 1)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            AdaptiveIcon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "下移",
                                modifier = Modifier.size(20.dp),
                                tint = if (index < wallets.lastIndex) adaptiveOnSurfaceColor() else palette.neutral,
                            )
                        }
                    }
                    if (index < wallets.lastIndex) {
                        OasisRowDivider(startInset = 8)
                    }
                }
            }
            Spacer(Modifier.size(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveButton(onClick = onReset) {
                    AdaptiveText(
                        text = "恢复默认",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.width(8.dp))
                AdaptiveButton(onClick = onDismiss, prominent = true) {
                    AdaptiveText(
                        text = "完成",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}
