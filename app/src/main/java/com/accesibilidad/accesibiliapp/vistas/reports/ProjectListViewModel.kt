package com.accesibilidad.accesibiliapp.vistas.reports

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.models.CategoryEntity
import com.accesibilidad.accesibiliapp.data.models.ProjectWithIssues
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.CategoryRepository
import com.accesibilidad.accesibiliapp.data.repository.HeuristicRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectListViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val categoryRepository: CategoryRepository,
    private val captureRepository: CaptureRepository,
    private val heuristicRepository: HeuristicRepository
) : ViewModel() {

    private val _currentCategoryId = MutableStateFlow<Long?>(null)
    val currentCategoryId: StateFlow<Long?> = _currentCategoryId.asStateFlow()

    // Map to store prefetched subcategories: ParentId -> List of Children
    // We use Long? to support the root level (key = null)
    private val _prefetchedSubcategories = MutableStateFlow<Map<Long?, List<CategoryEntity>>>(emptyMap())

    @OptIn(ExperimentalCoroutinesApi::class)
    val categoriesToShow: StateFlow<List<CategoryEntity>> = _currentCategoryId.flatMapLatest { id ->
        val prefetched = _prefetchedSubcategories.value[id]
        val baseFlow = if (id == null) {
            categoryRepository.getRootCategories()
        } else {
            categoryRepository.getSubcategories(id)
        }
        
        // If we have prefetched data, we emit it immediately while Room connects
        if (prefetched != null) {
            baseFlow.onStart { emit(prefetched) }
        } else {
            baseFlow
        }
    }.onEach { categories ->
        // Trigger prefetch for each visible category (N+1 depth)
        categories.forEach { category ->
            prefetchSubcategories(category.id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Initial prefetch for root categories
        prefetchSubcategories(null)
        viewModelScope.launch {
            heuristicRepository.initializeDefaultRubricsIfNeeded()
        }
    }

    private fun prefetchSubcategories(parentId: Long?) {
        viewModelScope.launch {
            val flow = if (parentId == null) {
                categoryRepository.getRootCategories()
            } else {
                categoryRepository.getSubcategories(parentId)
            }
            
            flow.firstOrNull()?.let { subcategories ->
                _prefetchedSubcategories.update { currentMap ->
                    currentMap + (parentId to subcategories)
                }
            }
        }
    }

    // Helper to get categories synchronously if prefetched
    fun getPrefetchedSubcategories(parentId: Long): List<CategoryEntity>? {
        return _prefetchedSubcategories.value[parentId]
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val projectsToShow: StateFlow<List<ProjectWithIssues>> = _currentCategoryId.flatMapLatest { id ->
        projectRepository.getProjectsWithIssuesByCategoryId(id)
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

    fun deleteProject(projectWithIssues: ProjectWithIssues) {
        viewModelScope.launch {
            projectRepository.deleteProject(projectWithIssues.project)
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
