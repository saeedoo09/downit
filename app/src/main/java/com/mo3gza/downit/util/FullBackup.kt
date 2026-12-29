package com.mo3gza.downit.util

import android.content.Context
import android.net.Uri
import com.mo3gza.downit.R
import com.mo3gza.downit.database.objects.DownloadedVideoInfo
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.ScheduledDownloads
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.getLong
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateInt
import com.mo3gza.downit.util.PreferenceUtil.updateLong
import com.mo3gza.downit.util.PreferenceUtil.updateString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import org.koin.core.context.GlobalContext

/**
 * One file with everything worth keeping: settings, history, unfinished
 * downloads and scheduled ones. [version] lets a later app read an older file.
 */
@Serializable
data class FullBackup(
    val version: Int = VERSION,
    val app: String = "Downit",
    val createdAt: Long = System.currentTimeMillis(),
    val settings: Map<String, JsonElement> = emptyMap(),
    val history: List<DownloadedVideoInfo> = emptyList(),
    /** The queue, in the same JSON the app saves it in. */
    val tasks: String = "",
    val scheduled: String = "",
) {
    companion object {
        const val VERSION = 1
    }
}

data class RestoreResult(val settings: Int, val history: Int, val tasks: Int, val scheduled: Int)

/** 50 MB: far more than any real backup (settings, history and queue are text). */
private const val MAX_BACKUP_BYTES = 50 * 1024 * 1024

private fun java.io.InputStream.readAtMost(limit: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(64 * 1024)
    while (out.size() < limit) {
        val n = read(buf, 0, minOf(buf.size, limit - out.size()))
        if (n < 0) break
        out.write(buf, 0, n)
    }
    return out.toByteArray()
}

object FullBackupUtil {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    // Typed by how the app reads them. Secrets (cookies, PO token), the SD-card
    // permission and device-only state (yt-dlp version, last clipboard link) stay out.
    private val booleanKeys =
        listOf(
            EXTRACT_AUDIO, THUMBNAIL, YT_DLP_AUTO_UPDATE, DEBUG, CONFIGURE, AUDIO_CONVERT, AUTO_RESUME,
            TYPE_FOLDERS, QUEUE_SUMMARY, FORMAT_SORTING, SUBDIRECTORY_EXTRACTOR, SUBDIRECTORY_PLAYLIST_TITLE,
            PLAYLIST, NOTIFICATION, HAPTICS, SUBTITLE, EMBED_SUBTITLE, KEEP_SUBTITLE_FILES, AUTO_SUBTITLE,
            AUTO_TRANSLATED_SUBTITLES, SPONSORBLOCK, ARIA2C, USER_AGENT, AUTO_UPDATE, PRIVATE_MODE,
            CELLULAR_DOWNLOAD, REPORT_FAILURES, RATE_LIMIT, PRIVATE_DIRECTORY, CROP_ARTWORK, EMBED_THUMBNAIL,
            FORMAT_SELECTION, PROXY, DOWNLOAD_ARCHIVE, EMBED_METADATA, RESTRICT_FILENAMES, FORCE_IPV4,
            MERGE_OUTPUT_MKV, USE_CUSTOM_AUDIO_PRESET,
        )
    private val intKeys =
        listOf(
            CONCURRENT, AUDIO_CONVERSION_FORMAT, AUDIO_FORMAT, AUDIO_QUALITY, VIDEO_FORMAT, VIDEO_QUALITY,
            FAVORITE_QUALITY, RETRY_COUNT, RETRY_DELAY, RETRY_MAX_DELAY, MAX_CONCURRENT, APP_FONT,
            CONVERT_SUBTITLE, UPDATE_CHANNEL, DOWNLOAD_TYPE_INITIALIZATION, YT_DLP_UPDATE_CHANNEL,
            DARK_THEME_VALUE,
        )
    private val stringKeys =
        listOf(
            FILENAME_TEMPLATE, FILENAME_DATE_FORMAT, SORTING_FIELDS, VIDEO_DIRECTORY, AUDIO_DIRECTORY,
            COMMAND_DIRECTORY, SUBTITLE_LANGUAGE, SPONSORBLOCK_CATEGORIES, USER_AGENT_STRING, MAX_RATE,
            PROXY_URL, OUTPUT_TEMPLATE, CUSTOM_OUTPUT_TEMPLATE,
        )
    private val longKeys = listOf(YT_DLP_UPDATE_INTERVAL)
    private val folderKeys = setOf(VIDEO_DIRECTORY, AUDIO_DIRECTORY, COMMAND_DIRECTORY)

    private fun isWritableDir(path: String): Boolean =
        runCatching { java.io.File(path).let { (it.isDirectory || it.mkdirs()) && it.canWrite() } }.getOrDefault(false)

    fun fileName(): String =
        "Downit-backup-" + SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) + ".json"

    suspend fun export(context: Context, uri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val settings = buildMap<String, JsonElement> {
                    booleanKeys.forEach { if (PreferenceUtil.containsKey(it)) put(it, JsonPrimitive(it.getBoolean())) }
                    intKeys.forEach { if (PreferenceUtil.containsKey(it)) put(it, JsonPrimitive(it.getInt())) }
                    stringKeys.forEach { if (PreferenceUtil.containsKey(it)) put(it, JsonPrimitive(it.getString())) }
                    longKeys.forEach { if (PreferenceUtil.containsKey(it)) put(it, JsonPrimitive(it.getLong())) }
                }
                val downloader = GlobalContext.get().get<DownloaderV2>()
                val tasks =
                    downloader.getTaskStateMap().toMap().filterValues {
                        it.downloadState !is Task.DownloadState.Completed
                    }
                val backup =
                    FullBackup(
                        settings = settings,
                        history = DatabaseUtil.getDownloadHistory(),
                        tasks = PreferenceUtil.encodeTasks(tasks),
                        scheduled = ScheduledDownloads.exportJson(),
                    )
                (context.contentResolver.openOutputStream(uri, "wt") ?: error("Can't write the backup file")).use {
                    it.write(json.encodeToString(FullBackup.serializer(), backup).toByteArray())
                }
            }
        }

    /** Reads the file; nothing is changed until [apply]. */
    suspend fun read(context: Context, uri: Uri): Result<FullBackup> =
        withContext(Dispatchers.IO) {
            runCatching {
                val text =
                    (context.contentResolver.openInputStream(uri) ?: error("Can't open the backup file")).use {
                        // A wrong or huge file is refused instead of filling the memory.
                        val bytes = it.readAtMost(MAX_BACKUP_BYTES + 1)
                        require(bytes.size <= MAX_BACKUP_BYTES) { context.getString(R.string.backup_not_downit) }
                        bytes.decodeToString()
                    }
                val backup = json.decodeFromString(FullBackup.serializer(), text)
                require(backup.app == "Downit") { context.getString(R.string.backup_not_downit) }
                require(backup.version <= FullBackup.VERSION) { context.getString(R.string.backup_too_new) }
                backup
            }
        }

    /**
     * Merge keeps what is here and adds what is missing; replace makes this
     * device match the file. Restored downloads always come back paused.
     */
    suspend fun apply(context: Context, backup: FullBackup, replace: Boolean): RestoreResult {
        var settings = 0
        backup.settings.forEach { (key, value) ->
            val p = value as? JsonPrimitive ?: return@forEach
            val ok =
                when (key) {
                    in booleanKeys -> p.booleanOrNull?.let { key.updateBoolean(it) }
                    in intKeys -> p.intOrNull?.let { key.updateInt(it) }
                    // A folder from another phone may not exist here, or not be ours to write: keep this one's.
                    in folderKeys -> if (p.isString && isWritableDir(p.content)) key.updateString(p.content) else null
                    in stringKeys -> if (p.isString) key.updateString(p.content) else null
                    in longKeys -> p.longOrNull?.let { key.updateLong(it) }
                    else -> null
                }
            if (ok != null) settings++
        }

        com.mo3gza.downit.App.reloadDownloadDirs()

        val history =
            withContext(Dispatchers.IO) {
                if (replace) DatabaseUtil.clearHistory()
                val have = DatabaseUtil.getDownloadHistory().map { it.videoPath }.toSet()
                val fresh = backup.history.filter { it.videoPath !in have }.distinctBy { it.videoPath }.map { it.copy(id = 0) }
                DatabaseUtil.insertHistory(fresh)
                fresh.size
            }

        val downloader = GlobalContext.get().get<DownloaderV2>()
        val tasks =
            withContext(Dispatchers.Main) {
                val map = downloader.getTaskStateMap()
                if (replace)
                    map.keys.toList().forEach {
                        downloader.cancel(it)
                        downloader.remove(it)
                    }
                var n = 0
                PreferenceUtil.decodeTasks(backup.tasks).forEach { (task, state) ->
                    // A custom command can carry any yt-dlp option (like --exec).
                    // Never restore one from a file; the user can add it again on purpose.
                    if (task.type is Task.TypeInfo.CustomCommand) return@forEach
                    if (map.keys.any { it.id == task.id }) return@forEach
                    val action =
                        if (state.videoInfo != null || task.type is Task.TypeInfo.DirectFile) Task.RestartableAction.Download
                        else Task.RestartableAction.FetchInfo
                    downloader.enqueue(
                        task,
                        state.copy(
                            downloadState = Task.DownloadState.Paused(action),
                            meta = state.meta.copy(userPaused = true, retryAt = 0),
                        ),
                    )
                    n++
                }
                n
            }

        val scheduled = withContext(Dispatchers.Main) { ScheduledDownloads.importJson(context, backup.scheduled.ifBlank { "[]" }, replace) }
        return RestoreResult(settings, history, tasks, scheduled)
    }
}
