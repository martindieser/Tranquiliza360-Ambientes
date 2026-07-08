package com.accesibilidad.accesibiliapp.vistas.curation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.repository.CatalogRepository
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class CurationItem(
    val name: String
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
            val catalogItem = catalogRepository.items.find { it.name == label }
            CurationItem(
                name = catalogItem?.name ?: label
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fullCatalogItems: List<CurationItem> by lazy {
        catalogRepository.items.map {
            CurationItem(it.name)
        }
    }

    init {
        _selectedLabels.value = captureRepository.recordedLabels.value
    }

    fun addItem(name: String) {
        _selectedLabels.update { it + name }
    }

    fun removeItem(name: String) {
        _selectedLabels.update { it - name }
    }

    fun confirmCuration() {
        captureRepository.setRecordedLabels(_selectedLabels.value)
    }
}
