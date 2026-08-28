package com.example.hesabyar.ui.history

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hesabyar.R
import com.example.hesabyar.ui.components.MainScaffold
import com.example.hesabyar.util.JalaliCalendarHelper

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onDashboardClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAddTransaction: () -> Unit = {},
    onTransactionClick: (Long) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HistoryContract.Effect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    MainScaffold(
        currentScreen = "history",
        onDashboardClick = onDashboardClick,
        onHistoryClick = { /* Already here */ },
        onStatsClick = onStatsClick,
        onProfileClick = onProfileClick,
        onAddTransactionClick = onAddTransaction,
        onMenuClick = {
            scope.launch {
                snackbarHostState.showSnackbar("Side menu coming soon!")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        HistoryContent(
            state = state,
            onSearchQueryChange = { viewModel.handleIntent(HistoryContract.Intent.SearchChanged(it)) },
            onCategorySelect = { viewModel.handleIntent(HistoryContract.Intent.FilterSelected(it)) },
            paddingValues = paddingValues,
            onTransactionClick = onTransactionClick,
            onDeleteTransaction = { viewModel.handleIntent(HistoryContract.Intent.DeleteTransaction(it)) },
            onEditTransaction = { onTransactionClick(it) },
            onAddTransaction = onAddTransaction
        )
    }
}

@Composable
fun HistoryContent(
    state: HistoryContract.State,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (Long?) -> Unit,
    paddingValues: PaddingValues,
    onTransactionClick: (Long) -> Unit = {},
    onDeleteTransaction: (Long) -> Unit = {},
    onEditTransaction: (Long) -> Unit = {},
    onAddTransaction: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = { Text(stringResource(R.string.search_placeholder), color = Color(0xFF707A6C)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF0D631B)) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF707A6C))
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFDBF1FE),
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Color(0xFF0D631B),
                focusedPlaceholderColor = Color(0xFF707A6C).copy(alpha = 0.6f),
                unfocusedPlaceholderColor = Color(0xFF707A6C).copy(alpha = 0.6f)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            singleLine = true
        )

        // Filter Chips
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 4.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedCategoryId == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text(stringResource(R.string.filter_all)) },
                    shape = RoundedCornerShape(24.dp)
                )
            }
            items(state.categories) { category ->
                FilterChip(
                    selected = state.selectedCategoryId == category.id,
                    onClick = { onCategorySelect(category.id) },
                    label = { Text(category.name) },
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.transactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.no_transactions_found), color = Color(0xFF40493D))
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onAddTransaction() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D631B))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.add_transaction))
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize()
            ) {
                state.transactions.forEach { transaction ->
                    TransactionHistoryListItem(
                        title = transaction.title,
                        subtitle = JalaliCalendarHelper.fromGregorian(transaction.date).formatFull(),
                        amount = (if (transaction.type == "Expense") "-" else "+") + "${transaction.amount} ${stringResource(R.string.currency_symbol)}",
                        isExpense = transaction.type == "Expense",
                        onClick = { onTransactionClick(transaction.id) },
                        onDelete = { onDeleteTransaction(transaction.id) },
                        onEdit = { onEditTransaction(transaction.id) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun TransactionHistoryListItem(
    title: String,
    subtitle: String,
    amount: String,
    isExpense: Boolean,
    onClick: () -> Unit = {},
    onDelete: () -> Unit = {},
    onEdit: () -> Unit = {}
) {
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color(0xFFE6F6FF),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                color = if (isExpense) Color(0xFFABF4AC) else Color(0xFFCCEACD),
                shape = CircleShape
            ) {
                Icon(
                    if (isExpense) Icons.Default.ShoppingCart else Icons.Default.Payments,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = Color(0xFF071E27)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF071E27)
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF40493D)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    amount,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isExpense) Color(0xFFBA1A1A) else Color(0xFF286B33)
                )
                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.see_all), tint = Color(0xFF707A6C))
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_edit)) },
                            onClick = {
                                showMenu = false
                                onEdit()
                            },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_delete)) },
                            onClick = {
                                showMenu = false
                                onDelete()
                            },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            colors = MenuDefaults.itemColors(
                                textColor = Color.Red,
                                leadingIconColor = Color.Red
                            )
                        )
                    }
                }
            }
        }
    }
}
