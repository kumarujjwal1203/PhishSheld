package com.phishshield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phishshield.data.model.ScanItem
import com.phishshield.data.repository.HistoryRepository
import com.phishshield.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for History screen: load scans list and delete scan.
 */
class HistoryViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _scansState = MutableStateFlow<Resource<List<ScanItem>>>(Resource.Loading)
    val scansState: StateFlow<Resource<List<ScanItem>>> = _scansState.asStateFlow()

    private val _deleteState = MutableStateFlow<Resource<Unit>?>(null)
    val deleteState: StateFlow<Resource<Unit>?> = _deleteState.asStateFlow()

    fun loadScans() {
        viewModelScope.launch {
            _scansState.value = Resource.Loading
            _scansState.value = historyRepository.getScans()
        }
    }

    fun deleteScan(scanId: String) {
        viewModelScope.launch {
            _deleteState.value = Resource.Loading
            when (val result = historyRepository.deleteScan(scanId)) {
                is Resource.Success -> {
                    _deleteState.value = Resource.Success(Unit)
                    loadScans()
                }
                is Resource.Error -> _deleteState.value = Resource.Error(result.message)
                is Resource.Loading -> { /* already set */ }
            }
        }
    }

    fun clearDeleteState() {
        _deleteState.value = null
    }
}
