package uno.skkk.oasis

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import uno.skkk.oasis.data.OasisClientVersion

class OasisApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        OasisClientVersion.load(applicationContext)
        appScope.launch { OasisClientVersion.refresh(applicationContext) }
    }
}
