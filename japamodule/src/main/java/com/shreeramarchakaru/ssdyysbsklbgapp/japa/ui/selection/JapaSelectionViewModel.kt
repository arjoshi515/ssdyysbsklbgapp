package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.DefaultJapa
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.repository.JapaCategoryRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaModuleRegistry
import kotlinx.coroutines.launch

class JapaSelectionViewModel(application: Application) : AndroidViewModel(application) {

    private val dataSource = JapaModuleRegistry.requireDataSource()
    private val categoryRepository = JapaCategoryRepository(application)

    private val _categoryId = MutableLiveData<String>()
    val japas: MediatorLiveData<List<JapaItem>> = MediatorLiveData()

    private val _showAddJapaDialog = MutableLiveData(false)
    val showAddJapaDialog: LiveData<Boolean> = _showAddJapaDialog

    private val _navigateToSankalpJapaId = MutableLiveData<Long?>()
    val navigateToSankalpJapaId: LiveData<Long?> = _navigateToSankalpJapaId

    private var categoryLiveData: LiveData<List<JapaItem>>? = null

    fun setCategoryId(categoryId: String) {
        if (_categoryId.value == categoryId) return
        _categoryId.value = categoryId
        categoryLiveData?.let { japas.removeSource(it) }
        val source = dataSource.observeJapasByCategory(categoryId)
        categoryLiveData = source
        japas.addSource(source) { japas.value = it }
        viewModelScope.launch {
            categoryRepository.categoryById(categoryId)?.let { category ->
                if (category.hasJapaTextConfig()) {
                    dataSource.syncCategoryJapaFromConfig(category)
                }
            }
        }
    }

    fun onAddCustomJapaClicked() {
        _showAddJapaDialog.value = true
    }

    fun onAddJapaDialogShown() {
        _showAddJapaDialog.value = false
    }

    fun addCustomJapa(name: String, mantra: String, targetCount: Int) {
        val categoryId = _categoryId.value ?: JapaCategoryIds.CUSTOM
        viewModelScope.launch {
            dataSource.addJapa(
                JapaItem(
                    name = name,
                    mantra = mantra,
                    targetCount = targetCount,
                    categoryId = categoryId
                )
            )
        }
    }

    fun startNewDefaultJapaForStartJapa(startJapaId: String) {
        viewModelScope.launch {
            val template = dataSource.getJapaById(DefaultJapa.TEMPLATE_ID) ?: return@launch
            val newId = dataSource.addJapa(
                template.copy(
                    id = 0,
                    currentCount = 0,
                    isStarted = false,
                    isCompleted = false,
                    completedAt = null,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    startJapaId = startJapaId,
                    categoryId = JapaCategoryIds.SHRI_SURYANARAYAN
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
            val japa = dataSource.getJapaById(japaId) ?: return@launch
            dataSource.updateJapa(
                japa.copy(
                    currentCount = 0,
                    isStarted = false,
                    isCompleted = false,
                    completedAt = null,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun createNewJapaFromTemplate(templateJapa: JapaItem) {
        viewModelScope.launch {
            dataSource.addJapa(
                templateJapa.copy(
                    id = 0,
                    currentCount = 0,
                    isStarted = false,
                    isCompleted = false,
                    completedAt = null,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    startJapaId = ""
                )
            )
        }
    }
}