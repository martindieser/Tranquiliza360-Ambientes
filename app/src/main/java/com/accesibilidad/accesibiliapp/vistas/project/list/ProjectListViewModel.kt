package com.accesibilidad.accesibiliapp.vistas.project.list

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.CategoryEntity
import com.accesibilidad.accesibiliapp.data.entity.newreport.UnifiedReportWithDetails
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.CategoryRepository
import com.accesibilidad.accesibiliapp.data.repository.UnifiedReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectListViewModel @Inject constructor(
    private val unifiedReportRepository: UnifiedReportRepository,
    private val categoryRepository: CategoryRepository,
    private val captureRepository: CaptureRepository
) : ViewModel() {

    private val _currentCategoryId = MutableStateFlow<Long?>(null)
    val currentCategoryId: StateFlow<Long?> = _currentCategoryId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val categoriesToShow: StateFlow<List<CategoryEntity>> = _currentCategoryId.flatMapLatest { id ->
        if (id == null) {
            categoryRepository.getRootCategories()
        } else {
            categoryRepository.getSubcategories(id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val reportsToShow: StateFlow<List<UnifiedReportWithDetails>> = _currentCategoryId.flatMapLatest { id ->
        unifiedReportRepository.getReportsByCategory(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentCategory: StateFlow<CategoryEntity?> = combine(
        categoryRepository.getAllCategories(),
        _currentCategoryId
    ) { allCategories, categoryId ->
        categoryId?.let { id -> allCategories.find { it.id == id } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val canNavigateBack: StateFlow<Boolean> = _currentCategoryId.map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val navigationStack = mutableListOf<Long?>()

    fun navigateToCategory(categoryId: Long) {
        navigationStack.add(_currentCategoryId.value)
        _currentCategoryId.value = categoryId
    }

    fun navigateBack() {
        if (navigationStack.isNotEmpty()) {
            _currentCategoryId.value = navigationStack.removeAt(navigationStack.lastIndex)
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            val newCategory = CategoryEntity(
                name = name,
                parentId = _currentCategoryId.value
            )
            categoryRepository.insert(newCategory)
        }
    }

    fun updateCategoryName(category: CategoryEntity, newName: String) {
        viewModelScope.launch {
            categoryRepository.updateCategory(category.copy(name = newName))
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(category)
        }
    }

    fun deleteReport(report: UnifiedReportWithDetails) {
        viewModelScope.launch {
            unifiedReportRepository.deleteReport(report.report)
        }
    }

    fun prepareForProjectCreation() {
        captureRepository.clear()
        captureRepository.setCategoryId(_currentCategoryId.value)
    }

    fun prepareForCapture() {
        captureRepository.clear()
        captureRepository.setCategoryId(_currentCategoryId.value)
    }

    fun prepareForCaptureWithImage(imageUri: Uri) {
        captureRepository.clear()
        captureRepository.setCategoryId(_currentCategoryId.value)
        captureRepository.setImageUri(imageUri)
    }
}
