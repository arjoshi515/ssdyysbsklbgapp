package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaSessionItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaModuleRegistry
import kotlinx.coroutines.launch

class JapaViewModel(application: Application) : AndroidViewModel(application) {

    private val dataSource = JapaModuleRegistry.requireDataSource()

    private val _japa = MutableLiveData<JapaItem>()
    val japa: LiveData<JapaItem> = _japa

    private val _currentCount = MutableLiveData<Int>()
    val currentCount: LiveData<Int> = _currentCount

    private val _showCompletionDialog = MutableLiveData<Boolean>()
    val showCompletionDialog: LiveData<Boolean> = _showCompletionDialog

    private val _showQuickCountDialog = MutableLiveData<Boolean>()
    val showQuickCountDialog: LiveData<Boolean> = _showQuickCountDialog

    private val _japaIncrement = MutableLiveData<Int>()
    val japaIncrement: LiveData<Int> = _japaIncrement

    private val _navigateToHistory = MutableLiveData<Boolean>()
    val navigateToHistory: LiveData<Boolean> = _navigateToHistory

    private val _isJapaCompleted = MutableLiveData<Boolean>()
    val isJapaCompleted: LiveData<Boolean> = _isJapaCompleted

    private var currentSession: JapaSessionItem? = null
    private var sessionId: Long = 0
    private var hasShownCompletionDialog = false

    init {
        loadJapaIncrement()
        checkForActiveSession()
    }

    fun loadJapa(japaId: Long) {
        viewModelScope.launch {
            val japaData = dataSource.getJapaById(japaId) ?: return@launch
            _japa.value = japaData
            _currentCount.value = japaData.currentCount
            _isJapaCompleted.value = japaData.isCompleted

            if (japaData.currentCount >= japaData.targetCount &&
                !japaData.isCompleted &&
                !hasShownCompletionDialog
            ) {
                _showCompletionDialog.value = true
                hasShownCompletionDialog = true
            }

            if (currentSession == null && !japaData.isCompleted) {
                val id = dataSource.startJapaSession(japaId)
                sessionId = id
                currentSession = dataSource.getActiveSession()
                    ?: JapaSessionItem(
                        id = id,
                        japaId = japaId,
                        sessionCount = japaData.currentCount,
                        startTime = System.currentTimeMillis()
                    )
            }
        }
    }

    fun updateIncrement(increment: Int) {
        viewModelScope.launch {
            dataSource.setJapaIncrement(increment)
            _japaIncrement.value = increment
        }
    }

    private fun loadJapaIncrement() {
        viewModelScope.launch {
            _japaIncrement.value = dataSource.getJapaIncrement()
        }
    }

    private fun checkForActiveSession() {
        viewModelScope.launch {
            currentSession = dataSource.getActiveSession()
        }
    }

    fun onJapaImageClicked() {
        val increment = _japaIncrement.value ?: 10
        updateCount((_currentCount.value ?: 0) + increment)
    }

    fun increaseCount() = updateCount((_currentCount.value ?: 0) + 1)

    fun decreaseCount() {
        val currentValue = _currentCount.value ?: 0
        if (currentValue > 0) updateCount(currentValue - 1)
    }

    fun setQuickCount(count: Int) = updateCount(count)

    fun addQuickCount(count: Int) = updateCount((_currentCount.value ?: 0) + count)

    private fun updateCount(newCount: Int) {
        _currentCount.value = newCount
        val japa = _japa.value ?: return
        viewModelScope.launch {
            dataSource.updateJapaCount(japa.id, newCount)
            currentSession?.let { session ->
                val updatedSession = session.copy(sessionCount = newCount)
                dataSource.updateJapaSession(updatedSession)
                currentSession = updatedSession
            }
            if (newCount >= japa.targetCount && !japa.isCompleted && !hasShownCompletionDialog) {
                _showCompletionDialog.value = true
                hasShownCompletionDialog = true
            }
        }
    }

    fun completeJapa() {
        val japa = _japa.value ?: return
        viewModelScope.launch {
            dataSource.markJapaAsCompleted(japa.id)
            currentSession?.let { session ->
                dataSource.updateJapaSession(
                    session.copy(
                        endTime = System.currentTimeMillis(),
                        isCompleted = true
                    )
                )
            }
            _isJapaCompleted.value = true
            _navigateToHistory.value = true
        }
    }

    fun onSkipCompletion() {
        _showCompletionDialog.value = false
        hasShownCompletionDialog = true
    }

    fun saveCurrentState() {
        val japa = _japa.value ?: return
        val currentValue = _currentCount.value ?: 0
        viewModelScope.launch {
            dataSource.updateJapaCount(japa.id, currentValue)
        }
    }

    fun saveCompletionRemarks(remarks: String) {
        val session = currentSession ?: return
        viewModelScope.launch {
            dataSource.updateJapaSession(
                session.copy(
                    remarks = remarks,
                    endTime = System.currentTimeMillis(),
                    isCompleted = true
                )
            )
        }
    }

    fun onCompletionDialogShown() {
        _showCompletionDialog.value = false
    }

    fun onQuickCountDialogShown() {
        _showQuickCountDialog.value = false
    }

    fun onNavigatedToHistory() {
        _navigateToHistory.value = false
    }

    fun onScreenTimeout() {
        Log.d("Japa", "Screen idle timeout")
    }
}