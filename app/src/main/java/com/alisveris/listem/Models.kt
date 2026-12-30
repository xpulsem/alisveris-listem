package com.alisveris.listem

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
    val note: String = "",
    val urgent: Boolean = false,
    val done: Boolean = false,
    val photoPath: String = "",
    val addedBy: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ShoppingListModel(
    val id: String,
    val name: String,
    val emoji: String = "🛒",
    val items: List<ShoppingItem> = emptyList(),
    val roomCode: String = "",
    val lastSyncedAt: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

data class HistoryEntry(
    val name: String,
    val categoryId: String,
    val unit: String,
    val count: Int,
    val lastUsedAt: Long
)

enum class SortMode(val label: String) {
    AISLE("Reyona göre"),
    URGENT("Acil üstte"),
    NEWEST("En yeni"),
    ALPHA("A-Z")
}

data class AppSettings(
    val darkThemeOverride: Boolean? = null,
    val keepScreenOn: Boolean = false,
    val groupByAisle: Boolean = true,
    val sortMode: SortMode = SortMode.AISLE,
    val memberName: String = "",
    val firebaseUrl: String = "",
    val aisleOrder: List<String> = emptyList(),
    val activeListId: String = ""
)

data class ParsedEntry(
    val name: String,
    val qty: Int,
    val unit: String,
    val categoryId: String,
    val note: String
)

data class SuggestionItem(
    val name: String,
    val categoryId: String,
    val defaultUnit: String,
    val fromHistory: Boolean = false
)
