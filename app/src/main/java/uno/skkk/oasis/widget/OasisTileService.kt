package uno.skkk.oasis.widget

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import uno.skkk.oasis.MainActivity
import uno.skkk.oasis.R

/**
 * 快捷设置磁贴：下拉通知栏点一下就启动默认设备。
 *
 * 与旧版行为一致：
 *   - 未登录/未选设备：提示先去 App 设置；
 *   - 正在监测：提示已在运行；
 *   - 启动成功：磁贴短暂变成「启动中…」，1.2 秒后恢复。
 * 磁贴 subtitle 显示当前默认设备名，减少误触。
 */
class OasisTileService : TileService() {

    companion object {
        private const val RESET_DELAY_MILLIS = 1_200L
        private const val REQUEST_CODE_OPEN_APP = 300
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    private fun defaultLabel(): String = getString(R.string.tile_label)

    override fun onStartListening() {
        super.onStartListening()
        updateTile(Tile.STATE_INACTIVE, defaultLabel())
    }

    override fun onTileAdded() {
        super.onTileAdded()
        updateTile(Tile.STATE_INACTIVE, defaultLabel())
    }

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    override fun onClick() {
        super.onClick()

        if (!WidgetPrefs.isReady(this)) {
            Toast.makeText(this, R.string.widget_status_login_required, Toast.LENGTH_SHORT).show()
            openApp()
            return
        }

        when (WaterMonitorService.startDefaultDevice(this)) {
            WaterMonitorService.RESULT_STARTED -> {
                updateTile(Tile.STATE_ACTIVE, getString(R.string.tile_status_starting))
                mainHandler.postDelayed(
                    { updateTile(Tile.STATE_INACTIVE, defaultLabel()) },
                    RESET_DELAY_MILLIS,
                )
            }
            WaterMonitorService.RESULT_ALREADY_RUNNING ->
                Toast.makeText(this, R.string.widget_status_monitoring, Toast.LENGTH_SHORT).show()
            WaterMonitorService.RESULT_NOT_READY -> {
                Toast.makeText(this, R.string.widget_status_login_required, Toast.LENGTH_SHORT).show()
                openApp()
            }
            else ->
                Toast.makeText(this, R.string.widget_status_failed, Toast.LENGTH_SHORT).show()
        }
    }

    /** 更新磁贴状态、文案与副标题。 */
    private fun updateTile(state: Int, label: String) {
        val tile = qsTile ?: return
        tile.state = state
        tile.label = label
        // Tile.setSubtitle 从 Android 10 (API 29) 开始提供，恰好是当前 minSdk。
        tile.subtitle = if (WidgetPrefs.isReady(this)) {
            WidgetPrefs.deviceName(this)
        } else {
            getString(R.string.widget_status_login_required)
        }
        tile.icon = Icon.createWithResource(this, R.drawable.ic_water_drop)
        tile.updateTile()
    }

    /** 折叠通知栏并打开 App。 */
    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pending = PendingIntent.getActivity(
                this,
                REQUEST_CODE_OPEN_APP,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            startActivityAndCollapse(pending)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
