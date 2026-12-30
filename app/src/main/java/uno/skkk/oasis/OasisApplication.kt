package uno.skkk.oasis

import android.app.Application
import uno.skkk.oasis.data.OasisClientVersion

class OasisApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        OasisClientVersion.load(applicationContext)
    }
}
