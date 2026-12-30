package com.alisveris.listem

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

data class MergeReport(
    val mergedList: ShoppingListModel,
    val addedCount: Int,
    val updatedCount: Int
)

object FamilySyncManager {
    private const val CODE_PREFIX = "ALISVERIS2:"

    fun generateRoomCode(): String {
        val digits = (1000..9999).random()
        return "EV-$digits"
    }

    /**
     * Builds a family-friendly WhatsApp/SMS message that is both human-readable AND contains
     * a compressed sync token + deep link so another family member can import & merge in 1 tap.
     */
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
            appendLine("📲 Aile listesini uygulamada birleştirmek için bu mesajı kopyalayıp 'Aile Paylaşımı → Panodan Al' deyin:")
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
        val json = serializeListForSync(list).toString()
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { gzip ->
            gzip.write(json.toByteArray(Charsets.UTF_8))
        }
        return Base64.encodeToString(bos.toByteArray(), Base64.URL_SAFE or Base64.NO_WRAP)
    }

    /**
     * Extracts and decodes a shared list from a WhatsApp message, clipboard text, deep link, or raw JSON.
     */
    fun decodeFromText(rawText: String): Result<ShoppingListModel> {
        return runCatching {
            val trimmed = rawText.trim()
            if (trimmed.isEmpty()) error("Metin boş.")

            // Case 1: Deep link alisverislistem://import?d=...
            val linkRegex = Regex("alisverislistem://import\\?d=([A-Za-z0-9_\\-=]+)")
            val linkMatch = linkRegex.find(trimmed)

            // Case 2: Embedded sync token ALISVERIS2:...
            val codeRegex = Regex("ALISVERIS2:([A-Za-z0-9_\\-=]+)")
            val codeMatch = codeRegex.find(trimmed)

            val jsonStr = when {
                linkMatch != null -> gunzipBase64(linkMatch.groupValues[1])
                codeMatch != null -> gunzipBase64(codeMatch.groupValues[1])
                trimmed.startsWith("{") -> trimmed
                else -> error("Geçerli bir aile paylaşım kodu bulunamadı.")
            }
            deserializeListFromSync(JSONObject(jsonStr))
        }
    }

    private fun gunzipBase64(token: String): String {
        val bytes = Base64.decode(token, Base64.URL_SAFE)
        return GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readBytes().toString(Charsets.UTF_8) }
    }

    fun serializeListForSync(list: ShoppingListModel): JSONObject {
        return JSONObject().apply {
            put("v", 2)
            put("id", list.id)
            put("name", list.name)
            put("emoji", list.emoji)
            put("roomCode", list.roomCode)
            put("updatedAt", list.updatedAt)
            put("items", ShoppingStorage.serializeItemsArray(list.items, includeLocalPhoto = false))
        }
    }

    fun deserializeListFromSync(obj: JSONObject): ShoppingListModel {
        val itemsArr = obj.optJSONArray("items") ?: org.json.JSONArray()
        return ShoppingListModel(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = obj.optString("name", "Paylaşılan Liste").ifBlank { "Paylaşılan Liste" },
            emoji = obj.optString("emoji", "🛒").ifBlank { "🛒" },
            items = ShoppingStorage.parseItemsArray(itemsArr),
            roomCode = obj.optString("roomCode", ""),
            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
        )
    }

    /**
     * Smart timestamp-based merge between local list and incoming family list.
     * Preserves local photos and newer item states so no family member overwrites another's additions.
     */
    fun mergeLists(local: ShoppingListModel, incoming: ShoppingListModel): MergeReport {
        val resultMap = LinkedHashMap<String, ShoppingItem>()
        val nameIndex = HashMap<String, String>()

        local.items.forEach { item ->
            resultMap[item.id] = item
            nameIndex[item.name.trim().lowercase(SmartCatalog.trLocale)] = item.id
        }

        var added = 0
        var updated = 0

        incoming.items.forEach { inc ->
            val keyName = inc.name.trim().lowercase(SmartCatalog.trLocale)
            val existingId = when {
                resultMap.containsKey(inc.id) -> inc.id
                nameIndex.containsKey(keyName) -> nameIndex[keyName]
                else -> null
            }

            if (existingId == null) {
                resultMap[inc.id] = inc
                nameIndex[keyName] = inc.id
                added++
            } else {
                val cur = resultMap[existingId]!!
                if (inc.updatedAt > cur.updatedAt) {
                    resultMap[existingId] = inc.copy(
                        id = cur.id,
                        photoPath = cur.photoPath // keep local photo if any
                    )
                    updated++
                }
            }
        }

        val merged = local.copy(
            items = resultMap.values.toList(),
            updatedAt = maxOf(local.updatedAt, incoming.updatedAt),
            lastSyncedAt = System.currentTimeMillis()
        )
        return MergeReport(merged, added, updated)
    }

    // ---- Optional Live Family Room Sync via Firebase Realtime Database REST API ----

    private fun buildRoomUrl(firebaseBaseUrl: String, roomCode: String): String {
        val cleanBase = firebaseBaseUrl.trim().trimEnd('/')
        val cleanRoom = roomCode.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "")
        require(cleanBase.startsWith("https://")) { "Veritabanı adresi https:// ile başlamalı." }
        require(cleanRoom.length >= 3) { "Oda kodu en az 3 karakter olmalı." }
        return "$cleanBase/alisveris_rooms/$cleanRoom.json"
    }

    suspend fun pushToLiveRoom(firebaseUrl: String, roomCode: String, list: ShoppingListModel): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(buildRoomUrl(firebaseUrl, roomCode))
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "PUT"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
                val payload = serializeListForSync(list.copy(roomCode = roomCode.trim().uppercase())).toString()
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                conn.disconnect()
                if (code !in 200..299) error("Sunucu hatası (HTTP $code)")
            }
        }

    suspend fun pullFromLiveRoom(firebaseUrl: String, roomCode: String): Result<ShoppingListModel?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(buildRoomUrl(firebaseUrl, roomCode))
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    error("Sunucu hatası (HTTP $code)")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
                conn.disconnect()
                if (body.isEmpty() || body == "null") {
                    null
                } else {
                    deserializeListFromSync(JSONObject(body))
                }
            }
        }
}
