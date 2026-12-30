package uno.skkk.oasis.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 客户端伪装版本号：用于请求头 VersionCode 与 User-Agent 中的原厂版本标识。
 * 未自定义时使用与官方 3.1.11 协议一致的基线 3.1.11。
 */
object OasisClientVersion {
    const val BASELINE = "3.1.11"
    private const val PREFS_NAME = "oasis_prefs"
    private const val KEY_CLIENT_VERSION = "spoof_client_version"

    @Volatile
    private var activeVersion: String = BASELINE

    fun current(): String = activeVersion

    fun isValidVersion(version: String): Boolean {
        val value = version.trim()
        if (value.length !in 1..24) return false
        return Regex("^\\d+\\.\\d+(\\.\\d+)?$").matches(value)
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 启动时从 SharedPreferences 载入；非法或空值回退到基线。 */
    fun load(context: Context): String {
        val stored = prefs(context).getString(KEY_CLIENT_VERSION, null)?.trim().orEmpty()
        activeVersion = if (isValidVersion(stored)) stored else BASELINE
        return activeVersion
    }

    /** 保存自定义版本；空字符串恢复基线，格式非法返回 false。 */
    fun save(context: Context, version: String): Boolean {
        val value = version.trim()
        if (value.isEmpty()) {
            clear(context)
            return true
        }
        if (!isValidVersion(value)) return false
        prefs(context).edit().putString(KEY_CLIENT_VERSION, value).apply()
        activeVersion = value
        return true
    }

    fun clear(context: Context) {
        prefs(context).edit().remove(KEY_CLIENT_VERSION).apply()
        activeVersion = BASELINE
    }
}
