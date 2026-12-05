package com.shreeramarchakaru.ssdyysbsklbgapp.ui.kotijapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.JapaDashboardMetrics
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.JapaDashboardRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.JapaDashboardUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class JapaDashboardViewModel(
    private val repository: JapaDashboardRepository = JapaDashboardRepository()
) : ViewModel() {

    private val _selectedWeekIndex = MutableStateFlow(JapaDashboardMetrics.defaultSelectedWeek())

    val uiState: StateFlow<JapaDashboardUiState> = combine(
        repository.observeParticipants(),
        _selectedWeekIndex
    ) { participants, weekIndex ->
        participants to weekIndex
    }
        .mapLatest { (participants, weekIndex) ->
            withContext(Dispatchers.Default) {
                JapaDashboardMetrics.compute(participants, weekIndex)
            }
        }
        .catch { e ->
            emit(JapaDashboardUiState(isLoading = false, error = e.message))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = JapaDashboardUiState(isLoading = true)
        )

    val selectedWeekIndex: StateFlow<Int> = _selectedWeekIndex

    fun selectWeek(index: Int) {
        _selectedWeekIndex.update { index.coerceIn(0, 15) }
    }
}