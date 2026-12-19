package dev.aaa1115910.bv.tv.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.ContextCompat
import java.util.concurrent.ConcurrentHashMap

private val cachedTintedVectorBitmaps = ConcurrentHashMap<String, Bitmap>()
private val cachedCornerMasks = ConcurrentHashMap<Long, Array<Bitmap>>()

/**
 * Rasterizes a static vector drawable once per (resId, density, tintArgb) into a
 * pre-tinted [Bitmap] for zero-overhead native Canvas drawing inside video cards.
 */
@Composable
fun rememberCachedTintedVectorBitmap(@DrawableRes resId: Int, tintArgb: Int): Bitmap? {
    val context = LocalContext.current
    val density = LocalDensity.current
    val densityBits = java.lang.Float.floatToIntBits(density.density)
    val key = "$resId:$densityBits:$tintArgb"
    return remember(key) {
        cachedTintedVectorBitmaps[key] ?: ContextCompat.getDrawable(context, resId)?.mutate()?.let { drawable ->
            val width = drawable.intrinsicWidth.coerceAtLeast(1)
            val height = drawable.intrinsicHeight.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.colorFilter = PorterDuffColorFilter(tintArgb, PorterDuff.Mode.SRC_IN)
            drawable.setBounds(0, 0, width, height)
            drawable.draw(canvas)
            cachedTintedVectorBitmaps.putIfAbsent(key, bitmap) ?: bitmap
        }
    }
}

/**
 * Returns 4 pre-baked anti-aliased inverse-corner [Bitmap] masks (TL, TR, BL, BR)
 * in [bgColorArgb] so unfocused card covers achieve crisp rounded corners while keeping
 * zero-copy HardwareBitmaps and avoiding per-card GPU clipRRect RenderNodes.
 */
fun getRoundedCornerMaskBitmaps(radiusPx: Int, bgColorArgb: Int): Array<Bitmap> {
    val r = radiusPx.coerceAtLeast(1)
    val key = (r.toLong() shl 32) or (bgColorArgb.toLong() and 0xffffffffL)
    cachedCornerMasks[key]?.let { return it }

    val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }
    val rf = r.toFloat()
    val centers = arrayOf(
        rf to rf,
        0f to rf,
        rf to 0f,
        0f to 0f
    )
    val masks = Array(4) { i ->
        val bmp = Bitmap.createBitmap(r, r, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(bgColorArgb)
        val (cx, cy) = centers[i]
        canvas.drawCircle(cx, cy, rf, clearPaint)
        bmp
    }
    return cachedCornerMasks.putIfAbsent(key, masks) ?: masks
}
