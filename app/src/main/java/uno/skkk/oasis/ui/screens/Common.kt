package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveHorizontalDivider
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveInteractiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveLabelChip
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    AdaptiveText(
        text = text,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
        color = adaptiveOnSurfaceColor(),
    )
}

/** 与 DuckDetector 的 DuckPanel 同源：使用各风格原生卡片表面与分组表面色。 */
@Composable
internal fun OasisPanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    AdaptiveInteractiveCardSurface(
        modifier = modifier,
        onClick = onClick,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
        materialShape = MaterialTheme.shapes.large,
        materialContainerColor = OasisThemeTokens.palette.groupedSurface,
        content = content,
    )
}

@Composable
internal fun OasisRowDivider(startInset: Int = 68) {
    AdaptiveHorizontalDivider(
        modifier = Modifier.padding(start = startInset.dp),
        materialColor = OasisThemeTokens.palette.separator,
        miuixColor = OasisThemeTokens.palette.separator,
    )
}

@Composable
internal fun CompactSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    OasisPanel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveIcon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = adaptiveSecondaryTextColor(),
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 13.dp)
                    .semantics { contentDescription = placeholder },
                singleLine = true,
                textStyle = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge).copy(
                    color = adaptiveOnSurfaceColor(),
                ),
                cursorBrush = SolidColor(adaptivePrimaryColor()),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search,
                ),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            AdaptiveText(
                                text = placeholder,
                                style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                                color = adaptiveSecondaryTextColor(),
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "清除",
                        modifier = Modifier.size(18.dp),
                        tint = adaptiveSecondaryTextColor(),
                    )
                }
            }
        }
    }
}

@Composable
internal fun StatusChip(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    AdaptiveLabelChip(label = label, modifier = modifier, contentColor = color)
}

@Composable
internal fun OasisActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconRes: Int? = null,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconTint: androidx.compose.ui.graphics.Color = adaptivePrimaryColor(),
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            when {
                iconRes != null -> Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                icon != null -> AdaptiveIcon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = iconTint,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = title,
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.size(2.dp))
                AdaptiveText(
                    text = subtitle,
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

internal fun formatMoney(value: Double): String = "¥" + String.format(Locale.US, "%.2f", value)

internal fun formatDateTime(raw: Long): String {
    if (raw <= 0L) return "时间未知"
    val millis = if (raw < 100_000_000_000L) raw * 1000L else raw
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))
}
