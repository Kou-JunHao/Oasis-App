package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsNavigationItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsDropdownItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsToggleItem
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.BuildConfig
import uno.skkk.oasis.data.OasisUpdateChannel

@Composable
fun UpdateSettingsScreen(
    autoCheckUpdate: Boolean,
    updateChannel: OasisUpdateChannel,
    updateChecking: Boolean,
    mirrorName: String,
    onBack: () -> Unit,
    onAutoCheckUpdateChange: (Boolean) -> Unit,
    onUpdateChannelChange: (OasisUpdateChannel) -> Unit,
    onOpenMirrors: () -> Unit,
    onCheckUpdate: () -> Unit,
) {
    ComplianceScreen(title = "更新与镜像", onBack = onBack) {
        SettingsSection(title = "更新") {
            NativeSettingsSegmentedGroup {
                item(key = "update_channel") {
                    NativeSettingsDropdownItem(
                        title = "更新通道",
                        description = "",
                        items = OasisUpdateChannel.entries.map { it.label },
                        selectedIndex = updateChannel.ordinal,
                        icon = Icons.Rounded.SwapVert,
                        onItemSelected = { index ->
                            OasisUpdateChannel.entries.getOrNull(index)?.let(onUpdateChannelChange)
                        },
                    )
                }
                item(key = "auto_update") {
                    NativeSettingsToggleItem(
                        checked = autoCheckUpdate,
                        title = "自动检查更新",
                        description = "",
                        icon = Icons.Rounded.Sync,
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
                        description = "",
                        icon = Icons.Rounded.Update,
                        onClick = {
                            if (!updateChecking) {
                                onCheckUpdate()
                            }
                        },
                    )
                }
            }
        }
        AdaptiveText(
            text = "当前版本 ${BuildConfig.VERSION_NAME}（Build ${BuildConfig.VERSION_CODE}）",
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .padding(top = 4.dp),
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )
    }
}
