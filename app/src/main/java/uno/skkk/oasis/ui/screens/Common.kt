package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    AdaptiveText(
        text = text,
        modifier = modifier.padding(horizontal = 4.dp),
        style = adaptiveTitleStyle(MaterialTheme.typography.titleMedium),
        color = adaptiveOnSurfaceColor(),
    )
}

internal fun formatMoney(value: Double): String = "¥" + String.format(Locale.US, "%.2f", value)

internal fun formatDateTime(raw: Long): String {
    if (raw <= 0L) return "时间未知"
    val millis = if (raw < 100_000_000_000L) raw * 1000L else raw
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))
}
