package uno.skkk.oasis.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.chrome.DetailPageHost

enum class OasisLegalPage(val title: String, val url: String) {
    Privacy("隐私协议", "https://cloud.hnkzy.com/h5/#/pages/app/clause"),
    Agreement("用户协议", "https://cloud.hnkzy.com/h5/#/pages/app/agreement"),
}

data class InAppWebTarget(
    val title: String,
    val url: String,
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LegalWebScreen(
    page: OasisLegalPage,
    onBack: () -> Unit,
) {
    InAppWebScreen(title = page.title, url = page.url, onBack = onBack)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppWebScreen(
    title: String,
    url: String,
    onBack: () -> Unit,
) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pageError by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }

    val handleBack: () -> Unit = {
        val view = webView
        if (view != null && view.canGoBack()) {
            view.goBack()
        } else {
            onBack()
        }
    }
    BackHandler(onBack = handleBack)

    DisposableEffect(Unit) {
        onDispose {
            webView?.let { view ->
                runCatching {
                    view.stopLoading()
                    view.clearHistory()
                    view.destroy()
                    Unit
                }
            }
            webView = null
        }
    }

    DetailPageHost(
        title = title,
        onBack = onBack,
        enableBlurBackdrop = false,
    ) { contentPadding, scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(contentPadding),
        ) {
            pageError?.let { message ->
                InfoBanner(
                    message = message,
                    onClick = {
                        pageError = null
                        reloadTick++
                    },
                )
            }
            key(url, reloadTick) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { viewContext ->
                        WebView(viewContext).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    pageError = null
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    val uri = request?.url ?: return false
                                    if (uri.scheme == "http" || uri.scheme == "https") return false
                                    return runCatching {
                                        viewContext.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                        true
                                    }.getOrDefault(false)
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?,
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        pageError = "页面加载失败，点按重试"
                                    }
                                }
                            }
                            webView = this
                            loadUrl(url)
                        }
                    },
                    update = {},
                )
            }
        }
    }
}
