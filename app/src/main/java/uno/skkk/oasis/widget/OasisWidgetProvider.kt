package uno.skkk.oasis.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import uno.skkk.oasis.MainActivity
import uno.skkk.oasis.R

/**
 * 接水控制桌面小部件。
 *
 * 交互只有两种：
 *   - 还没在 App 里登录并选好默认设备：整张卡片 + 按钮都打开 App 去设置；
 *   - 已经选好默认设备：只有按钮直接启动接水（卡片本身仍打开 App，避免误触），
 *     点击后立刻回写状态文字。
 *
 * 状态文字由 [refreshAll] / [updateStatus] 通过 RemoteViews 回写，不依赖 Activity 存活。
 */
class OasisWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val TAG = "OasisWater"

        /** 小部件按钮广播（仅由按钮的 PendingIntent 触发，卡片其它区域只打开 App）。 */
        const val ACTION_START = "uno.skkk.oasis.widget.ACTION_WIDGET_START"

        private const val REQUEST_CODE_OPEN_APP = 100
        private const val REQUEST_CODE_START = 200

        /** 刷新所有已添加的小部件。 */
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, OasisWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            manager.updateAppWidget(ids, buildViews(context))
        }

        /** 用指定状态文字更新所有已添加的小部件（不改变默认设备配置）。 */
        fun updateStatus(context: Context, status: String) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, OasisWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            manager.updateAppWidget(ids, buildViews(context, status))
        }

        /** 构建小部件视图。 */
        fun buildViews(context: Context, status: String? = null): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_water)
            val ready = WidgetPrefs.isReady(context)

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                REQUEST_CODE_OPEN_APP,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            // HyperOS 按 @android:id/background 裁圆角；整张卡片点击只打开 App，不启动设备。
            views.setOnClickPendingIntent(android.R.id.background, openAppPending)

            if (!ready) {
                val statusText = status ?: if (WidgetPrefs.token(context).isEmpty()) {
                    context.getString(R.string.widget_status_login_required)
                } else {
                    context.getString(R.string.widget_status_unconfigured)
                }
                views.setTextViewText(
                    R.id.btn_start,
                    context.getString(R.string.widget_action_configure),
                )
                views.setTextViewText(R.id.widget_status, statusText)
                views.setOnClickPendingIntent(R.id.btn_start, openAppPending)
                return views
            }

            val startIntent = Intent(context, OasisWidgetProvider::class.java).apply {
                action = ACTION_START
            }
            val startPending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_START,
                startIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            // 已配置时按钮文案明确为「启动设备」，状态栏同时显示默认设备名与操作提示。
            views.setTextViewText(R.id.btn_start, context.getString(R.string.widget_action_start))
            views.setTextViewText(
                R.id.widget_status,
                status ?: "${WidgetPrefs.deviceName(context)} · " +
                    context.getString(R.string.widget_status_ready),
            )
            views.setOnClickPendingIntent(R.id.btn_start, startPending)
            return views
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        if (appWidgetIds.isEmpty()) return
        appWidgetManager.updateAppWidget(appWidgetIds, buildViews(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "widget onReceive action=${intent.action}")
        if (intent.action != ACTION_START) {
            super.onReceive(context, intent)
            return
        }

        // 登录态丢失或尚未选择默认设备时绝不启动，只回写提示。
        if (!WidgetPrefs.isReady(context)) {
            val messageRes = if (WidgetPrefs.token(context).isEmpty()) {
                R.string.widget_status_login_required
            } else {
                R.string.widget_status_unconfigured
            }
            updateStatus(context, context.getString(messageRes))
            return
        }

        val deviceId = WidgetPrefs.deviceId(context)
        if (deviceId.isEmpty()) {
            updateStatus(context, context.getString(R.string.widget_status_unconfigured))
            return
        }

        when (WaterMonitorService.start(context, deviceId)) {
            WaterMonitorService.RESULT_STARTED ->
                updateStatus(context, context.getString(R.string.widget_status_starting))
            WaterMonitorService.RESULT_ALREADY_RUNNING ->
                updateStatus(context, context.getString(R.string.widget_status_monitoring))
            WaterMonitorService.RESULT_NOT_READY ->
                updateStatus(context, context.getString(R.string.widget_status_login_required))
            else ->
                updateStatus(context, context.getString(R.string.widget_status_failed))
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        refreshAll(context)
    }
}
