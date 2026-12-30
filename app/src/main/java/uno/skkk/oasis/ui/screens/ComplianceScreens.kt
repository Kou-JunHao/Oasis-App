package uno.skkk.oasis.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveDetailSectionTitle
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveInsetTextPanel
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveTextRowsCard
import io.github.xiaotong6666.uihelper.adaptive.DetailTextRow
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import io.github.xiaotong6666.uihelper.chrome.DetailPageHost
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.MiuixPopupHost
import kotlinx.coroutines.delay
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun DisclaimerGate(onAccept: () -> Unit) {
    var secondsLeft by remember { mutableIntStateOf(5) }
    BackHandler(enabled = true) { }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1_000)
            secondsLeft = (secondsLeft - 1).coerceAtLeast(0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OasisThemeTokens.palette.groupedBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            AdaptiveText(
                text = "免责声明",
                style = adaptiveTitleStyle(MaterialTheme.typography.headlineMedium),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(16.dp))
            DisclaimerBody()
        }
        AdaptiveButton(
            onClick = onAccept,
            enabled = secondsLeft <= 0,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            prominent = true,
        ) {
            AdaptiveText(
                text = if (secondsLeft > 0) "同意并继续 ($secondsLeft)" else "同意并继续",
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = LocalContentColor.current,
            )
        }
    }
}

@Composable
fun DisclaimerBody() {
    val text = listOf(
        "1. 本应用为非官方客户端，与官方无任何关联。",
        "2. 仅供学习与研究使用，使用产生的后果由用户自行承担。",
        "3. 登录态与偏好仅保存在本机，不会上传至第三方。",
        "4. 请妥善保管账号信息，不要与他人分享。",
        "5. 继续使用即表示您已阅读并同意以上条款。",
    ).joinToString("\n\n")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AdaptiveDetailSectionTitle("使用条款")
        AdaptiveInsetTextPanel(text = text)
    }
}

@Composable
fun LicensesBody() {
    val libraries = listOf(
        "Material 3 / Jetpack Compose" to "Apache-2.0",
        "Miuix KMP" to "Apache-2.0",
        "Compose Fluent" to "Apache-2.0",
        "Glasmio" to "Apache-2.0",
        "uihelper" to "Apache-2.0",
        "DuckDetector 主题（派生）" to "Apache-2.0",
        "material-kolor" to "MIT / Apache-2.0",
        "OkHttp / Gson" to "Apache-2.0",
        "Kotlin / Coroutines" to "Apache-2.0",
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AdaptiveDetailSectionTitle("第三方组件")
        AdaptiveTextRowsCard(
            rows = libraries.map { (name, license) ->
                DetailTextRow(title = name, summary = license)
            },
        )
    }
}

@Composable
fun ComplianceScreen(
    title: String,
    onBack: () -> Unit,
    horizontalPadding: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val page: @Composable () -> Unit = {
        DetailPageHost(
            title = title,
            onBack = onBack,
        ) { paddingValues, scrollModifier ->
            val effectiveHorizontalPadding = horizontalPadding ?: when (LocalUiMode.current) {
                UiMode.Material -> 0.dp
                UiMode.Miuix, UiMode.Fluent, UiMode.Glasmio -> 16.dp
            }
            AdaptiveScrollColumn(
                contentPadding = paddingValues,
                modifier = Modifier
                    .fillMaxSize()
                    .then(scrollModifier),
                horizontalPadding = effectiveHorizontalPadding,
                verticalPadding = 8.dp,
                verticalSpacing = 12.dp,
                content = content,
            )
        }
    }
    OasisPredictiveBackContainer(
        enabled = true,
        onBack = onBack,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (LocalUiMode.current == UiMode.Miuix) {
            // Miuix 的 OverlayDropdownPreference / 弹层依赖 MiuixPopupHost，主外壳只覆盖主页面；
            // 二级页需要自己挂载，否则下拉菜单点击无反应。
            Box(modifier = Modifier.fillMaxSize()) {
                page()
                MiuixPopupHost()
            }
        } else {
            page()
        }
    }
}
