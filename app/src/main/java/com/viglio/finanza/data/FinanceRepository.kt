package com.viglio.finanza.data

import com.viglio.finanza.domain.AccountSummary
import com.viglio.finanza.domain.FinanceDashboardState
import com.viglio.finanza.domain.Goal
import com.viglio.finanza.domain.Investment
import com.viglio.finanza.domain.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface FinanceRepository {
    fun dashboardState(): Flow<FinanceDashboardState>
}

class FakeFinanceRepository : FinanceRepository {
    override fun dashboardState(): Flow<FinanceDashboardState> {
        return flowOf(
            FinanceDashboardState(
                summary = AccountSummary(
                    totalBalance = 24780.0,
                    monthlyDelta = 1210.0,
                    incomes = 4850.0,
                    expenses = 2940.0
                ),
                investments = listOf(
                    Investment("ETF MSCI World", 8430.0, 3.2),
                    Investment("BTP Valore", 5100.0, 0.7),
                    Investment("Nasdaq 100", 3250.0, -1.1)
                ),
                goals = listOf(
                    Goal("Fondo emergenza", 3600.0, 5000.0),
                    Goal("Viaggio Giappone", 1540.0, 3500.0)
                ),
                recentTransactions = listOf(
                    Transaction("Stipendio", "Entrata", 3200.0, incoming = true),
                    Transaction("Affitto", "Casa", 950.0, incoming = false),
                    Transaction("Spesa", "Alimentari", 134.5, incoming = false),
                    Transaction("PAC automatico", "Investimenti", 300.0, incoming = false)
                ),
                aiInsight = "Le tue spese variabili sono in calo del 14%. Mantieni questo ritmo per raggiungere l'obiettivo annuale con 2 mesi di anticipo."
            )
        )
    }
}
