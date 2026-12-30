package com.alisveris.listem

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ShoppingStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLists(): List<ShoppingListModel> {
        val rawV2 = prefs.getString(KEY_LISTS_V2, null)
        if (!rawV2.isNullOrBlank()) {
            val parsed = parseListsJson(rawV2)
            if (parsed.isNotEmpty()) return parsed
        }

        // Seamless migration from v1 single list
        val rawV1 = prefs.getString(KEY_ITEMS_V1, null)
        val migratedItems = if (!rawV1.isNullOrBlank()) {
            parseItemsArray(JSONArray(rawV1))
        } else {
            defaultStarterItems()
        }

        val initialList = ShoppingListModel(
            id = "list_main",
            name = "Haftalık Market",
            emoji = "🛒",
            items = migratedItems,
            updatedAt = System.currentTimeMillis()
        )
        val listSet = listOf(initialList)
        saveLists(listSet)
        return listSet
    }

    fun saveLists(lists: List<ShoppingListModel>) {
        val arr = JSONArray()
        lists.forEach { list ->
            val obj = JSONObject().apply {
                put("id", list.id)
                put("name", list.name)
                put("emoji", list.emoji)
                put("roomCode", list.roomCode)
                put("lastSyncedAt", list.lastSyncedAt)
                put("updatedAt", list.updatedAt)
                put("items", serializeItemsArray(list.items))
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_LISTS_V2, arr.toString()).apply()
    }

    fun loadHistory(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    add(
                        HistoryEntry(
                            name = name,
                            categoryId = o.optString("cat", "diger"),
                            unit = o.optString("unit", ""),
                            count = o.optInt("count", 1).coerceAtLeast(1),
                            lastUsedAt = o.optLong("lastUsedAt", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordHistory(current: List<HistoryEntry>, name: String, categoryId: String, unit: String): List<HistoryEntry> {
        val key = name.trim().lowercase(SmartCatalog.trLocale)
        if (key.isEmpty()) return current
        val now = System.currentTimeMillis()
        val existingIdx = current.indexOfFirst { it.name.lowercase(SmartCatalog.trLocale) == key }
        val updated = current.toMutableList()
        if (existingIdx >= 0) {
            val old = updated[existingIdx]
            updated[existingIdx] = old.copy(
                categoryId = categoryId,
                unit = unit.ifBlank { old.unit },
                count = old.count + 1,
                lastUsedAt = now
            )
        } else {
            updated.add(HistoryEntry(name.trim(), categoryId, unit.trim(), 1, now))
        }
        val trimmed = updated.sortedByDescending { it.count * 10 + (if (now - it.lastUsedAt < 14L * 86400_000L) 5 else 0) }.take(150)
        saveHistory(trimmed)
        return trimmed
    }

    private fun saveHistory(history: List<HistoryEntry>) {
        val arr = JSONArray()
        history.forEach { h ->
            arr.put(JSONObject().apply {
                put("name", h.name)
                put("cat", h.categoryId)
                put("unit", h.unit)
                put("count", h.count)
                put("lastUsedAt", h.lastUsedAt)
            })
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadSettings(): AppSettings {
        val darkOverride = when (prefs.getString(KEY_THEME, null)) {
            "dark" -> true
            "light" -> false
            else -> null
        }
        val sortName = prefs.getString(KEY_SORT, SortMode.AISLE.name) ?: SortMode.AISLE.name
        val sortMode = SortMode.entries.firstOrNull { it.name == sortName } ?: SortMode.AISLE
        val aisleRaw = prefs.getString(KEY_AISLE_ORDER, "") ?: ""
        val aisleOrder = if (aisleRaw.isBlank()) emptyList() else aisleRaw.split(",").filter { it.isNotBlank() }

        return AppSettings(
            darkThemeOverride = darkOverride,
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, false),
            groupByAisle = prefs.getBoolean(KEY_GROUP_BY_AISLE, true),
            sortMode = sortMode,
            memberName = prefs.getString(KEY_MEMBER_NAME, "") ?: "",
            firebaseUrl = prefs.getString(KEY_FIREBASE_URL, "") ?: "",
            aisleOrder = aisleOrder,
            activeListId = prefs.getString(KEY_ACTIVE_LIST_ID, "") ?: ""
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit().apply {
            when (settings.darkThemeOverride) {
                true -> putString(KEY_THEME, "dark")
                false -> putString(KEY_THEME, "light")
                null -> remove(KEY_THEME)
            }
            putBoolean(KEY_KEEP_SCREEN_ON, settings.keepScreenOn)
            putBoolean(KEY_GROUP_BY_AISLE, settings.groupByAisle)
            putString(KEY_SORT, settings.sortMode.name)
            putString(KEY_MEMBER_NAME, settings.memberName)
            putString(KEY_FIREBASE_URL, settings.firebaseUrl)
            putString(KEY_AISLE_ORDER, settings.aisleOrder.joinToString(","))
            putString(KEY_ACTIVE_LIST_ID, settings.activeListId)
            apply()
        }
    }

    /**
     * Copies a picked photo URI into app-private storage, downscaled to max 600px JPEG.
     */
    fun saveItemPhoto(uri: Uri): String? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sample = 1
            while (maxDim / sample > 600) sample *= 2

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val rawBmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null

            val ratio = minOf(600f / rawBmp.width, 600f / rawBmp.height, 1f)
            val scaled = if (ratio < 1f) {
                Bitmap.createScaledBitmap(
                    rawBmp,
                    (rawBmp.width * ratio).toInt().coerceAtLeast(1),
                    (rawBmp.height * ratio).toInt().coerceAtLeast(1),
                    true
                ).also { rawBmp.recycle() }
            } else {
                rawBmp
            }

            val dir = File(context.filesDir, "item_photos").apply { mkdirs() }
            val outFile = File(dir, "img_${UUID.randomUUID().toString().take(8)}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            scaled.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deletePhotoFile(path: String) {
        if (path.isBlank()) return
        try {
            val f = File(path)
            if (f.exists()) f.delete()
        } catch (_: Exception) {
        }
    }

    private fun parseListsJson(raw: String): List<ShoppingListModel> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    val itemsArr = o.optJSONArray("items") ?: JSONArray()
                    add(
                        ShoppingListModel(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            name = name,
                            emoji = o.optString("emoji", "🛒").ifBlank { "🛒" },
                            items = parseItemsArray(itemsArr),
                            roomCode = o.optString("roomCode", ""),
                            lastSyncedAt = o.optLong("lastSyncedAt", 0L),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun defaultStarterItems(): List<ShoppingItem> {
        val now = System.currentTimeMillis()
        return listOf(
            ShoppingItem("d1", "Süt", 2, "L", "sut", "Tam yağlı", false, false, "", "", now - 3000, now - 3000),
            ShoppingItem("d2", "Domates", 1, "kg", "manav", "Salkım", false, false, "", "", now - 2000, now - 2000),
            ShoppingItem("d3", "Ekmek", 2, "adet", "firin", "", true, false, "", "", now - 1000, now - 1000),
            ShoppingItem("d4", "Yumurta", 1, "koli", "sut", "", false, true, "", "", now - 4000, now - 4000)
        )
    }

    companion object {
        private const val PREFS_NAME = "alisveris_listem_prefs"
        private const val KEY_ITEMS_V1 = "items_json"
        private const val KEY_LISTS_V2 = "lists_v2_json"
        private const val KEY_HISTORY = "item_history_v2"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        private const val KEY_GROUP_BY_AISLE = "group_by_aisle"
        private const val KEY_SORT = "sort_mode"
        private const val KEY_MEMBER_NAME = "member_name"
        private const val KEY_FIREBASE_URL = "firebase_url"
        private const val KEY_AISLE_ORDER = "aisle_order"
        private const val KEY_ACTIVE_LIST_ID = "active_list_id"

        fun parseItemsArray(arr: JSONArray): List<ShoppingItem> {
            return buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    val created = obj.optLong("createdAt", System.currentTimeMillis())
                    add(
                        ShoppingItem(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = name,
                            qty = obj.optInt("qty", 1).coerceIn(1, 999),
                            unit = obj.optString("unit", ""),
                            categoryId = obj.optString("cat", "diger"),
                            note = obj.optString("note", ""),
                            urgent = obj.optBoolean("urgent", false),
                            done = obj.optBoolean("done", false),
                            photoPath = obj.optString("photoPath", ""),
                            addedBy = obj.optString("addedBy", ""),
                            createdAt = created,
                            updatedAt = obj.optLong("updatedAt", created)
                        )
                    )
                }
            }
        }

        fun serializeItemsArray(items: List<ShoppingItem>, includeLocalPhoto: Boolean = true): JSONArray {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("qty", item.qty)
                    put("unit", item.unit)
                    put("cat", item.categoryId)
                    put("note", item.note)
                    put("urgent", item.urgent)
                    put("done", item.done)
                    if (includeLocalPhoto && item.photoPath.isNotBlank()) {
                        put("photoPath", item.photoPath)
                    }
                    put("addedBy", item.addedBy)
                    put("createdAt", item.createdAt)
                    put("updatedAt", item.updatedAt)
                })
            }
            return arr
        }
    }
}
