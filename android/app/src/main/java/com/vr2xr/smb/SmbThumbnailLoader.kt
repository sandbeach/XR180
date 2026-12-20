package com.vr2xr.smb

import android.graphics.Bitmap
import android.media.MediaDataSource
import android.media.MediaMetadataRetriever
import android.util.LruCache
import android.widget.ImageView
import com.vr2xr.R
import java.io.Closeable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

class SmbThumbnailLoader(
    private val manager: SmbClientManager,
    private val profileId: String,
    private val thumbnailSizePx: Int
) : Closeable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val workers = Dispatchers.IO.limitedParallelism(2)
    private val cache = object : LruCache<String, Bitmap>(BITMAP_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun unbind(target: ImageView) {
        (target.tag as? Job)?.cancel()
        target.tag = null
    }

    fun bind(entry: MediaEntry, target: ImageView) {
        val key = entry.thumbnailKey()
        target.setImageResource(R.drawable.ic_smb_video)
        cache.get(key)?.let {
            show(target, it)
            return
        }
        target.tag = scope.launch {
            // A recycled cell cancels both queued work and delivery to its old view.
            val bitmap = withContext(workers) {
                runCatching { load(entry) }.getOrNull()
            } ?: return@launch
            cache.put(key, bitmap)
            show(target, bitmap)
        }
    }

    private fun show(target: ImageView, bitmap: Bitmap) {
        target.scaleType = ImageView.ScaleType.CENTER_CROP
        target.setImageBitmap(bitmap)
    }

    override fun close() {
        scope.cancel()
        cache.evictAll()
    }

    private fun load(entry: MediaEntry): Bitmap? {
        val source = manager.openRandomAccess(profileId, entry.uri)
        return SmbMediaDataSource(source).use { mediaSource ->
            MediaMetadataRetriever().use { retriever ->
                retriever.setDataSource(mediaSource)
                val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                val timeUs = if (durationMs > 0L) minOf(durationMs / 10, 30_000L) * 1000 else -1L
                fun frame(time: Long) = retriever.getScaledFrameAtTime(
                    time, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, thumbnailSizePx, thumbnailSizePx
                )
                frame(timeUs) ?: frame(-1L)
            }
        }
    }

    private fun MediaEntry.thumbnailKey(): String = "$uri|$size|$modifiedTime"

    companion object {
        private const val BITMAP_CACHE_BYTES = 12 * 1024 * 1024
    }
}

private class SmbMediaDataSource(
    private val source: RandomAccessSource
) : MediaDataSource() {
    private val closed = AtomicBoolean(false)

    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int =
        if (closed.get()) -1 else source.readAt(position, buffer, offset, size)

    override fun getSize(): Long = source.size()

    override fun close() {
        if (closed.compareAndSet(false, true)) source.close()
    }
}
