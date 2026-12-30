package uno.skkk.oasis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import uno.skkk.oasis.ui.OasisApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val demoMode = intent?.getBooleanExtra("oasis_demo", false) == true
        val demoStyle = intent?.getStringExtra("oasis_demo_style")
        val initialPage = intent?.getStringExtra("oasis_open")
        setContent {
            OasisApp(demoMode = demoMode, demoStyle = demoStyle, initialPage = initialPage)
        }
    }
}
