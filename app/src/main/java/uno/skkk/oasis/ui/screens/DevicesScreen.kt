package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveLabelChip
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoiceButtonGroup
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.visibleDevices

@Composable
fun DevicesScreen(
    state: OasisUiState,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onRefresh: () -> Unit,
    onStart: (OasisDevice) -> Unit,
    onStop: (OasisDevice) -> Unit,
    onOpenDevice: (OasisDevice) -> Unit,
    onAddDevice: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectGroup: (String) -> Unit,
    onCreateGroup: (String) -> Boolean,
    onRenameGroup: (String, String) -> Boolean,
    onDeleteGroup: (String) -> Unit,
    onClearGroupMessage: () -> Unit,
    onSetNote: (OasisDevice, String) -> Unit,
    onTogglePin: (OasisDevice) -> Unit,
    onAssignGroup: (OasisDevice, String) -> Unit,
    onRemoveDevice: (OasisDevice) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var draftId by remember { mutableStateOf("") }
    var showGroupManager by remember { mutableStateOf(false) }
    var actionDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var noteDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var moveDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var removeDevice by remember { mutableStateOf<OasisDevice?>(null) }

    val visible = remember(
        state.devices,
        state.deviceNotes,
        state.pinnedDeviceIds,
        state.activeGroupId,
        state.deviceGroupMap,
        state.deviceGroups,
        state.deviceSearchQuery,
    ) {
        state.visibleDevices()
    }
    val groupIds = remember(state.deviceGroups) { listOf("all") + state.deviceGroups.map { it.id } }
    val groupLabels = remember(state.deviceGroups) { listOf("全部") + state.deviceGroups.map { it.name } }
    val selectedGroupIndex = groupIds.indexOf(state.activeGroupId).coerceAtLeast(0)

    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        verticalSpacing = 12.dp,
    ) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val online = visible.count { it.online == true }
                val running = visible.count { it.running == true }
                AdaptiveText(
                    text = if (state.loading && state.devices.isEmpty()) {
                        "正在加载…"
                    } else {
                        "${visible.size} 台 · 在线 $online · 运行中 $running"
                    },
                    modifier = Modifier.weight(1f),
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
                if (state.loading || state.refreshing) {
                    AdaptiveCircularProgressIndicator(modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                }
                AdaptiveFilledIconButton(
                    onClick = {
                        onClearGroupMessage()
                        showGroupManager = true
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = "分组管理",
                        modifier = Modifier.size(20.dp),
                        tint = adaptiveOnSurfaceColor(),
                    )
                }
                Spacer(Modifier.width(6.dp))
                AdaptiveFilledIconButton(
                    onClick = {
                        draftId = ""
                        showAddDialog = true
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "添加设备",
                        modifier = Modifier.size(20.dp),
                        tint = adaptiveOnSurfaceColor(),
                    )
                }
            }
        }

        AppTextField(
            value = state.deviceSearchQuery,
            onValueChange = onSearchQueryChange,
            label = "搜索",
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        AdaptiveSingleChoiceButtonGroup(
            labels = groupLabels,
            selectedIndex = selectedGroupIndex,
            onSelectedIndexChange = { index -> groupIds.getOrNull(index)?.let(onSelectGroup) },
        )

        if (state.error != null) {
            InfoBanner(message = state.error, onClick = onRefresh)
        }
        if (state.actionMessage != null) {
            InfoBanner(message = state.actionMessage)
        }

        if (state.loading && state.devices.isEmpty()) {
            AdaptiveCardSurface(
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

        if (!state.loading && state.devices.isEmpty()) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "暂无设备",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        if (!state.loading && state.devices.isNotEmpty() && visible.isEmpty()) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "没有匹配的设备",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        visible.forEach { device ->
            DeviceCard(
                device = device,
                note = state.deviceNotes[device.id].orEmpty(),
                isPinned = device.id in state.pinnedDeviceIds,
                isBusy = state.busyDeviceId == device.id,
                busyAny = state.busyDeviceId != null,
                onStart = { onStart(device) },
                onStop = { onStop(device) },
                onOpen = { onOpenDevice(device) },
                onMore = { actionDevice = device },
            )
        }
    }

    if (showAddDialog) {
        Dialog(onDismissRequest = { showAddDialog = false }) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "添加设备",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(12.dp))
                AppTextField(
                    value = draftId,
                    onValueChange = { value ->
                        draftId = value.filter { it.isLetterOrDigit() }.lowercase().take(16)
                    },
                    label = "设备 ID",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(onClick = { showAddDialog = false }) {
                        AdaptiveText(
                            text = "取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    AdaptiveButton(
                        onClick = {
                            val id = draftId.trim()
                            showAddDialog = false
                            onAddDevice(id)
                        },
                        enabled = draftId.matches(Regex("[0-9a-z]{12,16}")) && !state.deviceListBusy,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "添加",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }

    actionDevice?.let { device ->
        DeviceActionsDialog(
            device = device,
            note = state.deviceNotes[device.id].orEmpty(),
            isPinned = device.id in state.pinnedDeviceIds,
            onDismiss = { actionDevice = null },
            onEditNote = {
                actionDevice = null
                noteDevice = device
            },
            onTogglePin = {
                actionDevice = null
                onTogglePin(device)
            },
            onMoveGroup = {
                actionDevice = null
                moveDevice = device
            },
            onRemove = {
                actionDevice = null
                removeDevice = device
            },
        )
    }

    noteDevice?.let { device ->
        DeviceNoteDialog(
            device = device,
            initialNote = state.deviceNotes[device.id].orEmpty(),
            onDismiss = { noteDevice = null },
            onSave = { note ->
                noteDevice = null
                onSetNote(device, note)
            },
        )
    }

    moveDevice?.let { device ->
        MoveGroupDialog(
            device = device,
            groups = state.deviceGroups,
            currentGroupId = state.deviceGroupMap[device.id] ?: "default",
            onDismiss = { moveDevice = null },
            onSelect = { groupId ->
                moveDevice = null
                onAssignGroup(device, groupId)
            },
        )
    }

    removeDevice?.let { device ->
        ConfirmRemoveDeviceDialog(
            device = device,
            note = state.deviceNotes[device.id].orEmpty(),
            onDismiss = { removeDevice = null },
            onConfirm = {
                removeDevice = null
                onRemoveDevice(device)
            },
        )
    }

    if (showGroupManager) {
        DeviceGroupManagerDialog(
            groups = state.deviceGroups,
            message = state.groupMessage,
            onDismiss = {
                showGroupManager = false
                onClearGroupMessage()
            },
            onCreate = onCreateGroup,
            onRename = onRenameGroup,
            onDelete = onDeleteGroup,
            onClearMessage = onClearGroupMessage,
        )
    }
}

@Composable
private fun DeviceCard(
    device: OasisDevice,
    note: String,
    isPinned: Boolean,
    isBusy: Boolean,
    busyAny: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onOpen: () -> Unit,
    onMore: () -> Unit,
) {
    val running = device.running
    val online = device.online
    val statusText = when {
        running == true && online == true -> "运行中"
        running == true -> "运行中 · 离线"
        running == false && online == true -> "在线 · 已停止"
        running == false -> "离线 · 已停止"
        online == true -> "在线"
        online == false -> "离线"
        else -> "状态未知"
    }
    val statusColor = when {
        running == true -> adaptivePrimaryColor()
        online == true -> adaptiveOnSurfaceColor()
        else -> adaptiveSecondaryTextColor()
    }
    val knownStatus = running != null && online != null
    val endpoint = device.endpointName.ifBlank { device.endpointId }.ifBlank { "未绑定端点" }
    val meta = listOf(
        if (note.isNotBlank()) device.name else "",
        endpoint,
        device.address,
    ).filter { it.isNotBlank() }.distinct().joinToString(" · ")

    AdaptiveCardSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "查看设备详情", onClick = onOpen),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isPinned) {
                        AdaptiveIcon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "已置顶",
                            modifier = Modifier.size(16.dp),
                            tint = adaptivePrimaryColor(),
                        )
                    }
                    AdaptiveText(
                        text = note.ifBlank { device.name.ifBlank { "未命名设备" } },
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                        color = adaptiveOnSurfaceColor(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    AdaptiveText(
                        text = meta,
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                AdaptiveLabelChip(
                    label = statusText,
                    contentColor = statusColor,
                )
                AdaptiveFilledIconButton(
                    onClick = onMore,
                    modifier = Modifier.size(34.dp),
                ) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "设备操作",
                        modifier = Modifier.size(18.dp),
                        tint = adaptiveSecondaryTextColor(),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        AdaptiveButton(
            onClick = { if (running == true) onStop() else onStart() },
            enabled = knownStatus && !busyAny,
            prominent = running != true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            AdaptiveIcon(
                imageVector = if (running == true) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = LocalContentColor.current,
            )
            Spacer(Modifier.width(8.dp))
            AdaptiveText(
                text = when {
                    isBusy -> "处理中…"
                    !knownStatus -> "状态未知"
                    running == true -> "停止设备"
                    else -> "启动设备"
                },
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = LocalContentColor.current,
            )
        }
    }
}
