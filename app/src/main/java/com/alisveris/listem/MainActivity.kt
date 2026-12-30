package com.alisveris.listem

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF115E59),
    secondary = Color(0xFFD97706),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF92400E),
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
    secondary = Color(0xFFFBBF24),
    secondaryContainer = Color(0xFF422006),
    onSecondaryContainer = Color(0xFFFDE68A),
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
    private val incomingDeepLink = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        val storage = ShoppingStorage(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var settings by remember { mutableStateOf(storage.loadSettings()) }
            val isDark = settings.darkThemeOverride ?: systemDark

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

            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            MaterialTheme(colorScheme = if (isDark) DarkColors else LightColors) {
                ShoppingAppScreen(
                    storage = storage,
                    settings = settings,
                    isDark = isDark,
                    pendingImportPayload = incomingDeepLink.value,
                    onConsumeImportPayload = { incomingDeepLink.value = null },
                    onUpdateSettings = { updated ->
                        settings = updated
                        storage.saveSettings(updated)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "alisverislistem" && data.host == "import") {
            incomingDeepLink.value = data.toString()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingAppScreen(
    storage: ShoppingStorage,
    settings: AppSettings,
    isDark: Boolean,
    pendingImportPayload: String?,
    onConsumeImportPayload: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var lists by remember { mutableStateOf(storage.loadLists()) }
    var history by remember { mutableStateOf(storage.loadHistory()) }
    var activeListId by remember {
        mutableStateOf(
            settings.activeListId.takeIf { id -> lists.any { it.id == id } } ?: lists.first().id
        )
    }

    val activeList = remember(lists, activeListId) {
        lists.firstOrNull { it.id == activeListId } ?: lists.first()
    }

    var activeFilter by remember { mutableStateOf("all") }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var doneExpanded by remember { mutableStateOf(true) }
    var collapsedAisles by remember { mutableStateOf(setOf<String>()) }

    var inputName by remember { mutableStateOf("") }
    var inputUnit by remember { mutableStateOf("") }
    var selectedCatId by remember { mutableStateOf("diger") }
    var catMenuOpen by remember { mutableStateOf(false) }
    var topMenuOpen by remember { mutableStateOf(false) }

    var showListSwitcher by remember { mutableStateOf(false) }
    var showPantrySheet by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showFamilySheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }
    var isSyncing by remember { mutableStateOf(false) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    fun persistLists(updated: List<ShoppingListModel>, triggerCloudPush: Boolean = true) {
        val safeLists = updated.ifEmpty {
            listOf(ShoppingListModel("list_main", "Haftalık Market", "🛒"))
        }
        lists = safeLists
        storage.saveLists(safeLists)
        if (safeLists.none { it.id == activeListId }) {
            activeListId = safeLists.first().id
            onUpdateSettings(settings.copy(activeListId = activeListId))
        }
        if (triggerCloudPush) {
            val cur = safeLists.firstOrNull { it.id == activeListId }
            if (cur != null && cur.roomCode.isNotBlank() && settings.firebaseUrl.startsWith("https://")) {
                scope.launch {
                    FamilySyncManager.pushToLiveRoom(settings.firebaseUrl, cur.roomCode, cur)
                }
            }
        }
    }

    fun updateActiveList(
        triggerCloudPush: Boolean = true,
        transform: (ShoppingListModel) -> ShoppingListModel
    ) {
        val updated = lists.map {
            if (it.id == activeList.id) transform(it).copy(updatedAt = System.currentTimeMillis()) else it
        }
        persistLists(updated, triggerCloudPush)
    }

    fun showUndoSnackbar(message: String, previousLists: List<ShoppingListModel>) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Geri al",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                persistLists(previousLists)
            }
        }
    }

    fun addParsedItems(entries: List<ParsedEntry>) {
        if (entries.isEmpty()) return
        val now = System.currentTimeMillis()
        var currentHistory = history
        val newItems = entries.mapIndexed { idx, entry ->
            currentHistory = storage.recordHistory(currentHistory, entry.name, entry.categoryId, entry.unit)
            ShoppingItem(
                id = UUID.randomUUID().toString(),
                name = entry.name,
                qty = entry.qty,
                unit = entry.unit,
                categoryId = entry.categoryId,
                note = entry.note,
                urgent = false,
                done = false,
                addedBy = settings.memberName.trim(),
                createdAt = now + idx,
                updatedAt = now + idx
            )
        }
        history = currentHistory
        updateActiveList { list ->
            // If an identical pending item exists, bump quantity instead of duplicating
            val mutable = list.items.toMutableList()
            newItems.forEach { fresh ->
                val dupIdx = mutable.indexOfFirst {
                    !it.done && it.name.equals(fresh.name, ignoreCase = true) && it.unit.equals(fresh.unit, ignoreCase = true)
                }
                if (dupIdx >= 0) {
                    val cur = mutable[dupIdx]
                    mutable[dupIdx] = cur.copy(
                        qty = (cur.qty + fresh.qty).coerceAtMost(999),
                        note = fresh.note.ifBlank { cur.note },
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    mutable.add(0, fresh)
                }
            }
            list.copy(items = mutable)
        }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun submitInput() {
        val entries = SmartCatalog.parseSmartInput(
            rawInput = inputName,
            manualUnit = inputUnit,
            manualCatId = selectedCatId,
            activeFilter = activeFilter,
            history = history
        )
        if (entries.isEmpty()) return
        addParsedItems(entries)
        inputName = ""
        inputUnit = ""
    }

    fun importFamilyPayload(rawText: String) {
        val decoded = FamilySyncManager.decodeFromText(rawText)
        decoded.onSuccess { incoming ->
            val report = FamilySyncManager.mergeLists(activeList, incoming)
            updateActiveList { report.mergedList }
            showMessage("Aile listesi birleştirildi: ${report.addedCount} yeni, ${report.updatedCount} güncellendi")
        }.onFailure { err ->
            showMessage(err.message ?: "Paylaşım kodu okunamadı.")
        }
    }

    fun syncLiveRoomNow(silent: Boolean = false) {
        val code = activeList.roomCode
        val url = settings.firebaseUrl
        if (code.isBlank() || !url.startsWith("https://")) return
        scope.launch {
            isSyncing = true
            val pull = FamilySyncManager.pullFromLiveRoom(url, code)
            pull.onSuccess { remote ->
                if (remote == null) {
                    FamilySyncManager.pushToLiveRoom(url, code, activeList)
                    if (!silent) showMessage("Aile odası ($code) oluşturuldu ve senkronize edildi.")
                } else {
                    val report = FamilySyncManager.mergeLists(activeList, remote)
                    val changed = report.addedCount > 0 || report.updatedCount > 0
                    if (changed) {
                        updateActiveList(triggerCloudPush = false) { report.mergedList }
                    }
                    FamilySyncManager.pushToLiveRoom(url, code, report.mergedList)
                    if (!silent) {
                        showMessage("Eşitlendi (${report.addedCount} yeni, ${report.updatedCount} güncel)")
                    }
                }
            }.onFailure {
                if (!silent) showMessage("Eşitleme hatası: ${it.message}")
            }
            isSyncing = false
        }
    }

    // Handle incoming deep link automatically
    LaunchedEffect(pendingImportPayload) {
        if (!pendingImportPayload.isNullOrBlank()) {
            importFamilyPayload(pendingImportPayload)
            onConsumeImportPayload()
        }
    }

    // Automatic background live polling every 10s when list is connected to a Live Family Room
    LaunchedEffect(activeList.id, activeList.roomCode, settings.firebaseUrl) {
        if (activeList.roomCode.isNotBlank() && settings.firebaseUrl.startsWith("https://")) {
            while (true) {
                delay(10_000L)
                syncLiveRoomNow(silent = true)
            }
        }
    }

    // Voice recognition launcher (Turkish)
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                val entries = SmartCatalog.parseSmartInput(
                    rawInput = spoken,
                    manualUnit = "",
                    manualCatId = "diger",
                    activeFilter = activeFilter,
                    history = history
                )
                if (entries.isNotEmpty()) {
                    addParsedItems(entries)
                    showMessage("${entries.size} ürün sesle eklendi")
                } else {
                    inputName = spoken
                }
            }
        }
    }

    // Photo picker launcher for editing item
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = editingItem
        if (uri != null && target != null) {
            val savedPath = storage.saveItemPhoto(uri)
            if (savedPath != null) {
                if (target.photoPath.isNotBlank()) storage.deletePhotoFile(target.photoPath)
                val updatedItem = target.copy(photoPath = savedPath, updatedAt = System.currentTimeMillis())
                editingItem = updatedItem
                updateActiveList { list ->
                    list.copy(items = list.items.map { if (it.id == updatedItem.id) updatedItem else it })
                }
                showMessage("Ürün fotoğrafı eklendi")
            } else {
                showMessage("Fotoğraf kaydedilemedi")
            }
        }
    }

    val totalCount = activeList.items.size
    val doneCount = activeList.items.count { it.done }
    val progressTarget = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "progress")

    val existingPendingNames = remember(activeList.items) {
        activeList.items.filter { !it.done }.map { it.name.lowercase(SmartCatalog.trLocale) }.toSet()
    }

    val suggestions = remember(inputName, history, existingPendingNames) {
        SmartCatalog.suggestItems(inputName, history, existingPendingNames)
    }

    val orderedCategories = remember(settings.aisleOrder) {
        SmartCatalog.orderedCategories(settings.aisleOrder)
    }

    val filteredItems = remember(activeList.items, activeFilter, searchQuery) {
        val byCat = if (activeFilter == "all") activeList.items else activeList.items.filter { it.categoryId == activeFilter }
        val q = searchQuery.trim().lowercase(SmartCatalog.trLocale)
        if (q.isEmpty()) byCat else byCat.filter {
            it.name.lowercase(SmartCatalog.trLocale).contains(q) ||
                it.note.lowercase(SmartCatalog.trLocale).contains(q)
        }
    }

    fun sortPending(raw: List<ShoppingItem>): List<ShoppingItem> {
        return when (settings.sortMode) {
            SortMode.AISLE -> raw.sortedWith(compareByDescending<ShoppingItem> { it.urgent }.thenByDescending { it.createdAt })
            SortMode.URGENT -> raw.sortedWith(compareByDescending<ShoppingItem> { it.urgent }.thenByDescending { it.createdAt })
            SortMode.NEWEST -> raw.sortedByDescending { it.createdAt }
            SortMode.ALPHA -> raw.sortedBy { it.name.lowercase(SmartCatalog.trLocale) }
        }
    }

    val pendingItems = remember(filteredItems, settings.sortMode) {
        sortPending(filteredItems.filter { !it.done })
    }
    val doneItems = remember(filteredItems) {
        filteredItems.filter { it.done }.sortedByDescending { it.updatedAt }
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showListSwitcher = true }
                                .padding(end = 6.dp, top = 2.dp, bottom = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(activeList.emoji, fontSize = 19.sp)
                            }
                            Spacer(Modifier.width(9.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = activeList.name,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Liste değiştir",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (totalCount == 0) "Liste boş" else "$doneCount / $totalCount alındı",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (activeList.roomCode.isNotBlank()) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDone,
                                            contentDescription = "Canlı oda",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    actions = {
                        // ONE-TAP FULL LIST SCREENSHOT & SHARE BUTTON
                        IconButton(
                            onClick = {
                                val res = ListImageRenderer.shareFullListScreenshot(
                                    context = context,
                                    list = activeList,
                                    aisleOrder = settings.aisleOrder,
                                    darkMode = isDark,
                                    includeDone = true
                                )
                                res.onFailure { showMessage("Görüntü oluşturulamadı: ${it.message}") }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "Tüm listenin ekran görüntüsünü paylaş",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // FAMILY SHARE & SYNC BUTTON
                        IconButton(onClick = { showFamilySheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = "Aile paylaşımı"
                            )
                        }

                        // SHOPPING MODE (KEEP SCREEN ON) TOGGLE
                        IconButton(
                            onClick = {
                                val next = !settings.keepScreenOn
                                onUpdateSettings(settings.copy(keepScreenOn = next))
                                showMessage(if (next) "Alışveriş modu açık (ekran kapanmaz)" else "Alışveriş modu kapalı")
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Ekranı açık tut",
                                tint = if (settings.keepScreenOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // MORE MENU
                        Box {
                            IconButton(onClick = { topMenuOpen = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Seçenekler")
                            }
                            DropdownMenu(
                                expanded = topMenuOpen,
                                onDismissRequest = { topMenuOpen = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (searchOpen) "Aramayı kapat" else "Listede ara") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                    onClick = {
                                        topMenuOpen = false
                                        searchOpen = !searchOpen
                                        if (!searchOpen) searchQuery = ""
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Sık alınanlar & Katalog") },
                                    leadingIcon = { Icon(Icons.Rounded.Inventory2, contentDescription = null) },
                                    onClick = {
                                        topMenuOpen = false
                                        showPantrySheet = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Sıralama & Reyon düzeni") },
                                    leadingIcon = { Icon(Icons.Rounded.SwapVert, contentDescription = null) },
                                    onClick = {
                                        topMenuOpen = false
                                        showSortSheet = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isDark) "Aydınlık tema" else "Koyu tema") },
                                    leadingIcon = {
                                        Icon(
                                            if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        topMenuOpen = false
                                        onUpdateSettings(settings.copy(darkThemeOverride = !isDark))
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Tüm işaretleri kaldır (Tekrar kullan)") },
                                    leadingIcon = { Icon(Icons.Rounded.Restore, contentDescription = null) },
                                    enabled = doneCount > 0,
                                    onClick = {
                                        topMenuOpen = false
                                        val prev = lists
                                        updateActiveList { list ->
                                            list.copy(items = list.items.map {
                                                it.copy(done = false, updatedAt = System.currentTimeMillis())
                                            })
                                        }
                                        showUndoSnackbar("Liste yeni alışverişe hazırlandı", prev)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Alınanları temizle") },
                                    enabled = doneCount > 0,
                                    onClick = {
                                        topMenuOpen = false
                                        val prev = lists
                                        updateActiveList { list -> list.copy(items = list.items.filterNot { it.done }) }
                                        showUndoSnackbar("$doneCount alınan ürün temizlendi", prev)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Tüm listeyi temizle", color = MaterialTheme.colorScheme.error) },
                                    enabled = activeList.items.isNotEmpty(),
                                    onClick = {
                                        topMenuOpen = false
                                        val prev = lists
                                        updateActiveList { list -> list.copy(items = emptyList()) }
                                        showUndoSnackbar("Liste temizlendi", prev)
                                    }
                                )
                            }
                        }
                    }
                )

                // Optional inline search bar
                AnimatedVisibility(visible = searchOpen) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Listede ürün veya not ara...") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = {
                                if (searchQuery.isNotEmpty()) searchQuery = "" else searchOpen = false
                            }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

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
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            }
        },
        bottomBar = {
            SmartQuickAddBar(
                name = inputName,
                onNameChange = { inputName = it },
                unit = inputUnit,
                onUnitChange = { inputUnit = it },
                selectedCatId = if (activeFilter != "all") activeFilter else selectedCatId,
                categories = orderedCategories,
                suggestions = suggestions,
                catMenuOpen = catMenuOpen,
                onCatMenuChange = { catMenuOpen = it },
                onCategoryPicked = {
                    selectedCatId = it
                    if (activeFilter != "all") activeFilter = it
                    catMenuOpen = false
                },
                onPickSuggestion = { sug ->
                    addParsedItems(listOf(ParsedEntry(sug.name, 1, sug.defaultUnit, sug.categoryId, "")))
                    inputName = ""
                    inputUnit = ""
                },
                onVoiceClick = {
                    try {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Örn: 2 kilo domates ve süt")
                        }
                        voiceLauncher.launch(intent)
                    } catch (_: Exception) {
                        showMessage("Bu cihazda sesli giriş servisi bulunamadı.")
                    }
                },
                onOpenPantry = { showPantrySheet = true },
                onSubmit = { submitInput() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Category filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val pendingTotal = activeList.items.count { !it.done }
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
                items(orderedCategories) { cat ->
                    val count = activeList.items.count { !it.done && it.categoryId == cat.id }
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
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "Aramanla eşleşen ürün yok"
                            else if (activeFilter == "all") "Liste boş"
                            else "Bu reyonda ürün yok",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Aşağıdan '2 kg domates, süt' gibi yazabilir, mikrofonla söyleyebilir veya Sık Alınanlar'dan tek dokunuşla ekleyebilirsin.",
                            fontSize = 13.sp,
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
                    val useAisleGrouping = settings.groupByAisle && settings.sortMode == SortMode.AISLE && activeFilter == "all"

                    if (pendingItems.isNotEmpty()) {
                        if (useAisleGrouping) {
                            orderedCategories.forEach { cat ->
                                val groupItems = pendingItems.filter { it.categoryId == cat.id }
                                if (groupItems.isNotEmpty()) {
                                    val isCollapsed = cat.id in collapsedAisles
                                    item(key = "aisle_${cat.id}") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    collapsedAisles = if (isCollapsed) collapsedAisles - cat.id else collapsedAisles + cat.id
                                                }
                                                .padding(top = 8.dp, bottom = 2.dp, start = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isCollapsed) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "${cat.emoji} ${cat.label} (${groupItems.size})",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    if (!isCollapsed) {
                                        items(groupItems, key = { it.id }) { item ->
                                            ShoppingItemCard(
                                                item = item,
                                                showCategoryBadge = false,
                                                onToggleDone = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    updateActiveList { list ->
                                                        list.copy(items = list.items.map {
                                                            if (it.id == item.id) it.copy(done = !it.done, updatedAt = System.currentTimeMillis()) else it
                                                        })
                                                    }
                                                },
                                                onInc = {
                                                    updateActiveList { list ->
                                                        list.copy(items = list.items.map {
                                                            if (it.id == item.id) it.copy(qty = (it.qty + 1).coerceAtMost(999), updatedAt = System.currentTimeMillis()) else it
                                                        })
                                                    }
                                                },
                                                onDec = {
                                                    if (item.qty > 1) {
                                                        updateActiveList { list ->
                                                            list.copy(items = list.items.map {
                                                                if (it.id == item.id) it.copy(qty = it.qty - 1, updatedAt = System.currentTimeMillis()) else it
                                                            })
                                                        }
                                                    } else {
                                                        val prev = lists
                                                        updateActiveList { list -> list.copy(items = list.items.filterNot { it.id == item.id }) }
                                                        showUndoSnackbar("'${item.name}' silindi", prev)
                                                    }
                                                },
                                                onDelete = {
                                                    val prev = lists
                                                    updateActiveList { list -> list.copy(items = list.items.filterNot { it.id == item.id }) }
                                                    showUndoSnackbar("'${item.name}' silindi", prev)
                                                },
                                                onClickBody = { editingItem = item }
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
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
                                ShoppingItemCard(
                                    item = item,
                                    showCategoryBadge = true,
                                    onToggleDone = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        updateActiveList { list ->
                                            list.copy(items = list.items.map {
                                                if (it.id == item.id) it.copy(done = !it.done, updatedAt = System.currentTimeMillis()) else it
                                            })
                                        }
                                    },
                                    onInc = {
                                        updateActiveList { list ->
                                            list.copy(items = list.items.map {
                                                if (it.id == item.id) it.copy(qty = (it.qty + 1).coerceAtMost(999), updatedAt = System.currentTimeMillis()) else it
                                            })
                                        }
                                    },
                                    onDec = {
                                        if (item.qty > 1) {
                                            updateActiveList { list ->
                                                list.copy(items = list.items.map {
                                                    if (it.id == item.id) it.copy(qty = it.qty - 1, updatedAt = System.currentTimeMillis()) else it
                                                })
                                            }
                                        } else {
                                            val prev = lists
                                            updateActiveList { list -> list.copy(items = list.items.filterNot { it.id == item.id }) }
                                            showUndoSnackbar("'${item.name}' silindi", prev)
                                        }
                                    },
                                    onDelete = {
                                        val prev = lists
                                        updateActiveList { list -> list.copy(items = list.items.filterNot { it.id == item.id }) }
                                        showUndoSnackbar("'${item.name}' silindi", prev)
                                    },
                                    onClickBody = { editingItem = item }
                                )
                            }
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
                                        val prev = lists
                                        val visibleDoneIds = doneItems.map { it.id }.toSet()
                                        updateActiveList { list ->
                                            list.copy(items = list.items.filterNot { it.id in visibleDoneIds })
                                        }
                                        showUndoSnackbar("${visibleDoneIds.size} alınan ürün silindi", prev)
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("Temizle", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        if (doneExpanded) {
                            items(doneItems, key = { it.id }) { item ->
                                ShoppingItemCard(
                                    item = item,
                                    showCategoryBadge = true,
                                    onToggleDone = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        updateActiveList { list ->
                                            list.copy(items = list.items.map {
                                                if (it.id == item.id) it.copy(done = !it.done, updatedAt = System.currentTimeMillis()) else it
                                            })
                                        }
                                    },
                                    onInc = {
                                        updateActiveList { list ->
                                            list.copy(items = list.items.map {
                                                if (it.id == item.id) it.copy(qty = (it.qty + 1).coerceAtMost(999), updatedAt = System.currentTimeMillis()) else it
                                            })
                                        }
                                    },
                                    onDec = {
                                        if (item.qty > 1) {
                                            updateActiveList { list ->
                                                list.copy(items = list.items.map {
                                                    if (it.id == item.id) it.copy(qty = it.qty - 1, updatedAt = System.currentTimeMillis()) else it
                                                })
                                            }
                                        } else {
                                            val prev = lists
                                            updateActiveList { list -> list.copy(items = list.items.filterNot { it.id == item.id }) }
                                            showUndoSnackbar("'${item.name}' silindi", prev)
                                        }
                                    },
                                    onDelete = {
                                        val prev = lists
                                        updateActiveList { list -> list.copy(items = list.items.filterNot { it.id == item.id }) }
                                        showUndoSnackbar("'${item.name}' silindi", prev)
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

    // ---- Sheets & Dialogs ----
    if (showListSwitcher) {
        ListSwitcherSheet(
            lists = lists,
            activeListId = activeList.id,
            onDismiss = { showListSwitcher = false },
            onSelectList = { newId ->
                activeListId = newId
                activeFilter = "all"
                onUpdateSettings(settings.copy(activeListId = newId))
            },
            onCreateList = { name, emoji ->
                val created = ShoppingListModel(UUID.randomUUID().toString(), name, emoji)
                persistLists(lists + created, triggerCloudPush = false)
                activeListId = created.id
                activeFilter = "all"
                onUpdateSettings(settings.copy(activeListId = created.id))
            },
            onRenameList = { id, newName, newEmoji ->
                persistLists(lists.map {
                    if (it.id == id) it.copy(name = newName, emoji = newEmoji, updatedAt = System.currentTimeMillis()) else it
                })
            },
            onDuplicateList = { src ->
                val copy = src.copy(
                    id = UUID.randomUUID().toString(),
                    name = "${src.name} (Kopya)",
                    roomCode = "",
                    items = src.items.map { it.copy(id = UUID.randomUUID().toString(), done = false) },
                    updatedAt = System.currentTimeMillis()
                )
                persistLists(lists + copy, triggerCloudPush = false)
                showMessage("Liste çoğaltıldı")
            },
            onDeleteList = { id ->
                if (lists.size > 1) {
                    val prev = lists
                    persistLists(lists.filterNot { it.id == id }, triggerCloudPush = false)
                    showUndoSnackbar("Liste silindi", prev)
                }
            }
        )
    }

    if (showPantrySheet) {
        PantryStaplesSheet(
            history = history,
            existingPendingNames = existingPendingNames,
            onDismiss = { showPantrySheet = false },
            onQuickAdd = { name, catId, unit ->
                addParsedItems(listOf(ParsedEntry(name, 1, unit, catId, "")))
            }
        )
    }

    if (showSortSheet) {
        SortAndAislesSheet(
            settings = settings,
            onDismiss = { showSortSheet = false },
            onUpdateSettings = onUpdateSettings
        )
    }

    if (showFamilySheet) {
        FamilyShareSheet(
            activeList = activeList,
            settings = settings,
            isSyncing = isSyncing,
            onDismiss = { showFamilySheet = false },
            onUpdateMemberName = { onUpdateSettings(settings.copy(memberName = it)) },
            onShareScreenshot = {
                val res = ListImageRenderer.shareFullListScreenshot(context, activeList, settings.aisleOrder, isDark, true)
                res.onFailure { showMessage("Görüntü paylaşılamadı: ${it.message}") }
            },
            onSaveScreenshot = {
                val res = ListImageRenderer.saveFullListToGallery(context, activeList, settings.aisleOrder, isDark, true)
                res.onSuccess { showMessage("Galeriye kaydedildi: Pictures/AlisverisListem") }
                    .onFailure { showMessage("Kaydedilemedi: ${it.message}") }
            },
            onShareFamilyMessage = {
                val msg = FamilySyncManager.buildFamilyShareMessage(activeList, includeDone = false)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, activeList.name)
                    putExtra(Intent.EXTRA_TEXT, msg)
                }
                context.startActivity(Intent.createChooser(share, "Aileyle paylaş"))
            },
            onSharePlainText = {
                val msg = FamilySyncManager.buildPlainTextSummary(activeList)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, msg)
                }
                context.startActivity(Intent.createChooser(share, "Metin olarak paylaş"))
            },
            onImportFromText = { importFamilyPayload(it) },
            onImportFromClipboard = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString() ?: ""
                if (clip.isBlank()) showMessage("Panoda kopyalanmış metin yok.")
                else importFamilyPayload(clip)
            },
            onConfigureLiveRoom = { fbUrl, code ->
                onUpdateSettings(settings.copy(firebaseUrl = fbUrl))
                updateActiveList(triggerCloudPush = false) { it.copy(roomCode = code.uppercase()) }
                scope.launch {
                    isSyncing = true
                    val pull = FamilySyncManager.pullFromLiveRoom(fbUrl, code)
                    pull.onSuccess { remote ->
                        if (remote == null) {
                            val pushed = FamilySyncManager.pushToLiveRoom(fbUrl, code, activeList.copy(roomCode = code.uppercase()))
                            pushed.onSuccess { showMessage("Aile odası $code hazır!") }
                                .onFailure { showMessage("Bağlantı hatası: ${it.message}") }
                        } else {
                            val report = FamilySyncManager.mergeLists(activeList.copy(roomCode = code.uppercase()), remote)
                            updateActiveList(triggerCloudPush = false) { report.mergedList }
                            FamilySyncManager.pushToLiveRoom(fbUrl, code, report.mergedList)
                            showMessage("Odaya bağlandı (${report.addedCount} yeni ürün geldi)")
                        }
                    }.onFailure {
                        showMessage("Odaya bağlanılamadı: ${it.message}")
                    }
                    isSyncing = false
                }
            },
            onDisconnectLiveRoom = {
                updateActiveList(triggerCloudPush = false) { it.copy(roomCode = "") }
                showMessage("Canlı aile odasından ayrıldın")
            },
            onManualLiveSync = { syncLiveRoomNow(silent = false) }
        )
    }

    editingItem?.let { current ->
        EditItemDialog(
            item = current,
            allLists = lists,
            currentListId = activeList.id,
            aisleOrder = settings.aisleOrder,
            onDismiss = { editingItem = null },
            onDelete = {
                editingItem = null
                val prev = lists
                updateActiveList { list -> list.copy(items = list.items.filterNot { it.id == current.id }) }
                showUndoSnackbar("'${current.name}' silindi", prev)
            },
            onMoveToList = { targetId ->
                editingItem = null
                val moved = current.copy(updatedAt = System.currentTimeMillis())
                persistLists(lists.map { list ->
                    when (list.id) {
                        activeList.id -> list.copy(items = list.items.filterNot { it.id == current.id })
                        targetId -> list.copy(items = listOf(moved) + list.items)
                        else -> list
                    }
                })
                showMessage("'${current.name}' taşındı")
            },
            onPickPhoto = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRemovePhoto = {
                storage.deletePhotoFile(current.photoPath)
                val updated = current.copy(photoPath = "", updatedAt = System.currentTimeMillis())
                editingItem = updated
                updateActiveList { list ->
                    list.copy(items = list.items.map { if (it.id == updated.id) updated else it })
                }
            },
            onSave = { updated ->
                editingItem = null
                updateActiveList { list ->
                    list.copy(items = list.items.map { if (it.id == updated.id) updated else it })
                }
            }
        )
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    showCategoryBadge: Boolean,
    onToggleDone: () -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit,
    onDelete: () -> Unit,
    onClickBody: () -> Unit
) {
    val category = SmartCatalog.find(item.categoryId)
    val thumbBitmap = remember(item.photoPath) {
        if (item.photoPath.isNotBlank() && File(item.photoPath).exists()) {
            BitmapFactory.decodeFile(item.photoPath)?.asImageBitmap()
        } else null
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (item.urgent && !item.done) 1.5.dp else 1.dp,
            color = if (item.urgent && !item.done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        ),
        tonalElevation = if (item.done) 0.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.done) 0.6f else 1f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.size(38.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (item.done) MaterialTheme.colorScheme.primary else Color.Transparent)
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

            if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onClickBody)
                )
                Spacer(Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClickBody)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.urgent && !item.done) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Acil",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        text = item.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.note.isNotBlank()) {
                    Text(
                        text = item.note,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (showCategoryBadge || item.unit.isNotBlank() || item.addedBy.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (showCategoryBadge) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "${category.emoji} ${category.label}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (item.unit.isNotBlank()) {
                            Text(
                                text = "${item.qty} ${item.unit}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (item.addedBy.isNotBlank()) {
                            Text(
                                text = "• ${item.addedBy}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDec),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("−", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = item.qty.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onInc),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Sil",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SmartQuickAddBar(
    name: String,
    onNameChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    selectedCatId: String,
    categories: List<ShoppingCategory>,
    suggestions: List<SuggestionItem>,
    catMenuOpen: Boolean,
    onCatMenuChange: (Boolean) -> Unit,
    onCategoryPicked: (String) -> Unit,
    onPickSuggestion: (SuggestionItem) -> Unit,
    onVoiceClick: () -> Unit,
    onOpenPantry: () -> Unit,
    onSubmit: () -> Unit
) {
    val selectedCat = SmartCatalog.find(selectedCatId)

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
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Smart autocomplete suggestion chips
            AnimatedVisibility(visible = suggestions.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(suggestions, key = { it.name }) { sug ->
                        val cat = SmartCatalog.find(sug.categoryId)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPickSuggestion(sug) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${cat.emoji} ${sug.name}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                if (sug.defaultUnit.isNotBlank()) {
                                    Text(
                                        text = " (${sug.defaultUnit})",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 160) onNameChange(it) },
                    placeholder = { Text("2 kg domates, süt...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        IconButton(onClick = onVoiceClick) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Sesle ekle",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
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
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Ekle", modifier = Modifier.size(26.dp))
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onCatMenuChange(true) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp)
                        ) {
                            Text(
                                text = "${selectedCat.emoji} ${selectedCat.label}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                    }
                    DropdownMenu(expanded = catMenuOpen, onDismissRequest = { onCatMenuChange(false) }) {
                        categories.forEach { cat ->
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
                        .height(32.dp)
                        .width(100.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        if (unit.isEmpty()) {
                            Text("Birim (kg)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        BasicTextField(
                            value = unit,
                            onValueChange = { if (it.length <= 16) onUnitChange(it) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenPantry)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Katalog",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
