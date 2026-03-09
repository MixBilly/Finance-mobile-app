package com.viglio.finanza.domain.usecase

import com.viglio.finanza.data.FinanceRepository
import com.viglio.finanza.domain.FinanceDashboardState
import kotlinx.coroutines.flow.Flow

class GetDashboardStateUseCase(
    private val repository: FinanceRepository
) {
    operator fun invoke(): Flow<FinanceDashboardState> = repository.dashboardState()
}
