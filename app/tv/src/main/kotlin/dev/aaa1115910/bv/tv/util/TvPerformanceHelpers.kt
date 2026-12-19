package dev.aaa1115910.bv.tv.util

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import java.util.concurrent.ConcurrentHashMap

private val cachedVectorPainters = ConcurrentHashMap<Long, BitmapPainter>()

/**
 * Rasterizes a static vector drawable once per (resId, density) and shares a
 * single [BitmapPainter] across all cards, avoiding per-item Compose VectorPainter
 * offscreen DrawCache textures and RenderTargets inside lazy grids.
 */
@Composable
fun rememberCachedVectorBitmapPainter(@DrawableRes resId: Int): Painter {
    val context = LocalContext.current
    val density = LocalDensity.current
    val densityKey = java.lang.Float.floatToIntBits(density.density)
    val cacheKey = (resId.toLong() shl 32) or (densityKey.toLong() and 0xffffffffL)
    val cached = remember(cacheKey) {
        cachedVectorPainters[cacheKey] ?: ContextCompat.getDrawable(context, resId)?.let { drawable ->
            val width = drawable.intrinsicWidth.coerceAtLeast(1)
            val height = drawable.intrinsicHeight.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, width, height)
            drawable.draw(canvas)
            val painter = BitmapPainter(bitmap.asImageBitmap())
            cachedVectorPainters.putIfAbsent(cacheKey, painter) ?: painter
        }
    }
    return cached ?: painterResource(id = resId)
}
