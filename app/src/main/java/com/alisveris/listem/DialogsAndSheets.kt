package com.alisveris.listem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.UUID

@Composable
fun FullScreenPhotoDialog(
    paths: List<String>,
    title: String,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    val validPaths = remember(paths) { paths.filter { it.isNotBlank() } }
    if (validPaths.isEmpty()) {
        onDismiss()
        return
    }
    val safeStart = initialIndex.coerceIn(0, validPaths.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeStart) { validPaths.size }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.98f))
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val bmp = rememberAsyncImageBitmap(validPaths[page], maxPx = 1440, highQuality = true)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "$title (${page + 1}/${validPaths.size})",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 64.dp)
                        )
                    } else {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Top bar with title and close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (validPaths.size > 1) {
                        Text(
                            text = "Sayfa ${pagerState.currentPage + 1} / ${validPaths.size}  •  Kaydırarak geç",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                }
            }

            // Bottom page controls when multiple screenshots exist
            if (validPaths.size > 1) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            enabled = pagerState.currentPage > 0,
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(AppIcons.ChevronLeft, contentDescription = "Önceki", tint = Color.White)
                        }
                        Text(
                            text = "${pagerState.currentPage + 1} / ${validPaths.size}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            enabled = pagerState.currentPage < validPaths.lastIndex,
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(AppIcons.ChevronRight, contentDescription = "Sonraki", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeScanningDialog(
    progressText: String,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Instagram Tarifi Okunuyor", fontWeight = FontWeight.Bold) },
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp
                )
                Column {
                    Text(
                        text = progressText.ifBlank { "Ekran görüntüleri analiz ediliyor..." },
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Malzemeler ve yapılışı otomatik birleştiriliyor (çevrimdışı).",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCancel) { Text("İptal") }
        }
    )
}

@Composable
fun RecipeImportDialog(
    draft: OcrRecipeDraft,
    editingRecipeId: String?,
    history: List<HistoryEntry>,
    onDismiss: () -> Unit,
    onAddMoreScreenshots: (currentDraft: OcrRecipeDraft) -> Unit,
    onRemoveScreenshot: (currentDraft: OcrRecipeDraft, pathToRemove: String) -> Unit,
    onViewGallery: (paths: List<String>, title: String, index: Int) -> Unit,
    onSaveRecipe: (recipe: MealRecipe, alsoAddToCart: Boolean) -> Unit
) {
    var title by remember(draft) { mutableStateOf(draft.title) }
    var emoji by remember(draft) { mutableStateOf(draft.emoji) }
    var ingredientsText by remember(draft) { mutableStateOf(draft.ingredientsText) }
    var instructions by remember(draft) { mutableStateOf(draft.instructions) }

    val parsedIngredients = remember(ingredientsText, history) {
        SmartCatalog.parseSmartInput(ingredientsText, "", "diger", "all", history)
    }

    fun currentEditedDraft(): OcrRecipeDraft {
        return draft.copy(
            title = title,
            emoji = emoji,
            ingredientsText = ingredientsText,
            instructions = instructions
        )
    }

    fun buildRecipe(): MealRecipe {
        val count = draft.screenshotPaths.size
        val tag = when {
            count > 1 -> "Instagram ($count SS)"
            count == 1 -> "Instagram SS"
            else -> draft.sourceTag.ifBlank { "Özel Tarif" }
        }
        return MealRecipe(
            id = editingRecipeId ?: "custom_${UUID.randomUUID().toString().take(8)}",
            name = title.trim().ifBlank { "Kaydedilen Tarif" },
            emoji = emoji.ifBlank { "🍽️" },
            servings = 2,
            ingredients = parsedIngredients.map {
                RecipeIngredient(it.name, it.qty, it.unit, it.categoryId, it.note)
            },
            instructions = instructions.trim(),
            screenshotPaths = draft.screenshotPaths,
            sourceTag = tag,
            createdAt = System.currentTimeMillis(),
            isCustom = true
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(AppIcons.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (editingRecipeId != null) "Tarifi Düzenle" else "Tarif Kitaplığına Kaydet",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Multi-Screenshot Thumbnail Strip + "+ SS Ekle" tile
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tarif Görselleri (${draft.screenshotPaths.size}/${RecipeOcrManager.MAX_RECIPE_SCREENSHOTS})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (draft.screenshotPaths.isNotEmpty()) {
                            Text(
                                text = "Büyütmek için dokun",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(draft.screenshotPaths, key = { idx, p -> "${idx}_$p" }) { idx, path ->
                            val thumbBmp = rememberAsyncImageBitmap(path, maxPx = 240)
                            Box(
                                modifier = Modifier
                                    .size(width = 74.dp, height = 96.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        onViewGallery(draft.screenshotPaths, title.ifBlank { "Tarif Görselleri" }, idx)
                                    }
                            ) {
                                if (thumbBmp != null) {
                                    Image(
                                        bitmap = thumbBmp,
                                        contentDescription = "SS ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        AppIcons.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                                // Page number badge (1/3)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.Black.copy(alpha = 0.76f),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}/${draft.screenshotPaths.size}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                                // Remove button on top-right
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(3.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.78f))
                                        .clickable {
                                            onRemoveScreenshot(currentEditedDraft(), path)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Görseli kaldır",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        if (draft.screenshotPaths.size < RecipeOcrManager.MAX_RECIPE_SCREENSHOTS) {
                            item(key = "add_more_ss") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .size(width = 78.dp, height = 96.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onAddMoreScreenshots(currentEditedDraft()) }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            AppIcons.AddPhotoAlternate,
                                            contentDescription = "Ek SS ekle",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "+ SS Ekle",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 54) title = it },
                    label = { Text("Tarif adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SmartCatalog.recipeEmojis) { em ->
                        val selected = em == emoji
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { emoji = em }
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(em, fontSize = 18.sp) }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Malzemeler", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${parsedIngredients.size} malzeme algılandı",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = ingredientsText,
                    onValueChange = { ingredientsText = it },
                    placeholder = { Text("Her satıra bir malzeme yazın...\nör. 2 kg patates\n500 g kıyma") },
                    minLines = 3,
                    maxLines = 7,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Yapılışı / Notlar (isteğe bağlı)") },
                    minLines = 2,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                val canSave = title.trim().isNotEmpty() && (parsedIngredients.isNotEmpty() || instructions.trim().isNotEmpty() || draft.screenshotPaths.isNotEmpty())
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = canSave && parsedIngredients.isNotEmpty(),
                        onClick = { onSaveRecipe(buildRecipe(), true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kaydet ve Sepete Ekle (${parsedIngredients.size})")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Vazgeç")
                        }
                        OutlinedButton(
                            enabled = canSave,
                            onClick = { onSaveRecipe(buildRecipe(), false) },
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text("Sadece Kitaplığa")
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListSwitcherSheet(
    lists: List<ShoppingListModel>,
    activeListId: String,
    onDismiss: () -> Unit,
    onSelectList: (String) -> Unit,
    onCreateList: (name: String, emoji: String) -> Unit,
    onRenameList: (id: String, newName: String, newEmoji: String) -> Unit,
    onDuplicateList: (ShoppingListModel) -> Unit,
    onDeleteList: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCreateDialog by remember { mutableStateOf(false) }
    var renamingList by remember { mutableStateOf<ShoppingListModel?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Listelerim", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Button(
                    onClick = { showCreateDialog = true },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Yeni Liste")
                }
            }
            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lists, key = { it.id }) { list ->
                    val isSelected = list.id == activeListId
                    val pending = list.items.count { !it.done }
                    val total = list.items.size
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectList(list.id)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(list.emoji, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = list.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val roomTag = if (list.roomCode.isNotBlank()) " • Oda: ${list.roomCode}" else ""
                                Text(
                                    text = "$pending alınacak / $total ürün$roomTag",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDuplicateList(list) }) {
                                Icon(AppIcons.ContentCopy, contentDescription = "Çoğalt", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { renamingList = list }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Düzenle", modifier = Modifier.size(18.dp))
                            }
                            if (lists.size > 1) {
                                IconButton(onClick = { onDeleteList(list.id) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Sil",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        ListNameDialog(
            title = "Yeni Alışveriş Listesi",
            initialName = "",
            initialEmoji = "🛒",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, emoji ->
                showCreateDialog = false
                onCreateList(name, emoji)
            }
        )
    }

    renamingList?.let { target ->
        ListNameDialog(
            title = "Listeyi Düzenle",
            initialName = target.name,
            initialEmoji = target.emoji,
            onDismiss = { renamingList = null },
            onConfirm = { name, emoji ->
                renamingList = null
                onRenameList(target.id, name, emoji)
            }
        )
    }
}

@Composable
private fun ListNameDialog(
    title: String,
    initialName: String,
    initialEmoji: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var emoji by remember { mutableStateOf(initialEmoji) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Liste adı") },
                    placeholder = { Text("ör. Pazar, Acil, Piknik") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Simge seç", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SmartCatalog.listEmojis) { em ->
                        val selected = em == emoji
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { emoji = em }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(em, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
        confirmButton = {
            Button(
                enabled = name.trim().isNotEmpty(),
                onClick = { onConfirm(name.trim(), emoji) }
            ) {
                Text("Kaydet")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditItemDialog(
    item: ShoppingItem,
    allLists: List<ShoppingListModel>,
    currentListId: String,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onMoveToList: (targetListId: String) -> Unit,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onViewPhoto: (path: String, title: String) -> Unit,
    onSave: (ShoppingItem) -> Unit
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var qtyText by remember(item.id) { mutableStateOf(item.qty.toString()) }
    var unit by remember(item.id) { mutableStateOf(item.unit) }
    var note by remember(item.id) { mutableStateOf(item.note) }
    var urgent by remember(item.id) { mutableStateOf(item.urgent) }
    var categoryId by remember(item.id) { mutableStateOf(item.categoryId) }
    var catDropdown by remember { mutableStateOf(false) }
    var moveDropdown by remember { mutableStateOf(false) }

    val categories = SmartCatalog.defaultCategories
    val selectedCat = SmartCatalog.find(categoryId)
    val otherLists = remember(allLists, currentListId) { allLists.filter { it.id != currentListId } }
    val photoBitmap = rememberAsyncImageBitmap(item.photoPath, maxPx = 200)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ürünü Düzenle", fontWeight = FontWeight.Bold)
                IconButton(onClick = { urgent = !urgent }) {
                    Icon(
                        imageVector = if (urgent) Icons.Rounded.Star else AppIcons.StarBorder,
                        contentDescription = "Acil",
                        tint = if (urgent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Ürün adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Miktar") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { if (it.length <= 16) unit = it },
                        label = { Text("Birim") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SmartCatalog.commonUnits.take(7).forEach { u ->
                        FilterChip(
                            selected = unit.equals(u, ignoreCase = true),
                            onClick = { unit = if (unit.equals(u, ignoreCase = true)) "" else u },
                            label = { Text(u, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 120) note = it },
                    label = { Text("Not (marka, olgunluk vb.)") },
                    placeholder = { Text("ör. Yarım yağlı olsun") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { catDropdown = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${selectedCat.emoji} ${selectedCat.label}", fontWeight = FontWeight.Medium)
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null)
                        }
                    }
                    DropdownMenu(expanded = catDropdown, onDismissRequest = { catDropdown = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.emoji} ${cat.label}") },
                                onClick = {
                                    categoryId = cat.id
                                    catDropdown = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap,
                            contentDescription = "Ürün fotoğrafı",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onViewPhoto(item.photoPath, name.ifBlank { item.name }) }
                        )
                        TextButton(onClick = onRemovePhoto) {
                            Text("Fotoğrafı kaldır", color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onPickPhoto,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(AppIcons.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ürün fotoğrafı ekle (isteğe bağlı)")
                        }
                    }
                }

                if (otherLists.isNotEmpty()) {
                    Box {
                        TextButton(onClick = { moveDropdown = true }) {
                            Text("Başka listeye taşı ▾")
                        }
                        DropdownMenu(expanded = moveDropdown, onDismissRequest = { moveDropdown = false }) {
                            otherLists.forEach { target ->
                                DropdownMenuItem(
                                    text = { Text("${target.emoji} ${target.name}") },
                                    onClick = {
                                        moveDropdown = false
                                        onMoveToList(target.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) {
                    Text("Sil", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) { Text("Vazgeç") }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.isNotEmpty()) {
                        val qty = qtyText.toIntOrNull()?.coerceIn(1, 999) ?: 1
                        onSave(
                            item.copy(
                                name = clean,
                                qty = qty,
                                unit = unit.trim(),
                                note = note.trim(),
                                urgent = urgent,
                                categoryId = categoryId,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            ) {
                Text("Kaydet")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantryAndRecipesSheet(
    initialTab: Int,
    history: List<HistoryEntry>,
    customRecipes: List<MealRecipe>,
    existingPendingNames: Set<String>,
    onDismiss: () -> Unit,
    onQuickAdd: (name: String, categoryId: String, unit: String) -> Unit,
    onAddEntries: (List<ParsedEntry>) -> Unit,
    onPickRecipeScreenshot: () -> Unit,
    onEditCustomRecipe: (MealRecipe) -> Unit,
    onSaveCustomRecipe: (MealRecipe) -> Unit,
    onDeleteCustomRecipe: (MealRecipe) -> Unit,
    onViewGallery: (paths: List<String>, title: String, index: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // 0 = 📚 Kitaplık (Tarifler & Instagram SS), 1 = ⭐ Sık Alınanlar, 2 = 📦 Kategoriler
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var selectedCat by remember { mutableStateOf("manav") }

    // Recipe detail state
    var selectedRecipe by remember { mutableStateOf<MealRecipe?>(null) }
    var recipeMultiplier by remember { mutableIntStateOf(1) }
    var uncheckedIndices by remember { mutableStateOf(setOf<Int>()) }

    // Paste text recipe state
    var showPasteRecipe by remember { mutableStateOf(false) }
    var pasteRecipeText by remember { mutableStateOf("") }
    var newRecipeTitle by remember { mutableStateOf("") }

    val restockItems = remember(history, existingPendingNames) {
        SmartCatalog.suggestRestockItems(history, existingPendingNames, limit = 6)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp)
        ) {
            Text(
                text = if (activeTab == 0) "Tarif Kitaplığı" else "Katalog & Kitaplık",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    0 to "📚 Kitaplık",
                    1 to "⭐ Sık Alınanlar",
                    2 to "📦 Kategoriler"
                ).forEach { (idx, title) ->
                    val selected = activeTab == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                activeTab = idx
                                selectedRecipe = null
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            when (activeTab) {
                0 -> {
                    val activeRec = selectedRecipe
                    if (activeRec != null) {
                        RecipeDetailView(
                            recipe = activeRec,
                            multiplier = recipeMultiplier,
                            uncheckedIndices = uncheckedIndices,
                            onBack = { selectedRecipe = null },
                            onChangeMultiplier = { recipeMultiplier = it },
                            onToggleIngredient = { idx ->
                                uncheckedIndices = if (idx in uncheckedIndices) uncheckedIndices - idx else uncheckedIndices + idx
                            },
                            onViewGallery = onViewGallery,
                            onEdit = {
                                selectedRecipe = null
                                onDismiss()
                                onEditCustomRecipe(activeRec)
                            },
                            onAddSelectedToCart = { entries ->
                                onAddEntries(entries)
                                selectedRecipe = null
                                onDismiss()
                            }
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 460.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Primary Instagram SS Import Card
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Instagram SS'ten Tarif Kaydet",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Uzun tarifler için 2-3 (en fazla 8) SS'i birden seç veya galeriden paylaş; hepsini tek tarifte birleştirip okur.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                onDismiss()
                                                onPickRecipeScreenshot()
                                            },
                                            modifier = Modifier.weight(1.2f)
                                        ) {
                                            Icon(AppIcons.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("SS Seç (Çoklu)")
                                        }
                                        OutlinedButton(
                                            onClick = { showPasteRecipe = !showPasteRecipe },
                                            modifier = Modifier.weight(0.9f)
                                        ) {
                                            Icon(AppIcons.RestaurantMenu, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Metin")
                                        }
                                    }

                                    if (showPasteRecipe) {
                                        OutlinedTextField(
                                            value = pasteRecipeText,
                                            onValueChange = { pasteRecipeText = it },
                                            label = { Text("Tarifi satır satır yapıştır") },
                                            placeholder = { Text("- 2 kg patates\n- 500 g kıyma\n- 2 yemek kaşığı salça") },
                                            minLines = 3,
                                            maxLines = 6,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = newRecipeTitle,
                                            onValueChange = { if (it.length <= 44) newRecipeTitle = it },
                                            label = { Text("Tarif adı") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        val draftPreview = remember(pasteRecipeText, history) {
                                            RecipeOcrManager.parseRecipeText(pasteRecipeText, emptyList(), "Metin", history)
                                        }
                                        val parsedPreview = remember(draftPreview.ingredientsText, history) {
                                            SmartCatalog.parseSmartInput(draftPreview.ingredientsText, "", "diger", "all", history)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                enabled = parsedPreview.isNotEmpty(),
                                                onClick = {
                                                    onAddEntries(parsedPreview)
                                                    pasteRecipeText = ""
                                                    newRecipeTitle = ""
                                                    showPasteRecipe = false
                                                    onDismiss()
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("${parsedPreview.size} Malzeme Ekle")
                                            }
                                            OutlinedButton(
                                                enabled = parsedPreview.isNotEmpty() || draftPreview.instructions.isNotBlank(),
                                                onClick = {
                                                    val custom = MealRecipe(
                                                        id = "custom_${UUID.randomUUID().toString().take(8)}",
                                                        name = newRecipeTitle.trim().ifBlank { draftPreview.title },
                                                        emoji = draftPreview.emoji,
                                                        servings = 2,
                                                        ingredients = parsedPreview.map {
                                                            RecipeIngredient(it.name, it.qty, it.unit, it.categoryId, it.note)
                                                        },
                                                        instructions = draftPreview.instructions,
                                                        sourceTag = "Metin",
                                                        createdAt = System.currentTimeMillis(),
                                                        isCustom = true
                                                    )
                                                    onSaveCustomRecipe(custom)
                                                    pasteRecipeText = ""
                                                    newRecipeTitle = ""
                                                    showPasteRecipe = false
                                                }
                                            ) {
                                                Text("Kitaplığa")
                                            }
                                        }
                                    }
                                }
                            }

                            // Saved Recipe Library (Instagram SS + Custom recipes)
                            if (customRecipes.isNotEmpty()) {
                                Text(
                                    text = "KAYITLI TARİFLERİM (${customRecipes.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                customRecipes.forEach { rec ->
                                    RecipeLibraryRow(
                                        recipe = rec,
                                        onOpen = {
                                            selectedRecipe = rec
                                            recipeMultiplier = 1
                                            uncheckedIndices = emptySet()
                                        },
                                        onDelete = { onDeleteCustomRecipe(rec) }
                                    )
                                }
                            }

                            Text(
                                text = "HAZIR TARİF ŞABLONLARI",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            SmartCatalog.builtInRecipes.forEach { rec ->
                                RecipeLibraryRow(
                                    recipe = rec,
                                    onOpen = {
                                        selectedRecipe = rec
                                        recipeMultiplier = 1
                                        uncheckedIndices = emptySet()
                                    },
                                    onDelete = null
                                )
                            }
                        }
                    }
                }

                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (restockItems.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                AppIcons.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "Evde Eksik Olabilir",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        TextButton(
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                            onClick = {
                                                onAddEntries(restockItems.map {
                                                    ParsedEntry(it.name, 1, it.unit, it.categoryId, "")
                                                })
                                            }
                                        ) {
                                            Text("Hepsini Ekle", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        restockItems.forEach { h ->
                                            QuickChip(
                                                label = h.name,
                                                alreadyInList = false,
                                                onClick = { onQuickAdd(h.name, h.categoryId, h.unit) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val popularItems: List<SuggestionItem> = remember(history) {
                            val fromHist = history.sortedByDescending { it.count }.take(20).map {
                                SuggestionItem(it.name, it.categoryId, it.unit, fromHistory = true)
                            }
                            if (fromHist.size >= 10) fromHist
                            else {
                                val seen = fromHist.map { it.name.lowercase(SmartCatalog.trLocale) }.toSet()
                                fromHist + SmartCatalog.builtInProducts.filter {
                                    it.name.lowercase(SmartCatalog.trLocale) !in seen
                                }.take(28 - fromHist.size)
                            }
                        }

                        Text("Tek dokunuşla ekle", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            popularItems.forEach { prod ->
                                val inList = prod.name.lowercase(SmartCatalog.trLocale) in existingPendingNames
                                QuickChip(
                                    label = prod.name,
                                    alreadyInList = inList,
                                    onClick = { onQuickAdd(prod.name, prod.categoryId, prod.defaultUnit) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SmartCatalog.defaultCategories.filter { it.id != "diger" }) { cat ->
                                FilterChip(
                                    selected = selectedCat == cat.id,
                                    onClick = { selectedCat = cat.id },
                                    label = { Text("${cat.emoji} ${cat.label}") }
                                )
                            }
                        }

                        val catItems = remember(selectedCat) {
                            SmartCatalog.builtInProducts.filter { it.categoryId == selectedCat }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                catItems.forEach { prod ->
                                    val inList = prod.name.lowercase(SmartCatalog.trLocale) in existingPendingNames
                                    QuickChip(
                                        label = prod.name,
                                        alreadyInList = inList,
                                        onClick = { onQuickAdd(prod.name, prod.categoryId, prod.defaultUnit) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeLibraryRow(
    recipe: MealRecipe,
    onOpen: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val thumb = rememberAsyncImageBitmap(recipe.primaryScreenshotPath, maxPx = 160)
    val ssCount = recipe.screenshotPaths.size

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb,
                        contentDescription = recipe.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (ssCount > 1) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = Color.Black.copy(alpha = 0.78f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                        ) {
                            Text(
                                text = "$ssCount SS",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                } else {
                    Text(recipe.emoji, fontSize = 22.sp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${recipe.ingredients.size} malzeme",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (recipe.sourceTag.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = recipe.sourceTag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "Sil",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Icon(
                Icons.Rounded.ShoppingCart,
                contentDescription = "Aç ve sepete ekle",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun RecipeDetailView(
    recipe: MealRecipe,
    multiplier: Int,
    uncheckedIndices: Set<Int>,
    onBack: () -> Unit,
    onChangeMultiplier: (Int) -> Unit,
    onToggleIngredient: (Int) -> Unit,
    onViewGallery: (paths: List<String>, title: String, index: Int) -> Unit,
    onEdit: () -> Unit,
    onAddSelectedToCart: (List<ParsedEntry>) -> Unit
) {
    val ssPaths = recipe.screenshotPaths

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${recipe.emoji} ${recipe.name}",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (recipe.isCustom) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Düzenle", modifier = Modifier.size(19.dp))
                }
            }
            TextButton(onClick = onBack) { Text("← Geri") }
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Original Instagram screenshots gallery (1 or 2-3+ swipeable pages)
            if (ssPaths.size == 1) {
                val thumb = rememberAsyncImageBitmap(ssPaths.first(), maxPx = 420)
                if (thumb != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onViewGallery(ssPaths, recipe.name, 0) }
                    ) {
                        Box {
                            Image(
                                bitmap = thumb,
                                contentDescription = "Orijinal tarif ekran görüntüsü",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(AppIcons.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tam ekran gör", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            } else if (ssPaths.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "TARİF GÖRSELLERİ (${ssPaths.size} SS • Büyütmek için dokun)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(ssPaths, key = { idx, p -> "${idx}_$p" }) { idx, path ->
                            val thumb = rememberAsyncImageBitmap(path, maxPx = 320)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .size(width = 124.dp, height = 160.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onViewGallery(ssPaths, recipe.name, idx) }
                            ) {
                                Box {
                                    if (thumb != null) {
                                        Image(
                                            bitmap = thumb,
                                            contentDescription = "Sayfa ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Icon(AppIcons.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = "${idx + 1}/${ssPaths.size}",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (recipe.ingredients.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text("Ölçek:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(listOf(1, 2, 3, 4)) { mult ->
                        FilterChip(
                            selected = multiplier == mult,
                            onClick = { onChangeMultiplier(mult) },
                            label = { Text("${mult}x (${recipe.servings * mult} kişi)", fontSize = 12.sp) }
                        )
                    }
                }

                Text(
                    text = "Malzemeler (evde olanların işaretini kaldır):",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    recipe.ingredients.forEachIndexed { idx, ing ->
                        val checked = idx !in uncheckedIndices
                        val scaledQty = (ing.qty * multiplier).coerceAtMost(999)
                        val amt = if (ing.unit.isNotBlank()) "$scaledQty ${ing.unit}" else "${scaledQty}x"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleIngredient(idx) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { onToggleIngredient(idx) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ing.name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                if (ing.note.isNotBlank()) {
                                    Text(ing.note, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(
                                text = amt,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (recipe.instructions.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "YAPILIŞI / NOTLAR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = recipe.instructions,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (recipe.ingredients.isNotEmpty()) {
            val chosenCount = recipe.ingredients.size - uncheckedIndices.size
            Button(
                enabled = chosenCount > 0,
                onClick = {
                    val entries = recipe.ingredients.mapIndexedNotNull { idx, ing ->
                        if (idx in uncheckedIndices) null
                        else ParsedEntry(
                            name = ing.name,
                            qty = (ing.qty * multiplier).coerceAtMost(999),
                            unit = ing.unit,
                            categoryId = ing.categoryId,
                            note = ing.note
                        )
                    }
                    onAddSelectedToCart(entries)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Seçilen $chosenCount Malzemeyi Sepete Ekle")
            }
        }
    }
}

@Composable
private fun QuickChip(
    label: String,
    alreadyInList: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (alreadyInList) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (alreadyInList) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = if (alreadyInList) Icons.Rounded.Check else Icons.Rounded.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortSheet(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Sıralama", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(
                "Alınacak ürünlerin listede nasıl sıralanacağını seç",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SortMode.entries) { mode ->
                    FilterChip(
                        selected = settings.sortMode == mode,
                        onClick = {
                            onUpdateSettings(settings.copy(sortMode = mode))
                            onDismiss()
                        },
                        label = { Text(mode.label, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PaletteSheet(
    activePaletteId: String,
    onDismiss: () -> Unit,
    onSelectPalette: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(AppIcons.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("AMOLED Renk Paleti", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                "Saf siyah AMOLED arka plan korunur; vurgu rengi uygulama ve ekran görüntüsü çıktısına anında uygulanır.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ThemePalettes.all.forEach { pal ->
                    val selected = pal.id == activePaletteId
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) pal.previewColor else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectPalette(pal.id)
                                onDismiss()
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(pal.previewColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Seçili",
                                        tint = Color(android.graphics.Color.parseColor(pal.onPrimaryHex)),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = pal.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyShareSheet(
    activeList: ShoppingListModel,
    settings: AppSettings,
    deviceProfile: DeviceProfile,
    syncState: SyncState,
    syncError: String?,
    serviceRunning: Boolean,
    notifPermissionGranted: Boolean,
    batteryOptimized: Boolean,
    onDismiss: () -> Unit,
    onUpdateMemberName: (String) -> Unit,
    onToggleBackgroundSync: (Boolean) -> Unit,
    onRequestNotifPermission: () -> Unit,
    onRequestIgnoreBatteryOpt: () -> Unit,
    onOpenOemAutoStart: () -> Unit,
    onSendMarketPing: () -> Unit,
    onShareScreenshot: (includeDone: Boolean) -> Unit,
    onSaveScreenshot: () -> Unit,
    onShareFamilyMessage: () -> Unit,
    onSharePlainText: () -> Unit,
    onShareRoomInvite: () -> Unit,
    onCopyRoomCode: (String) -> Unit,
    onImportFromText: (String) -> Unit,
    onImportFromClipboard: () -> Unit,
    onConnectLiveRoom: (roomCode: String, useCustomFirebase: Boolean, firebaseUrl: String) -> Unit,
    onDisconnectLiveRoom: () -> Unit,
    onManualLiveSync: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var memberName by remember(settings.memberName) { mutableStateOf(settings.memberName) }
    var pasteText by remember { mutableStateOf("") }
    var showPasteBox by remember { mutableStateOf(false) }

    var roomCode by remember(activeList.roomCode) {
        mutableStateOf(activeList.roomCode.ifBlank { FamilySyncManager.generateRoomCode() })
    }
    var useCustomFirebase by remember(activeList.useCustomFirebase) { mutableStateOf(activeList.useCustomFirebase) }
    var showAdvancedServer by remember(activeList.useCustomFirebase) { mutableStateOf(activeList.useCustomFirebase) }
    var firebaseUrl by remember(settings.firebaseUrl) { mutableStateOf(settings.firebaseUrl) }

    val isConnected = activeList.roomCode.isNotBlank()
    val isSyncing = syncState == SyncState.SYNCING
    val lastSyncStr = remember(activeList.lastSyncedAt) {
        if (activeList.lastSyncedAt > 0L) {
            SimpleDateFormat("HH:mm:ss", SmartCatalog.trLocale).format(Date(activeList.lastSyncedAt))
        } else ""
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Aile Sunucusu & Bildirimler", fontSize = 20.sp, fontWeight = FontWeight.Bold)

            // 1. ALWAYS-ON ZERO-SETUP LIVE FAMILY ROOM
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = when (syncState) {
                                    SyncState.CONNECTED -> AppIcons.CloudDone
                                    SyncState.ERROR -> AppIcons.CloudOff
                                    else -> AppIcons.CloudSync
                                },
                                contentDescription = null,
                                tint = if (syncState == SyncState.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Canlı Aile Odası (7/24)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                val bgBadge = if (serviceRunning) "Arka plan aktif" else "Sadece uygulama açıkken"
                                val statusLine = when {
                                    isSyncing -> "Sunucuyla eşitleniyor..."
                                    syncState == SyncState.ERROR && !syncError.isNullOrBlank() -> "Hata: $syncError"
                                    isConnected && lastSyncStr.isNotBlank() -> "${activeList.roomCode} • $bgBadge • $lastSyncStr"
                                    isConnected -> "${activeList.roomCode} • $bgBadge"
                                    else -> "Sunucu kurmadan anlık bildirimli aile senkronu"
                                }
                                Text(
                                    text = statusLine,
                                    fontSize = 11.sp,
                                    color = if (syncState == SyncState.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (isConnected) {
                            IconButton(onClick = onManualLiveSync, enabled = !isSyncing) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Eşitle", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = roomCode,
                            onValueChange = { if (it.length <= 16) roomCode = FamilySyncManager.normalizeRoomCode(it) },
                            label = { Text("Aile Oda Kodu") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (isConnected) {
                            IconButton(onClick = { onCopyRoomCode(activeList.roomCode) }) {
                                Icon(AppIcons.ContentCopy, contentDescription = "Kodu kopyala")
                            }
                        } else {
                            TextButton(onClick = { roomCode = FamilySyncManager.generateRoomCode() }) {
                                Text("Yeni Kod")
                            }
                        }
                    }

                    val canConnect = roomCode.trim().length >= 4 &&
                        (!useCustomFirebase || firebaseUrl.trim().startsWith("https://")) &&
                        !isSyncing

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = canConnect,
                            onClick = { onConnectLiveRoom(roomCode.trim(), useCustomFirebase, firebaseUrl.trim()) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                when {
                                    isSyncing -> "Bağlanıyor..."
                                    isConnected && roomCode == activeList.roomCode -> "Şimdi Eşitle"
                                    isConnected -> "Odayı Değiştir"
                                    else -> "Odaya Bağlan"
                                }
                            )
                        }
                        if (isConnected) {
                            OutlinedButton(onClick = {
                                onDismiss()
                                onShareRoomInvite()
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Davet Et")
                            }
                        }
                    }

                    if (isConnected) {
                        OutlinedButton(
                            enabled = !isSyncing,
                            onClick = {
                                onSendMarketPing()
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(AppIcons.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Marketteyim, eksik var mı? (Bildir)")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Her Zaman Açık Bildirimler", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(
                                "Uygulama kapalıyken bile biri ürün eklerse anında bildirim al",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.backgroundSyncEnabled,
                            onCheckedChange = onToggleBackgroundSync
                        )
                    }

                    // Device-specific 1-tap optimizer card: hides each button once enabled and disappears completely when done
                    val showNotifBtn = !notifPermissionGranted
                    val showBatteryBtn = batteryOptimized
                    val oemCoveredByBattery = !batteryOptimized &&
                        (deviceProfile.oem == OemFamily.SAMSUNG_ONE_UI || deviceProfile.oem == OemFamily.NOTHING_OS)
                    val showOemBtn = deviceProfile.autoStartLabel != null &&
                        !settings.oemBackgroundSetupDone &&
                        !oemCoveredByBattery

                    if (showNotifBtn || showBatteryBtn || showOemBtn) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        AppIcons.PhoneAndroid,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Cihaz Optimizasyonu: ${deviceProfile.displayName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = deviceProfile.optimizationHint,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (showNotifBtn || showBatteryBtn) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (showNotifBtn) {
                                            Button(
                                                onClick = onRequestNotifPermission,
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Icon(AppIcons.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Bildirim İzni", fontSize = 11.sp)
                                            }
                                        }
                                        if (showBatteryBtn) {
                                            OutlinedButton(
                                                onClick = onRequestIgnoreBatteryOpt,
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Icon(AppIcons.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Pil Kısıtı", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                                if (showOemBtn) {
                                    deviceProfile.autoStartLabel?.let { oemBtnLabel ->
                                        OutlinedButton(
                                            onClick = onOpenOemAutoStart,
                                            modifier = Modifier.fillMaxWidth(),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(oemBtnLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            contentPadding = PaddingValues(0.dp),
                            onClick = { showAdvancedServer = !showAdvancedServer }
                        ) {
                            Text(
                                text = if (showAdvancedServer) "Özel sunucu ayarını gizle" else "Özel Firebase sunucusu (isteğe bağlı)",
                                fontSize = 12.sp
                            )
                        }
                        if (isConnected) {
                            TextButton(
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                onClick = onDisconnectLiveRoom
                            ) {
                                Text("Odadan Ayrıl", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    if (showAdvancedServer) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Kendi Firebase adresimi kullan", fontSize = 12.sp)
                            Switch(
                                checked = useCustomFirebase,
                                onCheckedChange = { useCustomFirebase = it }
                            )
                        }
                        if (useCustomFirebase) {
                            OutlinedTextField(
                                value = firebaseUrl,
                                onValueChange = { firebaseUrl = it },
                                label = { Text("Firebase Realtime Database URL") },
                                placeholder = { Text("https://proje-default-rtdb.europe-west1.firebasedatabase.app") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = memberName,
                onValueChange = {
                    if (it.length <= 24) {
                        memberName = it
                        onUpdateMemberName(it)
                    }
                },
                label = { Text("Ailedeki adın (bildirimlerde görünür)") },
                placeholder = { Text("ör. Anne, Baba, Tuğra") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tek Tuşla Liste Ekran Görüntüsü", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "Uzun listelerin tamamını tek parça AMOLED PNG görseline çevirir.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onDismiss()
                                onShareScreenshot(true)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(AppIcons.PhotoCamera, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Tüm Liste")
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onShareScreenshot(false)
                            }
                        ) {
                            Text("Alınacaklar")
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onSaveScreenshot()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(AppIcons.Download, contentDescription = "Galeriye kaydet", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Mesajla Paylaş & Birleştir", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onDismiss()
                                onShareFamilyMessage()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Akıllı Liste Gönder")
                        }
                        OutlinedButton(onClick = {
                            onDismiss()
                            onSharePlainText()
                        }) {
                            Text("Sade Metin")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onImportFromClipboard()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(AppIcons.ContentPaste, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Panodan Al & Birleştir")
                        }
                        TextButton(onClick = { showPasteBox = !showPasteBox }) {
                            Text(if (showPasteBox) "Gizle" else "Elle Yapıştır")
                        }
                    }

                    if (showPasteBox) {
                        OutlinedTextField(
                            value = pasteText,
                            onValueChange = { pasteText = it },
                            label = { Text("Gelen mesajı veya oda davetini yapıştır") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            enabled = pasteText.isNotBlank(),
                            onClick = {
                                onImportFromText(pasteText)
                                pasteText = ""
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Uygula / Birleştir")
                        }
                    }
                }
            }
        }
    }
}
