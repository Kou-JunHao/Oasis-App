package uno.skkk.oasis.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCircularProgressIndicator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSurfaceTone
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisLoginState

@Composable
fun LoginScreen(
    state: OasisLoginState,
    onPhoneChange: (String) -> Unit,
    onCaptchaChange: (String) -> Unit,
    onSmsChange: (String) -> Unit,
    onRefreshCaptcha: () -> Unit,
    onRequestSms: () -> Unit,
    onLogin: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveText(
                text = "登录",
                style = adaptiveTitleStyle(MaterialTheme.typography.headlineMedium),
                color = adaptiveOnSurfaceColor(),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
            )
            AdaptiveFilledIconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(40.dp),
            ) {
                AdaptiveIcon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = "设置与更新",
                    modifier = Modifier.size(20.dp),
                    tint = adaptiveOnSurfaceColor(),
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            AppTextField(
                value = state.phone,
                onValueChange = onPhoneChange,
                label = "手机号",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextField(
                    value = state.captchaCode,
                    onValueChange = onCaptchaChange,
                    label = "图形验证码",
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                val captchaBitmap = remember(state.captchaBytes) {
                    state.captchaBytes?.let { bytes ->
                        runCatching {
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                        }.getOrNull()
                    }
                }
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(adaptiveSurfaceColor(AdaptiveSurfaceTone.High))
                        .clickable(onClick = onRefreshCaptcha)
                        .semantics { contentDescription = "图形验证码，点击刷新" },
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        captchaBitmap != null -> Image(
                            bitmap = captchaBitmap,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                        state.captchaLoading -> AdaptiveCircularProgressIndicator(modifier = Modifier.size(22.dp))
                        else -> AdaptiveIcon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = adaptiveOnSurfaceColor(),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppTextField(
                    value = state.smsCode,
                    onValueChange = onSmsChange,
                    label = "短信验证码",
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                AdaptiveButton(
                    onClick = onRequestSms,
                    enabled = !state.sendingSms && state.smsCountdown == 0 && !state.loggingIn,
                    modifier = Modifier.height(56.dp),
                ) {
                    AdaptiveText(
                        text = when {
                            state.smsCountdown > 0 -> "${state.smsCountdown}s"
                            state.sendingSms -> "发送中"
                            else -> "获取验证码"
                        },
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }

            if (state.error != null) {
                Spacer(Modifier.height(12.dp))
                InfoBanner(message = state.error)
            } else if (state.notice != null) {
                Spacer(Modifier.height(12.dp))
                InfoBanner(message = state.notice)
            }

            Spacer(Modifier.height(16.dp))
            AdaptiveButton(
                onClick = onLogin,
                enabled = !state.loggingIn && state.phone.length == 11 && state.smsCode.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                prominent = true,
            ) {
                if (state.loggingIn) {
                    AdaptiveCircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                AdaptiveText(
                    text = if (state.loggingIn) "登录中" else "登录",
                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                    color = LocalContentColor.current,
                )
            }
        }
    }
}
