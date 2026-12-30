package com.alisveris.listem

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class FamilySyncService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watcherJobs = mutableMapOf<String, Job>()
    private var watcherConfigs = mutableMapOf<String, String>()
    private var serviceStartedAt = System.currentTimeMillis()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        serviceStartedAt = System.currentTimeMillis()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAllWatchers()
            SyncEventBus.serviceRunning.value = false
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val storage = ShoppingStorage(applicationContext)
        val (settings, connectedLists) = SyncEventBus.withStorageLock {
            storage.loadSettings() to storage.loadLists().filter { it.roomCode.isNotBlank() }
        }

        val summary = when {
            connectedLists.isEmpty() -> "Bağlı aile odası yok"
            connectedLists.size == 1 -> "${connectedLists.first().name} (${connectedLists.first().roomCode}) canlı dinleniyor"
            else -> "${connectedLists.size} aile odası canlı dinleniyor"
        }
        startForegroundSafely(buildStatusNotification(summary))

        if (!settings.backgroundSyncEnabled || connectedLists.isEmpty()) {
            stopAllWatchers()
            SyncEventBus.serviceRunning.value = false
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        SyncEventBus.serviceRunning.value = true
        reconcileWatchers(connectedLists, settings.firebaseUrl)
        return START_STICKY
    }

    override fun onDestroy() {
        stopAllWatchers()
        SyncEventBus.serviceRunning.value = false
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startForegroundSafely(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                STATUS_NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING
            )
        } else {
            startForeground(STATUS_NOTIF_ID, notification)
        }
    }

    private fun stopAllWatchers() {
        watcherJobs.keys.toList().forEach { SyncEventBus.setStreamConnected(it, false) }
        watcherJobs.values.forEach { it.cancel() }
        watcherJobs.clear()
        watcherConfigs.clear()
    }

    private fun reconcileWatchers(connectedLists: List<ShoppingListModel>, firebaseUrl: String) {
        val activeIds = connectedLists.map { it.id }.toSet()

        watcherJobs.keys.filter { it !in activeIds }.toList().forEach { oldId ->
            watcherJobs.remove(oldId)?.cancel()
            watcherConfigs.remove(oldId)
            SyncEventBus.clearRoomState(oldId)
        }

        connectedLists.forEach { list ->
            val configKey = "${list.roomCode}|${list.useCustomFirebase}|$firebaseUrl"
            if (watcherConfigs[list.id] == configKey && watcherJobs[list.id]?.isActive == true) {
                return@forEach
            }
            watcherJobs.remove(list.id)?.cancel()
            watcherConfigs[list.id] = configKey
            watcherJobs[list.id] = serviceScope.launch {
                if (list.useCustomFirebase && firebaseUrl.startsWith("https://")) {
                    watchFirebaseRoomLoop(list.id, list.roomCode, firebaseUrl)
                } else {
                    watchBuiltInCloudStreamLoop(list.id, list.roomCode)
                }
            }
        }
    }

    private suspend fun watchBuiltInCloudStreamLoop(listId: String, roomCode: String) {
        val topic = try {
            FamilySyncManager.deriveCloudTopic(roomCode)
        } catch (e: Exception) {
            SyncEventBus.updateRoomState(listId, SyncState.ERROR, e.message)
            return
        }

        var backoffMs = 3_000L
        var lastEventEpochSec = 0L

        while (serviceScope.isActive) {
            var conn: HttpURLConnection? = null
            try {
                // Use lastEventEpochSec (not +1) so same-second family edits are never skipped; eventId dedup prevents repeats
                val sinceParam = if (lastEventEpochSec > 0L) lastEventEpochSec.toString() else "all"
                val url = URL("${FamilySyncManager.NTFY_BASE}/$topic/json?since=$sinceParam")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15_000
                    readTimeout = 75_000
                    setRequestProperty("Accept", "application/x-ndjson")
                    setRequestProperty("User-Agent", "AlisverisListemAndroid/3.6")
                }

                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("Sunucu hatası (HTTP $code)")
                }

                backoffMs = 3_000L
                SyncEventBus.setStreamConnected(listId, true)
                SyncEventBus.updateRoomState(listId, SyncState.CONNECTED, null)

                // If offline local edits accumulated while disconnected, flush them automatically
                flushOfflineChangesIfNeeded(listId)

                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                    while (serviceScope.isActive) {
                        val line = reader.readLine() ?: break
                        val trimmed = line.trim()
                        if (!trimmed.startsWith("{")) continue
                        val json = try {
                            JSONObject(trimmed)
                        } catch (_: Exception) {
                            continue
                        }
                        val eventType = json.optString("event", "")
                        val eventTime = json.optLong("time", 0L)
                        if (eventTime > lastEventEpochSec) lastEventEpochSec = eventTime

                        when (eventType) {
                            "open", "keepalive" -> {
                                SyncEventBus.setStreamConnected(listId, true)
                                SyncEventBus.updateRoomState(listId, SyncState.CONNECTED, null)
                            }
                            "message" -> {
                                val msg = json.optString("message", "")
                                val envelope = FamilySyncManager.decryptEnvelopeForRoom(roomCode, msg)
                                if (envelope != null) {
                                    handleIncomingEnvelope(listId, envelope)
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                if (!serviceScope.isActive) break
                SyncEventBus.setStreamConnected(listId, false)
                SyncEventBus.updateRoomState(listId, SyncState.ERROR, e.message ?: "Yeniden bağlanıyor...")
            } finally {
                SyncEventBus.setStreamConnected(listId, false)
                try {
                    conn?.disconnect()
                } catch (_: Exception) {
                }
            }

            if (!serviceScope.isActive) break
            delay(backoffMs)
            backoffMs = (backoffMs * 2L).coerceAtMost(20_000L)
        }
    }

    private suspend fun flushOfflineChangesIfNeeded(listId: String) {
        val storage = ShoppingStorage(applicationContext)
        val (target, settings, devId) = SyncEventBus.withStorageLock {
            Triple(
                storage.loadLists().firstOrNull { it.id == listId },
                storage.loadSettings(),
                storage.getOrCreateDeviceId()
            )
        }
        if (target != null && target.roomCode.isNotBlank() && target.updatedAt > target.lastSyncedAt) {
            SyncEventBus.networkMutex.withLock {
                FamilySyncManager.pushLatestLocal(
                    storage = storage,
                    targetListId = listId,
                    firebaseUrl = settings.firebaseUrl,
                    deviceId = devId,
                    actorName = settings.memberName
                )
            }
        }
    }

    private suspend fun watchFirebaseRoomLoop(listId: String, roomCode: String, firebaseUrl: String) {
        while (serviceScope.isActive) {
            val res = FamilySyncManager.pullEnvelopesFromFirebase(firebaseUrl, roomCode)
            res.onSuccess { list ->
                SyncEventBus.setStreamConnected(listId, true)
                SyncEventBus.updateRoomState(listId, SyncState.CONNECTED, null)
                list.forEach { env -> handleIncomingEnvelope(listId, env) }
            }.onFailure { err ->
                SyncEventBus.setStreamConnected(listId, false)
                SyncEventBus.updateRoomState(listId, SyncState.ERROR, err.message)
            }
            delay(8_000L)
        }
    }

    private fun handleIncomingEnvelope(listId: String, envelope: SyncEnvelope) {
        val storage = ShoppingStorage(applicationContext)
        val myDeviceId = SyncEventBus.withStorageLock { storage.getOrCreateDeviceId() }

        // NEVER re-apply our own device's echoed envelopes (prevents stale overwrites & flicker)
        if (envelope.actorDeviceId.isNotBlank() && envelope.actorDeviceId == myDeviceId) {
            if (envelope.eventId.isNotBlank()) {
                SyncEventBus.withStorageLock { storage.markEventSeen(envelope.eventId) }
            }
            return
        }

        var listTitle = ""
        var listEmoji = "🛒"
        var shouldNotify = false
        var notifyText = ""

        SyncEventBus.withStorageLock {
            if (envelope.eventId.isNotBlank() && storage.isEventSeen(envelope.eventId)) {
                return@withStorageLock
            }

            val allLists = storage.loadLists()
            val target = allLists.firstOrNull { it.id == listId } ?: return@withStorageLock
            listTitle = target.name
            listEmoji = target.emoji

            val report = FamilySyncManager.mergeLists(target, envelope.list)
            val changed = report.addedCount > 0 || report.updatedCount > 0 || report.removedCount > 0

            if (changed) {
                val stamped = report.mergedList.copy(lastSyncedAt = System.currentTimeMillis())
                val updatedAll = allLists.map { if (it.id == listId) stamped else it }
                storage.saveLists(updatedAll)
                SyncEventBus.listsChanged.tryEmit(listId)
            }

            if (envelope.eventId.isNotBlank()) {
                storage.markEventSeen(envelope.eventId)
            }

            // Only notify for reasonably fresh events (avoid re-notifying hours-old cached catchup on reboot)
            val isFreshEvent = envelope.sentAt >= serviceStartedAt - 120_000L
            if (isFreshEvent) {
                val actorPrefix = if (envelope.actorName.isNotBlank()) "${envelope.actorName}: " else ""
                when {
                    envelope.isPing && envelope.actionText.isNotBlank() -> {
                        shouldNotify = true
                        notifyText = "$actorPrefix${envelope.actionText}"
                    }
                    changed && envelope.actionText.isNotBlank() -> {
                        shouldNotify = true
                        notifyText = "$actorPrefix${envelope.actionText}"
                    }
                    report.addedItemNames.isNotEmpty() -> {
                        shouldNotify = true
                        val itemsStr = if (report.addedItemNames.size == 1) {
                            "${report.addedItemNames.first()} eklendi"
                        } else {
                            "${report.addedItemNames.take(3).joinToString(", ")} (${report.addedItemNames.size} ürün) eklendi"
                        }
                        notifyText = "$actorPrefix$itemsStr"
                    }
                    report.newlyDoneNames.isNotEmpty() -> {
                        shouldNotify = true
                        val doneStr = if (report.newlyDoneNames.size == 1) {
                            "${report.newlyDoneNames.first()} alındı ✓"
                        } else {
                            "${report.newlyDoneNames.size} ürün alındı ✓"
                        }
                        notifyText = "$actorPrefix$doneStr"
                    }
                    report.removedCount > 0 -> {
                        shouldNotify = true
                        notifyText = "${actorPrefix}Listeden ${report.removedCount} ürün kaldırıldı"
                    }
                }
            }
        }

        if (shouldNotify && notifyText.isNotBlank()) {
            showFamilyUpdateNotification(
                listId = listId,
                title = "$listEmoji $listTitle",
                body = notifyText
            )
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(NotificationManager::class.java) ?: return

        val statusChannel = NotificationChannel(
            CHANNEL_STATUS,
            "Canlı Aile Bağlantısı",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Aile listesinin arka planda anlık dinlenmesi için sessiz bağlantı göstergesi."
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }

        val updatesChannel = NotificationChannel(
            CHANNEL_UPDATES,
            "Aile Listesi Bildirimleri",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Aile bireyleri listeye ürün eklediğinde veya marketten haber verdiğinde anlık bildirim."
            enableVibration(true)
        }

        nm.createNotificationChannel(statusChannel)
        nm.createNotificationChannel(updatesChannel)
    }

    private fun buildStatusNotification(summary: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_stat_shopping)
            .setContentTitle("Aile Sunucusu Aktif")
            .setContentText(summary)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setContentIntent(pi)
            .build()
    }

    private fun showFamilyUpdateNotification(listId: String, title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_LIST_ID, listId)
        }
        val pi = PendingIntent.getActivity(
            this,
            listId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(this, CHANNEL_UPDATES)
            .setSmallIcon(R.drawable.ic_stat_shopping)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val notifId = (System.currentTimeMillis() % 100_000L).toInt() + 2000
        try {
            NotificationManagerCompat.from(this).notify(notifId, notif)
        } catch (_: SecurityException) {
        }
    }

    companion object {
        const val CHANNEL_STATUS = "family_sync_status"
        const val CHANNEL_UPDATES = "family_updates"
        const val STATUS_NOTIF_ID = 1001
        const val ACTION_STOP = "com.alisveris.listem.ACTION_STOP_SYNC"
        const val EXTRA_LIST_ID = "extra_list_id"

        fun refresh(context: Context) {
            val appCtx = context.applicationContext
            val storage = ShoppingStorage(appCtx)
            val (settings, hasRooms) = SyncEventBus.withStorageLock {
                storage.loadSettings() to storage.loadLists().any { it.roomCode.isNotBlank() }
            }

            if (settings.backgroundSyncEnabled && hasRooms) {
                val intent = Intent(appCtx, FamilySyncService::class.java)
                try {
                    ContextCompat.startForegroundService(appCtx, intent)
                } catch (_: Exception) {
                }
            } else if (SyncEventBus.serviceRunning.value) {
                val stopIntent = Intent(appCtx, FamilySyncService::class.java).apply {
                    action = ACTION_STOP
                }
                try {
                    appCtx.startService(stopIntent)
                } catch (_: Exception) {
                }
            }
        }
    }
}
