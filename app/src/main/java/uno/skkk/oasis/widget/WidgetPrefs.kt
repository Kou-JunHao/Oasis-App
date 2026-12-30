package uno.skkk.oasis.widget

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import uno.skkk.oasis.data.OasisWaterEstimate
import uno.skkk.oasis.data.OasisClientVersion

data class OasisWidgetState(
    val deviceId: String = "",
    val online: Boolean? = null,
    val running: Boolean = false,
    val monitoring: Boolean = false,
    val liters: Double = 0.0,
    val statusText: String = "",
    val updatedAt: Long = 0L,
)

data class OasisPointsWidgetState(
    val points: Int? = null,
    val walletName: String = "",
    val walletTotal: Double? = null,
    val signedToday: Boolean? = null,
    val statusText: String = "",
    val updatedAt: Long = 0L,
)

/**
 * 原生小部件 / 快捷设置磁贴 / 接水监测服务读取 Compose 侧状态。
 *
 * 与 [uno.skkk.oasis.data.OasisSession]、[uno.skkk.oasis.data.OasisDeviceStore] 共用
 * `oasis_prefs`，不再读取 Flutter 的 `FlutterSharedPreferences`，也不再需要 MethodChannel。
 *
 * 约定键名：
 *   token / user_id              登录态（OasisSession）
 *   widget_device_id             小部件与磁贴使用的默认设备 did
 *   widget_device_name           默认设备显示名（仅用于界面显示，可缺省）
 *   water_estimate_visible       是否显示预估水量（Boolean，默认 true）
 *   water_estimate_amount_yuan   换算基准金额（元，默认 0.16）
 *   water_estimate_volume_ml     换算基准水量（毫升，默认 500）
 *   spoof_client_version         可选的伪装客户端版本号（默认 3.1.11）
 */
object WidgetPrefs {
    private const val PREFS_NAME = "oasis_prefs"
    private const val STATE_PREFS_NAME = "oasis_widget_state"
    private const val POINTS_PREFS_NAME = "oasis_points_widget_state"

    private const val KEY_TOKEN = "token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_DATA_LEGACY = "user_data"
    private const val KEY_DEVICE_ID = "widget_device_id"
    private const val KEY_DEVICE_NAME = "widget_device_name"
    private const val KEY_CLIENT_VERSION = "spoof_client_version"
    private const val DEFAULT_CLIENT_VERSION = "3.1.11"
    private const val KEY_ESTIMATE_VISIBLE = "water_estimate_visible"
    private const val KEY_ESTIMATE_AMOUNT = "water_estimate_amount_yuan"
    private const val KEY_ESTIMATE_VOLUME = "water_estimate_volume_ml"
    private const val KEY_STATE_DEVICE_ID = "device_id"
    private const val KEY_STATE_ONLINE = "online"
    private const val KEY_STATE_RUNNING = "running"
    private const val KEY_STATE_MONITORING = "monitoring"
    private const val KEY_STATE_LITERS = "liters"
    private const val KEY_STATE_STATUS = "status_text"
    private const val KEY_STATE_UPDATED_AT = "updated_at"
    private const val KEY_POINTS = "points"
    private const val KEY_WALLET_NAME = "wallet_name"
    private const val KEY_WALLET_TOTAL = "wallet_total"
    private const val KEY_SIGNED_TODAY = "signed_today"
    private const val KEY_POINTS_STATUS = "status_text"
    private const val KEY_POINTS_UPDATED_AT = "updated_at"

    private const val DEFAULT_AMOUNT_YUAN = OasisWaterEstimate.DEFAULT_AMOUNT_YUAN
    private const val DEFAULT_VOLUME_ML = OasisWaterEstimate.DEFAULT_VOLUME_ML

    /**
     * 旧 Flutter shared_preferences 插件保存 double 时使用的前缀。
     * 现在 `oasis_prefs` 里可能由 Compose 侧写入 Float 或普通字符串，两种格式都兼容解析。
     */
    private const val DOUBLE_PREFIX = "VGhpcyBpcyB0aGUgcHJlZml4IGZvciBEb3VibGUu"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun statePrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(STATE_PREFS_NAME, Context.MODE_PRIVATE)

    private fun pointsPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(POINTS_PREFS_NAME, Context.MODE_PRIVATE)

    /** 读取积分/水卡小部件缓存状态。 */
    fun readPointsState(context: Context): OasisPointsWidgetState {
        val p = pointsPrefs(context)
        return OasisPointsWidgetState(
            points = if (p.contains(KEY_POINTS)) p.getInt(KEY_POINTS, 0) else null,
            walletName = p.getString(KEY_WALLET_NAME, "").orEmpty(),
            walletTotal = if (p.contains(KEY_WALLET_TOTAL)) {
                p.getString(KEY_WALLET_TOTAL, null)?.toDoubleOrNull()
            } else {
                null
            },
            signedToday = if (p.contains(KEY_SIGNED_TODAY)) {
                p.getBoolean(KEY_SIGNED_TODAY, false)
            } else {
                null
            },
            statusText = p.getString(KEY_POINTS_STATUS, "").orEmpty(),
            updatedAt = p.getLong(KEY_POINTS_UPDATED_AT, 0L),
        )
    }

    /** 更新积分/水卡小部件缓存状态；只写入传入的非空字段。 */
    fun updatePointsState(
        context: Context,
        points: Int? = null,
        walletName: String? = null,
        walletTotal: Double? = null,
        signedToday: Boolean? = null,
        statusText: String? = null,
    ) {
        val editor = pointsPrefs(context).edit()
        if (points != null) editor.putInt(KEY_POINTS, points)
        if (walletName != null) editor.putString(KEY_WALLET_NAME, walletName)
        if (walletTotal != null) editor.putString(KEY_WALLET_TOTAL, walletTotal.toString())
        if (signedToday != null) editor.putBoolean(KEY_SIGNED_TODAY, signedToday)
        if (statusText != null) editor.putString(KEY_POINTS_STATUS, statusText)
        editor.putLong(KEY_POINTS_UPDATED_AT, System.currentTimeMillis())
        editor.apply()
    }

    fun clearPointsState(context: Context) {
        pointsPrefs(context).edit().clear().apply()
    }

    /** 读取小部件缓存状态；默认设备已切换时丢弃旧设备状态。 */
    fun readState(context: Context): OasisWidgetState {
        val p = statePrefs(context)
        val currentId = deviceId(context)
        val storedId = p.getString(KEY_STATE_DEVICE_ID, null)?.trim().orEmpty()
        if (storedId.isNotEmpty() && currentId.isNotEmpty() && storedId != currentId) {
            return OasisWidgetState(deviceId = currentId)
        }
        val online = when (p.getInt(KEY_STATE_ONLINE, -1)) {
            1 -> true
            0 -> false
            else -> null
        }
        return OasisWidgetState(
            deviceId = storedId.ifEmpty { currentId },
            online = online,
            running = p.getBoolean(KEY_STATE_RUNNING, false),
            monitoring = p.getBoolean(KEY_STATE_MONITORING, false),
            liters = p.getString(KEY_STATE_LITERS, null)?.toDoubleOrNull() ?: 0.0,
            statusText = p.getString(KEY_STATE_STATUS, "").orEmpty(),
            updatedAt = p.getLong(KEY_STATE_UPDATED_AT, 0L),
        )
    }

    /** 更新小部件缓存状态；只写入传入的非空字段。 */
    fun updateWidgetState(
        context: Context,
        statusText: String? = null,
        online: Boolean? = null,
        running: Boolean? = null,
        monitoring: Boolean? = null,
        liters: Double? = null,
    ) {
        val editor = statePrefs(context).edit()
        val currentId = deviceId(context)
        if (currentId.isNotEmpty()) editor.putString(KEY_STATE_DEVICE_ID, currentId)
        if (statusText != null) editor.putString(KEY_STATE_STATUS, statusText)
        if (online != null) editor.putInt(KEY_STATE_ONLINE, if (online) 1 else 0)
        if (running != null) editor.putBoolean(KEY_STATE_RUNNING, running)
        if (monitoring != null) editor.putBoolean(KEY_STATE_MONITORING, monitoring)
        if (liters != null) editor.putString(KEY_STATE_LITERS, liters.toString())
        editor.putLong(KEY_STATE_UPDATED_AT, System.currentTimeMillis())
        editor.apply()
    }

    fun clearWidgetState(context: Context) {
        statePrefs(context).edit().clear().apply()
    }

    /** 登录 token，空串表示未登录。 */
    fun token(context: Context): String =
        prefs(context).getString(KEY_TOKEN, null)?.trim().orEmpty()

    /** 用户 uid，读不到返回空串。 */
    fun uid(context: Context): String {
        val p = prefs(context)
        val direct = p.getString(KEY_USER_ID, null)?.trim().orEmpty()
        if (direct.isNotEmpty()) return direct
        val raw = p.getString(KEY_USER_DATA_LEGACY, null) ?: return ""
        return runCatching { JSONObject(raw).optString("id", "").trim() }.getOrDefault("")
    }

    /** 小部件/磁贴使用的默认设备 id，未配置返回空串。 */
    fun deviceId(context: Context): String =
        prefs(context).getString(KEY_DEVICE_ID, null)?.trim().orEmpty()

    /** 持久化里实际保存的默认设备名称，可能为空串（未自动补全）。 */
    internal fun storedDeviceName(context: Context): String =
        prefs(context).getString(KEY_DEVICE_NAME, null)?.trim().orEmpty()

    /** 默认设备显示名；未保存名称时回退到 did 后 6 位。 */
    fun deviceName(context: Context): String {
        val name = storedDeviceName(context)
        if (name.isNotEmpty()) return name
        val id = deviceId(context)
        return when {
            id.isEmpty() -> ""
            id.length > 6 -> "设备 ${id.takeLast(6)}"
            else -> "设备 $id"
        }
    }

    /** 是否已登录且已选择默认设备，可以执行启动。 */
    fun isReady(context: Context): Boolean =
        token(context).isNotEmpty() && deviceId(context).isNotEmpty()

    /**
     * 设置小部件/磁贴默认设备并立即刷新所有已添加的小部件。
     * deviceId 为空时等价于清除默认设备，返回 false。
     */
    @JvmOverloads
    fun setDefaultDevice(context: Context, deviceId: String, deviceName: String = ""): Boolean {
        val id = deviceId.trim()
        if (id.isEmpty()) {
            clearDefaultDevice(context)
            return false
        }
        if (deviceId(context) != id) clearWidgetState(context)
        prefs(context).edit()
            .putString(KEY_DEVICE_ID, id)
            .putString(KEY_DEVICE_NAME, deviceName.trim())
            .apply()
        OasisWidgetProvider.refreshAll(context)
        return true
    }

    /** 清除默认设备，小部件与磁贴回到「未配置」状态。 */
    fun clearDefaultDevice(context: Context) {
        prefs(context).edit()
            .remove(KEY_DEVICE_ID)
            .remove(KEY_DEVICE_NAME)
            .apply()
        clearWidgetState(context)
        OasisWidgetProvider.refreshAll(context)
    }

    /** 通知原生侧刷新所有小部件（登录态、设备名或估算设置变化后可调用）。 */
    fun refreshWidgets(context: Context) {
        OasisWidgetProvider.refreshAll(context)
    }

    /** 旧接口名保留，内部转发到 [refreshWidgets]。 */
    fun notifyWidgets(context: Context) {
        refreshWidgets(context)
    }

    /** 伪装客户端版本号；未配置时使用与当前 Compose 版 API 一致的 3.1.11。 */
    fun clientVersion(context: Context): String {
        val effective = OasisClientVersion.current()
        return if (OasisClientVersion.isValidVersion(effective)) effective else DEFAULT_CLIENT_VERSION
    }

    /** 预估水量是否开启显示，默认开启。 */
    fun estimateVisible(context: Context): Boolean {
        val raw = runCatching { prefs(context).all[KEY_ESTIMATE_VISIBLE] }.getOrNull()
        return when (raw) {
            is Boolean -> raw
            is String -> raw.trim().equals("true", ignoreCase = true)
            else -> true
        }
    }

    private fun readDouble(p: SharedPreferences, key: String, fallback: Double): Double {
        val raw = runCatching { p.all[key] }.getOrNull() ?: return fallback
        val parsed: Double? = when (raw) {
            is Double -> raw
            is Float -> raw.toDouble()
            is Int -> raw.toDouble()
            is Long -> raw.toDouble()
            is String -> {
                val text = raw.trim()
                val normalized =
                    if (text.startsWith(DOUBLE_PREFIX)) text.substring(DOUBLE_PREFIX.length) else text
                normalized.toDoubleOrNull()
            }
            else -> null
        }
        return parsed?.takeIf { it.isFinite() && it > 0 } ?: fallback
    }

    /**
     * 「每元多少毫升」的换算比例。
     * 兼容 Float、Long 与字符串（含旧 Flutter 的 double 前缀），非法值回退到 500 ml / 0.16 元。
     */
    fun millilitresPerYuan(context: Context): Double {
        return estimateSettings(context).millilitresPerYuan()
    }

    /** 读取完整用水估算设置；缺失或非法项回退到默认值，保留显示开关。 */
    fun estimateSettings(context: Context): OasisWaterEstimate {
        val p = prefs(context)
        val visible = estimateVisible(context)
        val amount = readDouble(p, KEY_ESTIMATE_AMOUNT, DEFAULT_AMOUNT_YUAN)
        val volume = readDouble(p, KEY_ESTIMATE_VOLUME, DEFAULT_VOLUME_ML)
        return OasisWaterEstimate(
            visible = visible,
            amountYuan = amount,
            volumeMl = volume,
        ).takeIf { it.isValid }
            ?: OasisWaterEstimate(visible = visible)
    }

    /** 保存用水估算设置；非法值直接拒绝，不写入 SharedPreferences。 */
    fun saveEstimateSettings(context: Context, estimate: OasisWaterEstimate): Boolean {
        if (!estimate.isValid) return false
        prefs(context).edit()
            .putBoolean(KEY_ESTIMATE_VISIBLE, estimate.visible)
            .putString(KEY_ESTIMATE_AMOUNT, estimate.amountYuan.toString())
            .putString(KEY_ESTIMATE_VOLUME, estimate.volumeMl.toString())
            .apply()
        refreshWidgets(context)
        return true
    }
}
