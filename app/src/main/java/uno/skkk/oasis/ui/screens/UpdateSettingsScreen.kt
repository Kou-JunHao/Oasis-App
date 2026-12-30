package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsNavigationItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsToggleItem
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.BuildConfig

@Composable
fun UpdateSettingsScreen(
    autoCheckUpdate: Boolean,
    updateChecking: Boolean,
    updateMessage: String?,
    mirrorName: String,
    onBack: () -> Unit,
    onAutoCheckUpdateChange: (Boolean) -> Unit,
    onOpenMirrors: () -> Unit,
    onCheckUpdate: () -> Unit,
    onClearUpdateMessage: () -> Unit,
) {
    ComplianceScreen(title = "更新与镜像", onBack = onBack) {
        SettingsSection(title = "更新") {
            NativeSettingsSegmentedGroup {
                item(key = "auto_update") {
                    NativeSettingsToggleItem(
                        checked = autoCheckUpdate,
                        title = "自动检查更新",
                        description = "",
                        icon = Icons.Rounded.Update,
                        onCheckedChange = onAutoCheckUpdateChange,
                    )
                }
                item(key = "github_mirror") {
                    NativeSettingsNavigationItem(
                        title = "GitHub 镜像源",
                        description = mirrorName,
                        icon = Icons.Rounded.Cloud,
                        onClick = onOpenMirrors,
                    )
                }
                item(key = "check_update") {
                    NativeSettingsNavigationItem(
                        title = if (updateChecking) "正在检查…" else "检查更新",
                        description = updateMessage.orEmpty(),
                        icon = Icons.Rounded.Update,
                        onClick = {
                            if (!updateChecking) {
                                onClearUpdateMessage()
                                onCheckUpdate()
                            }
                        },
                    )
                }
            }
        }
        AdaptiveText(
            text = "当前版本 ${BuildConfig.VERSION_NAME}（Build ${BuildConfig.VERSION_CODE}）。检查更新使用 GitHub Releases，镜像失败时会自动回退。",
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .padding(top = 4.dp),
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )
    }
}
