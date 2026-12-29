package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveHorizontalDivider
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveErrorColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisDeviceGroup

@Composable
fun DeviceActionsDialog(
    device: OasisDevice,
    note: String,
    isPinned: Boolean,
    isWidgetDefault: Boolean,
    onDismiss: () -> Unit,
    onEditNote: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleWidgetDefault: () -> Unit,
    onMoveGroup: () -> Unit,
    onRemove: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            AdaptiveText(
                text = note.ifBlank { device.name.ifBlank { "设备" } },
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            AdaptiveHorizontalDivider()
            DialogActionRow("编辑备注", onClick = onEditNote)
            DialogActionRow(if (isPinned) "取消置顶" else "置顶", onClick = onTogglePin)
            DialogActionRow(
                if (isWidgetDefault) "取消小部件默认设备" else "设为小部件默认设备",
                onClick = onToggleWidgetDefault,
            )
            DialogActionRow("移动到分组", onClick = onMoveGroup)
            AdaptiveHorizontalDivider()
            DialogActionRow("移除设备", color = adaptiveErrorColor(), onClick = onRemove)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                AdaptiveButton(onClick = onDismiss) {
                    AdaptiveText(
                        text = "取消",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogActionRow(
    text: String,
    color: Color = adaptiveOnSurfaceColor(),
    onClick: () -> Unit,
) {
    AdaptiveText(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 14.dp),
        style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
        color = color,
    )
}

@Composable
fun DeviceNoteDialog(
    device: OasisDevice,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var draft by remember(device.id, initialNote) { mutableStateOf(initialNote) }
    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = "编辑备注",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(12.dp))
            AppTextField(
                value = draft,
                onValueChange = { draft = it.take(30) },
                label = "备注",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(4.dp))
            AdaptiveText(
                text = "${draft.length}/30",
                modifier = Modifier.fillMaxWidth(),
                style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                color = adaptiveSecondaryTextColor(),
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveButton(onClick = onDismiss) {
                    AdaptiveText(
                        text = "取消",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.width(8.dp))
                AdaptiveButton(
                    onClick = { onSave(draft) },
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

@Composable
fun MoveGroupDialog(
    device: OasisDevice,
    groups: List<OasisDeviceGroup>,
    currentGroupId: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            AdaptiveText(
                text = "移动到分组",
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                groups.forEach { group ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(group.id) }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdaptiveText(
                            text = group.name,
                            modifier = Modifier.weight(1f),
                            style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                            color = adaptiveOnSurfaceColor(),
                        )
                        if (group.id == currentGroupId) {
                            AdaptiveIcon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "当前分组",
                                modifier = Modifier.size(20.dp),
                                tint = adaptivePrimaryColor(),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                AdaptiveButton(onClick = onDismiss) {
                    AdaptiveText(
                        text = "取消",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}

@Composable
fun ConfirmRemoveDeviceDialog(
    device: OasisDevice,
    note: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = "移除设备",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(8.dp))
            AdaptiveText(
                text = "将从收藏中移除「${note.ifBlank { device.name.ifBlank { "该设备" } }}」",
                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                color = adaptiveSecondaryTextColor(),
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveButton(onClick = onDismiss) {
                    AdaptiveText(
                        text = "取消",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.width(8.dp))
                AdaptiveButton(onClick = onConfirm, prominent = true) {
                    AdaptiveText(
                        text = "移除",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceGroupManagerDialog(
    groups: List<OasisDeviceGroup>,
    message: String?,
    onDismiss: () -> Unit,
    onCreate: (String) -> Boolean,
    onRename: (String, String) -> Boolean,
    onDelete: (String) -> Unit,
    onClearMessage: () -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<OasisDeviceGroup?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<OasisDeviceGroup?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        ) {
            val renaming = renameTarget
            val deleting = deleteTarget
            when {
                deleting != null -> {
                    AdaptiveText(
                        text = "删除分组",
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    Spacer(Modifier.height(8.dp))
                    AdaptiveText(
                        text = "「${deleting.name}」内的设备将移到未分组",
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdaptiveButton(onClick = { deleteTarget = null }) {
                            AdaptiveText(
                                text = "取消",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        AdaptiveButton(
                            onClick = {
                                onDelete(deleting.id)
                                deleteTarget = null
                            },
                            prominent = true,
                        ) {
                            AdaptiveText(
                                text = "删除",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                }

                renaming != null -> {
                    AdaptiveText(
                        text = "重命名分组",
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    Spacer(Modifier.height(12.dp))
                    AppTextField(
                        value = renameDraft,
                        onValueChange = { renameDraft = it.take(20) },
                        label = "分组名称",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    if (message != null) {
                        Spacer(Modifier.height(10.dp))
                        InfoBanner(message = message, onClick = onClearMessage)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdaptiveButton(onClick = {
                            renameTarget = null
                            onClearMessage()
                        }) {
                            AdaptiveText(
                                text = "取消",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        AdaptiveButton(
                            onClick = {
                                if (onRename(renaming.id, renameDraft)) {
                                    renameTarget = null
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

                else -> {
                    AdaptiveText(
                        text = "分组管理",
                        modifier = Modifier.padding(horizontal = 4.dp),
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        groups.forEach { group ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AdaptiveText(
                                    text = group.name,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp),
                                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                                    color = adaptiveOnSurfaceColor(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!group.isDefault && group.id != "default") {
                                    AdaptiveFilledIconButton(
                                        onClick = {
                                            renameDraft = group.name
                                            renameTarget = group
                                            onClearMessage()
                                        },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        AdaptiveIcon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "重命名分组",
                                            modifier = Modifier.size(18.dp),
                                            tint = adaptiveOnSurfaceColor(),
                                        )
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    AdaptiveFilledIconButton(
                                        onClick = {
                                            deleteTarget = group
                                            onClearMessage()
                                        },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        AdaptiveIcon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "删除分组",
                                            modifier = Modifier.size(18.dp),
                                            tint = adaptiveOnSurfaceColor(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    AdaptiveHorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppTextField(
                            value = draft,
                            onValueChange = { draft = it.take(20) },
                            label = "新分组名称",
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        AdaptiveButton(
                            onClick = {
                                if (onCreate(draft)) draft = ""
                            },
                            enabled = draft.trim().isNotEmpty(),
                            prominent = true,
                            modifier = Modifier.height(56.dp),
                        ) {
                            AdaptiveText(
                                text = "创建",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                    if (message != null) {
                        Spacer(Modifier.height(10.dp))
                        InfoBanner(message = message, onClick = onClearMessage)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        AdaptiveButton(onClick = onDismiss) {
                            AdaptiveText(
                                text = "完成",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                }
            }
        }
    }
}
