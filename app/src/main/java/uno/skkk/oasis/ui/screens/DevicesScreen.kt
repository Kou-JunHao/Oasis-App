package uno.skkk.oasis.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoiceButtonGroup
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoicePresentation
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveStatusHeroCard
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.StatusHeroTone
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisDeviceAction
import uno.skkk.oasis.data.OasisDeviceControlPolicy
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.visibleDevices
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import uno.skkk.oasis.widget.WidgetIntegration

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
    onOpenScanner: () -> Unit,
    openAddDialogSignal: Int = 0,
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
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    var showAddDialog by remember { mutableStateOf(false) }
    var draftId by remember { mutableStateOf("") }
    var showGroupManager by remember { mutableStateOf(false) }
    var actionDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var noteDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var moveDevice by remember { mutableStateOf<OasisDevice?>(null) }
    var removeDevice by remember { mutableStateOf<OasisDevice?>(null) }

    LaunchedEffect(openAddDialogSignal) {
        if (openAddDialogSignal > 0) {
            draftId = ""
            showAddDialog = true
        }
    }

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
    val palette = OasisThemeTokens.palette
    val onlineCount = visible.count { it.online == true }
    val runningCount = visible.count { it.running == true }
    val isFiltering = state.activeGroupId != "all" || state.deviceSearchQuery.isNotBlank()

    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        verticalSpacing = 12.dp,
    ) {
        AdaptiveStatusHeroCard(
            title = if (state.loading && state.devices.isEmpty()) "正在加载…" else "$onlineCount 台在线",
            summary = if (isFiltering) {
                "当前 ${visible.size} 台 · 运行中 $runningCount · 全部 ${state.devices.size} 台"
            } else {
                "共 ${state.devices.size} 台 · 运行中 $runningCount"
            },
            icon = Icons.Rounded.WaterDrop,
            tone = if (onlineCount > 0) StatusHeroTone.Success else StatusHeroTone.Neutral,
            accentColor = if (onlineCount > 0) palette.positive else palette.neutral,
            glasmioIcon = Icons.Rounded.WaterDrop,
            modifier = Modifier.fillMaxWidth(),
        )

        CompactSearchField(
            value = state.deviceSearchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = "搜索设备",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AdaptiveSingleChoiceButtonGroup(
                labels = groupLabels,
                selectedIndex = selectedGroupIndex,
                onSelectedIndexChange = { index -> groupIds.getOrNull(index)?.let(onSelectGroup) },
                presentation = AdaptiveSingleChoicePresentation.Tabs,
                modifier = Modifier.weight(1f),
            )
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
        }

        if (state.error != null) {
            InfoBanner(message = state.error, onClick = onRefresh)
        }
        if (state.actionMessage != null) {
            InfoBanner(message = state.actionMessage)
        }

        if (state.loading && state.devices.isEmpty()) {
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

        if (!state.loading && state.devices.isEmpty()) {
            OasisPanel(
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
            OasisPanel(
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

        if (visible.isNotEmpty()) {
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                visible.forEachIndexed { index, device ->
                    DeviceRow(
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
                    if (index < visible.lastIndex) {
                        OasisRowDivider(startInset = 68)
                    }
                }
            }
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
        val isWidgetDefault = WidgetIntegration.isDefaultDevice(context, device.id)
        DeviceActionsDialog(
            device = device,
            note = state.deviceNotes[device.id].orEmpty(),
            isPinned = device.id in state.pinnedDeviceIds,
            isWidgetDefault = isWidgetDefault,
            onDismiss = { actionDevice = null },
            onEditNote = {
                actionDevice = null
                noteDevice = device
            },
            onTogglePin = {
                actionDevice = null
                onTogglePin(device)
            },
            onToggleWidgetDefault = {
                actionDevice = null
                val nowDefault = WidgetIntegration.toggleDefaultDevice(context, device, state.deviceNotes)
                val displayName = WidgetIntegration.displayName(device, state.deviceNotes)
                Toast.makeText(
                    context,
                    if (nowDefault) {
                        "已将「$displayName」设为默认设备"
                    } else {
                        "已取消默认设备"
                    },
                    Toast.LENGTH_SHORT,
                ).show()
                if (nowDefault && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !WidgetIntegration.notificationsPermitted(context)
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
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
private fun DeviceRow(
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
    val palette = OasisThemeTokens.palette
    val statusText = when {
        running == true && online == false -> "运行中 · 离线"
        running == true -> "运行中"
        online == true -> "在线"
        online == false || running == false -> "离线"
        else -> "状态未知"
    }
    val statusColor = when {
        running == true && online == false -> palette.caution
        running == true -> palette.positive
        online == true -> palette.positive
        else -> palette.neutral
    }
    val meta = listOf(
        if (note.isNotBlank()) device.name else "",
        device.address,
    ).filter { it.isNotBlank() }.distinct().joinToString(" · ")
    val action = OasisDeviceControlPolicy.actionFor(device)
    val actionEnabled = !busyAny && OasisDeviceControlPolicy.canPerform(device, action)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "查看设备详情", onClick = onOpen)
            .padding(start = 16.dp, end = 8.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(42.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(
                        if (running == true && online == false) {
                            palette.caution.copy(alpha = 0.16f)
                        } else if (running == true) {
                            palette.positive.copy(alpha = 0.18f)
                        } else if (online == true) {
                            palette.positive.copy(alpha = 0.09f)
                        } else {
                            palette.groupedInset
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AdaptiveIcon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp),
                    tint = if (online == true || running == true) palette.positive else palette.neutral,
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(palette.groupedSurface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(statusColor),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isPinned) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "已置顶",
                        modifier = Modifier.size(13.dp),
                        tint = adaptivePrimaryColor(),
                    )
                }
                AdaptiveText(
                    text = note.ifBlank { device.name.ifBlank { "未命名设备" } },
                    modifier = Modifier.weight(1f),
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveOnSurfaceColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(statusColor),
                )
                AdaptiveText(
                    text = statusText,
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.labelMedium),
                    color = statusColor,
                    maxLines = 1,
                )
                if (meta.isNotBlank()) {
                    AdaptiveText(
                        text = "· $meta",
                        modifier = Modifier.weight(1f),
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AdaptiveButton(
                onClick = {
                    when (action) {
                        OasisDeviceAction.Start -> onStart()
                        OasisDeviceAction.Stop -> onStop()
                    }
                },
                enabled = actionEnabled,
                prominent = action == OasisDeviceAction.Stop,
                fluentSubtle = false,
                materialColors = if (action == OasisDeviceAction.Stop) {
                    ButtonDefaults.buttonColors()
                } else {
                    ButtonDefaults.filledTonalButtonColors()
                },
                materialContentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
                AdaptiveText(
                    text = when {
                        isBusy -> "处理中"
                        action == OasisDeviceAction.Stop -> "停止"
                        else -> "启动"
                    },
                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                    color = LocalContentColor.current,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClickLabel = "设备操作", onClick = onMore),
                contentAlignment = Alignment.Center,
            ) {
                AdaptiveIcon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "设备操作",
                    modifier = Modifier.size(20.dp),
                    tint = adaptiveSecondaryTextColor(),
                )
            }
        }
    }
}
