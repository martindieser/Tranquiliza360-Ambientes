package com.accesibilidad.accesibiliapp.vistas.curation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.repository.CatalogRepository
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class CurationItem(
    val yoloLabel: String,
    val displayName: String,
    val icon: String
)

@HiltViewModel
class WebPreviewCurationViewModel @Inject constructor(
    private val captureRepository: CaptureRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _selectedLabels = MutableStateFlow<Set<String>>(emptySet())
    val selectedLabels = _selectedLabels.asStateFlow()

    val curationItems: StateFlow<List<CurationItem>> = _selectedLabels.map { labels ->
        labels.map { label ->
            val catalogItem = catalogRepository.items.find { it.yoloLabel == label }
            CurationItem(
                yoloLabel = label,
                displayName = catalogItem?.name ?: label,
                icon = catalogItem?.icon ?: "help"
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fullCatalogItems: List<CurationItem> by lazy {
        catalogRepository.items.map {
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
