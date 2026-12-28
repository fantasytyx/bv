package dev.aaa1115910.bv.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent

/**
 * 弹窗最外层图层的失效句柄：让弹窗内部任意重组作用域都能触发外层图层重绘。
 */
@Stable
class DialogDrawInvalidation internal constructor() {
    internal var version by mutableLongStateOf(0L)
        private set

    fun invalidate() {
        version++
    }
}

private val LocalDialogDrawInvalidation = staticCompositionLocalOf<DialogDrawInvalidation?> { null }

@Composable
fun rememberDialogDrawInvalidation(): DialogDrawInvalidation =
    remember { DialogDrawInvalidation() }

/**
 * 把 [invalidation] 挂到弹窗最外层（嵌套 GraphicsLayer 之外）的 modifier 上：
 * 自身每次重组、以及弹窗内部通过 [invalidateDrawOnRecompose] 触发的失效都会令外层图层重绘。
 */
@Composable
fun Modifier.observeDialogDrawInvalidation(invalidation: DialogDrawInvalidation): Modifier {
    SideEffect { invalidation.invalidate() }
    return drawWithContent {
        // 在绘制阶段读取，状态变化时 Compose 会令所属图层失效
        if (invalidation.version == Long.MIN_VALUE) return@drawWithContent
        drawContent()
    }
}

/**
 * 为弹窗内容提供 [invalidation]，需配合 [observeDialogDrawInvalidation] 使用。
 */
@Composable
fun ProvideDialogDrawInvalidation(
    invalidation: DialogDrawInvalidation,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDialogDrawInvalidation provides invalidation, content = content)
}

/**
 * 每次重组后让所在图层失效并重绘。
 *
 * 部分电视（如 Android 14 的小米电视）在 Dialog 内存在嵌套 GraphicsLayer（如 Material3
 * Surface 的 clip(shape)）时，仅内层图层失效不会刷新窗口画面；把本 Modifier 放在嵌套图层
 * 之外的内容根节点上（如 TvAlertDialog 的 modifier、Dialog 内 Surface 的 modifier），
 * 重组后主动令外层图层失效即可让弹窗内容正常刷新。
 *
 * 放在 [ProvideDialogDrawInvalidation] 包裹的弹窗内容里时，即使状态只在该内容自身的重组
 * 作用域内读取（例如弹窗内部 `remember` 的状态），也会通过失效句柄令弹窗外层图层失效。
 */
@Composable
fun Modifier.invalidateDrawOnRecompose(): Modifier {
    val dialogInvalidation = LocalDialogDrawInvalidation.current
    var version by remember { mutableLongStateOf(0L) }
    SideEffect {
        version++
        dialogInvalidation?.invalidate()
    }
    return drawWithContent {
        // 在绘制阶段读取，状态变化时 Compose 会令所属图层失效
        if (version == Long.MIN_VALUE) return@drawWithContent
        drawContent()
    }
}
