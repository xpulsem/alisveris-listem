package com.alisveris.listem

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class MainActivity : ComponentActivity() {
    private val incomingDeepLink = mutableStateOf<String?>(null)
    private val incomingListId = mutableStateOf<String?>(null)
    private val incomingSharedImages = mutableStateOf<List<Uri>>(emptyList())
    private val incomingSharedText = mutableStateOf<String?>(null)
    private val resumeTick = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        val storage = ShoppingStorage(applicationContext)
        FamilySyncService.refresh(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            var settings by remember { mutableStateOf(storage.loadSettings()) }
            val activePalette = remember(settings.paletteId) { ThemePalettes.find(settings.paletteId) }

            MaterialTheme(colorScheme = activePalette.toColorScheme()) {
                ShoppingAppScreen(
                    storage = storage,
                    settings = settings,
                    pendingDeepLink = incomingDeepLink.value,
                    onConsumeDeepLink = { incomingDeepLink.value = null },
                    pendingOpenListId = incomingListId.value,
                    onConsumeOpenListId = { incomingListId.value = null },
                    pendingSharedImages = incomingSharedImages.value,
                    onConsumeSharedImages = { incomingSharedImages.value = emptyList() },
                    pendingSharedText = incomingSharedText.value,
                    onConsumeSharedText = { incomingSharedText.value = null },
                    resumeTick = resumeTick.intValue,
                    onUpdateSettings = { updated ->
                        settings = updated
                        storage.saveSettings(updated)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick.intValue++
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    @Suppress("DEPRECATION")
    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val extraList = intent.getStringExtra(FamilySyncService.EXTRA_LIST_ID)
        if (!extraList.isNullOrBlank()) {
            incomingListId.value = extraList
        }

        val mime = intent.type.orEmpty()
        when (intent.action) {
            Intent.ACTION_SEND -> {
                if (mime.startsWith("image/")) {
                    val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM)
                    }
                    if (uri != null) {
                        incomingSharedImages.value = listOf(uri)
                        return
                    }
                } else if (mime.startsWith("text/")) {
                    val sharedTxt = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!sharedTxt.isNullOrBlank()) {
                        incomingSharedText.value = sharedTxt
                        return
                    }
                }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                if (mime.startsWith("image/")) {
                    val uris: List<Uri> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
                    } else {
                        intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
                    }
                    if (uris.isNotEmpty()) {
                        incomingSharedImages.value = uris.take(RecipeOcrManager.MAX_RECIPE_SCREENSHOTS)
                        return
                    }
                }
            }
        }

        val data = intent.data ?: return
        if (data.scheme == "alisverislistem" && (data.host == "import" || data.host == "room")) {
            incomingDeepLink.value = data.toString()
        }
    }
}

@SuppressLint("BatteryLife")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingAppScreen(
    storage: ShoppingStorage,
    settings: AppSettings,
    pendingDeepLink: String?,
    onConsumeDeepLink: () -> Unit,
    pendingOpenListId: String?,
    onConsumeOpenListId: () -> Unit,
    pendingSharedImages: List<Uri>,
    onConsumeSharedImages: () -> Unit,
    pendingSharedText: String?,
    onConsumeSharedText: () -> Unit,
    resumeTick: Int,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val deviceId = remember { storage.getOrCreateDeviceId() }

    var lists by remember { mutableStateOf(storage.loadLists()) }
    var history by remember { mutableStateOf(storage.loadHistory()) }
    var customRecipes by remember { mutableStateOf(storage.loadCustomRecipes()) }
    var activeListId by remember {
        mutableStateOf(
            settings.activeListId.takeIf { id -> lists.any { it.id == id } } ?: lists.first().id
        )
    }

    val latestLists by rememberUpdatedState(lists)
    val latestActiveListId by rememberUpdatedState(activeListId)
    val latestSettings by rememberUpdatedState(settings)

    val activeList = remember(lists, activeListId) {
        lists.firstOrNull { it.id == activeListId } ?: lists.first()
    }

    var activeFilter by remember { mutableStateOf("all") }
    var doneExpanded by remember { mutableStateOf(true) }

    var inputName by remember { mutableStateOf("") }
    var inputUnit by remember { mutableStateOf("") }
    var topMenuOpen by remember { mutableStateOf(false) }

    var showListSwitcher by remember { mutableStateOf(false) }
    var showPantrySheet by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showFamilySheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }
    var photoGallery by remember { mutableStateOf<PhotoGalleryState?>(null) }
    var pantryInitialTab by remember { mutableIntStateOf(0) }
    var isScanningRecipeOcr by remember { mutableStateOf(false) }
    var ocrProgressText by remember { mutableStateOf("") }
    var pendingRecipeDraft by remember { mutableStateOf<OcrRecipeDraft?>(null) }
    var editingCustomRecipeId by remember { mutableStateOf<String?>(null) }
    var unsavedDraftPhotos by remember { mutableStateOf(setOf<String>()) }
    val deviceProfile = remember { DeviceOptimizer.detect(context) }
    val activePalette = remember(settings.paletteId) { ThemePalettes.find(settings.paletteId) }

    val busRoomStates by SyncEventBus.roomStates.collectAsState()
    val busLastErrors by SyncEventBus.lastErrors.collectAsState()
    val serviceRunning by SyncEventBus.serviceRunning.collectAsState()

    val syncState = if (activeList.roomCode.isBlank()) {
        SyncState.IDLE
    } else {
        busRoomStates[activeList.id] ?: SyncState.CONNECTED
    }
    val syncError = busLastErrors[activeList.id]

    fun checkNotifGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun checkBatteryOptimized(): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return !pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    var notifPermissionGranted by remember { mutableStateOf(checkNotifGranted()) }
    var batteryOptimized by remember { mutableStateOf(checkBatteryOptimized()) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifPermissionGranted = granted
        if (granted) {
            FamilySyncService.refresh(context)
        }
    }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !checkNotifGranted()) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun openBatteryOptimizationDialog() {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (_: Exception) {
                showMessage("Pil ayarları açılamadı; Ayarlar → Uygulamalar'dan izin verebilirsin.")
            }
        }
    }

    val pushJobs = remember { mutableMapOf<String, Job>() }

    fun runLiveSync(
        targetListId: String,
        pushLocalChanges: Boolean,
        silent: Boolean,
        actionText: String = "",
        isPing: Boolean = false,
        fullPull: Boolean = true
    ) {
        scope.launch {
            SyncEventBus.networkMutex.withLock {
                val target = SyncEventBus.withStorageLock {
                    storage.loadLists().firstOrNull { it.id == targetListId }
                } ?: return@withLock

                if (target.roomCode.isBlank()) {
                    SyncEventBus.clearRoomState(targetListId)
                    return@withLock
                }

                SyncEventBus.updateRoomState(targetListId, SyncState.SYNCING, null)
                val useFastPush = !fullPull && pushLocalChanges && !isPing && SyncEventBus.isStreamConnected(targetListId)
                val res = if (useFastPush) {
                    FamilySyncManager.pushLatestLocal(
                        storage = storage,
                        targetListId = targetListId,
                        firebaseUrl = latestSettings.firebaseUrl,
                        deviceId = deviceId,
                        actorName = latestSettings.memberName,
                        actionText = actionText,
                        isPing = false
                    )
                } else {
                    FamilySyncManager.syncRoomFull(
                        storage = storage,
                        targetListId = targetListId,
                        firebaseUrl = latestSettings.firebaseUrl,
                        deviceId = deviceId,
                        actorName = latestSettings.memberName,
                        pushLocalChanges = pushLocalChanges,
                        actionText = actionText,
                        isPing = isPing
                    )
                }

                res.onSuccess { report ->
                    val freshAll = SyncEventBus.withStorageLock { storage.loadLists() }
                    lists = freshAll
                    SyncEventBus.updateRoomState(targetListId, SyncState.CONNECTED, null)
                    if (!silent) {
                        if (isPing) {
                            showMessage("Aileye bildirim gönderildi!")
                        } else {
                            val parts = buildList {
                                if (report.addedCount > 0) add("${report.addedCount} yeni")
                                if (report.updatedCount > 0) add("${report.updatedCount} güncel")
                                if (report.removedCount > 0) add("${report.removedCount} silindi")
                            }
                            val detail = if (parts.isEmpty()) "Güncel" else parts.joinToString(", ")
                            showMessage("Aile odası eşitlendi ($detail)")
                        }
                    }
                }.onFailure { err ->
                    val errMsg = err.message ?: "Bağlantı kurulamadı"
                    SyncEventBus.updateRoomState(targetListId, SyncState.ERROR, errMsg)
                    if (!silent) {
                        showMessage("Aile sunucusu hatası: $errMsg")
                    }
                }
            }
        }
    }

    fun scheduleCloudPush(targetListId: String, actionText: String) {
        pushJobs[targetListId]?.cancel()
        pushJobs[targetListId] = scope.launch {
            // Short coalesce window merges rapid +/- or multi-delete taps into one clean push
            delay(250L)
            val streamAlive = SyncEventBus.isStreamConnected(targetListId)
            runLiveSync(
                targetListId = targetListId,
                pushLocalChanges = true,
                silent = true,
                actionText = actionText,
                fullPull = !streamAlive
            )
        }
    }

    fun persistLists(
        updated: List<ShoppingListModel>,
        triggerCloudPush: Boolean = true,
        actionText: String = ""
    ) {
        val safeLists = updated.ifEmpty {
            listOf(ShoppingListModel("list_main", "Haftalık Market", "🛒"))
        }
        // Save synchronously under fast storageLock so disk/SharedPreferences is NEVER behind UI state
        SyncEventBus.withStorageLock {
            storage.saveLists(safeLists)
        }
        lists = safeLists
        if (safeLists.none { it.id == activeListId }) {
            activeListId = safeLists.first().id
            onUpdateSettings(settings.copy(activeListId = activeListId))
        }
        if (triggerCloudPush) {
            val cur = safeLists.firstOrNull { it.id == activeListId }
            if (cur != null && cur.roomCode.isNotBlank()) {
                scheduleCloudPush(cur.id, actionText)
            }
        }
    }

    fun updateActiveList(
        triggerCloudPush: Boolean = true,
        actionText: String = "",
        transform: (ShoppingListModel) -> ShoppingListModel
    ) {
        val targetId = latestActiveListId
        val updated = SyncEventBus.withStorageLock {
            val currentAll = storage.loadLists()
            val nextAll = currentAll.map { list ->
                if (list.id == targetId) {
                    val transformed = transform(list)
                    val monoTs = FamilySyncManager.nextTimestamp(transformed, list.updatedAt)
                    transformed.copy(updatedAt = monoTs)
                } else list
            }
            storage.saveLists(nextAll)
            nextAll
        }
        lists = updated
        if (triggerCloudPush) {
            val cur = updated.firstOrNull { it.id == targetId }
            if (cur != null && cur.roomCode.isNotBlank()) {
                scheduleCloudPush(cur.id, actionText)
            }
        }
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
                val targetId = latestActiveListId
                val updated = SyncEventBus.withStorageLock {
                    val currentAll = storage.loadLists()
                    val curTarget = currentAll.firstOrNull { it.id == targetId }
                    val prevTarget = previousLists.firstOrNull { it.id == targetId }
                    val nextAll = if (curTarget != null && prevTarget != null) {
                        val ts = FamilySyncManager.nextTimestamp(curTarget, prevTarget.updatedAt)
                        val restored = curTarget.copy(
                            items = prevTarget.items.mapIndexed { idx, it -> it.copy(updatedAt = ts + idx) },
                            updatedAt = ts + prevTarget.items.size + 1L
                        )
                        currentAll.map { if (it.id == targetId) restored else it }
                    } else {
                        previousLists
                    }
                    storage.saveLists(nextAll)
                    nextAll
                }
                lists = updated
                val cur = updated.firstOrNull { it.id == targetId }
                if (cur != null && cur.roomCode.isNotBlank()) {
                    scheduleCloudPush(cur.id, "Son işlemi geri aldı")
                }
            }
        }
    }

    fun showSurgicalUndoDelete(message: String, targetListId: String, deletedItems: List<ShoppingItem>) {
        if (deletedItems.isEmpty()) return
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Geri al",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                val updated = SyncEventBus.withStorageLock {
                    val currentAll = storage.loadLists()
                    val nextAll = currentAll.map { list ->
                        if (list.id != targetListId) return@map list
                        val baseTs = FamilySyncManager.nextTimestamp(list)
                        val existingIds = list.items.map { it.id }.toSet()
                        val toRestore = deletedItems
                            .filterNot { it.id in existingIds }
                            .mapIndexed { idx, item -> item.copy(updatedAt = baseTs + idx) }
                        list.copy(
                            items = toRestore + list.items,
                            updatedAt = baseTs + toRestore.size + 1L
                        )
                    }
                    storage.saveLists(nextAll)
                    nextAll
                }
                lists = updated
                val cur = updated.firstOrNull { it.id == targetListId }
                if (cur != null && cur.roomCode.isNotBlank()) {
                    scheduleCloudPush(cur.id, "Silinen ürünü geri aldı")
                }
            }
        }
    }

    fun deleteItemsFromActive(idsToDelete: Set<String>, toastLabel: String, actionText: String = "") {
        if (idsToDelete.isEmpty()) return
        val targetId = latestActiveListId
        var removedSnapshot: List<ShoppingItem> = emptyList()

        updateActiveList(actionText = actionText.ifBlank { toastLabel }) { list ->
            val removed = list.items.filter { it.id in idsToDelete }
            removedSnapshot = removed
            val surviving = list.items.filterNot { it.id in idsToDelete }
            val delTs = FamilySyncManager.nextTimestamp(list)

            val newDeleted = list.deletedIds.toMutableMap()
            val deletedNameKeys = HashSet<String>()
            removed.forEach { item ->
                newDeleted[item.id] = delTs
                val nk = FamilySyncManager.nameTombstoneKey(item.name)
                newDeleted[nk] = delTs
                deletedNameKeys.add(nk)
            }

            // If another item with the same name remains (e.g. deleted completed "Süt" while pending "Süt" exists),
            // bump its timestamp above delTs so it survives every merge cleanly.
            val safeSurviving = surviving.map { item ->
                if (FamilySyncManager.nameTombstoneKey(item.name) in deletedNameKeys) {
                    item.copy(updatedAt = delTs + 1L)
                } else {
                    item
                }
            }

            list.copy(
                items = safeSurviving,
                deletedIds = newDeleted,
                updatedAt = delTs + 2L
            )
        }
        showSurgicalUndoDelete(toastLabel, targetId, removedSnapshot)
    }

    fun addParsedItems(entries: List<ParsedEntry>) {
        if (entries.isEmpty()) return
        var currentHistory = history
        entries.forEach { entry ->
            currentHistory = storage.recordHistory(currentHistory, entry.name, entry.categoryId, entry.unit)
        }
        history = currentHistory

        val actionSummary = if (entries.size == 1) {
            val e = entries.first()
            val amt = if (e.unit.isNotBlank()) " (${e.qty} ${e.unit})" else if (e.qty > 1) " (${e.qty}x)" else ""
            "${e.name}$amt ekledi"
        } else {
            val preview = entries.take(3).joinToString(", ") { it.name }
            "$preview (${entries.size} ürün) ekledi"
        }

        updateActiveList(actionText = actionSummary) { list ->
            val baseTs = FamilySyncManager.nextTimestamp(list)
            val mutable = list.items.toMutableList()
            entries.forEachIndexed { idx, entry ->
                val itemTs = baseTs + idx
                val dupIdx = mutable.indexOfFirst {
                    !it.done && it.name.equals(entry.name, ignoreCase = true) && it.unit.equals(entry.unit, ignoreCase = true)
                }
                if (dupIdx >= 0) {
                    val cur = mutable[dupIdx]
                    mutable[dupIdx] = cur.copy(
                        qty = (cur.qty + entry.qty).coerceAtMost(999),
                        note = entry.note.ifBlank { cur.note },
                        updatedAt = maxOf(itemTs, cur.updatedAt + 1L)
                    )
                } else {
                    mutable.add(
                        0,
                        ShoppingItem(
                            id = UUID.randomUUID().toString(),
                            name = entry.name,
                            qty = entry.qty,
                            unit = entry.unit,
                            categoryId = entry.categoryId,
                            note = entry.note,
                            urgent = false,
                            done = false,
                            addedBy = latestSettings.memberName.trim(),
                            createdAt = itemTs,
                            updatedAt = itemTs
                        )
                    )
                }
            }
            list.copy(items = mutable, updatedAt = baseTs + entries.size + 1L)
        }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun submitInput() {
        val entries = SmartCatalog.parseSmartInput(
            rawInput = inputName,
            manualUnit = inputUnit,
            manualCatId = "diger",
            activeFilter = activeFilter,
            history = history
        )
        if (entries.isEmpty()) return
        addParsedItems(entries)
        inputName = ""
        inputUnit = ""
    }

    fun connectToRoom(code: String, useCustomFb: Boolean, fbUrl: String) {
        val cleanCode = FamilySyncManager.normalizeRoomCode(code)
        if (cleanCode.length < 4) {
            showMessage("Oda kodu en az 4 karakter olmalı.")
            return
        }
        requestNotifPermissionIfNeeded()
        if (useCustomFb) {
            onUpdateSettings(latestSettings.copy(firebaseUrl = fbUrl.trim()))
        }
        val targetId = latestActiveListId
        val updated = SyncEventBus.withStorageLock {
            val next = storage.loadLists().map {
                if (it.id == targetId) {
                    it.copy(roomCode = cleanCode, useCustomFirebase = useCustomFb)
                } else it
            }
            storage.saveLists(next)
            next
        }
        lists = updated
        FamilySyncService.refresh(context)
        runLiveSync(targetId, pushLocalChanges = true, silent = false, fullPull = true)
    }

    fun importFamilyPayload(rawText: String) {
        val roomCodeFound = FamilySyncManager.extractRoomCodeFromText(rawText)
        if (roomCodeFound != null && roomCodeFound.length >= 4 && !rawText.contains("ALISVERIS2:")) {
            connectToRoom(roomCodeFound, useCustomFb = false, fbUrl = "")
            return
        }
        val decoded = FamilySyncManager.decodeFromText(rawText)
        decoded.onSuccess { incoming ->
            var reportSummary = ""
            updateActiveList(actionText = "Paylaşılan listeyi birleştirdi") { cur ->
                val report = FamilySyncManager.mergeLists(cur, incoming)
                reportSummary = "Liste birleştirildi: ${report.addedCount} yeni, ${report.updatedCount} güncel"
                report.mergedList
            }
            if (reportSummary.isNotBlank()) showMessage(reportSummary)
        }.onFailure { err ->
            showMessage(err.message ?: "Paylaşım kodu okunamadı.")
        }
    }

    // Listen to instant updates pushed by Always-On FamilySyncService or full sync
    LaunchedEffect(Unit) {
        SyncEventBus.listsChanged.collect {
            lists = SyncEventBus.withStorageLock { storage.loadLists() }
        }
    }

    // Refresh permission & battery flags whenever Family sheet opens or user returns from system settings
    LaunchedEffect(showFamilySheet, resumeTick) {
        if (showFamilySheet) {
            notifPermissionGranted = checkNotifGranted()
            batteryOptimized = checkBatteryOptimized()
        }
    }

    // Open target list when tapping a family notification
    LaunchedEffect(pendingOpenListId) {
        if (!pendingOpenListId.isNullOrBlank()) {
            if (latestLists.any { it.id == pendingOpenListId }) {
                activeListId = pendingOpenListId
                activeFilter = "all"
                onUpdateSettings(latestSettings.copy(activeListId = pendingOpenListId))
            }
            onConsumeOpenListId()
        }
    }

    fun processRecipeScreenshotUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch {
            isScanningRecipeOcr = true
            ocrProgressText = if (uris.size > 1) "Ekran görüntüleri okunuyor (1 / ${uris.size})..." else "Ekran görüntüsü okunuyor..."
            editingCustomRecipeId = null
            val res = RecipeOcrManager.extractDraftFromScreenshots(
                context = context,
                storage = storage,
                uris = uris,
                history = history,
                onProgress = { cur, total ->
                    ocrProgressText = if (total > 1) "Ekran görüntüleri okunuyor ($cur / $total)..." else "Ekran görüntüsü okunuyor..."
                }
            )
            isScanningRecipeOcr = false
            ocrProgressText = ""
            res.onSuccess { draft ->
                unsavedDraftPhotos = draft.screenshotPaths.toSet()
                pendingRecipeDraft = draft
            }.onFailure { err ->
                showMessage("Tarif okunamadı: ${err.message}")
            }
        }
    }

    fun appendScreenshotsToCurrentDraft(newUris: List<Uri>) {
        val current = pendingRecipeDraft ?: return
        if (newUris.isEmpty()) return
        scope.launch {
            isScanningRecipeOcr = true
            ocrProgressText = "Ek görseller taranıyor (1 / ${newUris.size})..."
            val res = RecipeOcrManager.appendScreenshotsToDraft(
                context = context,
                storage = storage,
                currentDraft = current,
                newUris = newUris,
                history = history,
                onProgress = { cur, total ->
                    ocrProgressText = "Ek görseller taranıyor ($cur / $total)..."
                }
            )
            isScanningRecipeOcr = false
            ocrProgressText = ""
            res.onSuccess { (updatedDraft, newlyAddedPaths) ->
                unsavedDraftPhotos = unsavedDraftPhotos + newlyAddedPaths
                pendingRecipeDraft = updatedDraft
                showMessage("${newlyAddedPaths.size} ek SS tarife eklendi ve okundu")
            }.onFailure { err ->
                showMessage(err.message ?: "Ek görseller okunamadı")
            }
        }
    }

    // Handle incoming deep links
    LaunchedEffect(pendingDeepLink) {
        if (!pendingDeepLink.isNullOrBlank()) {
            importFamilyPayload(pendingDeepLink)
            onConsumeDeepLink()
        }
    }

    // Handle 1 or multiple (2-3+) Instagram screenshots shared via Android Share Sheet
    LaunchedEffect(pendingSharedImages) {
        if (pendingSharedImages.isNotEmpty()) {
            val batch = pendingSharedImages
            onConsumeSharedImages()
            val openDraft = pendingRecipeDraft
            if (openDraft != null) {
                appendScreenshotsToCurrentDraft(batch)
            } else {
                processRecipeScreenshotUris(batch)
            }
        }
    }

    // Handle shared text (either Family Room/List code OR Instagram recipe caption)
    LaunchedEffect(pendingSharedText) {
        if (!pendingSharedText.isNullOrBlank()) {
            val txt = pendingSharedText
            onConsumeSharedText()
            val isRoomOrList = txt.contains("ALISVERIS2:") ||
                txt.contains("alisverislistem://") ||
                FamilySyncManager.extractRoomCodeFromText(txt) != null
            if (isRoomOrList) {
                importFamilyPayload(txt)
            } else {
                editingCustomRecipeId = null
                pendingRecipeDraft = RecipeOcrManager.parseRecipeText(
                    rawText = txt,
                    screenshotPaths = emptyList(),
                    sourceTag = "Paylaşılan Tarif",
                    history = history
                )
            }
        }
    }

    // Start/reconcile Always-On Service, or fallback to foreground 5s polling if background mode is OFF
    LaunchedEffect(activeList.id, activeList.roomCode, activeList.useCustomFirebase, settings.firebaseUrl, settings.backgroundSyncEnabled) {
        FamilySyncService.refresh(context)
        if (activeList.roomCode.isNotBlank()) {
            if (!settings.backgroundSyncEnabled) {
                runLiveSync(activeList.id, pushLocalChanges = false, silent = true, fullPull = true)
                while (true) {
                    delay(5_000L)
                    runLiveSync(activeList.id, pushLocalChanges = false, silent = true, fullPull = true)
                }
            }
        } else {
            SyncEventBus.clearRoomState(activeList.id)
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

    // Multi-photo picker for importing 1 or 2-3+ Instagram screenshots into a single recipe
    val recipeScreenshotPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(RecipeOcrManager.MAX_RECIPE_SCREENSHOTS)
    ) { uris ->
        if (uris.isNotEmpty()) {
            processRecipeScreenshotUris(uris)
        }
    }

    // Multi-photo picker for appending additional screenshots to an already-open recipe draft
    val appendRecipeScreenshotsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(RecipeOcrManager.MAX_RECIPE_SCREENSHOTS)
    ) { uris ->
        if (uris.isNotEmpty()) {
            appendScreenshotsToCurrentDraft(uris)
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
                updateActiveList { list ->
                    val ts = FamilySyncManager.nextTimestamp(list, target.updatedAt)
                    val updatedItem = target.copy(photoPath = savedPath, updatedAt = ts)
                    editingItem = updatedItem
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

    val categories = SmartCatalog.defaultCategories

    val filteredItems = remember(activeList.items, activeFilter) {
        if (activeFilter == "all") activeList.items
        else activeList.items.filter { it.categoryId == activeFilter }
    }

    fun sortPending(raw: List<ShoppingItem>): List<ShoppingItem> {
        return when (settings.sortMode) {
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
                    .statusBarsPadding()
                    .displayCutoutPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left title block — wraps smoothly onto next line when list name is long
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showListSwitcher = true }
                            .padding(end = 6.dp, top = 2.dp, bottom = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(activeList.emoji, fontSize = 20.sp)
                        }
                        Spacer(Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeList.name,
                                    fontSize = 17.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    softWrap = true,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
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
                                        imageVector = when (syncState) {
                                            SyncState.SYNCING -> AppIcons.CloudSync
                                            SyncState.ERROR -> AppIcons.CloudOff
                                            else -> AppIcons.CloudDone
                                        },
                                        contentDescription = "Canlı oda",
                                        tint = when (syncState) {
                                            SyncState.ERROR -> MaterialTheme.colorScheme.error
                                            SyncState.SYNCING -> MaterialTheme.colorScheme.secondary
                                            else -> MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = activeList.roomCode,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (syncState == SyncState.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // 1-Tap Full-List Screenshot & Share
                    IconButton(
                        modifier = Modifier.size(44.dp),
                        onClick = {
                            val res = ListImageRenderer.shareFullListScreenshot(
                                context = context,
                                list = activeList,
                                sortMode = settings.sortMode,
                                includeDone = true,
                                palette = activePalette
                            )
                            res.onFailure { showMessage("Görüntü oluşturulamadı: ${it.message}") }
                        }
                    ) {
                        Icon(
                            imageVector = AppIcons.PhotoCamera,
                            contentDescription = "Tüm listenin ekran görüntüsünü paylaş",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Family Server & Share
                    IconButton(
                        modifier = Modifier.size(44.dp),
                        onClick = { showFamilySheet = true }
                    ) {
                        Icon(
                            imageVector = AppIcons.Group,
                            contentDescription = "Aile paylaşımı",
                            tint = if (activeList.roomCode.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // More Menu (Clean — NO search, NO Katalog, NO light theme)
                    Box {
                        IconButton(
                            modifier = Modifier.size(44.dp),
                            onClick = { topMenuOpen = true }
                        ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Seçenekler")
                        }
                        DropdownMenu(
                            expanded = topMenuOpen,
                            onDismissRequest = { topMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sıralama") },
                                leadingIcon = { Icon(AppIcons.SwapVert, contentDescription = null) },
                                onClick = {
                                    topMenuOpen = false
                                    showSortSheet = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Renk paleti (${activePalette.label})") },
                                leadingIcon = {
                                    Icon(
                                        AppIcons.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                onClick = {
                                    topMenuOpen = false
                                    showPaletteSheet = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Bu listeyi tarif/şablon yap") },
                                leadingIcon = { Icon(AppIcons.RestaurantMenu, contentDescription = null) },
                                enabled = activeList.items.isNotEmpty(),
                                onClick = {
                                    topMenuOpen = false
                                    val newRec = MealRecipe(
                                        id = "custom_${UUID.randomUUID().toString().take(8)}",
                                        name = activeList.name,
                                        emoji = activeList.emoji,
                                        servings = 2,
                                        ingredients = activeList.items.map {
                                            RecipeIngredient(it.name, it.qty, it.unit, it.categoryId, it.note)
                                        },
                                        isCustom = true
                                    )
                                    val updatedRecs = listOf(newRec) + customRecipes
                                    customRecipes = updatedRecs
                                    storage.saveCustomRecipes(updatedRecs)
                                    showMessage("'${activeList.name}' Tarifler sekmesine kaydedildi")
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Tüm işaretleri kaldır (Tekrar kullan)") },
                                leadingIcon = { Icon(AppIcons.Restore, contentDescription = null) },
                                enabled = doneCount > 0,
                                onClick = {
                                    topMenuOpen = false
                                    val prev = latestLists
                                    updateActiveList(actionText = "Listeyi yeni alışverişe hazırladı") { list ->
                                        val ts = FamilySyncManager.nextTimestamp(list)
                                        list.copy(items = list.items.mapIndexed { idx, it ->
                                            it.copy(done = false, updatedAt = ts + idx)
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
                                    val doneIds = activeList.items.filter { it.done }.map { it.id }.toSet()
                                    deleteItemsFromActive(doneIds, "${doneIds.size} alınan ürün temizlendi")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Tüm listeyi temizle", color = MaterialTheme.colorScheme.error) },
                                enabled = activeList.items.isNotEmpty(),
                                onClick = {
                                    topMenuOpen = false
                                    val allIds = activeList.items.map { it.id }.toSet()
                                    deleteItemsFromActive(allIds, "Liste temizlendi")
                                }
                            )
                        }
                    }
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
                suggestions = suggestions,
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
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Örn: iki kilo domates ve süt")
                        }
                        voiceLauncher.launch(intent)
                    } catch (_: Exception) {
                        showMessage("Bu cihazda sesli giriş servisi bulunamadı.")
                    }
                },
                onOpenPantry = {
                    pantryInitialTab = 1
                    showPantrySheet = true
                },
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
                item(key = "chip_library") {
                    FilterChip(
                        selected = false,
                        onClick = {
                            pantryInitialTab = 0
                            showPantrySheet = true
                        },
                        label = {
                            val cnt = customRecipes.size
                            Text(
                                text = if (cnt > 0) "📚 Kitaplık ($cnt)" else "📚 Kitaplık",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                        )
                    )
                }
                item(key = "chip_all") {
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
                items(categories) { cat ->
                    val count = activeList.items.count { !it.done && it.categoryId == cat.id }
                    if (count > 0 || activeFilter == cat.id) {
                        FilterChip(
                            selected = activeFilter == cat.id,
                            onClick = {
                                activeFilter = cat.id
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
                            text = if (activeFilter == "all") "Liste boş" else "Bu kategoride ürün yok",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Aşağıdan '2 kg domates, süt' gibi yazabilir, mikrofonla söyleyebilir veya Katalog'dan tarif/ürün seçebilirsin.",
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
                    // 100% Completed Celebration Card
                    if (activeFilter == "all" && totalCount > 0 && pendingItems.isEmpty()) {
                        item(key = "completed_banner") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("Alışveriş tamamlandı!", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Text(
                                                "$doneCount ürünün tamamı sepete eklendi.",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                val doneIds = activeList.items.filter { it.done }.map { it.id }.toSet()
                                                deleteItemsFromActive(doneIds, "${doneIds.size} alınan ürün temizlendi")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Alınanları Temizle")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val prev = latestLists
                                                updateActiveList(actionText = "Listeyi tekrar kullanıma hazırladı") { list ->
                                                    val ts = FamilySyncManager.nextTimestamp(list)
                                                    list.copy(items = list.items.mapIndexed { idx, it ->
                                                        it.copy(done = false, updatedAt = ts + idx)
                                                    })
                                                }
                                                showUndoSnackbar("Liste tekrar kullanıma hazır", prev)
                                            }
                                        ) {
                                            Text("Tekrar Kullan")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (pendingItems.isNotEmpty()) {
                        item(key = "header_pending") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 2.dp, start = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ALINACAKLAR (${pendingItems.size})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Sağa kaydır ✓ • Sola sil",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            }
                        }
                        items(pendingItems, key = { it.id }, contentType = { "item" }) { item ->
                            SwipeableShoppingItemCard(
                                item = item,
                                onToggleDone = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val nextDone = !item.done
                                    val act = if (nextDone) "${item.name} ürününü aldı ✓" else "${item.name} ürününü geri aldı"
                                    updateActiveList(actionText = act) { list ->
                                        val ts = FamilySyncManager.nextTimestamp(list, item.updatedAt)
                                        list.copy(items = list.items.map {
                                            if (it.id == item.id) it.copy(done = nextDone, updatedAt = ts) else it
                                        })
                                    }
                                },
                                onInc = {
                                    updateActiveList { list ->
                                        val ts = FamilySyncManager.nextTimestamp(list, item.updatedAt)
                                        list.copy(items = list.items.map {
                                            if (it.id == item.id) it.copy(qty = (it.qty + 1).coerceAtMost(999), updatedAt = ts) else it
                                        })
                                    }
                                },
                                onDec = {
                                    if (item.qty > 1) {
                                        updateActiveList { list ->
                                            val ts = FamilySyncManager.nextTimestamp(list, item.updatedAt)
                                            list.copy(items = list.items.map {
                                                if (it.id == item.id) it.copy(qty = it.qty - 1, updatedAt = ts) else it
                                            })
                                        }
                                    } else {
                                        deleteItemsFromActive(setOf(item.id), "'${item.name}' silindi")
                                    }
                                },
                                onDelete = {
                                    deleteItemsFromActive(setOf(item.id), "'${item.name}' silindi")
                                },
                                onClickPhoto = {
                                    if (item.photoPath.isNotBlank()) photoGallery = PhotoGalleryState(listOf(item.photoPath), item.name, 0)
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
                                        val visibleDoneIds = doneItems.map { it.id }.toSet()
                                        deleteItemsFromActive(visibleDoneIds, "${visibleDoneIds.size} alınan ürün silindi")
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("Temizle", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        if (doneExpanded) {
                            items(doneItems, key = { it.id }, contentType = { "item" }) { item ->
                                SwipeableShoppingItemCard(
                                    item = item,
                                    onToggleDone = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val nextDone = !item.done
                                        val act = if (nextDone) "${item.name} ürününü aldı ✓" else "${item.name} ürününü geri aldı"
                                        updateActiveList(actionText = act) { list ->
                                            val ts = FamilySyncManager.nextTimestamp(list, item.updatedAt)
                                            list.copy(items = list.items.map {
                                                if (it.id == item.id) it.copy(done = nextDone, updatedAt = ts) else it
                                            })
                                        }
                                    },
                                    onInc = {
                                        updateActiveList { list ->
                                            val ts = FamilySyncManager.nextTimestamp(list, item.updatedAt)
                                            list.copy(items = list.items.map {
                                                if (it.id == item.id) it.copy(qty = (it.qty + 1).coerceAtMost(999), updatedAt = ts) else it
                                            })
                                        }
                                    },
                                    onDec = {
                                        if (item.qty > 1) {
                                            updateActiveList { list ->
                                                val ts = FamilySyncManager.nextTimestamp(list, item.updatedAt)
                                                list.copy(items = list.items.map {
                                                    if (it.id == item.id) it.copy(qty = it.qty - 1, updatedAt = ts) else it
                                                })
                                            }
                                        } else {
                                            deleteItemsFromActive(setOf(item.id), "'${item.name}' silindi")
                                        }
                                    },
                                    onDelete = {
                                        deleteItemsFromActive(setOf(item.id), "'${item.name}' silindi")
                                    },
                                    onClickPhoto = {
                                        if (item.photoPath.isNotBlank()) photoGallery = PhotoGalleryState(listOf(item.photoPath), item.name, 0)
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

    // ---- Modals & Sheets ----
    photoGallery?.let { gal ->
        FullScreenPhotoDialog(
            paths = gal.paths,
            title = gal.title,
            initialIndex = gal.initialIndex,
            onDismiss = { photoGallery = null }
        )
    }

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
                    deletedIds = emptyMap(),
                    items = src.items.map { it.copy(id = UUID.randomUUID().toString(), done = false) },
                    updatedAt = System.currentTimeMillis()
                )
                persistLists(lists + copy, triggerCloudPush = false)
                showMessage("Liste çoğaltıldı")
            },
            onDeleteList = { id ->
                if (lists.size > 1) {
                    val prev = latestLists
                    persistLists(lists.filterNot { it.id == id }, triggerCloudPush = false)
                    showUndoSnackbar("Liste silindi", prev)
                }
            }
        )
    }

    if (isScanningRecipeOcr) {
        RecipeScanningDialog(
            progressText = ocrProgressText,
            onCancel = {
                isScanningRecipeOcr = false
                ocrProgressText = ""
            }
        )
    }

    pendingRecipeDraft?.let { draft ->
        RecipeImportDialog(
            draft = draft,
            editingRecipeId = editingCustomRecipeId,
            history = history,
            onDismiss = {
                unsavedDraftPhotos.forEach { storage.deletePhotoFile(it) }
                unsavedDraftPhotos = emptySet()
                pendingRecipeDraft = null
                editingCustomRecipeId = null
            },
            onAddMoreScreenshots = { editedDraft ->
                pendingRecipeDraft = editedDraft
                appendRecipeScreenshotsLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRemoveScreenshot = { editedDraft, pathToRemove ->
                if (pathToRemove in unsavedDraftPhotos) {
                    storage.deletePhotoFile(pathToRemove)
                    unsavedDraftPhotos = unsavedDraftPhotos - pathToRemove
                }
                pendingRecipeDraft = editedDraft.copy(
                    screenshotPaths = editedDraft.screenshotPaths.filterNot { it == pathToRemove }
                )
            },
            onViewGallery = { paths, title, idx ->
                photoGallery = PhotoGalleryState(paths, title, idx)
            },
            onSaveRecipe = { recipe, alsoAddToCart ->
                val previous = customRecipes.firstOrNull { it.id == recipe.id }
                if (previous != null) {
                    val keptSet = recipe.screenshotPaths.toSet()
                    previous.screenshotPaths.filter { it !in keptSet }.forEach { storage.deletePhotoFile(it) }
                }
                val updated = if (previous != null) {
                    customRecipes.map { if (it.id == recipe.id) recipe else it }
                } else {
                    listOf(recipe) + customRecipes
                }
                customRecipes = updated
                storage.saveCustomRecipes(updated)
                unsavedDraftPhotos = emptySet()
                pendingRecipeDraft = null
                editingCustomRecipeId = null

                if (alsoAddToCart && recipe.ingredients.isNotEmpty()) {
                    addParsedItems(recipe.ingredients.map {
                        ParsedEntry(it.name, it.qty, it.unit, it.categoryId, it.note)
                    })
                    showMessage("'${recipe.name}' kitaplığa kaydedildi ve ${recipe.ingredients.size} malzeme sepete eklendi")
                } else {
                    showMessage("'${recipe.name}' Tarif Kitaplığına kaydedildi")
                }
            }
        )
    }

    if (showPantrySheet) {
        PantryAndRecipesSheet(
            initialTab = pantryInitialTab,
            history = history,
            customRecipes = customRecipes,
            existingPendingNames = existingPendingNames,
            onDismiss = { showPantrySheet = false },
            onQuickAdd = { name, catId, unit ->
                addParsedItems(listOf(ParsedEntry(name, 1, unit, catId, "")))
            },
            onAddEntries = { entries ->
                addParsedItems(entries)
                showMessage("${entries.size} malzeme sepete eklendi")
            },
            onPickRecipeScreenshot = {
                recipeScreenshotPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onEditCustomRecipe = { rec ->
                editingCustomRecipeId = rec.id
                unsavedDraftPhotos = emptySet()
                val ingLines = rec.ingredients.joinToString("\n") { ing ->
                    val amt = if (ing.unit.isNotBlank()) "${ing.qty} ${ing.unit} " else if (ing.qty > 1) "${ing.qty} " else ""
                    val noteStr = if (ing.note.isNotBlank()) " (${ing.note})" else ""
                    "$amt${ing.name}$noteStr"
                }
                pendingRecipeDraft = OcrRecipeDraft(
                    title = rec.name,
                    emoji = rec.emoji,
                    ingredientsText = ingLines,
                    instructions = rec.instructions,
                    screenshotPaths = rec.screenshotPaths,
                    sourceTag = rec.sourceTag.ifBlank { "Özel Tarif" }
                )
            },
            onSaveCustomRecipe = { rec ->
                val updated = listOf(rec) + customRecipes
                customRecipes = updated
                storage.saveCustomRecipes(updated)
                showMessage("'${rec.name}' kitaplığa kaydedildi")
            },
            onDeleteCustomRecipe = { rec ->
                rec.screenshotPaths.forEach { storage.deletePhotoFile(it) }
                val updated = customRecipes.filterNot { it.id == rec.id }
                customRecipes = updated
                storage.saveCustomRecipes(updated)
                showMessage("'${rec.name}' kitaplıktan silindi")
            },
            onViewGallery = { paths, title, idx ->
                photoGallery = PhotoGalleryState(paths, title, idx)
            }
        )
    }

    if (showSortSheet) {
        SortSheet(
            settings = settings,
            onDismiss = { showSortSheet = false },
            onUpdateSettings = onUpdateSettings
        )
    }

    if (showPaletteSheet) {
        PaletteSheet(
            activePaletteId = settings.paletteId,
            onDismiss = { showPaletteSheet = false },
            onSelectPalette = { id ->
                onUpdateSettings(settings.copy(paletteId = id))
                showMessage("Renk paleti: ${ThemePalettes.find(id).label}")
            }
        )
    }

    if (showFamilySheet) {
        FamilyShareSheet(
            activeList = activeList,
            settings = settings,
            deviceProfile = deviceProfile,
            syncState = syncState,
            syncError = syncError,
            serviceRunning = serviceRunning,
            notifPermissionGranted = notifPermissionGranted,
            batteryOptimized = batteryOptimized,
            onDismiss = { showFamilySheet = false },
            onUpdateMemberName = { onUpdateSettings(settings.copy(memberName = it)) },
            onToggleBackgroundSync = { enabled ->
                onUpdateSettings(settings.copy(backgroundSyncEnabled = enabled))
                if (enabled) requestNotifPermissionIfNeeded()
                FamilySyncService.refresh(context)
                showMessage(if (enabled) "Her zaman açık bildirimler açıldı" else "Arka plan dinleme kapatıldı")
            },
            onRequestNotifPermission = { requestNotifPermissionIfNeeded() },
            onRequestIgnoreBatteryOpt = { openBatteryOptimizationDialog() },
            onOpenOemAutoStart = {
                val ok = DeviceOptimizer.openOemBackgroundSettings(context)
                if (ok) {
                    onUpdateSettings(settings.copy(oemBackgroundSetupDone = true))
                } else {
                    showMessage("Ayarlar sayfası açılamadı; telefon Ayarları → Uygulamalar'dan açabilirsin.")
                }
            },
            onSendMarketPing = {
                runLiveSync(
                    targetListId = activeList.id,
                    pushLocalChanges = true,
                    silent = false,
                    actionText = "Marketteyim, eksik var mı? 🛒",
                    isPing = true
                )
            },
            onShareScreenshot = { includeDone ->
                val res = ListImageRenderer.shareFullListScreenshot(context, activeList, settings.sortMode, includeDone, activePalette)
                res.onFailure { showMessage("Görüntü paylaşılamadı: ${it.message}") }
            },
            onSaveScreenshot = {
                val res = ListImageRenderer.saveFullListToGallery(context, activeList, settings.sortMode, true, activePalette)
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
            onShareRoomInvite = {
                val msg = FamilySyncManager.buildRoomInviteMessage(activeList)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Canlı Aile Odası Daveti")
                    putExtra(Intent.EXTRA_TEXT, msg)
                }
                context.startActivity(Intent.createChooser(share, "Oda davetini paylaş"))
            },
            onCopyRoomCode = { code ->
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Aile Oda Kodu", code))
                showMessage("Oda kodu kopyalandı: $code")
            },
            onImportFromText = { importFamilyPayload(it) },
            onImportFromClipboard = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString() ?: ""
                if (clip.isBlank()) showMessage("Panoda kopyalanmış metin yok.")
                else importFamilyPayload(clip)
            },
            onConnectLiveRoom = { code, useFb, fbUrl ->
                connectToRoom(code, useFb, fbUrl)
            },
            onDisconnectLiveRoom = {
                pushJobs[activeList.id]?.cancel()
                val updated = SyncEventBus.withStorageLock {
                    val next = storage.loadLists().map {
                        if (it.id == activeList.id) it.copy(roomCode = "", useCustomFirebase = false) else it
                    }
                    storage.saveLists(next)
                    next
                }
                lists = updated
                SyncEventBus.clearRoomState(activeList.id)
                FamilySyncService.refresh(context)
                showMessage("Canlı aile odasından ayrıldın")
            },
            onManualLiveSync = {
                runLiveSync(activeList.id, pushLocalChanges = true, silent = false, fullPull = true)
            }
        )
    }

    editingItem?.let { current ->
        EditItemDialog(
            item = current,
            allLists = lists,
            currentListId = activeList.id,
            onDismiss = { editingItem = null },
            onDelete = {
                editingItem = null
                deleteItemsFromActive(setOf(current.id), "'${current.name}' silindi")
            },
            onMoveToList = { targetId ->
                editingItem = null
                val allCur = SyncEventBus.withStorageLock { storage.loadLists() }
                val srcList = allCur.firstOrNull { it.id == activeList.id } ?: activeList
                val delTs = FamilySyncManager.nextTimestamp(srcList, current.updatedAt)
                val moved = current.copy(updatedAt = delTs + 1L)
                persistLists(allCur.map { list ->
                    when (list.id) {
                        activeList.id -> list.copy(
                            items = list.items.filterNot { it.id == current.id },
                            deletedIds = list.deletedIds + (current.id to delTs) + (FamilySyncManager.nameTombstoneKey(current.name) to delTs),
                            updatedAt = delTs
                        )
                        targetId -> list.copy(items = listOf(moved) + list.items, updatedAt = delTs + 1L)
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
                updateActiveList { list ->
                    val ts = FamilySyncManager.nextTimestamp(list, current.updatedAt)
                    val updated = current.copy(photoPath = "", updatedAt = ts)
                    editingItem = updated
                    list.copy(items = list.items.map { if (it.id == updated.id) updated else it })
                }
            },
            onViewPhoto = { path, title ->
                photoGallery = PhotoGalleryState(listOf(path), title, 0)
            },
            onSave = { updated ->
                editingItem = null
                updateActiveList(actionText = "${updated.name} ürününü düzenledi") { list ->
                    val ts = FamilySyncManager.nextTimestamp(list, current.updatedAt, updated.updatedAt)
                    val stamped = updated.copy(updatedAt = ts)
                    list.copy(items = list.items.map { if (it.id == stamped.id) stamped else it })
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableShoppingItemCard(
    item: ShoppingItem,
    onToggleDone: () -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit,
    onDelete: () -> Unit,
    onClickPhoto: () -> Unit,
    onClickBody: () -> Unit
) {
    val currentOnToggle by rememberUpdatedState(onToggleDone)
    val currentOnDelete by rememberUpdatedState(onDelete)

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    currentOnToggle()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    currentOnDelete()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Color(0xFF0E3B35)
                SwipeToDismissBoxValue.EndToStart -> Color(0xFF3E1313)
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            val align = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                else -> Alignment.CenterEnd
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = align
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (item.done) AppIcons.Undo else Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (item.done) "Geri al" else "Alındı",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Sil",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    SwipeToDismissBoxValue.Settled -> Unit
                }
            }
        }
    ) {
        ShoppingItemCard(
            item = item,
            onToggleDone = onToggleDone,
            onInc = onInc,
            onDec = onDec,
            onDelete = onDelete,
            onClickPhoto = onClickPhoto,
            onClickBody = onClickBody
        )
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    onToggleDone: () -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit,
    onDelete: () -> Unit,
    onClickPhoto: () -> Unit,
    onClickBody: () -> Unit
) {
    val category = SmartCatalog.find(item.categoryId)
    val thumbBitmap = rememberAsyncImageBitmap(item.photoPath, maxPx = 160)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (item.urgent && !item.done) 1.5.dp else 1.dp,
            color = if (item.urgent && !item.done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
        ),
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.done) 0.58f else 1f)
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
                    contentDescription = "Ürün fotoğrafını büyüt",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onClickPhoto)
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
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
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
    suggestions: List<SuggestionItem>,
    onPickSuggestion: (SuggestionItem) -> Unit,
    onVoiceClick: () -> Unit,
    onOpenPantry: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(visible = suggestions.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(suggestions, key = { it.name }) { sug ->
                        val cat = SmartCatalog.find(sug.categoryId)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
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
                    onValueChange = { if (it.length <= 240) onNameChange(it) },
                    placeholder = { Text("2 kg domates, süt...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        IconButton(onClick = onVoiceClick) {
                            Icon(
                                imageVector = AppIcons.Mic,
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

            // Clean bottom utility row: Unit input + wide thumb-friendly Katalog button (no category button)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(0.85f)
                        .height(44.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        if (unit.isEmpty()) {
                            Text("Birim (kg, L)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        BasicTextField(
                            value = unit,
                            onValueChange = { if (it.length <= 16) onUnitChange(it) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .weight(1.45f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenPantry)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Inventory2,
                            contentDescription = "Katalog ve Tarifler",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Katalog & Tarifler",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
