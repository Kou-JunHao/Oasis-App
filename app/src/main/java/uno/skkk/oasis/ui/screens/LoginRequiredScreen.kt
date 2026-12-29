package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle

@Composable
fun LoginRequiredScreen(onReloadSession: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AdaptiveIcon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = adaptivePrimaryColor(),
        )
        Spacer(Modifier.height(16.dp))
        AdaptiveText(
            text = "需要登录",
            style = adaptiveTitleStyle(MaterialTheme.typography.headlineSmall),
            color = adaptiveOnSurfaceColor(),
        )
        Spacer(Modifier.height(24.dp))
        AdaptiveButton(
            onClick = onReloadSession,
            modifier = Modifier.fillMaxWidth(),
            prominent = true,
        ) {
            AdaptiveIcon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = LocalContentColor.current,
            )
            Spacer(Modifier.size(8.dp))
            AdaptiveText(
                text = "重新读取登录态",
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = LocalContentColor.current,
            )
        }
    }
}
