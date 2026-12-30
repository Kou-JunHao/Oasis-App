package uno.skkk.oasis.data

import android.content.Context
import com.google.gson.JsonParser

data class OasisLegacyLogin(
    val token: String,
    val uid: String,
    val phone: String,
    val name: String,
    val avatar: String,
)

/** 从旧版 Flutter 的 SharedPreferences 迁移登录态与常用设置，升级后无需重新登录。 */
object OasisLegacyMigration {
    private const val LEGACY_PREFS = "FlutterSharedPreferences"
    private const val NEW_PREFS = "oasis_prefs"
    private const val MIGRATED_KEY = "flutter_legacy_migrated_v1"
    private const val FLUTTER_STRING_PREFIX = "VGhpcyBpcyB0aGUgcHJlZml4IGZvciBhIHN0cmluZy4="

    private fun decodeFlutterString(value: Any?): String? {
        val text = value?.toString() ?: return null
        return if (text.startsWith(FLUTTER_STRING_PREFIX)) {
            text.removePrefix(FLUTTER_STRING_PREFIX)
        } else {
            text
        }
    }

    internal fun parseLegacyLogin(token: String?, userJson: String?): OasisLegacyLogin? {
        val json = runCatching {
            userJson?.takeIf { it.isNotBlank() }?.let { JsonParser.parseString(it).asJsonObject }
        }.getOrNull()
        val parsedToken = token?.trim()?.takeIf { it.isNotEmpty() }
            ?: json?.get("token")?.takeIf { it.isJsonPrimitive }?.let {
                runCatching { it.asString.trim() }.getOrNull()
            }.orEmpty()
        if (parsedToken.isEmpty()) return null

        fun field(vararg keys: String): String {
            for (key in keys) {
                val value = json?.get(key)?.takeIf { it.isJsonPrimitive }?.let {
                    runCatching { it.asString.trim() }.getOrNull()
                }.orEmpty()
                if (value.isNotEmpty()) return value
            }
            return ""
        }

        val uid = field("userId", "uid", "id")
        val phone = field("phoneNumber", "phone", "pn")
        val name = field("username", "name").ifBlank { phone }
        val avatar = field("avatar", "img")
        return OasisLegacyLogin(
            token = parsedToken,
            uid = uid,
            phone = phone,
            name = name,
            avatar = avatar,
        )
    }

    fun migrate(context: Context) {
        val target = context.getSharedPreferences(NEW_PREFS, Context.MODE_PRIVATE)
        if (target.getBoolean(MIGRATED_KEY, false)) return
        val legacy = context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
        val editor = target.edit()

        fun legacyValue(key: String): Any? {
            val prefixed = "flutter.$key"
            return legacy.all[prefixed] ?: legacy.all[key]
        }

        val token = decodeFlutterString(legacyValue("user_token"))
        val userJson = decodeFlutterString(legacyValue("user_data"))
        val login = parseLegacyLogin(token, userJson)
        if (target.getString("token", null).isNullOrBlank() && login != null) {
            editor
                .putString("token", login.token)
                .putString("user_id", login.uid)
                .putString("user_phone", login.phone)
                .putString("user_name", login.name.ifBlank { login.phone })
                .putString("user_avatar", login.avatar)
                .putInt("user_use_score", 0)
        }

        // 迁移旧版 Flutter 的常用设置；只在目标不存在时复制，避免覆盖新版用户选择。
        fun copyIfAbsent(key: String) {
            if (target.contains(key)) return
            val value = legacyValue(key) ?: return
            when (key) {
                "auto_check_update", "disclaimer_accepted", "water_estimate_visible" -> {
                    val bool = when (value) {
                        is Boolean -> value
                        else -> value.toString().trim().equals("true", ignoreCase = true)
                    }
                    editor.putBoolean(key, bool)
                }
                "widget_device_id", "widget_device_name", "water_estimate_amount_yuan",
                "water_estimate_volume_ml", "spoof_client_version" -> {
                    editor.putString(key, decodeFlutterString(value).orEmpty())
                }
            }
        }
        listOf(
            "auto_check_update",
            "disclaimer_accepted",
            "water_estimate_visible",
            "water_estimate_amount_yuan",
            "water_estimate_volume_ml",
            "widget_device_id",
            "widget_device_name",
            "spoof_client_version",
        ).forEach(::copyIfAbsent)

        editor.putBoolean(MIGRATED_KEY, true).apply()
    }
}
