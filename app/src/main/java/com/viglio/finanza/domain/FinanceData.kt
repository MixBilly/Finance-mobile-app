package com.viglio.finanza.domain

data class AccountSummary(
    val totalBalance: Double,
    val monthlyDelta: Double,
    val incomes: Double,
    val expenses: Double
)

data class Investment(
    val name: String,
    val amount: Double,
    val monthlyPerformancePct: Double
)

data class Goal(
    val name: String,
    val current: Double,
    val target: Double
) {
    val progress: Int get() = ((current / target) * 100).toInt().coerceIn(0, 100)
}

data class Transaction(
    val title: String,
    val category: String,
    val amount: Double,
    val incoming: Boolean
)

data class FinanceDashboardState(
    val summary: AccountSummary,
    val investments: List<Investment>,
    val goals: List<Goal>,
    val recentTransactions: List<Transaction>,
    val aiInsight: String
)
