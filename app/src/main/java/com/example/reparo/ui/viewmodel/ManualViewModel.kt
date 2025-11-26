package com.example.reparo.ui.viewmodel

import android.content.ContentValues.TAG
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reparo.data.repository.ManualRepository
import com.example.reparo.domain.model.Manual
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UploadState {
    object Idle : UploadState()
    object Loading : UploadState()
    data class Success(val manual: Manual) : UploadState()
    data class Error(val message: String) : UploadState()
}
sealed class ManualsState {
    object Idle : ManualsState()
    object Loading : ManualsState()
    data class Success(val manuals: List<Manual>) : ManualsState()
    data class Error(val message: String) : ManualsState()
}
@HiltViewModel
class ManualViewModel @Inject constructor(
    private val repository: ManualRepository
) : ViewModel() {

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()
    private val _manualsState = MutableStateFlow<ManualsState>(ManualsState.Idle)
    val manualsState: StateFlow<ManualsState> = _manualsState.asStateFlow()

    private val _selectedManual = MutableStateFlow<Manual?>(null)
    val selectedManual: StateFlow<Manual?> = _selectedManual.asStateFlow()
    private val _updateState = MutableStateFlow<UploadState>(UploadState.Idle)
    val updateState: StateFlow<UploadState> = _updateState.asStateFlow()

    private val _deleteState = MutableStateFlow<UploadState>(UploadState.Idle)
    val deleteState: StateFlow<UploadState> = _deleteState.asStateFlow()



    fun uploadManual(
        uri: Uri,
        fileName: String,
        carBrand: String,
        coreSystem: String,
        unitName: String,
        category: String,
        context: Context
    ) {
        Log.d(TAG, "uploadManual called")
        Log.d(TAG, "Parameters - Brand: $carBrand, System: $coreSystem, Unit: $unitName, Category: $category")


        viewModelScope.launch {
            try {
                Log.d(TAG, "Setting state to Loading")
                _uploadState.value = UploadState.Loading

                Log.d(TAG, "Calling repository.uploadManual...")
                val result = repository.uploadManual(
                    uri = uri,
                    fileName = fileName,
                    carBrand = carBrand,
                    coreSystem = coreSystem,
                    unitName = unitName,
                    category = category,
                    context = context
                )

                Log.d(TAG, "Repository call completed")
                Log.d(TAG, "Result isSuccess: ${result.isSuccess}")

                _uploadState.value = when {
                    result.isSuccess -> {
                        Log.d(TAG, "Upload successful!")
                        UploadState.Success(result.getOrNull()!!)
                    }
                    else -> {
                        val error = result.exceptionOrNull()?.message ?: "Unknown error occurred"
                        Log.e(TAG, "Upload failed: $error")
                        UploadState.Error(error)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in uploadManual", e)
                _uploadState.value = UploadState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun loadManuals() {
        Log.d(TAG, "loadManuals called")
        viewModelScope.launch {
            try {
                _manualsState.value = ManualsState.Loading

                val result = repository.getManuals()

                _manualsState.value = when {
                    result.isSuccess -> {
                        Log.d(TAG, "Manuals loaded successfully: ${result.getOrNull()?.size}")
                        ManualsState.Success(result.getOrNull() ?: emptyList())
                    }
                    else -> {
                        val error = result.exceptionOrNull()?.message ?: "Unknown error"
                        Log.e(TAG, "Failed to load manuals: $error")
                        ManualsState.Error(error)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception loading manuals", e)
                _manualsState.value = ManualsState.Error(e.message ?: "Unknown error")
            }
        }
    }
    fun loadManualById(id: Long) {
        Log.d(TAG, "loadManualById called with id: $id")
        viewModelScope.launch {
            try {
                val result = repository.getManualById(id)

                if (result.isSuccess) {
                    _selectedManual.value = result.getOrNull()
                    Log.d(TAG, "Manual loaded: ${_selectedManual.value}")
                } else {
                    Log.e(TAG, "Failed to load manual: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception loading manual", e)
            }
        }
    }
    fun loadManualsByUser(email: String) {
        viewModelScope.launch {
            try {
                _manualsState.value = ManualsState.Loading

                val result = repository.getManualsByEmail(email)

                _manualsState.value = when {
                    result.isSuccess -> ManualsState.Success(result.getOrNull() ?: emptyList())
                    else -> ManualsState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
                }
            } catch (e: Exception) {
                _manualsState.value = ManualsState.Error(e.message ?: "Unknown error")
            }
        }
    }
    fun updateManual(id: Long, unitName: String, category: String) {
        viewModelScope.launch {
            try {
                _updateState.value = UploadState.Loading

                val result = repository.updateManual(id, unitName, category)

                _updateState.value = when {
                    result.isSuccess -> {
                        Log.d(TAG, "Manual updated successfully")
                        UploadState.Success(result.getOrNull()!!)
                    }
                    else -> {
                        val error = result.exceptionOrNull()?.message ?: "Unknown error"
                        Log.e(TAG, "Update failed: $error")
                        UploadState.Error(error)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception updating manual", e)
                _updateState.value = UploadState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun deleteManual(id: Long, pdfUrl: String) {
        viewModelScope.launch {
            try {
                _deleteState.value = UploadState.Loading

                val result = repository.deleteManual(id, pdfUrl)

                _deleteState.value = when {
                    result.isSuccess -> {
                        Log.d(TAG, "Manual deleted successfully")
                        UploadState.Success(Manual(0, "", "", "", "", "", "", ""))
                    }
                    else -> {
                        val error = result.exceptionOrNull()?.message ?: "Unknown error"
                        Log.e(TAG, "Delete failed: $error")
                        UploadState.Error(error)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception deleting manual", e)
                _deleteState.value = UploadState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = UploadState.Idle
    }

    fun resetDeleteState() {
        _deleteState.value = UploadState.Idle
    }
    fun resetUploadState() {
        Log.d(TAG, "Resetting upload state to Idle")
        _uploadState.value = UploadState.Idle
    }
}