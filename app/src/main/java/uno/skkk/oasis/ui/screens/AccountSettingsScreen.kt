package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun AccountSettingsScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onReloadSession: () -> Unit,
    onLogout: () -> Unit,
) {
    val user = state.user
    val palette = OasisThemeTokens.palette
    ComplianceScreen(title = "账号", onBack = onBack) {
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp),
        ) {
            AdaptiveText(
                text = user?.name?.takeIf { it.isNotBlank() } ?: "Oasis",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(4.dp))
            AdaptiveText(
                text = listOfNotNull(
                    user?.phone?.takeIf { it.isNotBlank() },
                    user?.id?.takeIf { it.isNotBlank() }?.let { "UID $it" },
                ).joinToString(" · ").ifBlank { "未读取到账号信息" },
                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                color = adaptiveSecondaryTextColor(),
            )
        }

        SectionHeading("登录态")
        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AdaptiveButton(
                    onClick = onReloadSession,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp),
                ) {
                    AdaptiveText(
                        text = "重新读取登录态",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = androidx.compose.material3.LocalContentColor.current,
                    )
                }
                AdaptiveButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    AdaptiveText(
                        text = "退出登录",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = palette.critical,
                    )
                }
            }
        }
        AdaptiveText(
            text = "退出登录将清除本机登录态，本地设备分组/备注与钱包排序会保留。",
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )
    }
}
