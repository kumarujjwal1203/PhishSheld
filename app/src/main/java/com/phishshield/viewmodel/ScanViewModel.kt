package com.phishshield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phishshield.data.remote.PhishingResult
import com.phishshield.data.repository.ScanRepository
import com.phishshield.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Home (scan) and Result screens.
 */
class ScanViewModel(
    private val scanRepository: ScanRepository
) : ViewModel() {

    private val _scanState = MutableStateFlow<Resource<PhishingResult>?>(null)
    val scanState: StateFlow<Resource<PhishingResult>?> = _scanState.asStateFlow()

    private val _saveState = MutableStateFlow<Resource<Unit>?>(null)
    val saveState: StateFlow<Resource<Unit>?> = _saveState.asStateFlow()

    private var lastAnalyzedText: String = ""

    fun analyzeText(text: String) {
        lastAnalyzedText = text
        viewModelScope.launch {
            _scanState.value = Resource.Loading
            _scanState.value = scanRepository.analyzeText(text)
        }
    }

    fun getLastAnalyzedText(): String = lastAnalyzedText

    fun saveResult(riskScore: Int, label: String, reasons: List<String>) {
        viewModelScope.launch {
            _saveState.value = Resource.Loading
            when (val result = scanRepository.saveScan(lastAnalyzedText, riskScore, label, reasons)) {
                is Resource.Success -> _saveState.value = Resource.Success(Unit)
                is Resource.Error -> _saveState.value = Resource.Error(result.message)
                is Resource.Loading -> { }
            }
        }
    }

    fun clearScanState() {
        _scanState.value = null
    }

    fun clearSaveState() {
        _saveState.value = null
    }
}
