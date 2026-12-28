package dev.aaa1115910.bv.util

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.ShapeDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme

/**
 * 获取到焦点时显示白色边框
 */
fun Modifier.focusedBorder(
    shape: Shape = ShapeDefaults.Large,
    animate: Boolean = false
): Modifier = composed {
    var hasFocus by remember { mutableStateOf(false) }

    val borderColor = if (hasFocus) {
        if (animate) {
            val infiniteTransition = rememberInfiniteTransition(label = "infinite border color transition")
            val animatedColor by infiniteTransition.animateColor(
                initialValue = MaterialTheme.colorScheme.border.copy(alpha = 1f),
                targetValue = MaterialTheme.colorScheme.border.copy(alpha = 0.1f),
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "focused border animate color"
            )
            animatedColor
        } else {
            MaterialTheme.colorScheme.border
        }
    } else {
        Color.Transparent
    }

    onFocusChanged { hasFocus = it.hasFocus }
        .border(
            width = 3.dp,
            color = borderColor,
            shape = shape
        )
}

/**
 * 获取到焦点时显示 [border]，边框按 [inset] 绘制在内容外侧
 */
fun Modifier.focusedBorder(
    border: BorderStroke,
    shape: Shape = ShapeDefaults.Large,
    inset: Dp = 0.dp
): Modifier = composed {
    var hasFocus by remember { mutableStateOf(false) }

    onFocusChanged { hasFocus = it.hasFocus }
        .drawWithCache {
            val insetPx = inset.toPx()
            val outline = shape.createOutline(
                size = Size(size.width + insetPx * 2, size.height + insetPx * 2),
                layoutDirection = layoutDirection,
                density = this
            )
            val stroke = Stroke(width = border.width.toPx())
            onDrawWithContent {
                drawContent()
                if (!hasFocus) return@onDrawWithContent
                translate(left = -insetPx, top = -insetPx) {
                    drawOutline(outline, border.brush, style = stroke)
                }
            }
        }
}

/**
 * 在没有获取到焦点的时候缩小，以便在获取到焦点的时候“放大”
 */
fun Modifier.focusedScale(
    scale: Float = 0.9f
): Modifier = composed {
    var hasFocus by remember { mutableStateOf(false) }
    val scaleValue by animateFloatAsState(
        targetValue = if (hasFocus) 1f else scale,
        label = "focused scale"
    )

    onFocusChanged { hasFocus = it.hasFocus }
        .scale(scaleValue)
}

/**
 * 延迟处理焦点变化的Modifier扩展函数
 * 
 * @param delayTime 延迟时间（毫秒）
 * @param action 延迟后要执行的操作
 */
fun Modifier.onDelayFocusChanged(
    delayTime: Long = 200L,
    action: (FocusState) -> Unit
) = composed {
    val scope = rememberCoroutineScope()
    val debouncer = rememberDebouncer<FocusState>(delayTime)
    
    onFocusChanged { focusState ->
        debouncer.debounce(scope, focusState, action)
    }
}
