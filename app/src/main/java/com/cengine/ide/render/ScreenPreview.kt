package com.cengine.ide.render

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cengine.ide.model.UiNode
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TIME_PLACEHOLDER = "{time}"
private const val DEFAULT_CLOCK_FORMAT = "HH:mm"

@Composable
fun ScreenPreview(
    screen: UiNode,
    modifier: Modifier = Modifier,
    background: Color? = Color(0xFF101318),
    onAction: (String) -> Unit = {},
) {
    val now = rememberNowMillis()
    val styled = if (background != null) modifier.background(background) else modifier
    Column(
        modifier = styled.safeDrawingPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        screen.children.forEach { child -> RenderNode(child, now, onAction) }
    }
}

@Composable
private fun RenderNode(node: UiNode, now: Long, onAction: (String) -> Unit) {
    val modifier = node.layoutModifier()
    when (node.tag) {
        "Text" -> Text(
            text = node.attributes["value"].orEmpty()
                .replace(TIME_PLACEHOLDER, formatTime(DEFAULT_CLOCK_FORMAT, now)),
            modifier = modifier,
            color = node.attributes.color("color", Color.White),
            fontSize = node.attributes.spValue("size") ?: TextUnit.Unspecified,
        )
        "Clock" -> Text(
            text = formatTime(node.attributes["format"] ?: DEFAULT_CLOCK_FORMAT, now),
            modifier = modifier,
            color = node.attributes.color("color", Color.White),
            fontSize = node.attributes.spValue("size") ?: TextUnit.Unspecified,
        )
        "Button" -> Button(
            onClick = { node.attributes["onClick"]?.let { action -> onAction(action) } },
            modifier = modifier,
        ) {
            Text(node.attributes["text"].orEmpty())
        }
        "Row" -> Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            node.children.forEach { child -> RenderNode(child, now, onAction) }
        }
        "Column" -> Column(modifier = modifier) {
            node.children.forEach { child -> RenderNode(child, now, onAction) }
        }
    }
}

@Composable
private fun rememberNowMillis(): Long {
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    return now
}

private fun formatTime(pattern: String, millis: Long): String =
    runCatching { SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis)) }
        .getOrDefault("--:--")

private fun UiNode.layoutModifier(): Modifier {
    var modifier: Modifier = Modifier
    attributes["width"]?.let { width ->
        modifier = if (width.endsWith("%")) {
            modifier.fillMaxWidth((width.removeSuffix("%").toFloatOrNull() ?: 100f) / 100f)
        } else {
            attributes.dpValue("width")?.let { modifier.width(it) } ?: modifier
        }
    }
    attributes.dpValue("height")?.let { modifier = modifier.height(it) }
    modifier = modifier.padding(
        start = attributes.dpValue("marginLeft") ?: 0.dp,
        top = attributes.dpValue("marginTop") ?: 0.dp,
        end = attributes.dpValue("marginRight") ?: 0.dp,
        bottom = attributes.dpValue("marginBottom") ?: 0.dp,
    )
    attributes.dpValue("padding")?.let { modifier = modifier.padding(it) }
    return modifier
}

private fun Map<String, String>.dpValue(key: String): Dp? =
    this[key]?.removeSuffix("dp")?.toFloatOrNull()?.dp

private fun Map<String, String>.spValue(key: String): TextUnit? =
    this[key]?.removeSuffix("sp")?.toFloatOrNull()?.sp

private fun Map<String, String>.color(key: String, fallback: Color): Color =
    this[key]?.let { value ->
        runCatching { Color(android.graphics.Color.parseColor(value)) }.getOrNull()
    } ?: fallback
