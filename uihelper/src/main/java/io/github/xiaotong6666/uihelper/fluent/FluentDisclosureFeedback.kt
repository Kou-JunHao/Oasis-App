package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme

/** Adds keyboard focus feedback and platform disclosure actions to an existing clickable header. */
@Composable
fun Modifier.fluentDisclosureFeedback(
    interactionSource: InteractionSource,
    expanded: Boolean,
    onToggle: () -> Unit,
): Modifier {
    val focused by interactionSource.collectIsFocusedAsState()
    val showFocus = focused && LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val focusStroke = FluentTheme.colors.stroke.focus
    val focusModifier = if (showFocus) {
        Modifier.drawWithCache {
            // Keep both Fluent focus strokes inside the row so a rounded parent cannot clip them.
            val edge = 1.dp.toPx()
            val outerWidth = 2.dp.toPx()
            val innerWidth = 1.dp.toPx()
            val outside = edge + outerWidth / 2f
            val inside = edge + outerWidth + innerWidth / 2f
            onDrawWithContent {
                drawContent()
                if (size.minDimension > inside * 2f) {
                    drawRoundRect(
                        color = focusStroke.outer,
                        topLeft = Offset(outside, outside),
                        size = Size(size.width - outside * 2f, size.height - outside * 2f),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                        style = Stroke(outerWidth),
                    )
                    drawRoundRect(
                        color = focusStroke.inner,
                        topLeft = Offset(inside, inside),
                        size = Size(size.width - inside * 2f, size.height - inside * 2f),
                        cornerRadius = CornerRadius(2.5.dp.toPx()),
                        style = Stroke(innerWidth),
                    )
                }
            }
        }
    } else {
        Modifier
    }
    return then(focusModifier).semantics {
        val toggle = {
            onToggle()
            true
        }
        if (expanded) collapse(action = toggle) else expand(action = toggle)
    }
}
