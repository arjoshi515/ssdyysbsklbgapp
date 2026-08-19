package com.shreeramarchakaru.gysrayarmattapp.ui.selection

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.gysrayarmattapp.data.database.JapaDatabase
import com.shreeramarchakaru.gysrayarmattapp.data.models.Japa
import com.shreeramarchakaru.gysrayarmattapp.data.repository.JapaRepository
import kotlinx.coroutines.launch

class JapaSelectionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JapaRepository

    val japas: LiveData<List<Japa>>

    private val _showAddJapaDialog = MutableLiveData<Boolean>()
    val showAddJapaDialog: LiveData<Boolean> = _showAddJapaDialog

    private val _gayatriJapaStatus = MutableLiveData<Japa?>()
    val gayatriJapaStatus: LiveData<Japa?> = _gayatriJapaStatus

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

    fun checkGayatriJapaStatus() {
        viewModelScope.launch {
            val gayatriJapa = repository.getJapaById(1L)
            _gayatriJapaStatus.value = gayatriJapa
        }
    }

    /**
     * STARTJAPA flow: create a new Gayatri japa from the seeded template (id=1)
     * so we never resume an existing in-progress/completed japa. [startJapaId]
     * marks the row as tracked for the "Japa Tracked" label.
     */
    fun startNewGayatriForStartJapa(startJapaId: String) {
        viewModelScope.launch {
            val template = repository.getJapaById(1L) ?: return@launch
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
            // Reset japa to initial state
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
                id = 0, // Auto-generate new ID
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