package com.viglio.finanza.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.viglio.finanza.data.FinanceRepository
import com.viglio.finanza.data.FakeFinanceRepository
import com.viglio.finanza.domain.FinanceDashboardState
import com.viglio.finanza.domain.usecase.GetDashboardStateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FinanceDashboardUiState(
    val loading: Boolean = true,
    val data: FinanceDashboardState? = null,
    val error: String? = null
)

class FinanceDashboardViewModel(
    private val getDashboardStateUseCase: GetDashboardStateUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(FinanceDashboardUiState())
    val uiState: StateFlow<FinanceDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            getDashboardStateUseCase()
                .catch { throwable ->
                    _uiState.update {
                        it.copy(loading = false, error = throwable.message ?: "Errore imprevisto")
                    }
                }
                .collect { state ->
                    _uiState.update {
                        it.copy(loading = false, data = state, error = null)
                    }
                }
        }
    }
}

class FinanceDashboardViewModelFactory(
    private val repository: FinanceRepository = FakeFinanceRepository()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceDashboardViewModel::class.java)) {
            return FinanceDashboardViewModel(GetDashboardStateUseCase(repository)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
