package com.alisveris.listem

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class ShoppingCategory(
    val id: String,
    val label: String,
    val emoji: String
)

data class ShoppingItem(
    val id: String,
    val name: String,
    val qty: Int = 1,
    val unit: String = "",
    val categoryId: String = "diger",
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

object ShoppingCatalog {
    private val trLocale = Locale.forLanguageTag("tr-TR")

    val categories = listOf(
        ShoppingCategory("manav", "Manav", "🥬"),
        ShoppingCategory("sut", "Süt & Kahvaltı", "🥛"),
        ShoppingCategory("et", "Et & Tavuk", "🍗"),
        ShoppingCategory("temel", "Temel Gıda", "🍚"),
        ShoppingCategory("atistirmalik", "Atıştırmalık", "🍪"),
        ShoppingCategory("icecek", "İçecek", "🥤"),
        ShoppingCategory("temizlik", "Temizlik", "🧼"),
        ShoppingCategory("diger", "Diğer", "📦")
    )

    private val byId = categories.associateBy { it.id }

    fun find(id: String): ShoppingCategory = byId[id] ?: categories.last()

    fun guessCategory(name: String, fallback: String = "diger"): String {
        val t = name.lowercase(trLocale)
        return when {
            Regex("(domates|salatalık|biber|soğan|patates|elma|muz|portakal|limon|marul|maydanoz|meyve|sebze|havuç|çilek|avokado|üzüm|sarımsak)").containsMatchIn(t) -> "manav"
            Regex("(süt|yoğurt|peynir|yumurta|tereyağ|kaymak|ayran|kefir|zeytin|bal|reçel)").containsMatchIn(t) -> "sut"
            Regex("(tavuk|et|kıyma|balık|sucuk|salam|sosis|köfte|biftek|hindi|bonfile)").containsMatchIn(t) -> "et"
            Regex("(ekmek|makarna|pirinç|bulgur|un|şeker|tuz|yağ|salça|mercimek|nohut|fasulye|yulaf|baharat)").containsMatchIn(t) -> "temel"
            Regex("(cips|çikolata|bisküvi|gofret|kraker|kuruyemiş|fındık|fıstık|badem|kek)").containsMatchIn(t) -> "atistirmalik"
            Regex("(su|kola|gazoz|kahve|çay|meyve suyu|soda|maden suyu|şurup|enerji)").containsMatchIn(t) -> "icecek"
            Regex("(deterjan|sabun|şampuan|peçete|kağıt|havlu|tuvalet|çamaşır|bulaşık|poşet|diş macunu|sünger|temizleyici)").containsMatchIn(t) -> "temizlik"
            else -> fallback
        }
    }
}

class ShoppingStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadItems(): List<ShoppingItem> {
        val initialized = prefs.getBoolean(KEY_INITIALIZED, false)
        val raw = prefs.getString(KEY_ITEMS, null)
        if (!initialized && raw == null) {
            val defaults = defaultItems()
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            saveItems(defaults)
            return defaults
        }
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    add(
                        ShoppingItem(
                            id = obj.optString("id", "${System.currentTimeMillis()}_$i"),
                            name = name,
                            qty = obj.optInt("qty", 1).coerceIn(1, 999),
                            unit = obj.optString("unit", ""),
                            categoryId = obj.optString("cat", "diger"),
                            done = obj.optBoolean("done", false),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveItems(items: List<ShoppingItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("qty", item.qty)
                put("unit", item.unit)
                put("cat", item.categoryId)
                put("done", item.done)
                put("createdAt", item.createdAt)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_ITEMS, arr.toString()).apply()
    }

    fun loadDarkThemeOverride(): Boolean? {
        return when (prefs.getString(KEY_THEME, null)) {
            "dark" -> true
            "light" -> false
            else -> null
        }
    }

    fun saveDarkThemeOverride(dark: Boolean) {
        prefs.edit().putString(KEY_THEME, if (dark) "dark" else "light").apply()
    }

    private fun defaultItems(): List<ShoppingItem> {
        val now = System.currentTimeMillis()
        return listOf(
            ShoppingItem("d1", "Süt", 2, "L", "sut", false, now - 3000),
            ShoppingItem("d2", "Domates", 1, "kg", "manav", false, now - 2000),
            ShoppingItem("d3", "Ekmek", 2, "adet", "temel", false, now - 1000),
            ShoppingItem("d4", "Yumurta", 1, "paket", "sut", true, now - 4000)
        )
    }

    companion object {
        private const val PREFS_NAME = "alisveris_listem_prefs"
        private const val KEY_ITEMS = "items_json"
        private const val KEY_INITIALIZED = "initialized"
        private const val KEY_THEME = "theme_mode"
    }
}
