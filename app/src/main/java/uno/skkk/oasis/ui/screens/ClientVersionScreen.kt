package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import kotlinx.coroutines.launch
import uno.skkk.oasis.data.OasisClientVersion
import uno.skkk.oasis.data.OasisVersionSource

@Composable
fun ClientVersionScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val status by OasisClientVersion.status.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var text by remember {
        mutableStateOf(if (status.source == OasisVersionSource.Custom) status.version else "")
    }
    var formatError by remember { mutableStateOf<String?>(null) }

    ComplianceScreen(title = "伪装版本号", onBack = onBack) {
        AdaptiveText(
            text = "请求头 VersionCode 与 User-Agent 使用当前生效版本。优先级：用户自定义 > 原厂商店动态获取 > 本地缓存 > 内置 ${OasisClientVersion.BASELINE}。",
            modifier = Modifier.padding(horizontal = 4.dp),
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )

        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AdaptiveText(
                    text = "当前生效：${status.version}",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(4.dp))
                AdaptiveText(
                    text = "来源：${status.source.label}" +
                        if (status.lastCheckedAt > 0) {
                            " · 上次检查 ${formatDateTime(status.lastCheckedAt)}"
                        } else {
                            ""
                        },
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(12.dp))
                AdaptiveButton(
                    onClick = {
                        if (refreshing) return@AdaptiveButton
                        refreshing = true
                        localError = null
                        scope.launch {
                            val result = OasisClientVersion.refresh(context, force = true)
                            refreshing = false
                            if (result.error != null) localError = result.error
                        }
                    },
                    enabled = !refreshing,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = if (refreshing) "正在获取最新版本…" else "动态获取最新版本",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }

        val errorMessage = localError ?: formatError
        if (errorMessage != null) {
            InfoBanner(
                message = errorMessage,
                onClick = {
                    localError = null
                    formatError = null
                },
            )
        }

        SectionHeading("自定义版本号")
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AdaptiveText(
                    text = "留空保存即恢复自动获取；自定义值优先于动态获取与缓存。",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(10.dp))
                AppTextField(
                    value = text,
                    onValueChange = {
                        text = it.trim().take(24)
                        formatError = null
                    },
                    label = "版本号（例如 3.1.9）",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(
                        onClick = {
                            OasisClientVersion.clear(context)
                            onBack()
                        },
                        materialContentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        AdaptiveText(
                            text = "恢复自动获取",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    AdaptiveButton(
                        onClick = {
                            val value = text.trim()
                            if (value.isEmpty()) {
                                OasisClientVersion.clear(context)
                                onBack()
                                return@AdaptiveButton
                            }
                            if (!OasisClientVersion.isValidVersion(value)) {
                                formatError = "格式应为 x.y 或 x.y.z，例如 3.1.11"
                            } else if (OasisClientVersion.save(context, value)) {
                                onBack()
                            } else {
                                formatError = "保存失败，请检查版本号格式"
                            }
                        },
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "保存",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
        AdaptiveText(
            text = OasisClientVersion.SOURCE_URL,
            modifier = Modifier.padding(horizontal = 4.dp),
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )
    }
}
