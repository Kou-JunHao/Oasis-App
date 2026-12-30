package uno.skkk.oasis.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import uno.skkk.oasis.MainActivity
import uno.skkk.oasis.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 接水控制桌面小部件。
 *
 * - 样式跟随 App 内选择的 Material / MIUIX / Fluent / Glasmio 与深色模式；
 * - 根据小部件尺寸自动切换紧凑布局（2x1 / 3x1）与完整布局（4x2 及以上）；
 * - 显示默认设备、在线/运行状态、当前接水水量与最近结果；
 * - 主按钮按状态切换「启动接水 / 停止出水」，右上角可刷新设备状态；
 * - 点击卡片其它区域打开 App。
 */
class OasisWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val TAG = "OasisWater"

        /** 主按钮广播：根据当前状态启动或停止接水。 */
        const val ACTION_START = "uno.skkk.oasis.widget.ACTION_WIDGET_START"

        /** 刷新设备状态广播。 */
        const val ACTION_REFRESH = "uno.skkk.oasis.widget.ACTION_WIDGET_REFRESH"

        private const val REQUEST_CODE_OPEN_APP = 100
        private const val REQUEST_CODE_TOGGLE = 200
        private const val REQUEST_CODE_REFRESH = 300

        private const val COMPACT_WIDTH_DP = 220
        private const val COMPACT_HEIGHT_DP = 100

        /** 刷新所有已添加的小部件。 */
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, OasisWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            for (id in ids) {
                manager.updateAppWidget(id, buildViews(context, id, manager.getAppWidgetOptions(id)))
            }
        }

        /** 用指定状态文字更新所有已添加的小部件。 */
        fun updateStatus(context: Context, status: String) {
            WidgetPrefs.updateWidgetState(context, statusText = status)
            refreshAll(context)
        }

        private fun isCompact(options: Bundle?): Boolean {
            if (options == null) return false
            val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            if (width <= 0 && height <= 0) return false
            return width < COMPACT_WIDTH_DP || height < COMPACT_HEIGHT_DP
        }

        private fun formatTime(timestamp: Long): String =
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))

        /** 构建小部件视图。 */
        fun buildViews(
            context: Context,
            appWidgetId: Int = 0,
            options: Bundle? = null,
            transientStatus: String? = null,
        ): RemoteViews {
            val theme = OasisWidgetThemeResolver.theme(context)
            val compact = isCompact(options)
            val layoutRes = if (compact) theme.compactLayoutRes else theme.layoutRes
            val views = RemoteViews(context.packageName, layoutRes)

            views.setInt(android.R.id.background, "setBackgroundResource", theme.backgroundRes)
            views.setInt(R.id.widget_icon, "setColorFilter", theme.accentColor)
            views.setTextColor(R.id.widget_title, theme.textColor)
            views.setTextColor(R.id.widget_device, theme.textColor)
            views.setTextColor(R.id.widget_status, theme.secondaryColor)
            views.setTextColor(R.id.widget_detail, theme.secondaryColor)
            views.setTextColor(R.id.widget_refresh, theme.accentColor)

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                REQUEST_CODE_OPEN_APP,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(android.R.id.background, openAppPending)

            val tokenPresent = WidgetPrefs.token(context).isNotEmpty()
            val ready = WidgetPrefs.isReady(context)
            val state = WidgetPrefs.readState(context)
            val monitoring = state.monitoring &&
                (WaterMonitorService.isMonitoring() || WaterMonitorService.isStarting())
            val running = state.running || monitoring

            if (!ready) {
                val deviceText = if (!tokenPresent) {
                    context.getString(R.string.widget_status_login_required)
                } else {
                    context.getString(R.string.widget_status_no_device)
                }
                val statusText = transientStatus ?: if (!tokenPresent) {
                    context.getString(R.string.widget_status_login_required)
                } else {
                    context.getString(R.string.widget_status_unconfigured)
                }
                views.setTextViewText(R.id.widget_device, deviceText)
                views.setTextViewText(R.id.widget_status, statusText)
                views.setTextViewText(R.id.widget_detail, "")
                views.setTextViewText(
                    R.id.btn_start,
                    context.getString(R.string.widget_status_open_app),
                )
                views.setTextColor(R.id.btn_start, theme.buttonTextColor)
                views.setInt(R.id.btn_start, "setBackgroundResource", theme.buttonRes)
                views.setOnClickPendingIntent(R.id.btn_start, openAppPending)
                if (!compact) {
                    views.setViewVisibility(R.id.widget_refresh, View.GONE)
                }
                return views
            }

            val deviceName = WidgetPrefs.deviceName(context)
            val statusText = transientStatus ?: when {
                monitoring -> context.getString(R.string.widget_status_monitoring)
                running -> context.getString(R.string.widget_status_running)
                state.online == false -> context.getString(R.string.widget_status_offline)
                state.statusText.isNotBlank() -> state.statusText
                state.online == true -> context.getString(R.string.widget_status_ready)
                else -> context.getString(R.string.widget_status_unknown)
            }
            val detailText = when {
                monitoring -> context.getString(
                    R.string.widget_status_monitoring_detail,
                    OasisWidgetThemeResolver.formatLiters(state.liters),
                )
                running -> context.getString(R.string.widget_status_running)
                state.online == false -> context.getString(R.string.widget_status_unknown)
                state.updatedAt > 0L -> context.getString(
                    R.string.widget_status_updated,
                    formatTime(state.updatedAt),
                )
                else -> ""
            }

            views.setTextViewText(R.id.widget_device, deviceName)
            views.setTextViewText(R.id.widget_status, statusText)
            views.setTextViewText(R.id.widget_detail, detailText)
            views.setTextColor(
                R.id.widget_status,
                if (monitoring || running) theme.accentColor else theme.secondaryColor,
            )

            val toggleIntent = Intent(context, OasisWidgetProvider::class.java).apply {
                action = ACTION_START
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val togglePending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_TOGGLE + appWidgetId,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setTextViewText(
                R.id.btn_start,
                context.getString(
                    if (running || monitoring) R.string.widget_action_stop else R.string.widget_action_start,
                ),
            )
            views.setTextColor(
                R.id.btn_start,
                if (running || monitoring) theme.stopButtonTextColor else theme.buttonTextColor,
            )
            views.setInt(
                R.id.btn_start,
                "setBackgroundResource",
                if (running || monitoring) theme.stopButtonRes else theme.buttonRes,
            )
            views.setOnClickPendingIntent(R.id.btn_start, togglePending)

            if (!compact) {
                val refreshIntent = Intent(context, OasisWidgetProvider::class.java).apply {
                    action = ACTION_REFRESH
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                }
                val refreshPending = PendingIntent.getBroadcast(
                    context,
                    REQUEST_CODE_REFRESH + appWidgetId,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                views.setViewVisibility(R.id.widget_refresh, View.VISIBLE)
                views.setOnClickPendingIntent(R.id.widget_refresh, refreshPending)
            }
            return views
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(
                id,
                buildViews(context, id, appWidgetManager.getAppWidgetOptions(id)),
            )
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        appWidgetManager.updateAppWidget(
            appWidgetId,
            buildViews(context, appWidgetId, newOptions),
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "widget onReceive action=${intent.action}")
        when (intent.action) {
            ACTION_START -> handleToggle(context)
            ACTION_REFRESH -> handleRefresh(context)
            else -> super.onReceive(context, intent)
        }
    }

    private fun handleToggle(context: Context) {
        if (!WidgetPrefs.isReady(context)) {
            refreshAll(context)
            return
        }
        val deviceId = WidgetPrefs.deviceId(context)
        if (deviceId.isEmpty()) {
            refreshAll(context)
            return
        }
        val state = WidgetPrefs.readState(context)
        val monitoring = state.monitoring &&
            (WaterMonitorService.isMonitoring() || WaterMonitorService.isStarting())
        val running = state.running || monitoring

        if (running || monitoring) {
            val ok = WaterMonitorService.stopDeviceAndMonitor(context, deviceId)
            WidgetPrefs.updateWidgetState(
                context,
                statusText = context.getString(
                    if (ok) R.string.widget_status_stopping else R.string.widget_status_failed,
                ),
                monitoring = false,
                running = true,
            )
            refreshAll(context)
            return
        }

        when (WaterMonitorService.start(context, deviceId)) {
            WaterMonitorService.RESULT_STARTED -> {
                WidgetPrefs.updateWidgetState(
                    context,
                    statusText = context.getString(R.string.widget_status_starting),
                    monitoring = true,
                    running = true,
                    liters = 0.0,
                )
                refreshAll(context)
            }
            WaterMonitorService.RESULT_ALREADY_RUNNING -> {
                WidgetPrefs.updateWidgetState(
                    context,
                    statusText = context.getString(R.string.widget_status_monitoring),
                    monitoring = true,
                    running = true,
                )
                refreshAll(context)
            }
            WaterMonitorService.RESULT_NOT_READY -> refreshAll(context)
            else -> {
                WidgetPrefs.updateWidgetState(
                    context,
                    statusText = context.getString(R.string.widget_status_failed),
                )
                refreshAll(context)
            }
        }
    }

    private fun handleRefresh(context: Context) {
        val pendingResult = goAsync()
        Thread({
            try {
                if (!WidgetPrefs.isReady(context)) {
                    refreshAll(context)
                    return@Thread
                }
                val deviceId = WidgetPrefs.deviceId(context)
                val result = OasisApi.deviceStatus(context, deviceId)
                if (result.code == -99) {
                    WidgetPrefs.updateWidgetState(
                        context,
                        statusText = context.getString(R.string.widget_status_login_expired),
                    )
                } else if (!result.ok) {
                    WidgetPrefs.updateWidgetState(
                        context,
                        statusText = context.getString(
                            R.string.widget_status_refresh_failed,
                            result.message.ifBlank { "网络异常" },
                        ),
                    )
                } else {
                    val device = result.data?.optJSONObject("device")
                    val online = device?.optInt("status", 0) == 1
                    val gene = device?.optJSONObject("gene")
                    val running = gene?.optInt("status", 99) != 99
                    val out = gene?.optDouble("out", 0.0)?.takeIf { it.isFinite() && it >= 0.0 }
                    val state = WidgetPrefs.readState(context)
                    val monitoring = state.monitoring &&
                        (WaterMonitorService.isMonitoring() || WaterMonitorService.isStarting())
                    WidgetPrefs.updateWidgetState(
                        context,
                        statusText = if (monitoring) null else "",
                        online = online,
                        running = running || monitoring,
                        liters = if (monitoring) null else out,
                    )
                }
            } catch (error: Exception) {
                WidgetPrefs.updateWidgetState(
                    context,
                    statusText = context.getString(
                        R.string.widget_status_refresh_failed,
                        error.message ?: "网络异常",
                    ),
                )
            } finally {
                refreshAll(context)
                pendingResult.finish()
            }
        }, "oasis-widget-refresh").start()
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        refreshAll(context)
    }
}
