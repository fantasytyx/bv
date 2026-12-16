package dev.aaa1115910.bv.tv.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface

/**
 * 列表卡片的统一聚焦样式：描边 + 内边距 + 内容区反色，不放大。
 *
 * 描边占有一半宽度在内侧，[ContentPadding] 需要比描边的一半更宽，露出的部分即
 * 描边与内容之间的间隙（显示列表背景）。反色背景只铺在内容区，不铺到间隙里。
 */
object CardFocusDefaults {
    val BorderWidth = 2.dp
    val ContentPadding = BorderWidth / 2 + 2.dp
    val Scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f)
}

@Composable
fun CardFocusSurface(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onFocus: () -> Unit = {},
    /** 仅用于预览：没有真实焦点时也绘制聚焦态 */
    initialFocus: Boolean = false,
    containerColor: Color = Color.Transparent,
    unfocusedBorderColor: Color? = null,
    tonalElevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val showFocusState = initialFocus || focused || pressed
    val inverseContainerColor = MaterialTheme.colorScheme.inverseSurface
    val inverseContentColor = MaterialTheme.colorScheme.inverseOnSurface
    val shape = MaterialTheme.shapes.medium

    Surface(
        modifier = modifier.onFocusChanged { if (it.isFocused) onFocus() },
        onClick = onClick,
        onLongClick = onLongClick,
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            focusedContainerColor = Color.Transparent,
            focusedContentColor = inverseContentColor,
            pressedContainerColor = Color.Transparent,
            pressedContentColor = inverseContentColor
        ),
        tonalElevation = tonalElevation,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        scale = CardFocusDefaults.Scale,
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(CardFocusDefaults.BorderWidth, unfocusedBorderColor ?: Color.Transparent),
                shape = shape
            ),
            focusedBorder = Border(
                border = BorderStroke(CardFocusDefaults.BorderWidth, MaterialTheme.colorScheme.border),
                shape = shape
            )
        ),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .padding(CardFocusDefaults.ContentPadding)
                .then(
                    if (showFocusState) {
                        Modifier.background(inverseContainerColor, shape)
                    } else {
                        Modifier
                    }
                )
        ) {
            if (initialFocus) {
                CompositionLocalProvider(LocalContentColor provides inverseContentColor) {
                    content()
                }
            } else {
                content()
            }
        }
    }
}
