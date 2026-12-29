package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Description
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
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisSession

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    var links by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadTick) {
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) { runCatching { api.fetchHelpLinks() } }
        links = result.getOrNull().orEmpty()
        loading = false
        if (result.isFailure) error = result.exceptionOrNull()?.message ?: "加载失败"
    }

    ComplianceScreen(title = "帮助", onBack = onBack) {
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
                        onClick = { onOpenUrl(url) },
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
