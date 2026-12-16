package com.mo3gza.downit.util

import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** MD5, SHA-1 and SHA-256 of one file, read once. */
data class FileHashes(val md5: String, val sha1: String, val sha256: String) {
    /** Which algorithm the pasted hash matches, or null when none does. */
    fun match(expected: String): String? {
        val e = expected.trim().lowercase().filter { it.isLetterOrDigit() }
        if (e.isEmpty()) return null
        return when (e) {
            md5 -> "MD5"
            sha1 -> "SHA-1"
            sha256 -> "SHA-256"
            else -> null
        }
    }
}

object FileHash {
    /** Reads the whole file in the background; [onProgress] gets 0..1. */
    suspend fun compute(file: File, onProgress: (Float) -> Unit = {}): FileHashes =
        withContext(Dispatchers.IO) {
            val md5 = MessageDigest.getInstance("MD5")
            val sha1 = MessageDigest.getInstance("SHA-1")
            val sha256 = MessageDigest.getInstance("SHA-256")
            val total = file.length().coerceAtLeast(1)
            var read = 0L
            var lastReport = 0L
            file.inputStream().buffered(1 shl 16).use { input ->
                val buf = ByteArray(1 shl 16)
                while (true) {
                    ensureActive()
                    val n = input.read(buf)
                    if (n < 0) break
                    md5.update(buf, 0, n)
                    sha1.update(buf, 0, n)
                    sha256.update(buf, 0, n)
                    read += n
                    if (read - lastReport > 4L shl 20) {
                        lastReport = read
                        onProgress(read.toFloat() / total)
                    }
                }
            }
            onProgress(1f)
            FileHashes(md5.digest().toHex(), sha1.digest().toHex(), sha256.digest().toHex())
        }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
