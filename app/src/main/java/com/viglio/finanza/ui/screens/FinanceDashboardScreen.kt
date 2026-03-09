package com.viglio.finanza.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SouthEast
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.viglio.finanza.domain.FinanceDashboardState
import com.viglio.finanza.domain.Transaction
import java.text.NumberFormat
import java.util.Locale

private enum class MainTab(val label: String) {
    HOME("Home"), BUDGET("Budget"), INVEST("Invest"), GOALS("Goals")
}

private data class QuickAction(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

private data class MonthlyFlow(val label: String, val amount: String, val positive: Boolean)
private data class InvestmentPosition(val name: String, val value: String, val performance: String, val positive: Boolean)
private data class SavingGoal(val name: String, val progress: Int, val current: String, val target: String)

@Composable
fun FinanceDashboardScreen(
    loading: Boolean,
    state: FinanceDashboardState?,
    error: String?
) {
    when {
        loading -> DashboardMessage("Caricamento dati finanziari…")
        error != null -> DashboardMessage("Errore: $error")
        state == null -> DashboardMessage("Nessun dato disponibile")
        else -> FinanceDashboardContent(state)
    }
}

@Composable
private fun DashboardMessage(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.titleMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceDashboardContent(state: FinanceDashboardState) {
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.ITALY) }

    val quickActions = listOf(
        QuickAction("Trasferisci", Icons.Rounded.Payments, Color(0xFF4F7CFF)),
        QuickAction("Risparmia", Icons.Rounded.Savings, Color(0xFF0FA958)),
        QuickAction("Investi", Icons.Rounded.ShowChart, Color(0xFF8B5CF6)),
        QuickAction("Budget", Icons.Rounded.GridView, Color(0xFFF59E0B))
    )

    val cashflow = state.summary.incomes - state.summary.expenses
    val flows = listOf(
        MonthlyFlow("Entrate", currencyFormatter.format(state.summary.incomes), true),
        MonthlyFlow("Uscite", currencyFormatter.format(state.summary.expenses), false),
        MonthlyFlow("Cashflow", currencyFormatter.format(cashflow), cashflow >= 0)
    )

    val positions = state.investments.map {
        InvestmentPosition(
            name = it.name,
            value = currencyFormatter.format(it.amount),
            performance = "${if (it.monthlyPerformancePct >= 0) "+" else ""}${it.monthlyPerformancePct}%",
            positive = it.monthlyPerformancePct >= 0
        )
    }

    val goals = state.goals.map {
        SavingGoal(it.name, it.progress, currencyFormatter.format(it.current), currencyFormatter.format(it.target))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Ciao Viglio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Panoramica finanziaria", style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    Icon(
                        Icons.Rounded.NotificationsNone,
                        contentDescription = "Notifiche",
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(8.dp)
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        MainTab.HOME -> Icons.Rounded.AccountBalanceWallet
                        MainTab.BUDGET -> Icons.Rounded.GridView
                        MainTab.INVEST -> Icons.Rounded.ShowChart
                        MainTab.GOALS -> Icons.Rounded.Flag
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TotalBalanceCard(
                    total = currencyFormatter.format(state.summary.totalBalance),
                    delta = state.summary.monthlyDelta
                )
            }
            item { QuickActionsCard(quickActions) }
            item { MonthlyFlowCard(flows) }
            item { SectionTitle("Investimenti") }
            items(positions) { position -> InvestmentPositionRow(position) }
            item { SectionTitle("Obiettivi") }
            items(goals) { goal -> GoalProgressCard(goal) }
            item { SectionTitle("Movimenti recenti") }
            items(state.recentTransactions) { tx -> RecentTransactionRow(tx, currencyFormatter) }
            item { AiInsightCard(state.aiInsight) }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun TotalBalanceCard(total: String, delta: Double) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1F2D9C), Color(0xFF3652FF), Color(0xFF59B5FF))
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Patrimonio totale", color = Color.White.copy(alpha = 0.8f))
                Text(total, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                val deltaLabel = if (delta >= 0) "+€${"%.0f".format(delta)}" else "-€${"%.0f".format(-delta)}"
                Text("$deltaLabel questo mese", color = Color(0xFFC4FFD0), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun QuickActionsCard(actions: List<QuickAction>) {
    Card(shape = RoundedCornerShape(20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            actions.forEach { action ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        action.icon,
                        contentDescription = action.label,
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(action.color)
                            .padding(10.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(action.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun MonthlyFlowCard(flows: List<MonthlyFlow>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            flows.forEach { flow ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(flow.label, style = MaterialTheme.typography.labelMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (flow.positive) Icons.Rounded.NorthEast else Icons.Rounded.SouthEast,
                            contentDescription = null,
                            tint = if (flow.positive) Color(0xFF0FA958) else Color(0xFFD13438),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            flow.amount,
                            color = if (flow.positive) Color(0xFF0FA958) else Color(0xFFD13438),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun InvestmentPositionRow(position: InvestmentPosition) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.ShowChart,
                contentDescription = null,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(8.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(position.name, fontWeight = FontWeight.SemiBold)
                Text(position.value, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                position.performance,
                color = if (position.positive) Color(0xFF0FA958) else Color(0xFFD13438),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GoalProgressCard(goal: SavingGoal) {
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(goal.name, fontWeight = FontWeight.SemiBold)
                Text("${goal.progress}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(100))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(goal.progress / 100f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(100))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            Text("${goal.current} / ${goal.target}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun RecentTransactionRow(transaction: Transaction, currencyFormatter: NumberFormat) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(transaction.title, fontWeight = FontWeight.SemiBold)
                Text(transaction.category, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "${if (transaction.incoming) "+" else "-"}${currencyFormatter.format(transaction.amount)}",
                fontWeight = FontWeight.Bold,
                color = if (transaction.incoming) Color(0xFF0FA958) else Color(0xFFD13438)
            )
        }
    }
}

@Composable
private fun AiInsightCard(insight: String) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Insight AI", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(
                insight,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
