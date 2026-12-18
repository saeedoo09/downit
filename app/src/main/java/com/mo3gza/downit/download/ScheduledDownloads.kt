package com.mo3gza.downit.download

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateString
import java.util.Calendar
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.koin.core.context.GlobalContext

/** A download waiting for its time (or for the user, or for Wi-Fi) before it joins the queue. */
@Serializable
data class ScheduledDownload(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val title: String,
    val preferences: DownloadUtil.DownloadPreferences,
    /** Epoch millis to start at; null = no specific time (the user starts it, or Wi-Fi). */
    val triggerAt: Long? = null,
    val whenWifi: Boolean = false,
    val created: Long = System.currentTimeMillis(),
    /** Set for a plain file link: it starts as a direct download, not through yt-dlp. */
    val direct: Task.TypeInfo.DirectFile? = null,
    val autoRetry: Boolean = true,
)

sealed interface ScheduleChoice {
    /** Just add to the list with a schedule mark; the user starts it later. */
    data object NoTime : ScheduleChoice

    data object InOneHour : ScheduleChoice

    data object Tonight : ScheduleChoice

    data object OnWifi : ScheduleChoice

    data class At(val hour: Int, val minute: Int) : ScheduleChoice
}

object ScheduledDownloads {
    private const val KEY = "scheduled_downloads"
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val items: SnapshotStateList<ScheduledDownload> = mutableStateListOf()
    private var loaded = false

    @Synchronized
    fun load() {
        if (loaded) return
        loaded = true
        runCatching { json.decodeFromString<List<ScheduledDownload>>(KEY.getString("[]")) }
            .onSuccess { items.addAll(it) }
    }

    private fun save() {
        KEY.updateString(json.encodeToString(items.toList()))
    }

    /** Next time the clock shows [hour]:[minute], strictly after [now]. */
    internal fun nextOccurrence(now: Long, hour: Int, minute: Int): Long {
        val cal =
            Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        if (cal.timeInMillis <= now) cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }

    internal fun triggerFor(choice: ScheduleChoice, now: Long = System.currentTimeMillis()): Long? =
        when (choice) {
            ScheduleChoice.NoTime,
            ScheduleChoice.OnWifi -> null
            ScheduleChoice.InOneHour -> now + 60 * 60 * 1000L
            ScheduleChoice.Tonight -> nextOccurrence(now, 2, 0)
            is ScheduleChoice.At -> nextOccurrence(now, choice.hour, choice.minute)
        }

    fun schedule(
        context: Context,
        url: String,
        title: String,
        preferences: DownloadUtil.DownloadPreferences,
        choice: ScheduleChoice,
        direct: Task.TypeInfo.DirectFile? = null,
        autoRetry: Boolean = true,
    ) {
        load()
        val item =
            ScheduledDownload(
                url = url,
                title = title.ifBlank { url },
                preferences = preferences,
                triggerAt = triggerFor(choice),
                whenWifi = choice == ScheduleChoice.OnWifi,
                direct = direct,
                autoRetry = autoRetry,
            )
        items.add(0, item)
        save()
        setAlarm(context, item)
    }

    fun cancel(context: Context, id: String) {
        load()
        val item = items.find { it.id == id } ?: return
        items.remove(item)
        save()
        cancelAlarm(context, item)
    }

    /** Move the item into the real download queue now. */
    fun startNow(context: Context, id: String) {
        load()
        val item = items.find { it.id == id } ?: return
        items.remove(item)
        save()
        cancelAlarm(context, item)
        val downloader = GlobalContext.get().get<DownloaderV2>()
        val task =
            item.direct?.let { Task(url = item.url, type = it, preferences = item.preferences) }
                ?: Task(url = item.url, preferences = item.preferences)
        // The retry choice goes in with the task: set afterwards, a failure in the first
        // moments could already have been retried.
        val title = item.direct?.fileName ?: item.title.ifBlank { item.url }
        downloader.enqueue(
            task,
            Task.State(
                Task.DownloadState.Idle,
                null,
                Task.ViewState(url = item.url, title = title),
                Task.Meta(autoRetry = item.autoRetry),
            ),
        )
    }

    /** Start everything whose time has come. */
    fun runDue(context: Context) {
        load()
        val now = System.currentTimeMillis()
        items.filter { (it.triggerAt ?: Long.MAX_VALUE) <= now }.forEach { startNow(context, it.id) }
    }

    /** Called when an unmetered Wi-Fi connection appears. */
    fun runWifi(context: Context) {
        load()
        items.filter { it.whenWifi }.forEach { startNow(context, it.id) }
    }

    fun exportJson(): String {
        load()
        return json.encodeToString(items.toList())
    }

    /** From a backup file. Replace drops what is scheduled now; merge keeps it and skips ids it already has. */
    fun importJson(context: Context, text: String, replace: Boolean): Int {
        load()
        val incoming = runCatching { json.decodeFromString<List<ScheduledDownload>>(text) }.getOrDefault(emptyList())
        if (replace) {
            items.toList().forEach { cancelAlarm(context, it) }
            items.clear()
        }
        val fresh = incoming.filter { new -> items.none { it.id == new.id } }
        items.addAll(fresh)
        save()
        fresh.forEach { setAlarm(context, it) }
        runDue(context)
        return fresh.size
    }

    fun rescheduleAll(context: Context) {
        load()
        items.forEach { setAlarm(context, it) }
    }

    private fun pending(context: Context, item: ScheduledDownload): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            item.id.hashCode(),
            Intent(context, ScheduledDownloadReceiver::class.java).setAction("downit.SCHEDULED"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun setAlarm(context: Context, item: ScheduledDownload) {
        val at = item.triggerAt ?: return
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // Inexact on purpose: no exact-alarm permission needed, a few minutes of drift is fine.
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(context, item))
    }

    private fun cancelAlarm(context: Context, item: ScheduledDownload) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pending(context, item))
    }
}

/**
 * Alarms for scheduled downloads, and the boot / app-updated wake-up. Starting
 * the process is enough for unfinished downloads: App.onCreate brings the
 * saved queue back once yt-dlp is ready.
 */
class ScheduledDownloadReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            ScheduledDownloads.rescheduleAll(context)
        }
        ScheduledDownloads.runDue(context)
    }
}
