package com.alisveris.listem

import android.graphics.BitmapFactory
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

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
                                    maxLines = 1,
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
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Çoğalt", modifier = Modifier.size(18.dp))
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
    aisleOrder: List<String>,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onMoveToList: (targetListId: String) -> Unit,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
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

    val categories = remember(aisleOrder) { SmartCatalog.orderedCategories(aisleOrder) }
    val selectedCat = SmartCatalog.find(categoryId)
    val otherLists = remember(allLists, currentListId) { allLists.filter { it.id != currentListId } }

    val photoBitmap = remember(item.photoPath) {
        if (item.photoPath.isNotBlank() && File(item.photoPath).exists()) {
            BitmapFactory.decodeFile(item.photoPath)?.asImageBitmap()
        } else null
    }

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
                        imageVector = if (urgent) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Acil",
                        tint = if (urgent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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

                // Quick unit chips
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

                // Category dropdown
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

                // Product photo section (exact brand visual reference)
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
                        )
                        TextButton(onClick = onRemovePhoto) {
                            Text("Fotoğrafı kaldır", color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onPickPhoto,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ürün fotoğrafı ekle (isteğe bağlı)")
                        }
                    }
                }

                // Move to another list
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
fun PantryStaplesSheet(
    history: List<HistoryEntry>,
    existingPendingNames: Set<String>,
    onDismiss: () -> Unit,
    onQuickAdd: (name: String, categoryId: String, unit: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCat by remember { mutableStateOf("popular") }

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
            Text("Sık Alınanlar & Hızlı Katalog", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(
                "Tek dokunuşla listene ekle",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCat == "popular",
                        onClick = { selectedCat = "popular" },
                        label = { Text("⭐ Sık Aldıklarım") }
                    )
                }
                items(SmartCatalog.defaultCategories.filter { it.id != "diger" }) { cat ->
                    FilterChip(
                        selected = selectedCat == cat.id,
                        onClick = { selectedCat = cat.id },
                        label = { Text("${cat.emoji} ${cat.label}") }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            val shownItems: List<SuggestionItem> = remember(selectedCat, history) {
                if (selectedCat == "popular") {
                    val fromHist = history.sortedByDescending { it.count }.take(20).map {
                        SuggestionItem(it.name, it.categoryId, it.unit, fromHistory = true)
                    }
                    if (fromHist.size >= 8) fromHist
                    else {
                        val seen = fromHist.map { it.name.lowercase(SmartCatalog.trLocale) }.toSet()
                        fromHist + SmartCatalog.builtInProducts.filter {
                            it.name.lowercase(SmartCatalog.trLocale) !in seen
                        }.take(24 - fromHist.size)
                    }
                } else {
                    SmartCatalog.builtInProducts.filter { it.categoryId == selectedCat }
                }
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
                    shownItems.forEach { prod ->
                        val alreadyInList = prod.name.lowercase(SmartCatalog.trLocale) in existingPendingNames
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (alreadyInList) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (alreadyInList) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onQuickAdd(prod.name, prod.categoryId, prod.defaultUnit) }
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
                                Text(
                                    text = prod.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortAndAislesSheet(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var orderedCats by remember(settings.aisleOrder) {
        mutableStateOf(SmartCatalog.orderedCategories(settings.aisleOrder))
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
                .padding(bottom = 24.dp)
        ) {
            Text("Sıralama & Reyon Düzeni", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reyonlara göre grupla", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Market yürüyüş sırasına göre kategorize eder",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.groupByAisle,
                    onCheckedChange = { onUpdateSettings(settings.copy(groupByAisle = it)) }
                )
            }

            Spacer(Modifier.height(10.dp))
            Text("Sıralama ölçütü", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SortMode.entries) { mode ->
                    FilterChip(
                        selected = settings.sortMode == mode,
                        onClick = { onUpdateSettings(settings.copy(sortMode = mode)) },
                        label = { Text(mode.label) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))
            Text("Market reyon sırası", fontWeight = FontWeight.SemiBold)
            Text(
                "Gittiğin marketteki reyon sırasına göre yukarı/aşağı taşı",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(orderedCats, key = { _, c -> c.id }) { idx, cat ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${cat.emoji}  ${cat.label}", modifier = Modifier.weight(1f), fontSize = 14.sp)
                            IconButton(
                                enabled = idx > 0,
                                onClick = {
                                    val mutable = orderedCats.toMutableList()
                                    val tmp = mutable[idx - 1]
                                    mutable[idx - 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    orderedCats = mutable
                                    onUpdateSettings(settings.copy(aisleOrder = mutable.map { it.id }))
                                }
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Yukarı")
                            }
                            IconButton(
                                enabled = idx < orderedCats.lastIndex,
                                onClick = {
                                    val mutable = orderedCats.toMutableList()
                                    val tmp = mutable[idx + 1]
                                    mutable[idx + 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    orderedCats = mutable
                                    onUpdateSettings(settings.copy(aisleOrder = mutable.map { it.id }))
                                }
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Aşağı")
                            }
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
    isSyncing: Boolean,
    onDismiss: () -> Unit,
    onUpdateMemberName: (String) -> Unit,
    onShareScreenshot: () -> Unit,
    onSaveScreenshot: () -> Unit,
    onShareFamilyMessage: () -> Unit,
    onSharePlainText: () -> Unit,
    onImportFromText: (String) -> Unit,
    onImportFromClipboard: () -> Unit,
    onConfigureLiveRoom: (firebaseUrl: String, roomCode: String) -> Unit,
    onDisconnectLiveRoom: () -> Unit,
    onManualLiveSync: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var memberName by remember(settings.memberName) { mutableStateOf(settings.memberName) }
    var pasteText by remember { mutableStateOf("") }
    var showPasteBox by remember { mutableStateOf(false) }
    var showLiveSetup by remember { mutableStateOf(activeList.roomCode.isNotBlank()) }
    var firebaseUrl by remember(settings.firebaseUrl) { mutableStateOf(settings.firebaseUrl) }
    var roomCode by remember(activeList.roomCode) {
        mutableStateOf(activeList.roomCode.ifBlank { FamilySyncManager.generateRoomCode() })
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
            Text("Aile Paylaşımı & Görüntü", fontSize = 20.sp, fontWeight = FontWeight.Bold)

            // 1. One-tap full list screenshot actions
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tüm Listenin Ekran Görüntüsü", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "Liste ne kadar uzun olursa olsun tek parça yüksek çözünürlüklü görsel oluşturur.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onDismiss()
                                onShareScreenshot()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Görüntü Paylaş")
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onSaveScreenshot()
                            }
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Galeri")
                        }
                    }
                }
            }

            // 2. Family member label
            OutlinedTextField(
                value = memberName,
                onValueChange = {
                    if (it.length <= 24) {
                        memberName = it
                        onUpdateMemberName(it)
                    }
                },
                label = { Text("Ailedeki adın (isteğe bağlı)") },
                placeholder = { Text("ör. Tuğra, Anne, Baba") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Zero-setup instant family sharing (WhatsApp smart code + merge)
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
                    Text("Hızlı Aile Paylaşımı (Kurulumsuz)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "Listeyi WhatsApp'tan gönder; aile bireyi mesajı kopyalayıp 'Panodan Al' dediğinde eksikler otomatik birleşir.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                            Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(17.dp))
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
                            label = { Text("Gelen aile mesajını yapıştır") },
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
                            Text("Listeyi Birleştir")
                        }
                    }
                }
            }

            // 4. Optional Live Family Room (Real-time automatic sync)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Canlı Aile Odası (Anlık Senkron)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    if (activeList.roomCode.isNotBlank()) "Bağlı oda: ${activeList.roomCode}"
                                    else "Ücretsiz Firebase RTDB ile tüm telefonlarda anlık güncelleme",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(onClick = { showLiveSetup = !showLiveSetup }) {
                            Text(if (showLiveSetup) "Gizle" else "Ayarla")
                        }
                    }

                    if (showLiveSetup) {
                        OutlinedTextField(
                            value = firebaseUrl,
                            onValueChange = { firebaseUrl = it },
                            label = { Text("Firebase Realtime Database URL") },
                            placeholder = { Text("https://proje-default-rtdb.europe-west1.firebasedatabase.app") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = roomCode,
                                onValueChange = { if (it.length <= 16) roomCode = it.uppercase() },
                                label = { Text("Aile Oda Kodu") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { roomCode = FamilySyncManager.generateRoomCode() }) {
                                Text("Yeni Kod")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                enabled = firebaseUrl.trim().startsWith("https://") && roomCode.trim().length >= 3 && !isSyncing,
                                onClick = { onConfigureLiveRoom(firebaseUrl.trim(), roomCode.trim()) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isSyncing) "Eşitleniyor..." else "Odaya Bağlan & Eşitle")
                            }
                            if (activeList.roomCode.isNotBlank()) {
                                OutlinedButton(onClick = onManualLiveSync, enabled = !isSyncing) {
                                    Text("Şimdi Eşitle")
                                }
                            }
                        }
                        if (activeList.roomCode.isNotBlank()) {
                            TextButton(onClick = onDisconnectLiveRoom) {
                                Text("Canlı odadan ayrıl", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
