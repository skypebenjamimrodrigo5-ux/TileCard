package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.example.MainActivity
import com.example.R
import com.example.model.LiveNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap

private data class NotificationActionHandle(
    val contentIntent: PendingIntent?,
    val replyAction: Notification.Action?,
    val remoteInput: android.app.RemoteInput?,
    val isClearable: Boolean
)

object NotificationStore {
    private val _notifications = MutableStateFlow<List<LiveNotification>>(emptyList())
    val notifications: StateFlow<List<LiveNotification>> = _notifications.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val actionHandles = ConcurrentHashMap<String, NotificationActionHandle>()
    private var serviceRef: WeakReference<LauncherNotificationListenerService>? = null

    fun attachService(service: LauncherNotificationListenerService?) {
        serviceRef = service?.let { WeakReference(it) }
    }

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    fun updateFromStatusBarNotifications(
        context: Context,
        sbns: Array<StatusBarNotification>?
    ) {
        if (sbns == null) {
            _notifications.value = emptyList()
            actionHandles.clear()
            return
        }

        val pm = context.packageManager
        val list = mutableListOf<LiveNotification>()
        val activeKeys = HashSet<String>()

        sbns.sortedByDescending { it.postTime }.forEach { sbn ->
            val notification = sbn.notification ?: return@forEach
            val isOngoing = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0
            val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
            if (isGroupSummary || (isOngoing && isGroupSummary)) {
                return@forEach
            }

            val extras = notification.extras
            val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
            val text = bigText ?: extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()

            if (title.isBlank() && text.isBlank()) return@forEach

            val appLabel = try {
                val appInfo = pm.getApplicationInfo(sbn.packageName, 0)
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                sbn.packageName
            }

            val picture: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                extras?.getParcelable(Notification.EXTRA_PICTURE, Bitmap::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras?.getParcelable(Notification.EXTRA_PICTURE) as? Bitmap
            } ?: run {
                val largeIcon = notification.getLargeIcon()
                val d = largeIcon?.loadDrawable(context)
                (d as? BitmapDrawable)?.bitmap
            }

            var replyAction: Notification.Action? = null
            var remoteInput: android.app.RemoteInput? = null
            notification.actions?.forEach { action ->
                val inputs = action.remoteInputs
                if (inputs != null && inputs.isNotEmpty() && replyAction == null) {
                    replyAction = action
                    remoteInput = inputs.first()
                }
            }

            val key = sbn.key
            val clearable = sbn.isClearable && !isOngoing
            activeKeys.add(key)
            actionHandles[key] = NotificationActionHandle(
                contentIntent = notification.contentIntent,
                replyAction = replyAction,
                remoteInput = remoteInput,
                isClearable = clearable
            )

            list.add(
                LiveNotification(
                    key = key,
                    packageName = sbn.packageName,
                    appLabel = appLabel,
                    title = title.ifBlank { appLabel },
                    message = text.ifBlank { "Nova notificação" },
                    timestampMillis = sbn.postTime,
                    canReply = replyAction != null && remoteInput != null,
                    replyLabel = replyAction?.title?.toString()?.takeIf { it.isNotBlank() } ?: "Responder",
                    pictureBitmap = picture,
                    hasPendingIntent = notification.contentIntent != null
                )
            )
        }

        actionHandles.keys.retainAll(activeKeys)
        _notifications.value = list
    }

    fun clearAllNotifications(): Int {
        val service = serviceRef?.get()
        val current = _notifications.value
        var cleared = 0
        if (service != null) {
            current.forEach { item ->
                val handle = actionHandles[item.key]
                if (handle == null || handle.isClearable) {
                    runCatching {
                        service.cancelNotification(item.key)
                        cleared++
                    }
                }
            }
        }
        // Keep persistent/ongoing notifications, clear everything else immediately
        val remaining = current.filter { item ->
            val handle = actionHandles[item.key]
            handle != null && !handle.isClearable
        }
        _notifications.value = remaining
        return cleared
    }

    fun openNotification(key: String): Boolean {
        val handle = actionHandles[key] ?: return false
        return try {
            handle.contentIntent?.send()
            handle.contentIntent != null
        } catch (e: Exception) {
            Log.e("NotificationStore", "Failed to open notification intent", e)
            false
        }
    }

    fun sendQuickReply(context: Context, key: String, replyText: String): Boolean {
        val handle = actionHandles[key] ?: return false
        val action = handle.replyAction ?: return false
        val remoteInput = handle.remoteInput ?: return false
        if (replyText.isBlank()) return false

        return try {
            val fillInIntent = Intent()
            val results = Bundle().apply {
                putCharSequence(remoteInput.resultKey, replyText)
            }
            android.app.RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillInIntent, results)
            action.actionIntent.send(context, 0, fillInIntent)
            true
        } catch (e: Exception) {
            Log.e("NotificationStore", "Failed to send remote input reply", e)
            false
        }
    }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(context.packageName)
    }
}

class LauncherNotificationListenerService : NotificationListenerService() {
    override fun onCreate() {
        super.onCreate()
        NotificationStore.attachService(this)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationStore.attachService(this)
        NotificationStore.setConnected(true)
        syncAll()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationStore.setConnected(false)
    }

    override fun onDestroy() {
        NotificationStore.attachService(null)
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        syncAll()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        syncAll()
    }

    private fun syncAll() {
        try {
            NotificationStore.updateFromStatusBarNotifications(applicationContext, activeNotifications)
        } catch (e: Exception) {
            Log.e("LauncherNotifService", "Error syncing active notifications", e)
        }
    }
}

class TestReplyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val results = RemoteInput.getResultsFromIntent(intent)
        val reply = results?.getCharSequence(KEY_TEXT_REPLY)?.toString() ?: return
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 4201)

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val updated = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Resposta enviada pelo TileCard")
            .setContentText("Você respondeu: \"$reply\"")
            .setAutoCancel(true)
            .build()
        nm.notify(notifId, updated)
    }

    companion object {
        const val CHANNEL_ID = "tilecard_test_channel"
        const val KEY_TEXT_REPLY = "key_tilecard_reply"
        const val EXTRA_NOTIF_ID = "extra_notif_id"

        fun postTestNotification(context: Context) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Testes de Live Tile",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notificações reais para testar cartões e resposta rápida no TileCard"
                }
                nm.createNotificationChannel(channel)
            }

            val notifId = 4201
            val openIntent = PendingIntent.getActivity(
                context,
                100,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val replyIntent = Intent(context, TestReplyReceiver::class.java).apply {
                putExtra(EXTRA_NOTIF_ID, notifId)
            }
            val replyPendingIntent = PendingIntent.getBroadcast(
                context,
                101,
                replyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            val remoteInput = RemoteInput.Builder(KEY_TEXT_REPLY)
                .setLabel("Responder via TileCard")
                .build()

            val replyAction = NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_send,
                "Responder",
                replyPendingIntent
            ).addRemoteInput(remoteInput).build()

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("TileCard Live")
                .setContentText("Arraste este tile pro lado e toque aqui para testar a resposta rápida!")
                .setContentIntent(openIntent)
                .addAction(replyAction)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()

            nm.notify(notifId, notification)
        }
    }
}
