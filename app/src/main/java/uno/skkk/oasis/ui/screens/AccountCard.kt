package uno.skkk.oasis.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisUser
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object OasisAvatarCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun get(url: String): ImageBitmap? = cache[url]

    fun put(url: String, bitmap: ImageBitmap) {
        if (cache.size >= 32) cache.clear()
        cache[url] = bitmap
    }
}

@Composable
internal fun rememberAvatarBitmap(url: String?): ImageBitmap? {
    val safeUrl = url?.trim()?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
    var bitmap by remember(safeUrl) { mutableStateOf(safeUrl?.let(OasisAvatarCache::get)) }
    LaunchedEffect(safeUrl) {
        if (safeUrl == null) {
            bitmap = null
            return@LaunchedEffect
        }
        if (bitmap != null) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(safeUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Oasis/3.0")
                }
                connection.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
        if (loaded != null) {
            OasisAvatarCache.put(safeUrl, loaded)
            bitmap = loaded
        }
    }
    return bitmap
}

/** 账号头像：优先显示官方 img 网络头像，失败/为空时回退到昵称首字。 */
@Composable
internal fun OasisAvatar(
    user: OasisUser?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val displayName = user?.name?.takeIf { it.isNotBlank() } ?: "Oasis"
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString()
    val bitmap = rememberAvatarBitmap(user?.avatar)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(OasisThemeTokens.palette.groupedInset),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "头像",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else if (initial != null) {
            AdaptiveText(
                text = initial,
                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                color = adaptivePrimaryColor(),
                maxLines = 1,
            )
        } else {
            AdaptiveIcon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = adaptivePrimaryColor(),
            )
        }
    }
}

/** 设置页顶部/账号页共用的账号卡片；显示头像首字、昵称、手机号与 UID。 */
@Composable
internal fun OasisAccountCard(
    user: OasisUser?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showChevron: Boolean = onClick != null,
) {
    val displayName = user?.name?.takeIf { it.isNotBlank() } ?: "Oasis"
    val details = listOfNotNull(
        user?.phone?.takeIf { it.isNotBlank() },
        user?.id?.takeIf { it.isNotBlank() }?.let { "UID $it" },
    ).joinToString(" · ").ifBlank { "未读取到账号信息" }

    OasisPanel(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OasisAvatar(user = user, size = 52.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                AdaptiveText(
                    text = displayName,
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AdaptiveText(
                    text = details,
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (showChevron) {
                AdaptiveIcon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "打开账号与安全",
                    modifier = Modifier.size(20.dp),
                    tint = adaptiveSecondaryTextColor(),
                )
            }
        }
    }
}
