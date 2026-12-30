package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisUpdateInfo

@Composable
fun UpdateDialog(
    info: OasisUpdateInfo,
    downloading: Boolean,
    progress: Int?,
    error: String?,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onOpenRelease: () -> Unit,
) {
    Dialog(onDismissRequest = { if (!downloading) onDismiss() }) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = "发现新版本 ${info.tagName}",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val notes = releaseNotesToText(info.notes)
            if (notes.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                AdaptiveText(
                    text = notes,
                    modifier = Modifier
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                InfoBanner(message = error)
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveButton(
                    onClick = onDismiss,
                    enabled = !downloading,
                ) {
                    AdaptiveText(
                        text = "稍后",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (info.downloadUrl.isNotBlank()) {
                    AdaptiveButton(
                        onClick = onDownload,
                        enabled = !downloading,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = when {
                                downloading && progress != null -> "下载中 $progress%"
                                downloading -> "下载中"
                                else -> "立即更新"
                            },
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                } else {
                    AdaptiveButton(
                        onClick = onOpenRelease,
                        enabled = !downloading,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "前往下载",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}

internal fun releaseNotesToText(raw: String): String {
    if (raw.isBlank()) return ""
    val output = mutableListOf<String>()
    var inCodeBlock = false
    for (line in raw.replace("\r\n", "\n").lines()) {
        val trimmed = line.trim()
        if (trimmed.startsWith("```")) {
            inCodeBlock = !inCodeBlock
            continue
        }
        if (inCodeBlock) {
            output.add(line)
            continue
        }
        if (trimmed.matches(Regex("^\\|?\\s*:?-{2,}:?\\s*(\\|\\s*:?-{2,}:?\\s*)*\\|?$"))) continue
        var text = trimmed
        if (text.startsWith("|") && text.endsWith("|")) {
            text = text.trim('|').split("|").joinToString(" · ") { it.trim() }
        }
        text = text.replace(Regex("^#{1,6}\\s*"), "")
        text = text.replace(Regex("^>\\s*"), "")
        text = text.replace("**", "").replace("__", "").replace("`", "")
        text = text.replace(Regex("!?\\[([^\\]]+)]\\(([^)]+)\\)"), "$1")
        output.add(text)
    }
    return output.joinToString("\n").replace(Regex("\n{3,}"), "\n\n").trim()
}
