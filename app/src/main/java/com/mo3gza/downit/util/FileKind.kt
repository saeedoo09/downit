package com.mo3gza.downit.util

import androidx.compose.ui.graphics.vector.ImageVector
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.icon.DownitIcons
import java.util.Locale

/** What a file is, from its name or MIME type: picks the row icon and the per-type folder. */
enum class FileKind(val folder: String, val labelRes: Int) {
    Video("Videos", R.string.kind_video),
    Audio("Audio", R.string.kind_audio),
    Archive("Archives", R.string.kind_archive),
    App("Apps", R.string.kind_app),
    Document("Documents", R.string.kind_document),
    Web("Web", R.string.kind_web),
    Image("Images", R.string.kind_image),
    Other("Other", R.string.kind_other);

    val icon: ImageVector
        get() =
            when (this) {
                Video -> DownitIcons.Movie
                Audio -> DownitIcons.MusicNote
                Archive -> DownitIcons.FolderZip
                App -> DownitIcons.Android
                Document -> DownitIcons.Article
                Web -> DownitIcons.Public
                Image -> DownitIcons.Image
                Other -> DownitIcons.InsertDriveFile
            }

    companion object {
        private val byExt: Map<String, FileKind> =
            buildMap {
                listOf("mp4", "mkv", "webm", "mov", "avi", "m4v", "3gp", "flv", "ts", "wmv").forEach { put(it, Video) }
                listOf("mp3", "m4a", "aac", "opus", "ogg", "flac", "wav", "wma", "amr").forEach { put(it, Audio) }
                listOf("zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "iso").forEach { put(it, Archive) }
                listOf("apk", "xapk", "apks", "apkm", "aab", "obb").forEach { put(it, App) }
                listOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "odt", "csv", "epub", "md")
                    .forEach { put(it, Document) }
                listOf("html", "htm", "mhtml", "mht", "xhtml").forEach { put(it, Web) }
                listOf("jpg", "jpeg", "png", "gif", "webp", "heic", "bmp", "svg", "avif").forEach { put(it, Image) }
            }

        fun ofExtension(ext: String?): FileKind? = ext?.lowercase(Locale.US)?.let { byExt[it] }

        fun ofName(name: String?): FileKind? =
            name?.substringAfterLast('.', "")?.takeIf { it.isNotEmpty() && it.length <= 5 }?.let(::ofExtension)

        fun ofMime(mime: String?): FileKind? {
            val m = mime?.lowercase(Locale.US)?.substringBefore(';')?.trim() ?: return null
            return when {
                m.startsWith("video/") -> Video
                m.startsWith("audio/") -> Audio
                m.startsWith("image/") -> Image
                m == "application/vnd.android.package-archive" -> App
                m == "text/html" || m == "application/xhtml+xml" -> Web
                m == "application/pdf" || m.startsWith("text/") || m.contains("document") ||
                    m.contains("msword") || m.contains("spreadsheet") || m.contains("presentation") -> Document
                m.contains("zip") || m.contains("rar") || m.contains("7z") || m.contains("tar") ||
                    m.contains("gzip") || m.contains("compressed") -> Archive
                else -> null
            }
        }

        fun of(name: String?, mime: String? = null): FileKind = ofName(name) ?: ofMime(mime) ?: Other
    }
}
