package uno.skkk.oasis.data

import android.content.ClipData
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import okhttp3.OkHttpClient
import okhttp3.Request
import uno.skkk.oasis.BuildConfig
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.TimeUnit

/**
 * 更新包下载、安装与清理。
 * - 下载到应用私有 cacheDir/updates，不写公共 Download 目录。
 * - 通过 FileProvider 把缓存 APK 交给系统默认安装器处理，兼容 InstallerX 等替换安装器。
 * - 安装包保留到下次启动时清理，避免安装器尚未读取时文件已被删除。
 */
object OasisUpdateInstaller {
    const val ACTION_INSTALL_RESULT = "uno.skkk.oasis.action.INSTALL_RESULT"
    const val EXTRA_SUCCESS = "success"
    const val EXTRA_MESSAGE = "message"

    private const val PREFS = "oasis_update_prefs"
    private const val KEY_PENDING_VERSION = "pending_version"
    private const val KEY_RESULT_SUCCESS = "result_success"
    private const val KEY_RESULT_MESSAGE = "result_message"
    private const val KEY_PENDING_AT = "pending_at"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    internal fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun updatesDir(context: Context): File = File(context.cacheDir, "updates")

    fun safeVersion(version: String): String =
        version.trim().replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "update" }

    fun cachedApk(context: Context, version: String): File =
        File(updatesDir(context), "Oasis-${safeVersion(version)}.apk")

    fun isApkFile(file: File): Boolean {
        if (!file.isFile || file.length() < 1024L) return false
        return runCatching {
            FileInputStream(file).use { input ->
                val header = ByteArray(4)
                input.read(header) == 4 &&
                    header[0] == 'P'.code.toByte() &&
                    header[1] == 'K'.code.toByte()
            }
        }.getOrDefault(false)
    }

    fun download(
        context: Context,
        url: String,
        version: String,
        onProgress: (Int) -> Unit = {},
    ): File {
        val dir = updatesDir(context).apply { mkdirs() }
        val target = cachedApk(context, version)
        val part = File(dir, "${target.name}.part")
        if (part.exists()) part.delete()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Oasis-Android/${BuildConfig.VERSION_NAME}")
            .header("Accept", "application/vnd.android.package-archive,*/*")
            .get()
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw OasisApiException("HTTP ${response.code}")
                val body = response.body ?: throw OasisApiException("下载内容为空")
                val total = body.contentLength()
                var lastPercent = -1
                body.byteStream().use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var written = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            written += read
                            if (total > 0L) {
                                val percent = ((written * 100L) / total).toInt().coerceIn(0, 100)
                                if (percent != lastPercent) {
                                    lastPercent = percent
                                    onProgress(percent)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }
        } catch (error: Throwable) {
            part.delete()
            throw if (error is OasisApiException) error else OasisApiException(error.message ?: "网络错误")
        }
        if (!isApkFile(part)) {
            part.delete()
            throw OasisApiException("下载的安装包无效")
        }
        if (target.exists()) target.delete()
        if (!part.renameTo(target)) {
            part.delete()
            throw OasisApiException("保存安装包失败")
        }
        onProgress(100)
        return target
    }

    fun hasInstallPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    /** InstallerX 等替换安装器自带提权工作流，不应被系统「未知来源应用」设置挡住。 */
    fun canStartInstall(context: Context): Boolean {
        if (hasInstallPermission(context)) return true
        val probe = Intent(Intent.ACTION_VIEW)
            .setDataAndType(
                Uri.parse("content://${context.packageName}.fileprovider/updates/probe.apk"),
                "application/vnd.android.package-archive",
            )
        val packageName = runCatching {
            context.packageManager.resolveActivity(probe, PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo?.packageName
        }.getOrNull()
        return packageName != null && !packageName.contains("packageinstaller", ignoreCase = true)
    }

    fun openInstallPermissionSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun install(context: Context, apkFile: File, version: String) {
        if (!isApkFile(apkFile)) throw OasisApiException("安装包无效")
        prefs(context).edit()
            .putString(KEY_PENDING_VERSION, version)
            .putLong(KEY_PENDING_AT, System.currentTimeMillis())
            .remove(KEY_RESULT_SUCCESS)
            .remove(KEY_RESULT_MESSAGE)
            .apply()
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .apply {
                clipData = ClipData.newUri(context.contentResolver, "update", uri)
            }
        try {
            context.startActivity(intent)
        } catch (error: Throwable) {
            throw if (error is OasisApiException) {
                error
            } else {
                OasisApiException("无法调用安装器：${error.message ?: "未知错误"}")
            }
        }
    }

    fun cleanupCache(context: Context) {
        runCatching { updatesDir(context).deleteRecursively() }
    }

    internal fun isPendingVersionInstalled(pendingVersion: String, currentVersion: String): Boolean =
        !OasisUpdateChecker.isNewerVersion(pendingVersion, currentVersion)

    fun recordResult(context: Context, success: Boolean, message: String) {
        prefs(context).edit()
            .putBoolean(KEY_RESULT_SUCCESS, success)
            .putString(KEY_RESULT_MESSAGE, message)
            .remove(KEY_PENDING_VERSION)
            .remove(KEY_PENDING_AT)
            .apply()
    }

    /** 动态接收器展示后清除已保存结果，避免下次启动重复提示。 */
    fun clearStoredResult(context: Context) {
        prefs(context).edit()
            .remove(KEY_RESULT_SUCCESS)
            .remove(KEY_RESULT_MESSAGE)
            .remove(KEY_PENDING_VERSION)
            .remove(KEY_PENDING_AT)
            .apply()
    }

    /**
     * 启动时结算安装结果：
     * 1. 优先读取安装结果接收器写入的成功/失败提示；
     * 2. 如果应用已被新版本替换（进程被杀导致接收器没来得及运行），用待安装版本与当前版本对比判定成功；
     * 3. 清理残留缓存 APK。
     */
    fun consumeStartupResult(context: Context, currentVersion: String): String? {
        val p = prefs(context)
        var message = p.getString(KEY_RESULT_MESSAGE, null)
        if (message == null) {
            val pending = p.getString(KEY_PENDING_VERSION, null)
            if (pending != null && isPendingVersionInstalled(pending, currentVersion)) {
                message = "已更新到 $currentVersion"
            }
        }
        if (message != null) {
            clearStoredResult(context)
        }
        cleanupCache(context)
        return message
    }

    internal fun sendUiResult(context: Context, success: Boolean, message: String) {
        context.sendBroadcast(
            Intent(ACTION_INSTALL_RESULT)
                .setPackage(context.packageName)
                .putExtra(EXTRA_SUCCESS, success)
                .putExtra(EXTRA_MESSAGE, message),
        )
    }
}

class OasisInstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val statusMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            val confirm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_INTENT)
            }
            if (confirm != null) {
                runCatching {
                    confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    app.startActivity(confirm)
                }
            }
            return
        }
        OasisUpdateInstaller.cleanupCache(app)
        val success = status == PackageInstaller.STATUS_SUCCESS
        val message = when {
            success -> "安装成功"
            status == PackageInstaller.STATUS_FAILURE_ABORTED -> "已取消安装"
            status == PackageInstaller.STATUS_FAILURE_BLOCKED -> "安装被系统阻止"
            status == PackageInstaller.STATUS_FAILURE_CONFLICT -> "安装冲突，请确认签名一致"
            status == PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> "安装包与当前系统不兼容"
            status == PackageInstaller.STATUS_FAILURE_INVALID -> "安装包无效"
            status == PackageInstaller.STATUS_FAILURE_STORAGE -> "存储空间不足"
            else -> if (statusMessage.isNotBlank()) "安装失败：$statusMessage" else "安装失败（$status）"
        }
        OasisUpdateInstaller.recordResult(app, success, message)
        OasisUpdateInstaller.sendUiResult(app, success, message)
    }
}
