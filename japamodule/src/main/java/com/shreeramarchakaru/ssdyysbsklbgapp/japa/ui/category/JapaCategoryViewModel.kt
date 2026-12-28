package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.category

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaCategory
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.repository.JapaCategoryRepository

class JapaCategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JapaCategoryRepository(application)
    val categories: LiveData<List<JapaCategory>> = repository.categories

    fun refresh() = repository.refresh()
}