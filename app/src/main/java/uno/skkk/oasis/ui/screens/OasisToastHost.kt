package uno.skkk.oasis.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import kotlinx.coroutines.delay

/**
 * 浮层 Toast：不参与页面布局、不会挤动内容，自动消失，也不抢占返回键和触摸。
 */
@Composable
fun OasisToastHost(
    message: String?,
    onDismiss: () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    var displayed by remember { mutableStateOf<String?>(null) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(message) {
        if (message.isNullOrBlank()) {
            visible = false
            return@LaunchedEffect
        }
        displayed = message
        visible = true
        delay(2400)
        visible = false
        delay(180)
        currentOnDismiss()
    }

    val text = displayed ?: return
    Popup(
        alignment = Alignment.BottomCenter,
        properties = PopupProperties(
            focusable = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(160)),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 96.dp),
                contentAlignment = Alignment.Center,
            ) {
                AdaptiveCardSurface(
                    modifier = Modifier.widthIn(max = 420.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    AdaptiveText(
                        text = text,
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveOnSurfaceColor(),
                    )
                }
            }
        }
    }
}
