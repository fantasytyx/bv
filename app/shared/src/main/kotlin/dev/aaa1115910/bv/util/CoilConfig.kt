package dev.aaa1115910.bv.util

import android.content.Context
import android.os.Build
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import kotlinx.coroutines.Dispatchers
import java.io.File

/**
 * Coil ImageLoader 配置工具类
 * 优化多线程并发加载图片性能
 */
object CoilConfig {

    private const val MEMORY_CACHE_PERCENT = 0.25
    private const val TV_MEMORY_CACHE_PERCENT = 0.18
    private const val DISK_CACHE_SIZE = 512L * 1024 * 1024 // 512MB
    private const val TV_DISK_CACHE_SIZE = 256L * 1024 * 1024 // 256MB on TV
    private const val DISK_CACHE_DIRECTORY = "image_cache"

    // 抓取保持并发：缓存未命中时不必让每个可见卡片的 DNS/HTTP/磁盘读取串行化。
    // 只有解码是单车道，大型 ImageDecoder 任务不会互相争抢，硬件位图上传被自然间隔开，
    // 从而降低解码与纹理上传尖峰。
    private val tvImageFetchDispatcher by lazy {
        Dispatchers.IO.limitedParallelism(4)
    }

    private val tvImageDecodeDispatcher by lazy {
        Dispatchers.IO.limitedParallelism(1)
    }

    /**
     * 创建优化后的 ImageLoader
     *
     * 优化点：
     * 1. 配置多线程并发加载（使用 IO 调度器）
     * 2. 配置内存缓存策略
     * 3. 配置磁盘缓存策略
     * 4. 支持 GIF 和 SVG 解码
     * 5. 开启网络请求优化
     */
    fun createImageLoader(context: Context): ImageLoader {
        val isTv = DeviceUtil.isTvDevice(context)
        val builder = ImageLoader.Builder(context)
        if (isTv) {
            builder
                .fetcherDispatcher(tvImageFetchDispatcher)
                .decoderDispatcher(tvImageDecodeDispatcher)
        } else {
            builder.dispatcher(Dispatchers.IO)
        }

        return builder
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(if (isTv) TV_MEMORY_CACHE_PERCENT else MEMORY_CACHE_PERCENT)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(context.cacheDir, DISK_CACHE_DIRECTORY))
                    .maxSizeBytes(if (isTv) TV_DISK_CACHE_SIZE else DISK_CACHE_SIZE)
                    .build()
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
                add(SvgDecoder.Factory())
            }
            // Disable global crossfade on TV to avoid extra alpha-blend frames while scrolling.
            .crossfade(if (isTv) 0 else 200)
            // Use RGB_565 for opaque covers to halve decode memory and texture upload cost.
            .allowRgb565(true)
            .allowHardware(true)
            .respectCacheHeaders(true)
            .build()
    }
}

