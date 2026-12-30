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
import org.json.JSONObject
import uno.skkk.oasis.MainActivity
import uno.skkk.oasis.R
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

/**
 * 积分与水卡桌面小部件。
 *
 * - 展示积分、水卡余额和今日签到状态，支持下拉尺寸自适应（2x1 ~ 4x4）；
 * - 跟随 App 的 Material / MIUIX / Fluent / Glasmio 风格与深色模式；
 * - 右上角刷新通过原生 API 拉取最新数据；
 * - 底部按钮可直接打开签到页或任务中心。
 */
class OasisPointsWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val TAG = "OasisPointsWidget"
        const val ACTION_REFRESH = "uno.skkk.oasis.widget.ACTION_POINTS_REFRESH"

        private const val REQUEST_CODE_OPEN_APP = 400
        private const val REQUEST_CODE_REFRESH = 410
        private const val REQUEST_CODE_SIGN = 420
        private const val REQUEST_CODE_TASKS = 430
        private const val COMPACT_WIDTH_DP = 220
        private const val COMPACT_HEIGHT_DP = 100

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, OasisPointsWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            for (id in ids) {
                manager.updateAppWidget(id, buildViews(context, id, manager.getAppWidgetOptions(id)))
            }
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

        fun buildViews(
            context: Context,
            appWidgetId: Int = 0,
            options: Bundle? = null,
        ): RemoteViews {
            val theme = OasisWidgetThemeResolver.theme(context)
            val compact = isCompact(options)
            val views = RemoteViews(
                context.packageName,
                if (compact) R.layout.widget_points_compact else R.layout.widget_points,
            )
            views.setInt(android.R.id.background, "setBackgroundResource", theme.backgroundRes)
            views.setInt(R.id.widget_icon, "setColorFilter", theme.accentColor)
            views.setTextColor(R.id.widget_title, theme.textColor)
            views.setTextColor(R.id.widget_points, theme.textColor)
            views.setTextColor(R.id.widget_wallet, theme.secondaryColor)
            views.setTextColor(R.id.widget_status, theme.secondaryColor)
            views.setTextColor(R.id.widget_detail, theme.secondaryColor)
            views.setTextColor(R.id.widget_refresh, theme.accentColor)

            val openWallet = appPending(context, 0, "wallet")
            views.setOnClickPendingIntent(android.R.id.background, openWallet)

            val loggedIn = WidgetPrefs.token(context).isNotEmpty()
            val state = WidgetPrefs.readPointsState(context)
            if (!loggedIn) {
                views.setTextViewText(R.id.widget_points, "-- 积分")
                views.setTextViewText(R.id.widget_wallet, context.getString(R.string.points_widget_wallet_placeholder))
                views.setTextViewText(R.id.widget_status, context.getString(R.string.points_widget_login))
                views.setTextViewText(R.id.widget_detail, "")
                views.setTextViewText(R.id.btn_sign, context.getString(R.string.widget_status_open_app))
                views.setTextColor(R.id.btn_sign, theme.buttonTextColor)
                views.setInt(R.id.btn_sign, "setBackgroundResource", theme.buttonRes)
                views.setOnClickPendingIntent(R.id.btn_sign, openWallet)
                views.setViewVisibility(R.id.btn_tasks, View.GONE)
                if (!compact) views.setViewVisibility(R.id.widget_refresh, View.GONE)
                return views
            }

            val points = state.points
            views.setTextViewText(
                R.id.widget_points,
                if (points != null) context.getString(R.string.points_widget_points_format, points) else "-- 积分",
            )
            val walletTotal = state.walletTotal
            views.setTextViewText(
                R.id.widget_wallet,
                if (walletTotal != null) {
                    context.getString(
                        R.string.points_widget_wallet_format,
                        state.walletName.ifBlank { "水卡" },
                        String.format(Locale.CHINA, "%.2f", walletTotal),
                    )
                } else {
                    context.getString(R.string.points_widget_wallet_placeholder)
                },
            )
            val statusText = when {
                state.statusText.isNotBlank() -> state.statusText
                state.signedToday == true -> context.getString(R.string.points_widget_signed)
                state.signedToday == false -> context.getString(R.string.points_widget_unsigned)
                else -> ""
            }
            views.setTextViewText(R.id.widget_status, statusText)
            views.setTextViewText(
                R.id.widget_detail,
                if (state.updatedAt > 0L) {
                    context.getString(R.string.points_widget_updated, formatTime(state.updatedAt))
                } else {
                    ""
                },
            )

            val signIntent = appPending(context, appWidgetId, "signin")
            val tasksIntent = appPending(context, appWidgetId, "tasks")
            views.setTextViewText(R.id.btn_sign, context.getString(R.string.points_widget_sign))
            views.setTextColor(R.id.btn_sign, theme.buttonTextColor)
            views.setInt(R.id.btn_sign, "setBackgroundResource", theme.buttonRes)
            views.setOnClickPendingIntent(R.id.btn_sign, signIntent)
            if (!compact) {
                views.setTextViewText(R.id.btn_tasks, context.getString(R.string.points_widget_tasks))
                views.setTextColor(R.id.btn_tasks, theme.buttonTextColor)
                views.setInt(R.id.btn_tasks, "setBackgroundResource", theme.buttonRes)
                views.setOnClickPendingIntent(R.id.btn_tasks, tasksIntent)
                views.setViewVisibility(R.id.btn_tasks, View.VISIBLE)

                val refreshIntent = Intent(context, OasisPointsWidgetProvider::class.java).apply {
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

        private fun appPending(context: Context, widgetId: Int, page: String): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("oasis_open", page)
            }
            val requestCode = when (page) {
                "signin" -> REQUEST_CODE_SIGN
                "tasks" -> REQUEST_CODE_TASKS
                else -> REQUEST_CODE_OPEN_APP
            } + widgetId
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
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
        appWidgetManager.updateAppWidget(appWidgetId, buildViews(context, appWidgetId, newOptions))
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "points widget onReceive action=${intent.action}")
        if (intent.action == ACTION_REFRESH) {
            handleRefresh(context)
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        refreshAll(context)
    }

    private fun handleRefresh(context: Context) {
        val pendingResult = goAsync()
        Thread({
            try {
                if (WidgetPrefs.token(context).isEmpty()) {
                    refreshAll(context)
                    return@Thread
                }
                var success = false
                var errorMessage = ""
                val scoreResult = OasisApi.get(context, "acc/score/mission-lst")
                if (scoreResult.code == -99) {
                    WidgetPrefs.updatePointsState(
                        context,
                        statusText = context.getString(R.string.widget_status_login_expired),
                    )
                    refreshAll(context)
                    return@Thread
                }
                if (scoreResult.ok) {
                    val data = scoreResult.data
                    val info = data?.optJSONObject("accScoreRsp")
                    val points = info?.optInt("validScore", -1)?.takeIf { it >= 0 }
                    val week = info?.optJSONObject("daily")?.optInt("week", 0)
                    val weekday = LocalDate.now().dayOfWeek.value
                    val signedToday = if (week != null) {
                        (week and (1 shl (weekday - 1))) != 0
                    } else {
                        null
                    }
                    WidgetPrefs.updatePointsState(
                        context,
                        points = points,
                        signedToday = signedToday,
                    )
                    success = true
                } else {
                    errorMessage = scoreResult.message
                }
                val walletResult = OasisApi.get(context, "acc/wallet/owner?all=true")
                if (walletResult.code == -99) {
                    WidgetPrefs.updatePointsState(
                        context,
                        statusText = context.getString(R.string.widget_status_login_expired),
                    )
                    refreshAll(context)
                    return@Thread
                }
                if (walletResult.ok) {
                    val data = walletResult.data
                    val eps = data?.optJSONArray("eps")
                    val wallet = data?.optJSONObject("aw") ?: eps?.optJSONObject(0)
                    if (wallet != null) {
                        val total = if (wallet.has("total")) {
                            wallet.optDouble("total", 0.0)
                        } else {
                            wallet.optDouble("balance", 0.0)
                        }.takeIf { it.isFinite() }
                        val name = wallet.optString("name").ifBlank {
                            wallet.optJSONObject("ep")?.optString("name").orEmpty()
                        }.ifBlank { "水卡" }
                        WidgetPrefs.updatePointsState(
                            context,
                            walletName = name,
                            walletTotal = total,
                        )
                    }
                    success = true
                } else if (errorMessage.isBlank()) {
                    errorMessage = walletResult.message
                }
                WidgetPrefs.updatePointsState(
                    context,
                    statusText = if (success) "" else context.getString(
                        R.string.widget_status_refresh_failed,
                        errorMessage.ifBlank { "网络异常" },
                    ),
                )
            } catch (error: Exception) {
                WidgetPrefs.updatePointsState(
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
        }, "oasis-points-widget-refresh").start()
    }
}
