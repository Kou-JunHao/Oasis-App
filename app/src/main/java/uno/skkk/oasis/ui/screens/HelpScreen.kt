package uno.skkk.oasis.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisSession

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    onOpenWeb: (title: String, url: String) -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    var links by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }
    var supportLoading by remember { mutableStateOf(false) }
    var supportError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reloadTick) {
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) { runCatching { api.fetchHelpLinks() } }
        links = result.getOrNull().orEmpty()
        loading = false
        if (result.isFailure) error = result.exceptionOrNull()?.message ?: "加载失败"
    }

    ComplianceScreen(title = "帮助", onBack = onBack) {
        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            OasisActionRow(
                icon = Icons.Rounded.SupportAgent,
                title = "在线客服",
                subtitle = if (supportLoading) "正在连接…" else "在线客服",
                iconTint = adaptivePrimaryColor(),
                onClick = {
                    if (supportLoading) return@OasisActionRow
                    supportLoading = true
                    supportError = null
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching { api.fetchSupportTicket() }
                        }
                        result.onSuccess { ticket ->
                            supportLoading = false
                            val user = session.userOrNull()
                            val uid = user?.phone?.trim().orEmpty()
                                .ifBlank { user?.id?.trim().orEmpty() }
                            val url = "https://ai-assistant.ilife798.com/#/chat" +
                                "?ticket=${Uri.encode(ticket)}&userId=${Uri.encode(uid)}"
                            runCatching { onOpenWeb("在线客服", url) }.onFailure {
                                supportError = "无法打开页面，请稍后重试"
                            }
                        }.onFailure {
                            supportLoading = false
                            supportError = it.message ?: "连接客服失败"
                        }
                    }
                },
                trailing = {
                    if (supportLoading) {
                        AdaptiveCircularProgressIndicator(modifier = Modifier.size(20.dp))
                    } else {
                        AdaptiveIcon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = adaptiveSecondaryTextColor(),
                        )
                    }
                },
            )
        }
        val supportErrorText = supportError
        if (supportErrorText != null) {
            InfoBanner(message = supportErrorText, onClick = { supportError = null })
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
        val errorMessage = error
        if (errorMessage != null && !loading) {
            InfoBanner(message = errorMessage, onClick = { reloadTick++ })
        }
        if (!loading && errorMessage == null && links.isEmpty()) {
            OasisPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "暂无帮助内容",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }
        if (links.isNotEmpty()) {
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                links.forEachIndexed { index, (title, url) ->
                    OasisActionRow(
                        icon = Icons.Rounded.Description,
                        title = title,
                        subtitle = "",
                        iconTint = adaptivePrimaryColor(),
                        onClick = { onOpenWeb(title, url) },
                        trailing = {
                            AdaptiveIcon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = adaptiveSecondaryTextColor(),
                            )
                        },
                    )
                    if (index < links.lastIndex) {
                        OasisRowDivider(startInset = 64)
                    }
                }
            }
        }
    }
}
