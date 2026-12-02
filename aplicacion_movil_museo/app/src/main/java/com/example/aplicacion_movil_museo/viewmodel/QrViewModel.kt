package com.example.aplicacion_movil_museo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aplicacion_movil_museo.data.models.Museum
import com.example.aplicacion_movil_museo.data.models.QrRecord
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import kotlinx.coroutines.flow.StateFlow

class QrViewModel(
    private val repository: MuseoRepository = MuseoRepository
) : ViewModel() {

    val qrRecords: StateFlow<List<QrRecord>> = repository.qrRecords
    val museums: StateFlow<List<Museum>> = repository.museums

    fun processQrCode(rawCode: String): QrRecord? {
        return repository.processQrCode(rawCode)
    }
}
