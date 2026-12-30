package uno.skkk.oasis.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveHorizontalDivider
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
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
    val lines = listOf(
        "1. 本应用为非官方客户端，与官方无任何关联。",
        "2. 仅供学习与研究使用，使用产生的后果由用户自行承担。",
        "3. 登录态与偏好仅保存在本机，不会上传至第三方。",
        "4. 请妥善保管账号信息，不要与他人分享。",
        "5. 继续使用即表示您已阅读并同意以上条款。",
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        lines.forEach { line ->
            AdaptiveText(
                text = line,
                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                color = adaptiveOnSurfaceColor(),
            )
        }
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
    AdaptiveCardSurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    ) {
        libraries.forEachIndexed { index, (name, license) ->
            if (index > 0) AdaptiveHorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveText(
                    text = name,
                    modifier = Modifier.weight(1f),
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveOnSurfaceColor(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                AdaptiveText(
                    text = license,
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                    color = adaptiveSecondaryTextColor(),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ComplianceScreen(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(onBack = onBack)
    if (LocalUiMode.current == UiMode.Material) {
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
        val pageBackground = OasisThemeTokens.palette.groupedBackground
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = pageBackground,
            contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
            topBar = {
                LargeFlexibleTopAppBar(
                    title = { Text(text = title) },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(horizontal = 10.dp),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "返回",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = pageBackground,
                        scrolledContainerColor = pageBackground,
                    ),
                    scrollBehavior = scrollBehavior,
                    windowInsets = WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                    ),
                )
            },
        ) { paddingValues ->
            AdaptiveScrollColumn(
                contentPadding = paddingValues,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .navigationBarsPadding(),
                horizontalPadding = 0.dp,
                verticalPadding = 8.dp,
                verticalSpacing = 12.dp,
                content = content,
            )
        }
        return
    }
    val classicContent: @Composable () -> Unit = {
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
                    onClick = onBack,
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
                    text = title,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AdaptiveScrollColumn(
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                verticalPadding = 8.dp,
                verticalSpacing = 12.dp,
                content = content,
            )
        }
    }
    if (LocalUiMode.current == UiMode.Miuix) {
        // Miuix 的 OverlayDropdownPreference / 弹层依赖 MiuixPopupHost，主外壳只覆盖主页面；
        // 二级页需要自己挂载，否则下拉菜单点击无反应。
        Box(modifier = Modifier.fillMaxSize()) {
            classicContent()
            MiuixPopupHost()
        }
    } else {
        classicContent()
    }
}
