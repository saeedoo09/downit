package com.mo3gza.downit.download

import android.media.MediaScannerConnection
import com.mo3gza.downit.App
import com.mo3gza.downit.App.Companion.context
import com.mo3gza.downit.database.objects.DownloadedVideoInfo
import com.mo3gza.downit.util.DatabaseUtil
import com.mo3gza.downit.util.FileKind
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.FileUtil.getSdcardTempDir
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.TYPE_FOLDERS
import java.io.File

/** Where finished direct files go, and how they enter the history. */
object DirectFiles {
    /** Download folder for this file: the per-type subfolder when that setting is on. */
    fun targetDir(task: Task, kind: FileKind): File {
        val prefs = task.preferences
        if (prefs.privateDirectory) return File(App.privateDownloadDir)
        (task.type as? Task.TypeInfo.DirectFile)?.folder?.takeIf { it.isNotBlank() }?.let { return File(it) }
        return defaultDir(kind)
    }

    /** Where a file of this kind goes when nothing else was picked. */
    fun defaultDir(kind: FileKind): File {
        if (!TYPE_FOLDERS.getBoolean()) return File(App.videoDownloadDir)
        // Audio shares the folder yt-dlp audio already goes to, so music isn't split in two.
        return if (kind == FileKind.Audio) File(App.audioDownloadDir) else File(App.videoDownloadDir, kind.folder)
    }

    /** "name.zip", or "name (1).zip" when that is taken. */
    fun uniqueFile(dir: File, name: String): File {
        var file = File(dir, name)
        if (!file.exists()) return file
        val stem = name.substringBeforeLast('.', name)
        val ext = name.substringAfterLast('.', "").let { if (it.isEmpty() || it == name) "" else ".$it" }
        var n = 1
        while (file.exists()) file = File(dir, "$stem (${n++})$ext")
        return file
    }

    /** Moves the finished `.part` into place and records it; returns the final path (or SD-card URI). */
    fun finish(task: Task, part: File, file: Task.TypeInfo.DirectFile): String {
        val prefs = task.preferences
        // Cleaned again here: a task restored from a backup file never went through the probe.
        val name = sanitizeFileName(file.fileName).ifBlank { "download" }
        val kind = FileKind.of(name, file.mime)
        val path =
            if (prefs.sdcard && prefs.sdcardUri.isNotEmpty()) {
                val staging = context.getSdcardTempDir(DirectDownloader.sha1(task.id)).apply { mkdirs() }
                val staged = File(staging, name)
                if (!part.renameTo(staged)) {
                    part.copyTo(staged, overwrite = true)
                    part.delete()
                }
                FileUtil.moveFilesToSdcard(staging, prefs.sdcardUri).getOrThrow().first()
            } else {
                val dir = targetDir(task, kind).apply { mkdirs() }
                val dest = uniqueFile(dir, name)
                if (!part.renameTo(dest)) {
                    // Different volume: copy, then drop the part.
                    part.copyTo(dest, overwrite = false)
                    part.delete()
                }
                MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), null, null)
                dest.absolutePath
            }
        if (!prefs.privateMode) {
            DatabaseUtil.insertInfo(
                DownloadedVideoInfo(
                    id = 0,
                    videoTitle = file.fileName,
                    videoAuthor = runCatching { java.net.URI(task.url).host.removePrefix("www.") }.getOrDefault(""),
                    videoUrl = task.url,
                    thumbnailUrl = "",
                    videoPath = path,
                    extractor = "Direct",
                )
            )
        }
        return path
    }
}
