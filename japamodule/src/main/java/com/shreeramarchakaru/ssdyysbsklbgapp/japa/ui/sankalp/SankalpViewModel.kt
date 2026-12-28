package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.sankalp

import android.app.Application
import android.text.Html
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaModuleRegistry
import kotlinx.coroutines.launch

class SankalpViewModel(application: Application) : AndroidViewModel(application) {

    private val dataSource = JapaModuleRegistry.requireDataSource()

    private val _japa = MutableLiveData<JapaItem>()
    val japa: LiveData<JapaItem> = _japa

    private val _navigateToJapa = MutableLiveData<Long?>()
    val navigateToJapa: LiveData<Long?> = _navigateToJapa

    private val _sankalpText = MutableLiveData<String>()
    val sankalpText: LiveData<String> = _sankalpText

    init {
        val text = Html.fromHtml(
            application.getString(R.string.sankalpa_mantra),
            Html.FROM_HTML_MODE_LEGACY
        ).toString()
        _sankalpText.value = text
    }

    fun loadJapa(japaId: Long) {
        viewModelScope.launch {
            dataSource.getJapaById(japaId)?.let { _japa.value = it }
        }
    }

    fun onSankalpDone() {
        val japa = _japa.value ?: return
        viewModelScope.launch {
            dataSource.markJapaAsStarted(japa.id)
            _navigateToJapa.value = japa.id
        }
    }

    fun onNavigatedToJapa() {
        _navigateToJapa.value = null
    }
}