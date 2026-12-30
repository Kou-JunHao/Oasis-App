package uno.skkk.oasis.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import org.json.JSONObject
import uno.skkk.oasis.data.OasisMissionPolicy
import uno.skkk.oasis.data.OasisScore
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisUser
import uno.skkk.oasis.data.OasisWebTask
import uno.skkk.oasis.data.ScoreMission
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.util.UUID

/**
 * 官方 H5 JS 桥 harmonyAndroidScore 的本地实现。
 * 官方 WebActivity 让 H5 页面通过该桥读取 token/积分，并在任务完成后通知刷新。
 */
private class OasisWebScoreBridge(
    private val tokenProvider: () -> String,
    private val scoreProvider: () -> OasisScore?,
    private val refreshRequester: () -> Unit,
) {
    private var lastUpdateAt = 0L

    @JavascriptInterface
    fun getAdvertising(): String {
        val score = scoreProvider()
        val video = score?.missions?.firstOrNull {
            it.refId == OasisMissionPolicy.REF_REWARDED_VIDEO
        }
        val rawLimit = score?.limits?.get(OasisMissionPolicy.REF_REWARDED_VIDEO) ?: 0
        val current = if (rawLimit == -1) video?.limit ?: 0 else rawLimit
        val hasAd = video != null && video.limit > 0 && current < video.limit
        return JSONObject().put("hasAd", hasAd).toString()
    }

    @JavascriptInterface
    fun sendScoreAndToken(): String {
        return JSONObject()
            .put("token", tokenProvider())
            .put("score", scoreProvider()?.validScore?.toString() ?: "0")
            .toString()
    }

    @JavascriptInterface
    fun updateScore() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastUpdateAt < 2_000L) return
        lastUpdateAt = now
        refreshRequester()
    }

    @JavascriptInterface
    fun jumpPage(type: Int, json: String?) {
        // 官方 H5 偶尔调用跳转钱包/账单；当前任务页面无需处理。
    }

    @JavascriptInterface
    fun moveAdvertising() {
        // 兼容旧 H5 桥接方法。
    }
}

private fun ensureWebOaid(context: Context): String {
    val prefs = context.getSharedPreferences("oasis_prefs", Context.MODE_PRIVATE)
    val cached = prefs.getString("web_task_oaid", null)?.trim().orEmpty()
    if (cached.isNotEmpty()) return cached
    val generated = UUID.randomUUID().toString().replace("-", "")
    prefs.edit().putString("web_task_oaid", generated).apply()
    return generated
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebTaskScreen(
    mission: ScoreMission,
    user: OasisUser?,
    score: OasisScore?,
    onBack: () -> Unit,
    onScoreUpdated: () -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val currentScore by rememberUpdatedState(score)
    val currentRefresh by rememberUpdatedState(onScoreUpdated)
    val oaid = remember(context) { ensureWebOaid(context) }
    val url = remember(mission.refId, mission.url, user?.id, oaid) {
        OasisWebTask.buildUrl(mission, user?.id.orEmpty(), oaid)
    }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pageError by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableStateOf(0) }

    val handleBack: () -> Unit = {
        val view = webView
        if (view != null && view.canGoBack()) {
            view.goBack()
        } else {
            currentRefresh()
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
                }
            }
            webView = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OasisThemeTokens.palette.groupedBackground)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveFilledIconButton(
                onClick = handleBack,
                modifier = Modifier.size(44.dp),
            ) {
                AdaptiveIcon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    modifier = Modifier.size(20.dp),
                    tint = adaptiveOnSurfaceColor(),
                )
            }
            AdaptiveText(
                text = mission.name.ifBlank { "任务页面" },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val errorMessage = pageError
        if (errorMessage != null) {
            InfoBanner(
                message = errorMessage,
                onClick = {
                    pageError = null
                    reloadTick++
                },
            )
        }
        if (url == null) {
            InfoBanner(message = "该任务缺少官方页面地址")
        } else {
            key(url, reloadTick) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .navigationBarsPadding(),
                factory = { viewContext ->
                    WebView(viewContext).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.allowFileAccess = true
                        settings.allowContentAccess = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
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
                                    pageError = "页面加载失败：${error?.description ?: "网络错误"}，点按重试"
                                }
                            }
                        }
                        addJavascriptInterface(
                            OasisWebScoreBridge(
                                tokenProvider = { session.token.orEmpty() },
                                scoreProvider = { currentScore },
                                refreshRequester = {
                                    Handler(Looper.getMainLooper()).post { currentRefresh() }
                                },
                            ),
                            "harmonyAndroidScore",
                        )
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
