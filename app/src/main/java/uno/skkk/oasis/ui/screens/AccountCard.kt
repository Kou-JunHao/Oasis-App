package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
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

/** 设置页顶部/账号页共用的账号卡片；显示头像首字、昵称、手机号与 UID。 */
@Composable
internal fun OasisAccountCard(
    user: OasisUser?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showChevron: Boolean = onClick != null,
) {
    val displayName = user?.name?.takeIf { it.isNotBlank() } ?: "Oasis"
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString()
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
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(OasisThemeTokens.palette.groupedInset),
                contentAlignment = Alignment.Center,
            ) {
                if (initial != null) {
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
