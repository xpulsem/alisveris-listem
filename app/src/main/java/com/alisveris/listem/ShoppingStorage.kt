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
        val cutoff = System.currentTimeMillis() - TOMBSTONE_TTL_MS
        val arr = JSONArray()
        lists.forEach { list ->
            val delObj = JSONObject()
            list.deletedIds
                .filterValues { it >= cutoff }
                .forEach { (k, v) -> delObj.put(k, v) }

            val obj = JSONObject().apply {
                put("id", list.id)
                put("name", list.name)
                put("emoji", list.emoji)
                put("roomCode", list.roomCode)
                put("useCustomFirebase", list.useCustomFirebase)
                put("lastSyncedAt", list.lastSyncedAt)
                put("updatedAt", list.updatedAt)
                put("deletedIds", delObj)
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

    fun loadCustomRecipes(): List<MealRecipe> {
        val raw = prefs.getString(KEY_CUSTOM_RECIPES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    val ingArr = o.optJSONArray("ingredients") ?: JSONArray()
                    val ings = buildList {
                        for (j in 0 until ingArr.length()) {
                            val io = ingArr.optJSONObject(j) ?: continue
                            val iName = io.optString("name", "").trim()
                            if (iName.isEmpty()) continue
                            add(
                                RecipeIngredient(
                                    name = iName,
                                    qty = io.optInt("qty", 1).coerceIn(1, 999),
                                    unit = io.optString("unit", ""),
                                    categoryId = io.optString("cat", "diger"),
                                    note = io.optString("note", "")
                                )
                            )
                        }
                    }
                    val inst = o.optString("instructions", "")
                    val pathsList = buildList {
                        val pArr = o.optJSONArray("screenshotPaths")
                        if (pArr != null) {
                            for (k in 0 until pArr.length()) {
                                val p = pArr.optString(k, "").trim()
                                if (p.isNotEmpty()) add(p)
                            }
                        }
                        if (isEmpty()) {
                            val legacy = o.optString("screenshotPath", "").trim()
                            if (legacy.isNotEmpty()) add(legacy)
                        }
                    }
                    if (ings.isNotEmpty() || inst.isNotBlank() || pathsList.isNotEmpty()) {
                        add(
                            MealRecipe(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                name = name,
                                emoji = o.optString("emoji", "🍽️").ifBlank { "🍽️" },
                                servings = o.optInt("servings", 2).coerceIn(1, 20),
                                ingredients = ings,
                                instructions = inst,
                                screenshotPaths = pathsList,
                                sourceTag = o.optString("sourceTag", ""),
                                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                                isCustom = true
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomRecipes(recipes: List<MealRecipe>) {
        val arr = JSONArray()
        recipes.filter { it.isCustom }.forEach { r ->
            val ingArr = JSONArray()
            r.ingredients.forEach { ing ->
                ingArr.put(JSONObject().apply {
                    put("name", ing.name)
                    put("qty", ing.qty)
                    put("unit", ing.unit)
                    put("cat", ing.categoryId)
                    put("note", ing.note)
                })
            }
            val pathsArr = JSONArray()
            r.screenshotPaths.filter { it.isNotBlank() }.forEach { pathsArr.put(it) }
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("name", r.name)
                put("emoji", r.emoji)
                put("servings", r.servings)
                put("instructions", r.instructions)
                put("screenshotPath", r.primaryScreenshotPath)
                put("screenshotPaths", pathsArr)
                put("sourceTag", r.sourceTag)
                put("createdAt", r.createdAt)
                put("ingredients", ingArr)
            })
        }
        prefs.edit().putString(KEY_CUSTOM_RECIPES, arr.toString()).apply()
    }

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val created = "dev_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    fun isEventSeen(eventId: String): Boolean {
        if (eventId.isBlank()) return false
        val raw = prefs.getString(KEY_SEEN_EVENTS, "") ?: ""
        return raw.split(",").any { it == eventId }
    }

    fun markEventSeen(eventId: String) {
        if (eventId.isBlank()) return
        val raw = prefs.getString(KEY_SEEN_EVENTS, "") ?: ""
        val current = raw.split(",").filter { it.isNotBlank() }.toMutableList()
        if (eventId !in current) {
            current.add(0, eventId)
            val trimmed = current.take(250)
            prefs.edit().putString(KEY_SEEN_EVENTS, trimmed.joinToString(",")).apply()
        }
    }

    fun loadSettings(): AppSettings {
        val sortName = prefs.getString(KEY_SORT, SortMode.URGENT.name) ?: SortMode.URGENT.name
        val sortMode = SortMode.entries.firstOrNull { it.name == sortName } ?: SortMode.URGENT

        return AppSettings(
            sortMode = sortMode,
            memberName = prefs.getString(KEY_MEMBER_NAME, "") ?: "",
            firebaseUrl = prefs.getString(KEY_FIREBASE_URL, "") ?: "",
            activeListId = prefs.getString(KEY_ACTIVE_LIST_ID, "") ?: "",
            backgroundSyncEnabled = prefs.getBoolean(KEY_BG_SYNC_ENABLED, true),
            paletteId = prefs.getString(KEY_PALETTE_ID, "teal") ?: "teal",
            oemBackgroundSetupDone = prefs.getBoolean(KEY_OEM_BG_DONE, false)
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit().apply {
            putString(KEY_SORT, settings.sortMode.name)
            putString(KEY_MEMBER_NAME, settings.memberName)
            putString(KEY_FIREBASE_URL, settings.firebaseUrl)
            putString(KEY_ACTIVE_LIST_ID, settings.activeListId)
            putBoolean(KEY_BG_SYNC_ENABLED, settings.backgroundSyncEnabled)
            putString(KEY_PALETTE_ID, settings.paletteId)
            putBoolean(KEY_OEM_BG_DONE, settings.oemBackgroundSetupDone)
            apply()
        }
    }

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

    fun saveRecipeScreenshot(uri: Uri): String? {
        return try {
            val maxEdge = if (DeviceOptimizer.isLowRamTier(context)) 1080 else 1440
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sample = 1
            while (maxDim / (sample * 2) >= maxEdge) sample *= 2

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val rawBmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null

            val ratio = minOf(maxEdge.toFloat() / rawBmp.width, maxEdge.toFloat() / rawBmp.height, 1f)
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

            val dir = File(context.filesDir, "recipe_photos").apply { mkdirs() }
            val outFile = File(dir, "rec_${UUID.randomUUID().toString().take(8)}.jpg")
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
            ImageCache.evict(path)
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
                    val delMap = HashMap<String, Long>()
                    o.optJSONObject("deletedIds")?.let { dObj ->
                        val keys = dObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            delMap[k] = dObj.optLong(k, 0L)
                        }
                    }
                    add(
                        ShoppingListModel(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            name = name,
                            emoji = o.optString("emoji", "🛒").ifBlank { "🛒" },
                            items = parseItemsArray(itemsArr),
                            deletedIds = delMap,
                            roomCode = o.optString("roomCode", ""),
                            useCustomFirebase = o.optBoolean("useCustomFirebase", false),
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
        // Fixed old timestamps ensure starter items never override real edits/deletions when joining a family room
        val baseTs = 1_700_000_000_000L
        return listOf(
            ShoppingItem("d1", "Süt", 2, "L", "sut", "Tam yağlı", false, false, "", "", baseTs + 1, baseTs + 1),
            ShoppingItem("d2", "Domates", 1, "kg", "manav", "Salkım", false, false, "", "", baseTs + 2, baseTs + 2),
            ShoppingItem("d3", "Ekmek", 2, "adet", "firin", "", true, false, "", "", baseTs + 3, baseTs + 3),
            ShoppingItem("d4", "Yumurta", 1, "koli", "sut", "", false, true, "", "", baseTs + 4, baseTs + 4)
        )
    }

    companion object {
        private const val PREFS_NAME = "alisveris_listem_prefs"
        private const val KEY_ITEMS_V1 = "items_json"
        private const val KEY_LISTS_V2 = "lists_v2_json"
        private const val KEY_HISTORY = "item_history_v2"
        private const val KEY_CUSTOM_RECIPES = "custom_recipes_v3"
        private const val KEY_SORT = "sort_mode"
        private const val KEY_MEMBER_NAME = "member_name"
        private const val KEY_FIREBASE_URL = "firebase_url"
        private const val KEY_ACTIVE_LIST_ID = "active_list_id"
        private const val KEY_BG_SYNC_ENABLED = "bg_sync_enabled"
        private const val KEY_PALETTE_ID = "palette_id_v34"
        private const val KEY_OEM_BG_DONE = "oem_bg_setup_done_v35"
        private const val KEY_DEVICE_ID = "device_id_v31"
        private const val KEY_SEEN_EVENTS = "seen_events_v31"
        private const val TOMBSTONE_TTL_MS = 30L * 24L * 60L * 60L * 1000L

        fun parseItemsArray(arr: JSONArray): List<ShoppingItem> {
            return buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name", obj.optString("n", "")).trim()
                    if (name.isEmpty()) continue
                    val created = obj.optLong("createdAt", obj.optLong("ca", System.currentTimeMillis()))
                    add(
                        ShoppingItem(
                            id = obj.optString("id", obj.optString("i", UUID.randomUUID().toString())),
                            name = name,
                            qty = obj.optInt("qty", obj.optInt("q", 1)).coerceIn(1, 999),
                            unit = obj.optString("unit", obj.optString("u", "")),
                            categoryId = obj.optString("cat", obj.optString("c", "diger")),
                            note = obj.optString("note", obj.optString("nt", "")),
                            urgent = obj.optBoolean("urgent", obj.optBoolean("ug", false)),
                            done = obj.optBoolean("done", obj.optBoolean("d", false)),
                            photoPath = obj.optString("photoPath", ""),
                            addedBy = obj.optString("addedBy", obj.optString("ab", "")),
                            createdAt = created,
                            updatedAt = obj.optLong("updatedAt", obj.optLong("ua", created))
                        )
                    )
                }
            }
        }

        fun serializeItemsArray(items: List<ShoppingItem>, includeLocalPhoto: Boolean = true, compact: Boolean = false): JSONArray {
            val arr = JSONArray()
            items.forEach { item ->
                if (compact) {
                    arr.put(JSONObject().apply {
                        put("i", item.id)
                        put("n", item.name)
                        if (item.qty != 1) put("q", item.qty)
                        if (item.unit.isNotBlank()) put("u", item.unit)
                        if (item.categoryId != "diger") put("c", item.categoryId)
                        if (item.note.isNotBlank()) put("nt", item.note)
                        if (item.urgent) put("ug", true)
                        if (item.done) put("d", true)
                        if (item.addedBy.isNotBlank()) put("ab", item.addedBy)
                        put("ca", item.createdAt)
                        put("ua", item.updatedAt)
                    })
                } else {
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
            }
            return arr
        }
    }
}
