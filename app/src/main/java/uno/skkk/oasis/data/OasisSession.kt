package uno.skkk.oasis.data

import android.content.Context

/**
 * 本地登录态。与官方 App 的账号体系兼容：
 * token = 官方登录响应 data.al.token，user_id = data.al.uid。
 *
 * SharedPreferences 文件名 oasis_prefs.xml，便于通过 root 写入官方凭据做同账号登录验证。
 */
class OasisSession(context: Context) {
    private val prefs = context.getSharedPreferences("oasis_prefs", Context.MODE_PRIVATE)

    val token: String?
        get() = prefs.getString("token", null)?.takeIf { it.isNotBlank() }

    fun userOrNull(): OasisUser? {
        if (token == null) return null
        val id = prefs.getString("user_id", "").orEmpty()
        val phone = prefs.getString("user_phone", "").orEmpty()
        val name = prefs.getString("user_name", "").orEmpty().ifBlank { phone.ifBlank { "未命名用户" } }
        val avatar = prefs.getString("user_avatar", "").orEmpty()
        val useScore = prefs.getInt("user_use_score", 0)
        return OasisUser(
            id = id,
            name = name,
            phone = phone,
            avatar = avatar,
            useScore = useScore,
        )
    }

    fun saveLogin(token: String, uid: String, phone: String) {
        prefs.edit()
            .putString("token", token)
            .putString("user_id", uid)
            .putString("user_phone", phone)
            .putString("user_name", phone)
            .putInt("user_use_score", 0)
            .apply()
    }

    fun saveProfile(user: OasisUser) {
        if (token == null) return
        val editor = prefs.edit()
            .putString("user_id", user.id.ifBlank { prefs.getString("user_id", "").orEmpty() })
            .putString("user_name", user.name)
            .putString("user_phone", user.phone.ifBlank { prefs.getString("user_phone", "").orEmpty() })
            .putString("user_avatar", user.avatar)
        user.useScore?.let { editor.putInt("user_use_score", it) }
        editor.apply()
    }

    fun saveUseScore(enabled: Boolean) {
        if (token == null) return
        prefs.edit().putInt("user_use_score", if (enabled) 1 else 0).apply()
    }

    fun clear() {
        // 只清除登录态，保留免责声明确认、更新开关与本地设备分组/备注/置顶。
        prefs.edit()
            .remove("token")
            .remove("user_id")
            .remove("user_name")
            .remove("user_phone")
            .remove("user_avatar")
            .remove("user_use_score")
            .apply()
    }
}
