package com.alisveris.listem

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.UUID

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF115E59),
    background = Color(0xFFF3F6F5),
    onBackground = Color(0xFF13211E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF13211E),
    surfaceVariant = Color(0xFFEBF1EF),
    onSurfaceVariant = Color(0xFF556863),
    outline = Color(0xFFD6E0DD),
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFFB91C1C)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF062825),
    primaryContainer = Color(0xFF133B36),
    onPrimaryContainer = Color(0xFF99F6E4),
    background = Color(0xFF0D1412),
    onBackground = Color(0xFFEBF3F0),
    surface = Color(0xFF16201D),
    onSurface = Color(0xFFEBF3F0),
    surfaceVariant = Color(0xFF1E2C28),
    onSurfaceVariant = Color(0xFF94A8A2),
    outline = Color(0xFF293B36),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF3B1A1A),
    onErrorContainer = Color(0xFFFCA5A5)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = ShoppingStorage(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkOverride by remember { mutableStateOf(storage.loadDarkThemeOverride()) }
            val isDark = darkOverride ?: systemDark

            LaunchedEffect(isDark) {
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            MaterialTheme(colorScheme = if (isDark) DarkColors else LightColors) {
                ShoppingListScreen(
                    storage = storage,
                    isDark = isDark,
                    onToggleTheme = {
                        val next = !isDark
                        darkOverride = next
                        storage.saveDarkThemeOverride(next)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingListScreen(
    storage: ShoppingStorage,
    isDark: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var items by remember { mutableStateOf(storage.loadItems()) }
    var activeFilter by remember { mutableStateOf("all") }
    var doneExpanded by remember { mutableStateOf(true) }
    var inputName by remember { mutableStateOf("") }
    var inputUnit by remember { mutableStateOf("") }
    var selectedCatId by remember { mutableStateOf("diger") }
    var catMenuOpen by remember { mutableStateOf(false) }
    var topMenuOpen by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }

    fun persist(updated: List<ShoppingItem>) {
        items = updated
        storage.saveItems(updated)
    }

    fun showUndoSnackbar(message: String, previousList: List<ShoppingItem>) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Geri al",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                persist(previousList)
            }
        }
    }

    fun addItem() {
        val cleanName = inputName.trim()
        if (cleanName.isEmpty()) return
        val chosenCat = when {
            activeFilter != "all" -> activeFilter
            selectedCatId == "diger" -> ShoppingCatalog.guessCategory(cleanName, "diger")
            else -> selectedCatId
        }
        val newItem = ShoppingItem(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            qty = 1,
            unit = inputUnit.trim(),
            categoryId = chosenCat,
            done = false,
            createdAt = System.currentTimeMillis()
        )
        persist(listOf(newItem) + items)
        inputName = ""
        inputUnit = ""
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun sharePendingList() {
        val pendingAll = items.filter { !it.done }
        if (pendingAll.isEmpty()) {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar("Paylaşılacak alınmamış ürün yok.")
            }
            return
        }
        val body = buildString {
            appendLine("Alışveriş Listem:")
            pendingAll.forEach { item ->
                val amount = if (item.unit.isNotBlank()) "${item.qty} ${item.unit}" else "${item.qty}x"
                appendLine("• ${item.name} ($amount)")
            }
        }.trim()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Alışveriş Listem")
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, "Listeyi paylaş"))
    }

    val totalCount = items.size
    val doneCount = items.count { it.done }
    val progressTarget = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "progress")

    val filteredItems = remember(items, activeFilter) {
        if (activeFilter == "all") items else items.filter { it.categoryId == activeFilter }
    }
    val pendingItems = remember(filteredItems) {
        filteredItems.filter { !it.done }.sortedByDescending { it.createdAt }
    }
    val doneItems = remember(filteredItems) {
        filteredItems.filter { it.done }.sortedByDescending { it.createdAt }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingCart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Alışveriş Listem",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (totalCount == 0) "Liste boş" else "$doneCount / $totalCount alındı",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { sharePendingList() }) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Paylaş"
                            )
                        }
                        IconButton(onClick = onToggleTheme) {
                            Text(
                                text = if (isDark) "☀" else "☾",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box {
                            IconButton(onClick = { topMenuOpen = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Seçenekler"
                                )
                            }
                            DropdownMenu(
                                expanded = topMenuOpen,
                                onDismissRequest = { topMenuOpen = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Alınanları temizle") },
                                    enabled = doneCount > 0,
                                    onClick = {
                                        topMenuOpen = false
                                        val prev = items
                                        val removed = prev.count { it.done }
                                        if (removed > 0) {
                                            persist(prev.filterNot { it.done })
                                            showUndoSnackbar("$removed alınan ürün temizlendi", prev)
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Tüm listeyi temizle",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    enabled = items.isNotEmpty(),
                                    onClick = {
                                        topMenuOpen = false
                                        val prev = items
                                        persist(emptyList())
                                        showUndoSnackbar("Tüm liste temizlendi", prev)
                                    }
                                )
                            }
                        }
                    }
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(5.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            }
        },
        bottomBar = {
            QuickAddBar(
                name = inputName,
                onNameChange = { inputName = it },
                unit = inputUnit,
                onUnitChange = { inputUnit = it },
                selectedCatId = if (activeFilter != "all") activeFilter else selectedCatId,
                catMenuOpen = catMenuOpen,
                onCatMenuChange = { catMenuOpen = it },
                onCategoryPicked = {
                    selectedCatId = it
                    if (activeFilter != "all") activeFilter = it
                    catMenuOpen = false
                },
                onSubmit = { addItem() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val pendingTotal = items.count { !it.done }
                item {
                    FilterChip(
                        selected = activeFilter == "all",
                        onClick = { activeFilter = "all" },
                        label = {
                            Text(
                                text = if (pendingTotal > 0) "Tümü ($pendingTotal)" else "Tümü",
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
                items(ShoppingCatalog.categories) { cat ->
                    val count = items.count { !it.done && it.categoryId == cat.id }
                    if (count > 0 || activeFilter == cat.id) {
                        FilterChip(
                            selected = activeFilter == cat.id,
                            onClick = {
                                activeFilter = cat.id
                                selectedCatId = cat.id
                            },
                            label = {
                                Text(
                                    text = if (count > 0) "${cat.emoji} ${cat.label} ($count)" else "${cat.emoji} ${cat.label}",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            if (pendingItems.isEmpty() && doneItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (activeFilter == "all") "Liste boş" else "Bu kategoride ürün yok",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Aşağıdaki kutudan hızlıca ürün ekleyebilirsin. Veriler telefonunda saklanır.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (pendingItems.isNotEmpty()) {
                        item(key = "header_pending") {
                            Text(
                                text = "ALINACAKLAR (${pendingItems.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp, start = 2.dp)
                            )
                        }
                        items(pendingItems, key = { it.id }) { item ->
                            ShoppingItemRow(
                                item = item,
                                onToggleDone = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    persist(items.map { if (it.id == item.id) it.copy(done = !it.done) else it })
                                },
                                onInc = {
                                    persist(items.map {
                                        if (it.id == item.id) it.copy(qty = (it.qty + 1).coerceAtMost(999)) else it
                                    })
                                },
                                onDec = {
                                    if (item.qty > 1) {
                                        persist(items.map {
                                            if (it.id == item.id) it.copy(qty = it.qty - 1) else it
                                        })
                                    } else {
                                        val prev = items
                                        persist(prev.filterNot { it.id == item.id })
                                        showUndoSnackbar(""${item.name}" silindi", prev)
                                    }
                                },
                                onDelete = {
                                    val prev = items
                                    persist(prev.filterNot { it.id == item.id })
                                    showUndoSnackbar(""${item.name}" silindi", prev)
                                },
                                onClickBody = { editingItem = item }
                            )
                        }
                    }

                    if (doneItems.isNotEmpty()) {
                        item(key = "header_done") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { doneExpanded = !doneExpanded }
                                        .padding(vertical = 4.dp, horizontal = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (doneExpanded) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "ALINANLAR (${doneItems.size})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        val prev = items
                                        val visibleDoneIds = doneItems.map { it.id }.toSet()
                                        persist(prev.filterNot { it.id in visibleDoneIds })
                                        showUndoSnackbar("${visibleDoneIds.size} alınan ürün silindi", prev)
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = "Temizle",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        if (doneExpanded) {
                            items(doneItems, key = { it.id }) { item ->
                                ShoppingItemRow(
                                    item = item,
                                    onToggleDone = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        persist(items.map { if (it.id == item.id) it.copy(done = !it.done) else it })
                                    },
                                    onInc = {
                                        persist(items.map {
                                            if (it.id == item.id) it.copy(qty = (it.qty + 1).coerceAtMost(999)) else it
                                        })
                                    },
                                    onDec = {
                                        if (item.qty > 1) {
                                            persist(items.map {
                                                if (it.id == item.id) it.copy(qty = it.qty - 1) else it
                                            })
                                        } else {
                                            val prev = items
                                            persist(prev.filterNot { it.id == item.id })
                                            showUndoSnackbar(""${item.name}" silindi", prev)
                                        }
                                    },
                                    onDelete = {
                                        val prev = items
                                        persist(prev.filterNot { it.id == item.id })
                                        showUndoSnackbar(""${item.name}" silindi", prev)
                                    },
                                    onClickBody = { editingItem = item }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { current ->
        EditItemDialog(
            item = current,
            onDismiss = { editingItem = null },
            onDelete = {
                editingItem = null
                val prev = items
                persist(prev.filterNot { it.id == current.id })
                showUndoSnackbar(""${current.name}" silindi", prev)
            },
            onSave = { updated ->
                editingItem = null
                persist(items.map { if (it.id == updated.id) updated else it })
            }
        )
    }
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingItem,
    onToggleDone: () -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit,
    onDelete: () -> Unit,
    onClickBody: () -> Unit
) {
    val category = ShoppingCatalog.find(item.categoryId)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        tonalElevation = if (item.done) 0.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.done) 0.62f else 1f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.size(40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (item.done) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                        .border(
                            width = 2.dp,
                            color = if (item.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.done) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Alındı",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClickBody)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${category.emoji} ${category.label}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (item.unit.isNotBlank()) {
                        Text(
                            text = "${item.qty} ${item.unit}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDec),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("−", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = item.qty.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onInc),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Sil",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAddBar(
    name: String,
    onNameChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    selectedCatId: String,
    catMenuOpen: Boolean,
    onCatMenuChange: (Boolean) -> Unit,
    onCategoryPicked: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val selectedCat = ShoppingCatalog.find(selectedCatId)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) onNameChange(it) },
                    placeholder = { Text("Ürün ekle (ör. Süt, Domates)...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilledIconButton(
                    onClick = onSubmit,
                    shape = RoundedCornerShape(14.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.size(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Ekle",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onCatMenuChange(true) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Text(
                                text = "${selectedCat.emoji} ${selectedCat.label}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = catMenuOpen,
                        onDismissRequest = { onCatMenuChange(false) }
                    ) {
                        ShoppingCatalog.categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.emoji} ${cat.label}") },
                                onClick = { onCategoryPicked(cat.id) }
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(34.dp)
                        .width(124.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        if (unit.isEmpty()) {
                            Text(
                                text = "Birim (kg, L)",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = unit,
                            onValueChange = { if (it.length <= 16) onUnitChange(it) },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditItemDialog(
    item: ShoppingItem,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSave: (ShoppingItem) -> Unit
) {
    var name by remember(item) { mutableStateOf(item.name) }
    var qtyText by remember(item) { mutableStateOf(item.qty.toString()) }
    var unit by remember(item) { mutableStateOf(item.unit) }
    var categoryId by remember(item) { mutableStateOf(item.categoryId) }
    var catDropdown by remember { mutableStateOf(false) }
    val selectedCat = ShoppingCatalog.find(categoryId)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ürünü düzenle", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        onValueChange = { input ->
                            qtyText = input.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("Miktar") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { if (it.length <= 20) unit = it },
                        label = { Text("Birim / Not") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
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
                    DropdownMenu(
                        expanded = catDropdown,
                        onDismissRequest = { catDropdown = false }
                    ) {
                        ShoppingCatalog.categories.forEach { cat ->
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
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) {
                    Text("Sil", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) {
                    Text("Vazgeç")
                }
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
                                categoryId = categoryId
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
