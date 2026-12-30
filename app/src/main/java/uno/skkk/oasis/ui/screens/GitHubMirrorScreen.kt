package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisGitHubMirror
import uno.skkk.oasis.data.OasisMirrorStore

@Composable
fun GitHubMirrorScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val presetCount = OasisMirrorStore.presets.size
    var mirrors by remember { mutableStateOf(OasisMirrorStore.allMirrors(context)) }
    var selectedIndex by remember { mutableStateOf(OasisMirrorStore.selectedIndex(context)) }
    var showAddForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var apiBase by remember { mutableStateOf("") }
    var rawBase by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun reloadSelection() {
        mirrors = OasisMirrorStore.allMirrors(context)
        selectedIndex = OasisMirrorStore.selectedIndex(context)
    }

    ComplianceScreen(title = "GitHub 镜像源", onBack = onBack) {
        AdaptiveText(
            text = "检查更新时优先使用选中的镜像，失败时自动回退到其他镜像。",
            modifier = Modifier.padding(horizontal = 4.dp),
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )

        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            mirrors.forEachIndexed { index, mirror ->
                val isCustom = index >= presetCount
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedIndex = OasisMirrorStore.setSelectedIndex(context, index)
                        }
                        .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = index == selectedIndex,
                        onClick = {
                            selectedIndex = OasisMirrorStore.setSelectedIndex(context, index)
                        },
                    )
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        AdaptiveText(
                            text = mirror.name,
                            style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                            color = adaptiveOnSurfaceColor(),
                        )
                        AdaptiveText(
                            text = mirror.description.ifBlank { mirror.apiBase },
                            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                            color = adaptiveSecondaryTextColor(),
                        )
                    }
                    if (isCustom) {
                        Spacer(Modifier.width(4.dp))
                        AdaptiveFilledIconButton(
                            onClick = {
                                val customIndex = index - presetCount
                                if (OasisMirrorStore.removeCustom(context, customIndex)) {
                                    reloadSelection()
                                    error = null
                                }
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            AdaptiveIcon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "删除镜像 ${mirror.name}",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
                if (index < mirrors.lastIndex) {
                    OasisRowDivider(startInset = 16)
                }
            }
        }

        val errorMessage = error
        if (errorMessage != null) {
            InfoBanner(message = errorMessage, onClick = { error = null })
        }

        AdaptiveButton(
            onClick = {
                showAddForm = !showAddForm
                error = null
            },
            modifier = Modifier.fillMaxWidth(),
            materialContentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        ) {
            AdaptiveIcon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = LocalContentColor.current,
            )
            Spacer(Modifier.width(6.dp))
            AdaptiveText(
                text = if (showAddForm) "收起自定义镜像" else "添加自定义镜像",
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = LocalContentColor.current,
            )
        }

        if (showAddForm) {
            SectionHeading("自定义镜像")
            OasisPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(
                        value = name,
                        onValueChange = { name = it.take(24); error = null },
                        label = "镜像名称",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    AppTextField(
                        value = apiBase,
                        onValueChange = { apiBase = it.take(200); error = null },
                        label = "API 地址（例如 https://mirror.example.com/https://api.github.com）",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    AppTextField(
                        value = rawBase,
                        onValueChange = { rawBase = it.take(200); error = null },
                        label = "原始地址（例如 https://mirror.example.com/https://github.com）",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    AppTextField(
                        value = description,
                        onValueChange = { description = it.take(60); error = null },
                        label = "描述（可选）",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    AdaptiveButton(
                        onClick = {
                            val failure = OasisMirrorStore.addCustom(
                                context = context,
                                mirror = OasisGitHubMirror(
                                    name = name,
                                    apiBase = apiBase,
                                    rawBase = rawBase,
                                    description = description,
                                ),
                            )
                            if (failure == null) {
                                name = ""
                                apiBase = ""
                                rawBase = ""
                                description = ""
                                showAddForm = false
                                error = null
                                reloadSelection()
                            } else {
                                error = failure
                            }
                        },
                        enabled = name.isNotBlank() && apiBase.isNotBlank() && rawBase.isNotBlank(),
                        prominent = true,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AdaptiveText(
                            text = "保存镜像",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}
