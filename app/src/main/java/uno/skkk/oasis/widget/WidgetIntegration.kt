package uno.skkk.oasis.widget

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import uno.skkk.oasis.data.OasisDevice
import uno.skkk.oasis.data.OasisScore
import uno.skkk.oasis.data.OasisWallet
import java.time.LocalDate

/**
 * Compose 界面接入小部件默认设备的轻量 helper（不依赖 Compose，任何屏幕可直接调用）。
 *
 * 典型用法（设备操作菜单 / 设置页）：
 *   - 展示状态：`WidgetIntegration.isDefaultDevice(context, device.id)`
 *   - 设置/取消：`WidgetIntegration.toggleDefaultDevice(context, device, state.deviceNotes)`
 *   - 列表刷新后校正：`WidgetIntegration.syncDefaultDevice(context, state.devices, state.deviceNotes)`
 *   - 登录/登出/改备注后刷新：`WidgetIntegration.refreshWidgets(context)`
 */
object WidgetIntegration {
    /** 小部件/磁贴当前绑定的默认设备 id，未设置返回空串。 */
    fun defaultDeviceId(context: Context): String = WidgetPrefs.deviceId(context)

    /** 当前默认设备显示名；未设置返回空串。 */
    fun defaultDeviceName(context: Context): String =
        if (WidgetPrefs.deviceId(context).isEmpty()) "" else WidgetPrefs.deviceName(context)

    fun isDefaultDevice(context: Context, deviceId: String): Boolean {
        val id = deviceId.trim()
        return id.isNotEmpty() && WidgetPrefs.deviceId(context) == id
    }

    /** 与旧 Flutter 版一致：优先使用备注作为显示名，其次设备名，最后 did。 */
    fun displayName(device: OasisDevice, notes: Map<String, String> = emptyMap()): String {
        val note = notes[device.id]?.trim().orEmpty()
        if (note.isNotEmpty()) return note
        val name = device.name.trim()
        return name.ifEmpty { device.id }
    }

    /** 将设备设为小部件与快捷设置磁贴的默认设备，返回写入的显示名。 */
    fun setDefaultDevice(
        context: Context,
        device: OasisDevice,
        notes: Map<String, String> = emptyMap(),
    ): String {
        val name = displayName(device, notes)
        WidgetPrefs.setDefaultDevice(context, device.id, name)
        WidgetPrefs.updateWidgetState(
            context,
            online = device.online,
            running = device.running == true,
        )
        WidgetPrefs.refreshWidgets(context)
        return name
    }

    /** 清除默认设备，小部件回到「未配置」状态。 */
    fun clearDefaultDevice(context: Context) {
        WidgetPrefs.clearDefaultDevice(context)
    }

    /** 切换默认设备状态；返回 true 表示切换后为默认设备，false 表示已取消。 */
    fun toggleDefaultDevice(
        context: Context,
        device: OasisDevice,
        notes: Map<String, String> = emptyMap(),
    ): Boolean {
        if (isDefaultDevice(context, device.id)) {
            clearDefaultDevice(context)
            return false
        }
        setDefaultDevice(context, device, notes)
        return true
    }

    /**
     * 设备列表刷新后校正默认设备（对应旧 Flutter 版 _syncWidgetDefaultDevice）：
     *   - 默认设备已不在收藏设备列表中 → 清除，避免小部件启动已失效的设备；
     *   - 备注/名称变化 → 同步最新显示名并刷新小部件。
     * 传入空列表时不处理（通常表示尚未加载成功或加载失败）。
     */
    fun syncDefaultDevice(
        context: Context,
        devices: List<OasisDevice>,
        notes: Map<String, String> = emptyMap(),
    ) {
        val currentId = WidgetPrefs.deviceId(context)
        if (currentId.isEmpty() || devices.isEmpty()) return
        val match = devices.firstOrNull { it.id == currentId }
        if (match == null) {
            clearDefaultDevice(context)
            return
        }
        val desiredName = displayName(match, notes)
        val nameChanged = WidgetPrefs.storedDeviceName(context) != desiredName
        if (nameChanged) {
            WidgetPrefs.setDefaultDevice(context, currentId, desiredName)
        }
        val state = WidgetPrefs.readState(context)
        val onlineChanged = state.online != match.online
        val runningChanged = state.running != (match.running == true)
        if (onlineChanged || runningChanged) {
            WidgetPrefs.updateWidgetState(
                context,
                online = match.online,
                running = match.running == true,
            )
        }
        if (nameChanged || onlineChanged || runningChanged) {
            WidgetPrefs.refreshWidgets(context)
        }
    }

    /** 通知原生侧刷新所有小部件（登录态、设备备注或估算设置变化后可调用）。 */
    fun refreshWidgets(context: Context) {
        WidgetPrefs.refreshWidgets(context)
        OasisPointsWidgetProvider.refreshAll(context)
    }

    /** 将 App 内已加载的积分、水卡与签到状态同步到积分小部件。 */
    fun syncPointsWidget(
        context: Context,
        score: OasisScore?,
        wallets: List<OasisWallet>?,
    ) {
        if (score == null && wallets == null) return
        val weekday = LocalDate.now().dayOfWeek.value
        val signedToday = score?.let { (it.weekMask and (1 shl (weekday - 1))) != 0 }
        val wallet = wallets?.firstOrNull()
        val current = WidgetPrefs.readPointsState(context)
        val points = score?.validScore
        val walletName = wallet?.name
        val walletTotal = wallet?.total
        val changed = points != null && points != current.points ||
            walletName != null && walletName != current.walletName ||
            walletTotal != null && walletTotal != current.walletTotal ||
            signedToday != null && signedToday != current.signedToday
        if (!changed) return
        WidgetPrefs.updatePointsState(
            context,
            points = points,
            walletName = walletName,
            walletTotal = walletTotal,
            signedToday = signedToday,
            statusText = "",
        )
        OasisPointsWidgetProvider.refreshAll(context)
    }

    /** 从 App 内直接启动默认设备（与桌面小部件/磁贴走同一监测服务）。 */
    fun startDefaultDevice(context: Context): Int = WaterMonitorService.startDefaultDevice(context)

    fun isMonitoring(): Boolean = WaterMonitorService.isMonitoring()

    fun stopMonitoring(context: Context) {
        WaterMonitorService.requestStop(context)
    }

    /** Android 13+ 通知运行时权限是否已授予；低于 13 恒为 true。 */
    fun notificationsPermitted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }
}
