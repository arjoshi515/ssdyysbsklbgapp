package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaModuleRegistry

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val dataSource = JapaModuleRegistry.requireDataSource()

    val japas: LiveData<List<JapaItem>> = dataSource.observeAllJapas()

    private val _totalJapas = MutableLiveData<Int>()
    val totalJapas: LiveData<Int> = _totalJapas

    private val _isHistoryEmpty = MutableLiveData<Boolean>()
    val isHistoryEmpty: LiveData<Boolean> = _isHistoryEmpty

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _filterType = MutableLiveData<FilterType>()
    val filterType: LiveData<FilterType> = _filterType

    enum class FilterType {
        ALL, COMPLETED, IN_PROGRESS
    }

    init {
        _filterType.value = FilterType.ALL
        _isLoading.value = false
        japas.observeForever { japaList ->
            _totalJapas.value = japaList.size
            _isHistoryEmpty.value = japaList.isEmpty()
            _isLoading.value = false
        }
    }

    fun setFilter(filterType: FilterType) {
        _filterType.value = filterType
    }

    fun refreshHistory() {
        _isLoading.value = true
    }

    fun addRemarks(japaId: Long, remarks: String) {
        // Remarks persistence not wired to Room yet; no-op keeps dialog flow compiling.
    }

    fun filteredJapas(): LiveData<List<JapaItem>> =
        japas.map { list ->
            when (_filterType.value) {
                FilterType.COMPLETED -> list.filter { it.isCompleted }
                FilterType.IN_PROGRESS -> list.filter { it.isStarted && !it.isCompleted }
                else -> list
            }
        }
}