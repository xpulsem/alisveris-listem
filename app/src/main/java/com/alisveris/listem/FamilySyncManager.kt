package com.alisveris.listem

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class MergeReport(
    val mergedList: ShoppingListModel,
    val addedCount: Int,
    val updatedCount: Int,
    val removedCount: Int,
    val addedItemNames: List<String> = emptyList(),
    val newlyDoneNames: List<String> = emptyList()
)

object FamilySyncManager {
    private const val CODE_PREFIX = "ALISVERIS2:"
    private const val CLOUD_MSG_PREFIX = "AV3:"
    const val NAME_TOMBSTONE_PREFIX = "~"
    const val NTFY_BASE = "https://ntfy.sh"
    private const val MAX_CLOUD_PAYLOAD_BYTES = 3900

    private val random = SecureRandom()
    private val codeChars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generateRoomCode(): String {
        val part1 = (1..4).map { codeChars[random.nextInt(codeChars.length)] }.joinToString("")
        val part2 = (1..2).map { codeChars[random.nextInt(codeChars.length)] }.joinToString("")
        return "EV-$part1-$part2"
    }

    fun normalizeRoomCode(raw: String): String {
        return raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9-]"), "")
    }

    fun nameKey(name: String): String = name.trim().lowercase(SmartCatalog.trLocale)

    fun nameTombstoneKey(name: String): String = "$NAME_TOMBSTONE_PREFIX${nameKey(name)}"

    /**
     * Generates a strictly monotonic timestamp guaranteed to be newer than the list's latest
     * state and all referenced timestamps — completely immune to clock skew between phones.
     */
    fun nextTimestamp(list: ShoppingListModel, vararg extraTimestamps: Long): Long {
        var maxTs = maxOf(System.currentTimeMillis(), list.updatedAt)
        list.items.forEach { if (it.updatedAt > maxTs) maxTs = it.updatedAt }
        list.deletedIds.values.forEach { if (it > maxTs) maxTs = it }
        extraTimestamps.forEach { if (it > maxTs) maxTs = it }
        return maxTs + 1L
    }

    fun buildRoomInviteMessage(list: ShoppingListModel): String {
        val code = normalizeRoomCode(list.roomCode)
        return buildString {
            appendLine("${list.emoji} ${list.name} — Canlı Aile Odası")
            appendLine("Oda Kodu: $code")
            appendLine()
            appendLine("📲 Katılmak için uygulamada Aile Paylaşımı bölümüne girip bu kodu yazmanız veya aşağıdaki bağlantıya dokunmanız yeterli:")
            appendLine("alisverislistem://room?code=$code")
        }.trim()
    }

    fun buildFamilyShareMessage(list: ShoppingListModel, includeDone: Boolean = false): String {
        val token = encodeListToken(list)
        val pending = list.items.filter { !it.done }
        val done = list.items.filter { it.done }

        return buildString {
            appendLine("${list.emoji} ${list.name}")
            if (pending.isNotEmpty()) {
                pending.forEach { item ->
                    val star = if (item.urgent) "★ " else ""
                    val amount = if (item.unit.isNotBlank()) "${item.qty} ${item.unit}" else "${item.qty}x"
                    val notePart = if (item.note.isNotBlank()) " — ${item.note}" else ""
                    appendLine("• $star${item.name} ($amount)$notePart")
                }
            } else {
                appendLine("(Alınacak ürün kalmadı)")
            }
            if (includeDone && done.isNotEmpty()) {
                appendLine()
                appendLine("Alınanlar:")
                done.forEach { item -> appendLine("✓ ${item.name}") }
            }
            appendLine()
            appendLine("📲 Uygulamada birleştirmek için bu mesajı kopyalayıp 'Aile Paylaşımı → Panodan Al' deyin:")
            appendLine("$CODE_PREFIX$token")
        }.trim()
    }

    fun buildPlainTextSummary(list: ShoppingListModel): String {
        val pending = list.items.filter { !it.done }
        if (pending.isEmpty()) return "${list.emoji} ${list.name}: Alınacak ürün yok."
        return buildString {
            appendLine("${list.emoji} ${list.name}:")
            pending.forEach { item ->
                val star = if (item.urgent) "★ " else ""
                val amount = if (item.unit.isNotBlank()) "${item.qty} ${item.unit}" else "${item.qty}x"
                val notePart = if (item.note.isNotBlank()) " (${item.note})" else ""
                appendLine("• $star${item.name} - $amount$notePart")
            }
        }.trim()
    }

    fun encodeListToken(list: ShoppingListModel): String {
        val json = serializeEnvelope(SyncEnvelope(list = list), compact = true).toString()
        val compressed = gzipBytes(json.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(compressed, Base64.URL_SAFE or Base64.NO_WRAP)
    }

    fun extractRoomCodeFromText(rawText: String): String? {
        val linkMatch = Regex("alisverislistem://room\\?code=([A-Za-z0-9-]+)", RegexOption.IGNORE_CASE).find(rawText)
        if (linkMatch != null) return normalizeRoomCode(linkMatch.groupValues[1])

        val labelMatch = Regex("Oda Kodu\\s*:\\s*([A-Za-z0-9-]+)", RegexOption.IGNORE_CASE).find(rawText)
        if (labelMatch != null) return normalizeRoomCode(labelMatch.groupValues[1])
        return null
    }

    fun decodeFromText(rawText: String): Result<ShoppingListModel> {
        return runCatching {
            val trimmed = rawText.trim()
            if (trimmed.isEmpty()) error("Metin boş.")

            val linkRegex = Regex("alisverislistem://import\\?d=([A-Za-z0-9_\\-=\\s]+)")
            val linkMatch = linkRegex.find(trimmed)

            val codeRegex = Regex("ALISVERIS2:([A-Za-z0-9_\\-=\\s]+)")
            val codeMatch = codeRegex.find(trimmed)

            val jsonStr = when {
                linkMatch != null -> gunzipBase64(linkMatch.groupValues[1].replace(Regex("\\s+"), ""))
                codeMatch != null -> gunzipBase64(codeMatch.groupValues[1].replace(Regex("\\s+"), ""))
                trimmed.startsWith("{") -> trimmed
                else -> error("Geçerli bir aile paylaşım kodu bulunamadı.")
            }
            deserializeEnvelope(JSONObject(jsonStr)).list
        }
    }

    private fun gzipBytes(raw: ByteArray): ByteArray {
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { it.write(raw) }
        return bos.toByteArray()
    }

    private fun gunzipBytes(compressed: ByteArray): ByteArray {
        return GZIPInputStream(ByteArrayInputStream(compressed)).use { it.readBytes() }
    }

    private fun gunzipBase64(token: String): String {
        val bytes = Base64.decode(token, Base64.URL_SAFE)
        return gunzipBytes(bytes).toString(Charsets.UTF_8)
    }

    fun serializeEnvelope(envelope: SyncEnvelope, compact: Boolean = true, maxTombstones: Int = 120): JSONObject {
        val list = envelope.list
        val delObj = JSONObject()
        list.deletedIds.entries
            .sortedByDescending { it.value }
            .take(maxTombstones)
            .forEach { (k, v) -> delObj.put(k, v) }

        return JSONObject().apply {
            put("v", 5)
            put("id", list.id)
            put("name", list.name)
            put("emoji", list.emoji)
            put("roomCode", list.roomCode)
            put("updatedAt", list.updatedAt)
            if (envelope.eventId.isNotBlank()) put("eid", envelope.eventId)
            if (envelope.actorDeviceId.isNotBlank()) put("dev", envelope.actorDeviceId)
            if (envelope.actorName.isNotBlank()) put("act", envelope.actorName)
            if (envelope.actionText.isNotBlank()) put("msg", envelope.actionText)
            if (envelope.isPing) put("ping", true)
            put("ts", envelope.sentAt)
            if (delObj.length() > 0) put("del", delObj)
            put("items", ShoppingStorage.serializeItemsArray(list.items, includeLocalPhoto = false, compact = compact))
        }
    }

    fun deserializeEnvelope(obj: JSONObject): SyncEnvelope {
        val itemsArr = obj.optJSONArray("items") ?: JSONArray()
        val delMap = HashMap<String, Long>()
        (obj.optJSONObject("del") ?: obj.optJSONObject("deletedIds"))?.let { dObj ->
            val keys = dObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                delMap[k] = dObj.optLong(k, 0L)
            }
        }
        val list = ShoppingListModel(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = obj.optString("name", "Paylaşılan Liste").ifBlank { "Paylaşılan Liste" },
            emoji = obj.optString("emoji", "🛒").ifBlank { "🛒" },
            items = ShoppingStorage.parseItemsArray(itemsArr),
            deletedIds = delMap,
            roomCode = obj.optString("roomCode", ""),
            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
        )
        return SyncEnvelope(
            list = list,
            eventId = obj.optString("eid", ""),
            actorDeviceId = obj.optString("dev", ""),
            actorName = obj.optString("act", ""),
            actionText = obj.optString("msg", ""),
            isPing = obj.optBoolean("ping", false),
            sentAt = obj.optLong("ts", list.updatedAt)
        )
    }

    /**
     * Commutative, idempotent CRDT-style LWW merge with dual tombstones (item ID + normalized name).
     * - Deletions ALWAYS beat older item timestamps even across different UUIDs for the same product.
     * - Re-adding a deleted product later with a newer timestamp (> tombstone) cleanly restores it.
     * - Concurrent additions from different devices are preserved without overwriting each other.
     */
    fun mergeLists(local: ShoppingListModel, incoming: ShoppingListModel): MergeReport {
        val combinedDeleted = HashMap<String, Long>(local.deletedIds)
        incoming.deletedIds.forEach { (id, ts) ->
            val cur = combinedDeleted[id] ?: 0L
            if (ts > cur) combinedDeleted[id] = ts
        }

        fun effectiveDeletionTs(item: ShoppingItem): Long {
            val byId = combinedDeleted[item.id] ?: 0L
            val byName = combinedDeleted[nameTombstoneKey(item.name)] ?: 0L
            return maxOf(byId, byName)
        }

        val localById = local.items.associateBy { it.id }
        val resultMap = LinkedHashMap<String, ShoppingItem>()
        val pendingNameToId = HashMap<String, String>()
        val doneNameToId = HashMap<String, String>()

        var removed = 0
        local.items.forEach { item ->
            if (effectiveDeletionTs(item) >= item.updatedAt) {
                removed++
            } else {
                resultMap[item.id] = item
                val k = nameKey(item.name)
                if (item.done) doneNameToId[k] = item.id else pendingNameToId[k] = item.id
            }
        }

        var added = 0
        var updated = 0
        val addedNames = mutableListOf<String>()
        val newlyDone = mutableListOf<String>()

        incoming.items.forEach { inc ->
            if (effectiveDeletionTs(inc) >= inc.updatedAt) return@forEach

            val k = nameKey(inc.name)
            val existingId = when {
                resultMap.containsKey(inc.id) -> inc.id
                !inc.done && pendingNameToId.containsKey(k) -> pendingNameToId[k]
                inc.done && doneNameToId.containsKey(k) -> doneNameToId[k]
                else -> null
            }

            if (existingId == null) {
                resultMap[inc.id] = inc
                if (inc.done) doneNameToId[k] = inc.id else pendingNameToId[k] = inc.id
                added++
                if (!inc.done) addedNames.add(inc.name)
            } else {
                val cur = resultMap[existingId]!!
                if (inc.updatedAt > cur.updatedAt) {
                    if (!cur.done && inc.done) newlyDone.add(inc.name)
                    resultMap[existingId] = inc.copy(
                        id = cur.id,
                        photoPath = localById[cur.id]?.photoPath ?: cur.photoPath
                    )
                    updated++
                }
            }
        }

        val merged = local.copy(
            items = resultMap.values.toList(),
            deletedIds = combinedDeleted,
            updatedAt = maxOf(local.updatedAt, incoming.updatedAt)
        )
        return MergeReport(merged, added, updated, removed, addedNames, newlyDone)
    }

    // ==========================================================
    // Built-in Encrypted Always-On Cloud Relay (ntfy.sh + AES-256-GCM)
    // ==========================================================

    private fun sha256(input: String): ByteArray {
        return MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    }

    fun deriveCloudTopic(roomCode: String): String {
        val clean = normalizeRoomCode(roomCode)
        require(clean.length >= 4) { "Oda kodu en az 4 karakter olmalı." }
        val hashHex = sha256("alisveris_listem_v3_topic:$clean").joinToString("") { "%02x".format(it) }
        return "al3_${hashHex.take(28)}"
    }

    fun encryptEnvelopeForRoom(roomCode: String, envelope: SyncEnvelope): String {
        val clean = normalizeRoomCode(roomCode)
        val key = SecretKeySpec(sha256("alisveris_listem_v3_key:$clean"), "AES")
        val normalizedEnv = envelope.copy(list = envelope.list.copy(roomCode = clean))

        fun buildPayload(maxTombstones: Int): String {
            val json = serializeEnvelope(normalizedEnv, compact = true, maxTombstones = maxTombstones).toString()
            val gz = gzipBytes(json.toByteArray(Charsets.UTF_8))
            val iv = ByteArray(12).also { random.nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
            val ct = cipher.doFinal(gz)
            val combined = ByteArray(iv.size + ct.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(ct, 0, combined, iv.size, ct.size)
            return CLOUD_MSG_PREFIX + Base64.encodeToString(combined, Base64.URL_SAFE or Base64.NO_WRAP)
        }

        var payload = buildPayload(120)
        if (payload.length > MAX_CLOUD_PAYLOAD_BYTES) payload = buildPayload(60)
        if (payload.length > MAX_CLOUD_PAYLOAD_BYTES) payload = buildPayload(25)
        if (payload.length > MAX_CLOUD_PAYLOAD_BYTES) {
            error("Liste çok büyük; eski alınan ürünleri temizleyip tekrar deneyin.")
        }
        return payload
    }

    fun decryptEnvelopeForRoom(roomCode: String, message: String): SyncEnvelope? {
        if (!message.startsWith(CLOUD_MSG_PREFIX)) return null
        return try {
            val clean = normalizeRoomCode(roomCode)
            val key = SecretKeySpec(sha256("alisveris_listem_v3_key:$clean"), "AES")
            val combined = Base64.decode(message.removePrefix(CLOUD_MSG_PREFIX).trim(), Base64.URL_SAFE)
            if (combined.size <= 16) return null
            val iv = combined.copyOfRange(0, 12)
            val ct = combined.copyOfRange(12, combined.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            val gz = cipher.doFinal(ct)
            val jsonStr = gunzipBytes(gz).toString(Charsets.UTF_8)
            deserializeEnvelope(JSONObject(jsonStr))
        } catch (_: Exception) {
            null
        }
    }

    suspend fun pushEnvelopeToBuiltInCloud(roomCode: String, envelope: SyncEnvelope): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val topic = deriveCloudTopic(roomCode)
                val payload = encryptEnvelopeForRoom(roomCode, envelope)
                val url = URL("$NTFY_BASE/$topic")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    doOutput = true
                    setRequestProperty("Content-Type", "text/plain; charset=UTF-8")
                    setRequestProperty("Cache", "yes")
                    setRequestProperty("User-Agent", "AlisverisListemAndroid/3.6")
                }
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                conn.disconnect()
                if (code !in 200..299) error("Aile sunucusu yanıt vermedi (HTTP $code)")
            }
        }

    suspend fun pullEnvelopesFromBuiltInCloud(roomCode: String): Result<List<SyncEnvelope>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val topic = deriveCloudTopic(roomCode)
                val url = URL("$NTFY_BASE/$topic/json?poll=1&since=all")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("User-Agent", "AlisverisListemAndroid/3.6")
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    error("Aile sunucusu yanıt vermedi (HTTP $code)")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                conn.disconnect()

                val results = ArrayList<SyncEnvelope>()
                body.lineSequence().forEach { line ->
                    val trimmed = line.trim()
                    if (trimmed.startsWith("{")) {
                        try {
                            val env = JSONObject(trimmed)
                            if (env.optString("event") == "message") {
                                val msg = env.optString("message", "")
                                decryptEnvelopeForRoom(roomCode, msg)?.let { results.add(it) }
                            }
                        } catch (_: Exception) {
                        }
                    }
                }
                results.sortedBy { it.sentAt }
            }
        }

    // ==========================================================
    // Optional Custom Firebase Realtime Database REST API
    // ==========================================================

    private fun buildFirebaseRoomUrl(firebaseBaseUrl: String, roomCode: String): String {
        val cleanBase = firebaseBaseUrl.trim().trimEnd('/')
        val cleanRoom = normalizeRoomCode(roomCode)
        require(cleanBase.startsWith("https://")) { "Firebase adresi https:// ile başlamalı." }
        require(cleanRoom.length >= 4) { "Oda kodu en az 4 karakter olmalı." }
        return "$cleanBase/alisveris_rooms/$cleanRoom.json"
    }

    suspend fun pushEnvelopeToFirebase(firebaseUrl: String, roomCode: String, envelope: SyncEnvelope): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(buildFirebaseRoomUrl(firebaseUrl, roomCode))
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "PUT"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
                val normalized = envelope.copy(list = envelope.list.copy(roomCode = normalizeRoomCode(roomCode)))
                val payload = serializeEnvelope(normalized, compact = false).toString()
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                conn.disconnect()
                if (code !in 200..299) error("Firebase hatası (HTTP $code)")
            }
        }

    suspend fun pullEnvelopesFromFirebase(firebaseUrl: String, roomCode: String): Result<List<SyncEnvelope>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(buildFirebaseRoomUrl(firebaseUrl, roomCode))
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    error("Firebase hatası (HTTP $code)")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
                conn.disconnect()
                if (body.isEmpty() || body == "null") {
                    emptyList()
                } else {
                    listOf(deserializeEnvelope(JSONObject(body)))
                }
            }
        }

    // ==========================================================
    // Race-Free Sync Entrypoints (NEVER hold storageLock across HTTP I/O!)
    // ==========================================================

    /**
     * Fast push of the latest local list state (used when the live stream is already connected).
     * Marks eventId as seen BEFORE sending so self-echoes never re-trigger merges.
     */
    suspend fun pushLatestLocal(
        storage: ShoppingStorage,
        targetListId: String,
        firebaseUrl: String,
        deviceId: String,
        actorName: String,
        actionText: String = "",
        isPing: Boolean = false
    ): Result<MergeReport> {
        val snapshot = SyncEventBus.withStorageLock {
            storage.loadLists().firstOrNull { it.id == targetListId }
        } ?: return Result.failure(IllegalStateException("Liste bulunamadı."))

        val code = normalizeRoomCode(snapshot.roomCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("Geçerli bir oda kodu girin."))

        val eventId = UUID.randomUUID().toString().replace("-", "").take(12)
        SyncEventBus.withStorageLock {
            storage.markEventSeen(eventId)
        }

        val outgoing = SyncEnvelope(
            list = snapshot.copy(roomCode = code),
            eventId = eventId,
            actorDeviceId = deviceId,
            actorName = actorName.trim(),
            actionText = actionText.trim(),
            isPing = isPing,
            sentAt = System.currentTimeMillis()
        )

        val useFb = snapshot.useCustomFirebase && firebaseUrl.trim().startsWith("https://")
        val pushRes = if (useFb) {
            pushEnvelopeToFirebase(firebaseUrl, code, outgoing)
        } else {
            pushEnvelopeToBuiltInCloud(code, outgoing)
        }
        if (pushRes.isFailure) {
            return Result.failure(pushRes.exceptionOrNull() ?: Exception("Sunucuya yazılamadı"))
        }

        // Update lastSyncedAt on the LATEST local list without clobbering edits made during POST
        val syncedList = SyncEventBus.withStorageLock {
            val all = storage.loadLists()
            val cur = all.firstOrNull { it.id == targetListId } ?: snapshot
            val updatedCur = cur.copy(lastSyncedAt = maxOf(cur.lastSyncedAt, snapshot.updatedAt, System.currentTimeMillis()))
            storage.saveLists(all.map { if (it.id == targetListId) updatedCur else it })
            updatedCur
        }
        SyncEventBus.listsChanged.tryEmit(targetListId)

        return Result.success(MergeReport(syncedList, 0, 0, 0))
    }

    /**
     * Full pull -> re-merge against LATEST local storage -> conditional push.
     * Because storageLock is released during HTTP GET and re-acquired for the merge,
     * local edits made while the network request is in flight are NEVER lost or reverted.
     */
    suspend fun syncRoomFull(
        storage: ShoppingStorage,
        targetListId: String,
        firebaseUrl: String,
        deviceId: String,
        actorName: String,
        pushLocalChanges: Boolean,
        actionText: String = "",
        isPing: Boolean = false
    ): Result<MergeReport> {
        val initial = SyncEventBus.withStorageLock {
            storage.loadLists().firstOrNull { it.id == targetListId }
        } ?: return Result.failure(IllegalStateException("Liste bulunamadı."))

        val code = normalizeRoomCode(initial.roomCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("Geçerli bir oda kodu girin."))

        val useFb = initial.useCustomFirebase && firebaseUrl.trim().startsWith("https://")
        val pulledResult = if (useFb) {
            pullEnvelopesFromFirebase(firebaseUrl, code)
        } else {
            pullEnvelopesFromBuiltInCloud(code)
        }

        return pulledResult.fold(
            onFailure = { Result.failure(it) },
            onSuccess = { remoteEnvelopes ->
                var totalAdded = 0
                var totalUpdated = 0
                var totalRemoved = 0
                val allAddedNames = mutableListOf<String>()
                val allDoneNames = mutableListOf<String>()

                // Re-read LATEST local state from storage after HTTP GET finished!
                val (mergedList, shouldPush) = SyncEventBus.withStorageLock {
                    val all = storage.loadLists()
                    val latestLocal = all.firstOrNull { it.id == targetListId } ?: initial
                    var acc = latestLocal.copy(roomCode = code)

                    remoteEnvelopes.forEach { env ->
                        if (env.eventId.isNotBlank()) storage.markEventSeen(env.eventId)
                        // Ignore our own echoes if local already has newer edits; folding idempotently is safe either way
                        if (env.actorDeviceId == deviceId) return@forEach
                        val rep = mergeLists(acc, env.list)
                        acc = rep.mergedList
                        totalAdded += rep.addedCount
                        totalUpdated += rep.updatedCount
                        totalRemoved += rep.removedCount
                        allAddedNames.addAll(rep.addedItemNames)
                        allDoneNames.addAll(rep.newlyDoneNames)
                    }

                    val changed = totalAdded > 0 || totalUpdated > 0 || totalRemoved > 0
                    val latestRemoteTime = remoteEnvelopes.maxOfOrNull { it.list.updatedAt } ?: 0L
                    val needPush = pushLocalChanges || isPing || remoteEnvelopes.isEmpty() || acc.updatedAt > latestRemoteTime

                    val saved = acc.copy(lastSyncedAt = System.currentTimeMillis())
                    if (changed || latestLocal.lastSyncedAt == 0L) {
                        storage.saveLists(all.map { if (it.id == targetListId) saved else it })
                    }
                    saved to needPush
                }

                if (totalAdded > 0 || totalUpdated > 0 || totalRemoved > 0) {
                    SyncEventBus.listsChanged.tryEmit(targetListId)
                }

                if (shouldPush) {
                    val eventId = UUID.randomUUID().toString().replace("-", "").take(12)
                    SyncEventBus.withStorageLock {
                        storage.markEventSeen(eventId)
                    }
                    val outgoing = SyncEnvelope(
                        list = mergedList,
                        eventId = eventId,
                        actorDeviceId = deviceId,
                        actorName = actorName.trim(),
                        actionText = actionText.trim(),
                        isPing = isPing,
                        sentAt = System.currentTimeMillis()
                    )
                    val pushRes = if (useFb) {
                        pushEnvelopeToFirebase(firebaseUrl, code, outgoing)
                    } else {
                        pushEnvelopeToBuiltInCloud(code, outgoing)
                    }
                    if (pushRes.isFailure) {
                        return Result.failure(pushRes.exceptionOrNull() ?: Exception("Sunucuya yazılamadı"))
                    }
                    SyncEventBus.withStorageLock {
                        val all = storage.loadLists()
                        val cur = all.firstOrNull { it.id == targetListId } ?: mergedList
                        val stamped = cur.copy(lastSyncedAt = maxOf(cur.lastSyncedAt, mergedList.updatedAt, System.currentTimeMillis()))
                        storage.saveLists(all.map { if (it.id == targetListId) stamped else it })
                    }
                    SyncEventBus.listsChanged.tryEmit(targetListId)
                }

                Result.success(
                    MergeReport(
                        mergedList = mergedList,
                        addedCount = totalAdded,
                        updatedCount = totalUpdated,
                        removedCount = totalRemoved,
                        addedItemNames = allAddedNames,
                        newlyDoneNames = allDoneNames
                    )
                )
            }
        )
    }
}
