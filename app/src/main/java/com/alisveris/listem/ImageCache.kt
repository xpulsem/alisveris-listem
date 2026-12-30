package com.alisveris.listem

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object ImageCache {
    @Volatile
    private var cache: LruCache<String, ImageBitmap>? = null

    private fun getCache(context: Context): LruCache<String, ImageBitmap> {
        cache?.let { return it }
        synchronized(this) {
            cache?.let { return it }
            val lowRam = DeviceOptimizer.isLowRamTier(context.applicationContext)
            val maxKb = if (lowRam) 4 * 1024 else 12 * 1024
            val created = object : LruCache<String, ImageBitmap>(maxKb) {
                override fun sizeOf(key: String, value: ImageBitmap): Int {
                    // Approximate KB using 2 bytes/px for thumbnails and 4 bytes/px for full images
                    val bytesPerPx = if (key.endsWith(":full")) 4 else 2
                    return ((value.width.toLong() * value.height.toLong() * bytesPerPx) / 1024L)
                        .toInt()
                        .coerceAtLeast(1)
                }
            }
            cache = created
            return created
        }
    }

    fun evict(path: String) {
        if (path.isBlank()) return
        val cur = cache ?: return
        cur.snapshot().keys.filter { it.startsWith("$path:") }.forEach { cur.remove(it) }
    }

    suspend fun load(context: Context, path: String, maxPx: Int, highQuality: Boolean = false): ImageBitmap? {
        if (path.isBlank()) return null
        val key = "$path:${if (highQuality) "full" else maxPx}"
        val lru = getCache(context)
        lru.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            val file = File(path)
            if (!file.exists()) return@withContext null
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                val effectiveMax = if (DeviceOptimizer.isLowRamTier(context)) {
                    minOf(maxPx, if (highQuality) 1080 else 180)
                } else {
                    maxPx
                }

                var sample = 1
                while (maxDim / (sample * 2) >= effectiveMax) {
                    sample *= 2
                }

                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = if (highQuality) Bitmap.Config.ARGB_8888 else Bitmap.Config.RGB_565
                }
                val bmp = BitmapFactory.decodeFile(path, opts) ?: return@withContext null
                val imgBmp = bmp.asImageBitmap()
                lru.put(key, imgBmp)
                imgBmp
            } catch (_: OutOfMemoryError) {
                lru.evictAll()
                null
            } catch (_: Exception) {
                null
            }
        }
    }
}

@Composable
fun rememberAsyncImageBitmap(
    path: String,
    maxPx: Int = 180,
    highQuality: Boolean = false
): ImageBitmap? {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = path, key2 = maxPx, key3 = highQuality) {
        value = if (path.isBlank()) null else ImageCache.load(context, path, maxPx, highQuality)
    }
    return bitmap
}
