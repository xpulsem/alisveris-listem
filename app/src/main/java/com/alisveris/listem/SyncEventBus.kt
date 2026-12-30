package com.alisveris.listem

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex

object SyncEventBus {
    val storageMutex = Mutex()
    val listsChanged = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val roomStates = MutableStateFlow<Map<String, SyncState>>(emptyMap())
    val lastErrors = MutableStateFlow<Map<String, String?>>(emptyMap())
    val serviceRunning = MutableStateFlow(false)

    fun updateRoomState(listId: String, state: SyncState, error: String? = null) {
        roomStates.value = roomStates.value + (listId to state)
        lastErrors.value = lastErrors.value + (listId to error)
    }

    fun clearRoomState(listId: String) {
        roomStates.value = roomStates.value - listId
        lastErrors.value = lastErrors.value - listId
    }
}
