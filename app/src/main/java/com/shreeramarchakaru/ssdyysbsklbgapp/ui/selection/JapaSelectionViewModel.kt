package com.shreeramarchakaru.ssdyysbsklbgapp.ui.selection

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.DefaultJapa
import com.shreeramarchakaru.ssdyysbsklbgapp.data.database.JapaDatabase
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.Japa
import com.shreeramarchakaru.ssdyysbsklbgapp.data.repository.JapaRepository
import kotlinx.coroutines.launch

class JapaSelectionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JapaRepository

    val japas: LiveData<List<Japa>>

    private val _showAddJapaDialog = MutableLiveData<Boolean>()
    val showAddJapaDialog: LiveData<Boolean> = _showAddJapaDialog

    private val _defaultJapaStatus = MutableLiveData<Japa?>()
    val defaultJapaStatus: LiveData<Japa?> = _defaultJapaStatus

    private val _navigateToSankalpJapaId = MutableLiveData<Long?>()
    val navigateToSankalpJapaId: LiveData<Long?> = _navigateToSankalpJapaId

    init {
        val database = JapaDatabase.getDatabase(application)
        repository = JapaRepository(database.japaDao())
        japas = repository.getAllJapas()
    }

    fun onAddCustomJapaClicked() {
        _showAddJapaDialog.value = true
    }

    fun onAddJapaDialogShown() {
        _showAddJapaDialog.value = false
    }

    fun addCustomJapa(name: String, mantra: String, targetCount: Int) {
        viewModelScope.launch {
            val japa = Japa(
                name = name,
                mantra = mantra,
                targetCount = targetCount
            )
            repository.addJapa(japa)
        }
    }

    fun checkDefaultJapaStatus() {
        viewModelScope.launch {
            _defaultJapaStatus.value = repository.getJapaById(DefaultJapa.TEMPLATE_ID)
        }
    }

    /**
     * STARTJAPA flow: create a new japa from the seeded template (id=1)
     * so we never resume an existing in-progress/completed japa.
     */
    fun startNewDefaultJapaForStartJapa(startJapaId: String) {
        viewModelScope.launch {
            val template = repository.getJapaById(DefaultJapa.TEMPLATE_ID) ?: return@launch
            val newId = repository.addJapa(
                template.copy(
                    id = 0,
                    currentCount = 0,
                    isStarted = false,
                    isCompleted = false,
                    completedAt = null,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    startJapaId = startJapaId
                )
            )
            _navigateToSankalpJapaId.value = newId
        }
    }

    fun onNavigatedToSankalp() {
        _navigateToSankalpJapaId.value = null
    }

    fun restartJapa(japaId: Long) {
        viewModelScope.launch {
            val japa = repository.getJapaById(japaId)
            japa?.let {
                val restartedJapa = it.copy(
                    currentCount = 0,
                    isStarted = false,
                    isCompleted = false,
                    completedAt = null,
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateJapa(restartedJapa)
            }
        }
    }

    fun createNewJapaFromTemplate(templateJapa: Japa) {
        viewModelScope.launch {
            val newJapa = templateJapa.copy(
                id = 0,
                currentCount = 0,
                isStarted = false,
                isCompleted = false,
                completedAt = null,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                startJapaId = ""
            )
            repository.addJapa(newJapa)
        }
    }
}