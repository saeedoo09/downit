package com.mo3gza.downit.util

import java.util.Locale
import kotlin.math.roundToLong

/** What one yt-dlp progress line says, in plain numbers. */
data class ParsedProgress(
    val percent: Float? = null,
    val downloaded: Long = 0,
    val total: Long = 0,
    val speed: Long = 0,
    val eta: Long = -1,
    val part: Int = 0,
    val partCount: Int = 0,
)

/**
 * Reads yt-dlp's download line, e.g.
 * `[download]  45.2% of ~ 120.00MiB at  2.10MiB/s ETA 00:30 (frag 12/100)`.
 * Anything it can't read stays at its "unknown" value, so a new yt-dlp wording
 * never breaks the row; it only shows less.
 */
object ProgressParser {
    private val percentRe = Regex("""(\d{1,3}(?:\.\d+)?)%""")
    private val totalRe = Regex("""of\s+~?\s*([\d.]+\s*[KMGT]?i?B)""", RegexOption.IGNORE_CASE)
    private val speedRe = Regex("""at\s+([\d.]+\s*[KMGT]?i?B)/s""", RegexOption.IGNORE_CASE)
    private val etaRe = Regex("""ETA\s+((?:\d+:)?\d{1,2}:\d{2})""")
    private val fragRe = Regex("""\(frag\s+(\d+)/(\d+)\)""")

    fun parse(line: String): ParsedProgress {
        val percent = percentRe.find(line)?.groupValues?.get(1)?.toFloatOrNull()?.coerceIn(0f, 100f)
        val total = totalRe.find(line)?.groupValues?.get(1)?.let(::parseSize) ?: 0
        val speed = speedRe.find(line)?.groupValues?.get(1)?.let(::parseSize) ?: 0
        val eta = etaRe.find(line)?.groupValues?.get(1)?.let(::parseClock) ?: -1
        val frag = fragRe.find(line)
        val downloaded = if (percent != null && total > 0) (total * percent / 100.0).roundToLong() else 0
        return ParsedProgress(
            percent = percent,
            downloaded = downloaded,
            total = total,
            speed = speed,
            eta = eta,
            part = frag?.groupValues?.get(1)?.toIntOrNull() ?: 0,
            partCount = frag?.groupValues?.get(2)?.toIntOrNull() ?: 0,
        )
    }

    /** "2.10MiB" → bytes. Binary (KiB) and decimal (KB) units both count. */
    fun parseSize(text: String): Long? {
        val m = Regex("""([\d.]+)\s*([KMGT]?)(i?)B""", RegexOption.IGNORE_CASE).find(text.trim()) ?: return null
        val value = m.groupValues[1].toDoubleOrNull() ?: return null
        val base = if (m.groupValues[3].isNotEmpty()) 1024.0 else 1000.0
        val power =
            when (m.groupValues[2].uppercase(Locale.US)) {
                "K" -> 1
                "M" -> 2
                "G" -> 3
                "T" -> 4
                else -> 0
            }
        return (value * Math.pow(base, power.toDouble())).roundToLong()
    }

    /** "1:02:03" / "02:03" → seconds. */
    fun parseClock(text: String): Long? {
        val parts = text.split(":").map { it.toLongOrNull() ?: return null }
        return parts.fold(0L) { acc, p -> acc * 60 + p }
    }
}

/** 2_100_000 → "2.0 MB/s"; 0 → "". */
fun Long.toSpeedText(): String = if (this <= 0) "" else "${toCompactSize()}/s"

/** Bytes as "820 KB", "6.4 MB", "1.25 GB" (decimal units, like the system). */
fun Long.toCompactSize(): String {
    if (this < 1000) return "$this B"
    val kb = this / 1000.0
    if (kb < 1000) return String.format(Locale.US, "%.0f KB", kb)
    val mb = kb / 1000.0
    if (mb < 1000) return String.format(Locale.US, if (mb < 100) "%.1f MB" else "%.0f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1000.0)
}

/** 75 → "1:15", 3700 → "1:01:40"; negative → "". */
fun Long.toEtaText(): String {
    if (this < 0) return ""
    val h = this / 3600
    val m = (this % 3600) / 60
    val sec = this % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, sec)
    else String.format(Locale.US, "%d:%02d", m, sec)
}
