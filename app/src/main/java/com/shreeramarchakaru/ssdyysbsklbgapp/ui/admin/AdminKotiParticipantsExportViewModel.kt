package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaCloudWriteAccess
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaFirebaseRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiParticipantsXlsxExporter
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.SpreadsheetDownloadsSaver
import kotlinx.coroutines.launch

class AdminKotiParticipantsExportViewModel(application: Application) : AndroidViewModel(application) {

    private val firebaseRepo = KotiJapaFirebaseRepository.getInstance(application)
    private val xlsxExporter = KotiParticipantsXlsxExporter(firebaseRepo)
    private val downloadsSaver = SpreadsheetDownloadsSaver(application)

    private val _isExporting = MutableLiveData(false)
    val isExporting: LiveData<Boolean> = _isExporting

    private val _exportReady = MutableLiveData<ExportReadyEvent?>()
    val exportReady: LiveData<ExportReadyEvent?> = _exportReady

    private val _errorRes = MutableLiveData<Int?>()
    val errorRes: LiveData<Int?> = _errorRes

    fun clearEvents() {
        _exportReady.value = null
        _errorRes.value = null
    }

    fun exportParticipantsXlsx() {
        if (_isExporting.value == true) return
        viewModelScope.launch {
            _isExporting.value = true
            _errorRes.value = null
            try {
                val app = getApplication<Application>()
                val blockRes = KotiJapaCloudWriteAccess.blockReasonRes(app)
                if (blockRes != null) {
                    _errorRes.value = blockRes
                    return@launch
                }
                val bytes = xlsxExporter.exportXlsx()
                val saved = downloadsSaver.saveXlsx(KotiParticipantsXlsxExporter.FILE_NAME, bytes)
                _exportReady.value = ExportReadyEvent(
                    shareUri = saved.uri,
                    displayPath = saved.displayPath,
                    fileName = KotiParticipantsXlsxExporter.FILE_NAME
                )
            } catch (e: KotiParticipantsXlsxExporter.NoParticipantsException) {
                _errorRes.value = com.shreeramarchakaru.ssdyysbsklbgapp.R.string.koti_participants_export_empty
            } catch (e: Exception) {
                LogUtils.logException(e)
                val mapped = KotiJapaCloudWriteAccess.messageResForThrowable(e)
                _errorRes.value = if (mapped == com.shreeramarchakaru.ssdyysbsklbgapp.R.string.save_failed) {
                    com.shreeramarchakaru.ssdyysbsklbgapp.R.string.koti_participants_export_failed
                } else {
                    mapped
                }
            } finally {
                _isExporting.value = false
            }
        }
    }

    data class ExportReadyEvent(
        val shareUri: Uri,
        val displayPath: String,
        val fileName: String
    )
}