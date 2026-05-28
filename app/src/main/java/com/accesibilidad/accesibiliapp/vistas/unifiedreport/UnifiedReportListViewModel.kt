package com.accesibilidad.accesibiliapp.vistas.unifiedreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.newreport.UnifiedReportWithDetails
import com.accesibilidad.accesibiliapp.data.repository.UnifiedReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UnifiedReportListViewModel @Inject constructor(
    private val unifiedReportRepository: UnifiedReportRepository
) : ViewModel() {

    val reports: StateFlow<List<UnifiedReportWithDetails>> = 
        unifiedReportRepository.getAllReports()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteReport(report: UnifiedReportWithDetails) {
        viewModelScope.launch {
            unifiedReportRepository.deleteReport(report.report)
        }
    }
}
