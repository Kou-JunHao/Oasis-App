package uno.skkk.oasis.ui.screens

import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.text.KeyboardOptions
import com.alipay.sdk.app.OpenAuthTask
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoiceButtonGroup
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisAgreementChannel
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisApiException
import uno.skkk.oasis.data.OasisCollectionInfo
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.data.agreementTypeLabel
import java.net.URLDecoder
import kotlin.random.Random

internal fun maskCollectionAccount(label: String): String {
    val value = label.trim()
    if (value.length <= 7) return value
    return value.take(3) + "****" + value.takeLast(4)
}

@Composable
internal fun AgreementDialog(
    state: OasisUiState,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    val handler = remember { Handler(Looper.getMainLooper()) }
    val uriHandler = LocalUriHandler.current
    val wallets: List<OasisWallet> = remember(state.wallets, state.wallet) {
        state.wallets.filter { it.endpointId.isNotBlank() }.ifEmpty { listOfNotNull(state.wallet) }
    }
    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedWallet = wallets.getOrNull(selectedIndex.coerceIn(0, (wallets.size - 1).coerceAtLeast(0)))
    var channels by remember(selectedWallet?.endpointId) { mutableStateOf<List<OasisAgreementChannel>?>(null) }
    var loading by remember { mutableStateOf(false) }
    var signing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var confirmUnsign by remember { mutableStateOf(false) }

    LaunchedEffect(selectedWallet?.endpointId) {
        val endpointId = selectedWallet?.endpointId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) {
            runCatching { api.fetchAgreementChannels(endpointId) }
        }
        channels = result.getOrNull()
        if (result.isFailure) {
            error = "查询签约渠道失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
        }
        loading = false
    }

    Dialog(onDismissRequest = { if (!signing) onDismiss() }) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                AdaptiveText(
                    text = "免密支付签约",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(6.dp))
                AdaptiveText(
                    text = "通过官方 pga 渠道签约免密扣款协议，签约在对应支付 App 内完成。",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
                if (wallets.size > 1) {
                    Spacer(Modifier.height(12.dp))
                    AdaptiveText(
                        text = "选择水卡 / 商户",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.labelMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                    Spacer(Modifier.height(6.dp))
                    AdaptiveSingleChoiceButtonGroup(
                        labels = wallets.map { it.name.ifBlank { it.endpointId.takeLast(6) } },
                        selectedIndex = selectedIndex.coerceIn(0, wallets.lastIndex),
                        onSelectedIndexChange = { selectedIndex = it },
                    )
                } else if (selectedWallet != null) {
                    Spacer(Modifier.height(10.dp))
                    AdaptiveText(
                        text = "商户：${selectedWallet.name.ifBlank { selectedWallet.endpointId }}",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
                error?.let {
                    Spacer(Modifier.height(10.dp))
                    InfoBanner(message = it)
                }
                message?.let {
                    Spacer(Modifier.height(10.dp))
                    InfoBanner(message = it)
                }
                Spacer(Modifier.height(12.dp))
                val loaded = channels
                val alipay = loaded?.firstOrNull { it.type == 20 }
                if (loading) {
                    AdaptiveText(
                        text = "正在查询官方签约渠道…",
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                } else if (loaded != null) {
                    if (loaded.isEmpty()) {
                        AdaptiveText(
                            text = "官方未返回可用签约渠道",
                            style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                            color = adaptiveSecondaryTextColor(),
                        )
                    } else {
                        loaded.forEach { channel ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AdaptiveIcon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = adaptivePrimaryColor(),
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    AdaptiveText(
                                        text = "${channel.name}（${channel.type}）",
                                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                                        color = adaptiveOnSurfaceColor(),
                                    )
                                    if (channel.description.isNotBlank()) {
                                        AdaptiveText(
                                            text = channel.description,
                                            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                            color = adaptiveSecondaryTextColor(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                AdaptiveButton(
                    onClick = {
                        val endpointId = selectedWallet?.endpointId
                        if (endpointId.isNullOrBlank() || signing) return@AdaptiveButton
                        signing = true
                        error = null
                        message = null
                        Thread {
                            val result = runCatching {
                                val signData = api.requestAgreementSign(endpointId, 20)
                                if (signData.sign.isBlank()) {
                                    throw OasisApiException("官方未返回签约参数")
                                }
                                val activity = context.findActivity()
                                    ?: throw OasisApiException("无法启动支付宝")
                                val decoded = URLDecoder.decode(signData.sign, "UTF-8")
                                val callback = object : OpenAuthTask.Callback {
                                    override fun onResult(resultCode: Int, memo: String?, bundle: Bundle?) {
                                        handler.post {
                                            signing = false
                                            if (resultCode == OpenAuthTask.OK) {
                                                message = "支付宝免密签约成功"
                                                onMessage("支付宝免密签约成功")
                                            } else {
                                                error = memo?.takeIf { it.isNotBlank() }
                                                    ?: "签约未完成（结果码 $resultCode）"
                                            }
                                        }
                                    }
                                }
                                handler.post {
                                    try {
                                        OpenAuthTask(activity).execute(
                                            "ilife798",
                                            OpenAuthTask.BizType.Deduct,
                                            mapOf("sign_params" to decoded),
                                            callback,
                                            true,
                                        )
                                    } catch (t: Throwable) {
                                        signing = false
                                        error = "启动支付宝签约失败：${t.message ?: "未知错误"}"
                                    }
                                }
                            }
                            if (result.isFailure) {
                                handler.post {
                                    signing = false
                                    error = result.exceptionOrNull()?.message ?: "发起签约失败"
                                }
                            }
                        }.start()
                    },
                    enabled = alipay != null && !loading && !signing,
                    prominent = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = if (signing) "正在发起签约…" else "支付宝免密签约",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.height(8.dp))
                AdaptiveButton(
                    onClick = { confirmUnsign = true },
                    enabled = !signing,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = "解除免密签约",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.height(8.dp))
                AdaptiveButton(
                    onClick = { uriHandler.openUri("https://cloud.hnkzy.com/h5/html/unsign.html") },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = "查看解约须知",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    AdaptiveButton(onClick = onDismiss, enabled = !signing) {
                        AdaptiveText(
                            text = "关闭",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }

    if (confirmUnsign) {
        Dialog(onDismissRequest = { confirmUnsign = false }) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "解除免密签约",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "确认解除当前账号的免密支付签约？解约后可能需要重新签约才能免密扣款，详见《解约须知》。",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    AdaptiveButton(onClick = { confirmUnsign = false }) {
                        AdaptiveText(
                            text = "取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    AdaptiveButton(
                        onClick = {
                            confirmUnsign = false
                            signing = true
                            error = null
                            message = null
                            Thread {
                                val result = runCatching { api.unsignAgreement() }
                                handler.post {
                                    signing = false
                                    if (result.isSuccess) {
                                        message = "已解除免密签约"
                                        onMessage("已解除免密签约")
                                    } else {
                                        error = "解约失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
                                    }
                                }
                            }.start()
                        },
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "确认解约",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CollectionInfoDialog(
    state: OasisUiState,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    val scope = rememberCoroutineScope()
    val info = state.user?.collectionInfo
    var name by remember(info) { mutableStateOf("") }
    var account by remember(info) { mutableStateOf("") }
    var captchaText by remember { mutableStateOf("") }
    var smsCode by remember { mutableStateOf("") }
    var seed by remember { mutableDoubleStateOf(Random.nextDouble()) }
    var captchaBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var captchaReload by remember { mutableIntStateOf(0) }
    var sendingSms by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(seed, captchaReload) {
        val bytes = withContext(Dispatchers.IO) {
            runCatching { api.fetchCaptcha(seed, System.currentTimeMillis()) }.getOrNull()
        }
        captchaBitmap = bytes?.let {
            runCatching { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull()
        }
    }

    Dialog(onDismissRequest = { if (!saving && !sendingSms) onDismiss() }) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                AdaptiveText(
                    text = "收款信息",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                if (info == null) {
                    AdaptiveText(
                        text = "未读取到官方收款账户信息（acc/view-info 的 cas 为空）。",
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        AdaptiveButton(onClick = onDismiss) {
                            AdaptiveText(
                                text = "关闭",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                    return@Column
                }
                AdaptiveText(
                    text = "当前方式：${info.paymentMethodLabel()} · 状态 ${info.status}",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveOnSurfaceColor(),
                )
                AdaptiveText(
                    text = "当前收款账号：${maskCollectionAccount(info.accountLabel())}${if (info.pkName.isNotBlank()) " · ${info.pkName}" else ""}",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
                error?.let {
                    Spacer(Modifier.height(10.dp))
                    InfoBanner(message = it)
                }
                message?.let {
                    Spacer(Modifier.height(10.dp))
                    InfoBanner(message = it)
                }
                if (info.isAlipay) {
                    Spacer(Modifier.height(12.dp))
                    AdaptiveText(
                        text = "修改支付宝收款账户需要图形验证码 + 短信验证码；不修改的字段留空即可。",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                    )
                    Spacer(Modifier.height(10.dp))
                    AppTextField(
                        value = name,
                        onValueChange = { name = it.take(30) },
                        label = "姓名（留空保持不变）",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    AppTextField(
                        value = account,
                        onValueChange = { account = it.take(50) },
                        label = "支付宝账号（留空保持不变）",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { captchaReload++ }
                                .padding(2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val bitmap = captchaBitmap
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = "图形验证码",
                                    modifier = Modifier.fillMaxWidth(),
                                    contentScale = ContentScale.Fit,
                                )
                            } else {
                                AdaptiveText(
                                    text = "点击加载验证码",
                                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                    color = adaptiveSecondaryTextColor(),
                                )
                            }
                        }
                        AppTextField(
                            value = captchaText,
                            onValueChange = { captchaText = it.trim().take(8) },
                            label = "图形验证码",
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        AdaptiveButton(
                            onClick = {
                                if (sendingSms) return@AdaptiveButton
                                if (captchaText.isBlank()) {
                                    error = "请先输入图形验证码"
                                    return@AdaptiveButton
                                }
                                sendingSms = true
                                error = null
                                message = null
                                scope.launch {
                                    val result = withContext(Dispatchers.IO) {
                                        runCatching { api.sendCollectionSmsCode(seed, captchaText) }
                                    }
                                    sendingSms = false
                                    if (result.isSuccess) {
                                        message = "验证码已发送"
                                        captchaText = ""
                                        seed = Random.nextDouble()
                                        captchaReload++
                                    } else {
                                        error = "发送验证码失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
                                    }
                                }
                            },
                            enabled = !sendingSms && captchaText.isNotBlank() && !saving,
                        ) {
                            AdaptiveText(
                                text = if (sendingSms) "发送中…" else "获取验证码",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    AppTextField(
                        value = smsCode,
                        onValueChange = { smsCode = it.filter(Char::isDigit).take(8) },
                        label = "短信验证码",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    AdaptiveText(
                        text = "当前收款方式为${info.paymentMethodLabel()}；App 内暂只支持修改支付宝收款账户，其他收款方式请在官方 App 中调整。",
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    AdaptiveButton(
                        onClick = onDismiss,
                        enabled = !saving && !sendingSms,
                    ) {
                        AdaptiveText(
                            text = "取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    if (info.isAlipay) {
                        Spacer(Modifier.width(8.dp))
                        AdaptiveButton(
                            onClick = {
                                if (saving || smsCode.isBlank()) return@AdaptiveButton
                                val updated = info.copy(
                                    pkName = name.trim().ifBlank { info.pkName },
                                    pkPn = account.trim().ifBlank { info.pkPn },
                                )
                                saving = true
                                error = null
                                message = null
                                scope.launch {
                                    val result = withContext(Dispatchers.IO) {
                                        runCatching { api.updateCollectionInfo(smsCode, updated) }
                                    }
                                    saving = false
                                    if (result.isSuccess) {
                                        message = "收款信息已保存"
                                        onMessage("收款信息已保存")
                                    } else {
                                        error = "保存收款信息失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
                                    }
                                }
                            },
                            enabled = !saving && !sendingSms && smsCode.isNotBlank(),
                            prominent = true,
                        ) {
                            AdaptiveText(
                                text = if (saving) "保存中…" else "保存",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                }
            }
        }
    }
}
