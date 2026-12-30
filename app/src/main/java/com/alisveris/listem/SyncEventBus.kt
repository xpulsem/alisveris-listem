package com.alisveris.listem

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex

object SyncEventBus {
    /**
     * Fast in-memory lock protecting ONLY local SharedPreferences read/merge/write (<1 ms).
     * NEVER hold this lock across network I/O!
     */
    val storageLock = Any()

    /**
     * Serializes outgoing/incoming sync HTTP calls so rapid edits don't race each other.
     */
    val networkMutex = Mutex()

    val listsChanged = MutableSharedFlow<String>(extraBufferCapacity = 32)
    val roomStates = MutableStateFlow<Map<String, SyncState>>(emptyMap())
    val lastErrors = MutableStateFlow<Map<String, String?>>(emptyMap())
    val streamConnected = MutableStateFlow<Set<String>>(emptySet())
    val serviceRunning = MutableStateFlow(false)

    inline fun <T> withStorageLock(block: () -> T): T = synchronized(storageLock, block)

    fun isStreamConnected(listId: String): Boolean = listId in streamConnected.value

    fun setStreamConnected(listId: String, connected: Boolean) {
        streamConnected.value = if (connected) {
            streamConnected.value + listId
        } else {
            streamConnected.value - listId
        }
    }

    fun updateRoomState(listId: String, state: SyncState, error: String? = null) {
        roomStates.value = roomStates.value + (listId to state)
        lastErrors.value = lastErrors.value + (listId to error)
    }

    fun clearRoomState(listId: String) {
        roomStates.value = roomStates.value - listId
        lastErrors.value = lastErrors.value - listId
        streamConnected.value = streamConnected.value - listId
    }
}
