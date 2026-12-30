package uno.skkk.oasis.data

enum class OasisDeviceAction(val label: String) {
    Start("启动"),
    Stop("停止"),
}

/**
 * 设备启动/停止门槛与旧版 Oasis 一致：
 * - 离线设备两个动作都不可用；
 * - 只有在线且未运行时可以启动（gene 缺失按旧版语义视为未运行）；
 * - 只有在线且运行中时可以停止。
 */
object OasisDeviceControlPolicy {
    fun actionFor(device: OasisDevice): OasisDeviceAction =
        if (device.running == true) OasisDeviceAction.Stop else OasisDeviceAction.Start

    fun canStart(device: OasisDevice): Boolean =
        device.online == true && device.running != true

    fun canStop(device: OasisDevice): Boolean =
        device.online == true && device.running == true

    fun canPerform(device: OasisDevice, action: OasisDeviceAction): Boolean = when (action) {
        OasisDeviceAction.Start -> canStart(device)
        OasisDeviceAction.Stop -> canStop(device)
    }

    fun blockReason(device: OasisDevice, action: OasisDeviceAction): String? = when {
        device.online != true -> "设备离线，无法${action.label}"
        action == OasisDeviceAction.Start && device.running == true -> "设备已在运行，无需重复启动"
        action == OasisDeviceAction.Stop && device.running != true -> "设备已停止，无需重复停止"
        else -> null
    }
}
