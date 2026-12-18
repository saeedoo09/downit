package com.mo3gza.downit.download

import android.util.Log
import com.mo3gza.downit.util.FileUtil
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request

private const val TAG = "DirectDownloader"

/** The server answered 403/404/410: the address expired and must be fetched again from the page. */
class LinkExpiredException(code: Int) : IOException("HTTP Error $code: link expired")

/** Asked to continue but the server ignores byte ranges, so the file has to start over. */
class NotResumableException : IOException("Server does not support resuming")

/** Progress of a direct download, reported about twice a second. */
data class DirectProgress(val downloaded: Long, val total: Long, val speed: Long, val activeParts: Int, val parts: Int)

/**
 * Downloads one plain file over HTTP, IDM-style: up to 4 connections each
 * fetch their own byte range into one `.part` file. Where each connection got
 * to is saved as it goes, so a pause, a crash, a killed app or a reboot all
 * continue from the same bytes. Servers without byte ranges get one
 * connection and start over when resumed.
 */
class DirectDownloader(
    private val taskId: String,
    private val size: Long,
    private val resumable: Boolean,
) {
    // pos is written by its worker and read by the progress saver on another thread.
    private data class Part(val start: Long, val end: Long, @Volatile var pos: Long) {
        val done: Boolean
            get() = end >= 0 && pos > end
    }

    private val key = "direct_" + sha1(taskId)
    val partFile: File
        get() = File(FileUtil.getExternalTempDir(), "direct").apply { mkdirs() }.resolve("$key.part")

    private val store: com.mo3gza.downit.util.KeyValueStore
        get() = com.mo3gza.downit.util.Kv.store

    /** Bytes already on disk from earlier attempts. */
    fun savedBytes(): Long = loadParts()?.sumOf { it.pos - it.start } ?: 0

    fun discard() {
        partFile.delete()
        store.removeValueForKey(key)
    }

    private fun loadParts(): List<Part>? {
        val raw = store.decodeString(key) ?: return null
        if (!partFile.exists()) return null
        return runCatching {
                raw.split(';').filter { it.isNotBlank() }.map {
                    val (a, b, c) = it.split(':').map(String::toLong)
                    Part(a, b, c)
                }
            }
            .getOrNull()
    }

    private fun saveParts(parts: List<Part>) {
        store.encode(key, parts.joinToString(";") { "${it.start}:${it.end}:${it.pos}" })
    }

    private fun freshParts(): List<Part> {
        if (!resumable || size <= 0) return listOf(Part(0, -1, 0))
        val count =
            when {
                size >= 8L * 1024 * 1024 -> 4
                size >= 2L * 1024 * 1024 -> 2
                else -> 1
            }
        val chunk = size / count
        return List(count) { i ->
            val start = i * chunk
            val end = if (i == count - 1) size - 1 else start + chunk - 1
            Part(start, end, start)
        }
    }

    /**
     * Fetches [url] into [partFile] and returns it when complete. Throws
     * [LinkExpiredException] when the address stopped working (the caller
     * refreshes it and calls again: saved parts are kept).
     */
    suspend fun run(url: String, onProgress: (DirectProgress) -> Unit): File =
        withContext(Dispatchers.IO) {
            var parts = loadParts()
            if (parts == null || !resumable) {
                partFile.delete()
                parts = freshParts()
            }
            RandomAccessFile(partFile, "rw").use { raf -> if (size > 0 && raf.length() != size) raf.setLength(size) }
            saveParts(parts)

            val counter = AtomicLong(parts.sumOf { it.pos - it.start })
            // Saved in finally too: a pause keeps the last bytes, not the last half-second tick.
            try { coroutineScope {
                val reporter = launch {
                    var last = counter.get()
                    var smooth = 0.0
                    while (isActive) {
                        delay(500)
                        val now = counter.get()
                        val instant = (now - last) * 2.0
                        smooth = if (smooth == 0.0) instant else smooth * 0.7 + instant * 0.3
                        last = now
                        saveParts(parts)
                        onProgress(
                            DirectProgress(
                                downloaded = now,
                                total = size,
                                speed = smooth.toLong(),
                                activeParts = parts.count { !it.done },
                                parts = parts.size,
                            )
                        )
                    }
                }
                val workers = parts.filter { !it.done }.map { part -> launch { fetchPart(url, part, counter) } }
                workers.forEach { it.join() }
                reporter.cancel()
            } } finally {
                saveParts(parts)
            }
            // The file is preallocated, so its length says nothing: every range must be done.
            if (parts.any { it.end >= 0 && !it.done }) throw IOException("Incomplete file")
            store.removeValueForKey(key)
            partFile
        }

    private suspend fun fetchPart(url: String, part: Part, counter: AtomicLong) {
        var failures = 0
        while (!part.done) {
            currentCoroutineContext().ensureActive()
            try {
                readRange(url, part, counter)
                if (part.end < 0) return // unknown size: the stream ended, that's the whole file
            } catch (e: LinkExpiredException) {
                throw e
            } catch (e: NotResumableException) {
                throw e
            } catch (e: IOException) {
                currentCoroutineContext().ensureActive()
                if (++failures > 4) throw e
                Log.w(TAG, "part ${part.start} failed ($failures): ${e.message}")
                delay(1000L * failures)
            }
        }
    }

    private suspend fun readRange(url: String, part: Part, counter: AtomicLong) {
        val builder = Request.Builder().url(url).header("User-Agent", DirectProbe.USER_AGENT)
        val ranged = resumable && (part.pos > 0 || part.end >= 0)
        if (!ranged && part.pos > part.start) {
            // No byte ranges: this request starts from byte 0 again, so drop what the
            // broken one wrote instead of appending the new copy after it.
            counter.addAndGet(-(part.pos - part.start))
            part.pos = part.start
            RandomAccessFile(partFile, "rw").use { it.setLength(if (size > 0) size else 0) }
        }
        if (ranged) builder.header("Range", "bytes=${part.pos}-${if (part.end >= 0) part.end else ""}")
        val call = DirectProbe.client.newCall(builder.build())
        val handle = currentCoroutineContext().job.invokeOnCompletion { call.cancel() }
        try {
            call.execute().use { response ->
                when {
                    response.code == 403 || response.code == 404 || response.code == 410 ->
                        throw LinkExpiredException(response.code)
                    !response.isSuccessful -> throw IOException("HTTP Error ${response.code}")
                    ranged && response.code != 206 -> throw NotResumableException()
                    // A server that answers with other bytes than asked would corrupt the file.
                    ranged && rangeStart(response.header("Content-Range")).let { it != null && it != part.pos } ->
                        throw NotResumableException()
                }
                val body = response.body
                RandomAccessFile(partFile, "rw").use { raf ->
                    raf.seek(part.pos)
                    val buffer = ByteArray(64 * 1024)
                    body.byteStream().use { input ->
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val max =
                                if (part.end >= 0) minOf(buffer.size.toLong(), part.end - part.pos + 1).toInt()
                                else buffer.size
                            if (max <= 0) break
                            val n = input.read(buffer, 0, max)
                            if (n < 0) break
                            raf.write(buffer, 0, n)
                            part.pos += n
                            counter.addAndGet(n.toLong())
                        }
                    }
                }
                if (part.end >= 0 && !part.done) throw IOException("Connection closed early")
            }
        } finally {
            handle.dispose()
        }
    }

    companion object {
        /** The first byte of a `Content-Range: bytes a-b/total` header, or null when absent or unreadable. */
        internal fun rangeStart(header: String?): Long? =
            header?.let { Regex("""bytes\s+(\d+)-""").find(it)?.groupValues?.get(1)?.toLongOrNull() }

        fun sha1(text: String): String =
            MessageDigest.getInstance("SHA-1").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }.take(16)
    }
}
