package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisClientVersion

@Composable
fun ClientVersionDialog(
    currentVersion: String,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit,
) {
    val context = LocalContext.current
    var text by remember(currentVersion) {
        mutableStateOf(
            if (currentVersion == OasisClientVersion.BASELINE) "" else currentVersion,
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = "伪装版本号",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(6.dp))
            AdaptiveText(
                text = "用于请求头 VersionCode 与 User-Agent，留空保存即恢复 3.1.11",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
            )
            Spacer(Modifier.height(12.dp))
            AppTextField(
                value = text,
                onValueChange = {
                    text = it.trim().take(24)
                    error = null
                },
                label = "版本号（例如 3.1.9）",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            val errorMessage = error
            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                InfoBanner(message = errorMessage, onClick = { error = null })
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveButton(
                    onClick = {
                        OasisClientVersion.clear(context)
                        onSaved(OasisClientVersion.current())
                    },
                    materialContentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    AdaptiveText(
                        text = "恢复默认",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.weight(1f))
                AdaptiveButton(onClick = onDismiss) {
                    AdaptiveText(
                        text = "取消",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.width(8.dp))
                AdaptiveButton(
                    onClick = {
                        val value = text.trim()
                        if (value.isEmpty()) {
                            OasisClientVersion.clear(context)
                            onSaved(OasisClientVersion.current())
                            return@AdaptiveButton
                        }
                        if (!OasisClientVersion.isValidVersion(value)) {
                            error = "格式应为 x.y 或 x.y.z，例如 3.1.11"
                            return@AdaptiveButton
                        }
                        if (OasisClientVersion.save(context, value)) {
                            onSaved(OasisClientVersion.current())
                        } else {
                            error = "保存失败，请检查版本号格式"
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
}
