package uno.skkk.oasis

import android.app.Application
import android.content.pm.ApplicationInfo
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.lsposed.hiddenapibypass.HiddenApiBypass
import uno.skkk.oasis.data.OasisClientVersion
import uno.skkk.oasis.data.OasisLegacyMigration

class OasisApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        /**
         * Mirrors KernelSU's dynamic predictive-back switch. The manifest enables predictive
         * back for Android 13+, while Android 14+ allows overriding it at runtime per app.
         */
        fun setEnableOnBackInvokedCallback(appInfo: ApplicationInfo, enable: Boolean) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
            try {
                HiddenApiBypass.addHiddenApiExemptions(
                    "Landroid/content/pm/ApplicationInfo;->setEnableOnBackInvokedCallback",
                )
                val method = ApplicationInfo::class.java.getDeclaredMethod(
                    "setEnableOnBackInvokedCallback",
                    Boolean::class.javaPrimitiveType,
                )
                method.isAccessible = true
                method.invoke(appInfo, enable)
            } catch (error: Throwable) {
                Log.w("OasisApplication", "Could not configure predictive back", error)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        OasisLegacyMigration.migrate(applicationContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val enabled = getSharedPreferences("oasis_ui_prefs", MODE_PRIVATE)
                .getBoolean("predictive_back", true)
            setEnableOnBackInvokedCallback(applicationInfo, enabled)
        }
        OasisClientVersion.load(applicationContext)
        appScope.launch { OasisClientVersion.refresh(applicationContext) }
    }
}
