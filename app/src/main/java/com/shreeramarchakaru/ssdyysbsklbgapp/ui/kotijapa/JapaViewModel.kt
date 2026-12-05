package com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.JapaRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class JapaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JapaRepository.getInstance(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val participants: StateFlow<List<ParticipantJapaEntity>> = _searchQuery
        .flatMapLatest { query -> repository.search(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val grandTotal: StateFlow<Int> = repository.getGrandTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        refreshFromFirebase()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun refreshFromFirebase() {
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val sync = repository.syncFromFirebase()
                _statusMessage.value = when {
                    !sync.cloudError.isNullOrBlank() ->
                        "Local list only: ${sync.cloudError}"
                    sync.importedCount > 0 ->
                        "Synced ${sync.importedCount} participants from Firebase"
                    else -> "No participants in Firebase yet"
                }
            } catch (e: Exception) {
                LogUtils.logException(e)
                _errorMessage.value = e.message ?: "Firebase sync failed"
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun saveWeeklyCounts(participant: ParticipantJapaEntity, weeklyCounts: List<Int>) {
        viewModelScope.launch {
            try {
                val updated = participant.withWeeklyCounts(weeklyCounts)
                repository.upsert(updated)
                _statusMessage.value = "Saved ${updated.regNo} (total ${updated.total})"
            } catch (e: Exception) {
                LogUtils.logException(e)
                _errorMessage.value = e.message ?: "Save failed"
            }
        }
    }
}