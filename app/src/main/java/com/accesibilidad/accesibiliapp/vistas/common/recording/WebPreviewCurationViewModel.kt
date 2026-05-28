package com.accesibilidad.accesibiliapp.vistas.common.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.model.CatalogManager
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CurationItem(
    val yoloLabel: String,
    val displayName: String,
    val icon: String
)

@HiltViewModel
class WebPreviewCurationViewModel @Inject constructor(
    private val captureRepository: CaptureRepository,
    private val catalogManager: CatalogManager
) : ViewModel() {

    private val _selectedLabels = MutableStateFlow<Set<String>>(emptySet())
    val selectedLabels = _selectedLabels.asStateFlow()

    val curationItems: StateFlow<List<CurationItem>> = _selectedLabels.map { labels ->
        labels.map { label ->
            val catalogItem = catalogManager.items.find { it.yoloLabel == label }
            CurationItem(
                yoloLabel = label,
                displayName = catalogItem?.name ?: label,
                icon = catalogItem?.icon ?: "help"
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fullCatalogItems: List<CurationItem> by lazy {
        catalogManager.items.map { 
            CurationItem(it.yoloLabel, it.name, it.icon)
        }
    }

    init {
        _selectedLabels.value = captureRepository.recordedLabels.value
    }

    fun addItem(yoloLabel: String) {
        _selectedLabels.update { it + yoloLabel }
    }

    fun removeItem(yoloLabel: String) {
        _selectedLabels.update { it - yoloLabel }
    }

    fun confirmCuration() {
        captureRepository.setRecordedLabels(_selectedLabels.value)
    }
}
