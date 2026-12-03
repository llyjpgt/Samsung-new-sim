package com.riteldevelopment.carriertestoverride.ui.components

import android.content.Context
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * App icons loaded off the main thread and held in a bounded, thread-safe [LruCache].
 *
 * Bounding the cache prevents scrolling through a long launcher list in the target-app picker from
 * retaining hundreds of decoded bitmaps for the lifetime of the process. Misses are not cached so an
 * app installed while the screen is open still resolves on the next pass.
 */
private const val MAX_CACHED_ICONS = 96
private val iconCache = LruCache<String, ImageBitmap>(MAX_CACHED_ICONS)

/** Adaptive icons rasterise at whatever size is asked for; this is comfortably past the display size. */
private const val ICON_PIXELS = 96

@Composable
fun rememberAppIcon(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    var icon by remember(packageName) { mutableStateOf(iconCache.get(packageName)) }
    LaunchedEffect(packageName) {
        if (icon != null) return@LaunchedEffect
        val cached = iconCache.get(packageName)
        if (cached != null) {
            icon = cached
            return@LaunchedEffect
        }
        val loaded = withContext(Dispatchers.IO) { loadIcon(context, packageName) }
        if (loaded != null) {
            iconCache.put(packageName, loaded)
            icon = loaded
        }
    }
    return icon
}

private fun loadIcon(context: Context, packageName: String): ImageBitmap? = runCatching {
    context.packageManager
        .getApplicationIcon(packageName)
        .toBitmap(ICON_PIXELS, ICON_PIXELS)
        .asImageBitmap()
}.getOrNull()
