package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.R

private enum class SupportQr(
    val title: String,
    val appName: String,
    val imageRes: Int,
    val logoRes: Int,
    val aspectRatio: Float,
) {
    Alipay("支付宝收款码", "支付宝", R.drawable.alipay_qr, R.drawable.ic_alipay_logo, 1260f / 1890f),
    Wechat("微信收款码", "微信", R.drawable.wechat_qr, R.drawable.ic_wechat_logo, 1490f / 2030f),
}

@Composable
fun SupportAuthorScreen(
    onBack: () -> Unit,
    onOpenCoffee: () -> Unit,
) {
    var selectedLogin by rememberSaveable { mutableStateOf<String?>(null) }
    var activeQr by rememberSaveable { mutableStateOf<SupportQr?>(null) }
    val author = OasisContributors.first()
    val selected = OasisContributors.firstOrNull { it.login == selectedLogin }

    ComplianceScreen(
        title = "支持作者",
        onBack = onBack,
        horizontalPadding = 16.dp,
    ) {
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ContributorAvatar(
                    profile = author,
                    modifier = Modifier.size(56.dp),
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    AdaptiveText(
                        text = author.name,
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    AdaptiveText(
                        text = "Oasis 作者",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
            }
            OasisRowDivider(startInset = 18)
            OasisActionRow(
                iconRes = R.drawable.ic_alipay_logo,
                title = "支付宝",
                subtitle = "推荐使用支付宝扫码",
                onClick = { activeQr = SupportQr.Alipay },
            )
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                iconRes = R.drawable.ic_wechat_logo,
                title = "微信",
                subtitle = "推荐使用微信支付",
                onClick = { activeQr = SupportQr.Wechat },
            )
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                icon = Icons.Rounded.LocalCafe,
                title = "Buy Me a Coffee",
                subtitle = "Support via Buymeacoffee",
                onClick = onOpenCoffee,
            )
        }

        SectionHeading("贡献者")
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp),
        ) {
            ContributorWallCanvas(
                authors = OasisContributors,
                onSelect = { selectedLogin = it.login },
            )
            Spacer(Modifier.height(10.dp))
            AdaptiveText(
                text = "拖动浏览 · 双指缩放 · 点击头像查看详情",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
            )
        }
    }

    selected?.let { profile ->
        ContributorDetailsDialog(
            profile = profile,
            onDismiss = { selectedLogin = null },
        )
    }

    activeQr?.let { qr ->
        SupportQrDialog(
            qr = qr,
            onDismiss = { activeQr = null },
        )
    }
}

@Composable
private fun SupportQrDialog(
    qr: SupportQr,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(qr.logoRes),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.width(10.dp))
                AdaptiveText(
                    text = qr.title,
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(qr.imageRes),
                    contentDescription = qr.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(qr.aspectRatio),
                    contentScale = ContentScale.Fit,
                )
            }
            Spacer(Modifier.height(10.dp))
            AdaptiveText(
                text = "打开${qr.appName}扫一扫，或截图保存后扫码",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                AdaptiveButton(onClick = onDismiss, prominent = true) {
                    AdaptiveText(
                        text = "关闭",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}
