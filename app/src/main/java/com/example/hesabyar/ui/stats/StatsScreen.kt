package com.example.hesabyar.ui.stats

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hesabyar.R
import com.example.hesabyar.ui.components.MainScaffold

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onDashboardClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAddTransaction: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is StatsContract.Effect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    MainScaffold(
        currentScreen = "stats",
        onDashboardClick = onDashboardClick,
        onHistoryClick = onHistoryClick,
        onStatsClick = { /* Already here */ },
        onProfileClick = onProfileClick,
        onAddTransactionClick = onAddTransaction,
        onMenuClick = {
            scope.launch {
                snackbarHostState.showSnackbar("Side menu coming soon!")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            StatsContent(state = state, paddingValues = paddingValues)
        }
    }
}

@Composable
fun StatsContent(state: StatsContract.State, paddingValues: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Hero Stats Intro
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.financial_insights_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D631B)
            )
            Text(
                stringResource(R.string.financial_insights_desc),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Income / Spent Summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                title = stringResource(R.string.label_income_caps),
                amount = "${state.totalIncome} ${stringResource(R.string.currency_symbol)}",
                amountColor = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = stringResource(R.string.label_spent_caps),
                amount = "${state.totalExpense} ${stringResource(R.string.currency_symbol)}",
                amountColor = Color(0xFFBA1A1A),
                modifier = Modifier.weight(1f)
            )
        }

        // Animated Pie Chart (Donut)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentAlignment = Alignment.Center
        ) {
            val chartData = state.categoryBreakdown.map { 
                PieChartData(it.categoryName, it.amount.toFloat(), it.color)
            }
            
            PieChart(
                data = chartData,
                modifier = Modifier.size(180.dp),
                strokeWidth = 50f
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.label_balance_caps),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${state.totalBalance} ${stringResource(R.string.currency_symbol)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Category Breakdown
        CategoryBreakdown(state.categoryBreakdown)
    }
}

@Composable
fun SummaryCard(
    title: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFFE6F6FF),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFCFE6F2))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp
            )
            Text(
                amount,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
        }
    }
}

@Composable
fun CategoryBreakdown(breakdown: List<StatsContract.CategoryStat>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.category_breakdown_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (breakdown.isEmpty()) {
            Text(stringResource(R.string.no_expense_data))
        } else {
            breakdown.forEach { item ->
                CategoryItem(
                    name = item.categoryName,
                    amount = "${item.amount} ${stringResource(R.string.currency_symbol)}",
                    progress = item.percentage,
                    limit = "${item.limit} ${stringResource(R.string.currency_symbol)}",
                    icon = Icons.Default.Category,
                    color = item.color
                )
            }
        }
    }
}

@Composable
fun CategoryItem(
    name: String, 
    amount: String, 
    progress: Float, 
    limit: String, 
    icon: ImageVector,
    color: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFE6F6FF),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFCFE6F2))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                color = color.copy(alpha = 0.1f),
                shape = CircleShape
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.padding(12.dp), tint = color)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Text(amount, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = color)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = color,
                    trackColor = Color(0xFFDBF1FE)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.percentage_of_total, (progress * 100).toInt()), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
