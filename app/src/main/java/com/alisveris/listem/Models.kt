package com.alisveris.listem

import androidx.compose.runtime.Immutable

@Immutable
data class ShoppingCategory(
    val id: String,
    val label: String,
    val emoji: String
)

@Immutable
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

@Immutable
data class ShoppingListModel(
    val id: String,
    val name: String,
    val emoji: String = "🛒",
    val items: List<ShoppingItem> = emptyList(),
    val deletedIds: Map<String, Long> = emptyMap(),
    val roomCode: String = "",
    val useCustomFirebase: Boolean = false,
    val lastSyncedAt: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Immutable
data class SyncEnvelope(
    val list: ShoppingListModel,
    val eventId: String = "",
    val actorDeviceId: String = "",
    val actorName: String = "",
    val actionText: String = "",
    val isPing: Boolean = false,
    val sentAt: Long = System.currentTimeMillis()
)

@Immutable
data class HistoryEntry(
    val name: String,
    val categoryId: String,
    val unit: String,
    val count: Int,
    val lastUsedAt: Long
)

@Immutable
data class RecipeIngredient(
    val name: String,
    val qty: Int = 1,
    val unit: String = "",
    val categoryId: String = "diger",
    val note: String = ""
)

@Immutable
data class MealRecipe(
    val id: String,
    val name: String,
    val emoji: String,
    val servings: Int = 2,
    val ingredients: List<RecipeIngredient>,
    val instructions: String = "",
    val screenshotPaths: List<String> = emptyList(),
    val sourceTag: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isCustom: Boolean = false
) {
    val primaryScreenshotPath: String
        get() = screenshotPaths.firstOrNull().orEmpty()
}

@Immutable
data class OcrRecipeDraft(
    val title: String,
    val emoji: String,
    val ingredientsText: String,
    val instructions: String,
    val screenshotPaths: List<String> = emptyList(),
    val sourceTag: String = "",
    val rawText: String = ""
)

@Immutable
data class PhotoGalleryState(
    val paths: List<String>,
    val title: String,
    val initialIndex: Int = 0
)

enum class SortMode(val label: String) {
    URGENT("Acil üstte"),
    NEWEST("En yeni"),
    ALPHA("A-Z")
}

enum class SyncState {
    IDLE,
    SYNCING,
    CONNECTED,
    ERROR
}

@Immutable
data class AppSettings(
    val sortMode: SortMode = SortMode.URGENT,
    val memberName: String = "",
    val firebaseUrl: String = "",
    val activeListId: String = "",
    val backgroundSyncEnabled: Boolean = true,
    val paletteId: String = "teal",
    val oemBackgroundSetupDone: Boolean = false
)

@Immutable
data class ParsedEntry(
    val name: String,
    val qty: Int,
    val unit: String,
    val categoryId: String,
    val note: String
)

@Immutable
data class SuggestionItem(
    val name: String,
    val categoryId: String,
    val defaultUnit: String,
    val fromHistory: Boolean = false
)
