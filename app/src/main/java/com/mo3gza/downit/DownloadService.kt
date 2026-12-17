package com.mo3gza.downit

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import com.mo3gza.downit.util.NotificationUtil
import com.mo3gza.downit.util.NotificationUtil.SERVICE_NOTIFICATION_ID

private const val TAG = "DownloadService"

/** Holds the download notification so Android keeps the app alive while the queue runs. */
class DownloadService : Service() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder {
        promote()
        return DownloadServiceBinder()
    }

    /**
     * Shows the download notification and keeps the process alive. Android 12+ refuses
     * this while the app is in the background (a download resumed after the network came
     * back, or a scheduled one) unless battery optimisation is off for the app: then the
     * queue carries on without it, and the next time an app screen opens it is tried again.
     */
    private fun promote() {
        if (isForeground) return
        val pendingIntent: PendingIntent =
            Intent(this, MainActivity::class.java).let { notificationIntent ->
                PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)
            }
        val notification = NotificationUtil.makeServiceNotification(pendingIntent)
        val type =
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        isForeground =
            try {
                ServiceCompat.startForeground(this, SERVICE_NOTIFICATION_ID, notification, type)
                true
            } catch (e: Exception) {
                Log.w(TAG, "foreground start refused: ${e.message}")
                false
            }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(TAG, "onUnbind: ")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
        isForeground = false
        stopSelf()
        return super.onUnbind(intent)
    }

    private var isForeground = false

    companion object {
        @Volatile private var instance: DownloadService? = null

        /** An app screen is visible: a download notification refused earlier can be shown now. */
        fun promoteIfRunning() {
            instance?.let { service -> android.os.Handler(service.mainLooper).post { service.promote() } }
        }
    }

    inner class DownloadServiceBinder : Binder() {
        fun getService(): DownloadService = this@DownloadService
    }
}
