package com.example.hesabyar.ui.transaction

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hesabyar.R
import com.example.hesabyar.util.JalaliCalendarHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: AddTransactionViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AddTransactionContract.Effect.NavigateBack -> onBack()
                is AddTransactionContract.Effect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (state.transactionId == null) stringResource(R.string.title_new_entry) else stringResource(R.string.title_edit_entry),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF071E27)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color(0xFF071E27)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF3FAFF)
                )
            )
        },
        containerColor = Color(0xFFF3FAFF)
    ) { paddingValues ->
        AddTransactionContent(
            state = state,
            onIntent = { viewModel.handleIntent(it) },
            paddingValues = paddingValues
        )
    }
}

@Composable
fun AddTransactionContent(
    state: AddTransactionContract.State,
    onIntent: (AddTransactionContract.Intent) -> Unit,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Illustration Placeholder
        Box(
            modifier = Modifier
                .size(160.dp)
                .background(Color(0xFF0D631B).copy(alpha = 0.05f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                modifier = Modifier.size(70.dp),
                tint = Color(0xFF0D631B)
            )
        }

        // Transaction Form
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFFE6F6FF),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFDBF1FE)),
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Type Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFFDBF1FE))
                        .padding(4.dp)
                ) {
                    val expenseSelected = state.type == "Expense"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (expenseSelected) Color(0xFFBA1A1A) else Color.Transparent)
                            .clickable { onIntent(AddTransactionContract.Intent.TypeChanged("Expense")) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.label_expense_caps),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (expenseSelected) Color.White else Color(0xFF40493D)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (!expenseSelected) Color(0xFF0D631B) else Color.Transparent)
                            .clickable { onIntent(AddTransactionContract.Intent.TypeChanged("Income")) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.label_income_caps_alt),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (!expenseSelected) Color.White else Color(0xFF40493D)
                        )
                    }
                }

                // Description Input
                InputWrapper(label = stringResource(R.string.label_description_caps)) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { onIntent(AddTransactionContract.Intent.TitleChanged(it)) },
                        placeholder = {
                            Text(
                                stringResource(R.string.placeholder_description),
                                color = Color(0xFF40493D).copy(alpha = 0.4f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = textFieldColors()
                    )
                }

                // Amount Input
                InputWrapper(label = stringResource(R.string.label_amount_caps)) {
                    OutlinedTextField(
                        value = state.amount,
                        onValueChange = { onIntent(AddTransactionContract.Intent.AmountChanged(it)) },
                        placeholder = {
                            Text(
                                "0",
                                color = Color(0xFF40493D).copy(alpha = 0.3f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        prefix = {
                            Text(
                                stringResource(R.string.currency_symbol) + " ",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF0D631B).copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF0D631B)),
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        colors = textFieldColors()
                    )
                }

                // Category and Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InputWrapper(label = stringResource(R.string.label_category_caps), modifier = Modifier.weight(1f)) {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            OutlinedTextField(
                                value = state.categories.find { it.id == state.categoryId }?.name ?: "",
                                onValueChange = { },
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = true },
                                enabled = true,
                                shape = RoundedCornerShape(16.dp),
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color(0xFF0D631B)
                                    )
                                },
                                colors = textFieldColors()
                            )
                            // Transparent overlay to catch clicks if TextField doesn't
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { expanded = true }
                            )

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.fillMaxWidth(0.45f) // Limit width to match half-screen field
                            ) {
                                state.categories
                                    .filter { it.type == state.type }
                                    .forEach { category ->
                                        DropdownMenuItem(
                                            text = { Text(category.name) },
                                            onClick = {
                                                onIntent(AddTransactionContract.Intent.CategorySelected(category.id))
                                                expanded = false
                                            }
                                        )
                                    }
                            }
                        }
                    }
                    InputWrapper(label = stringResource(R.string.label_date_caps), modifier = Modifier.weight(1f)) {
                        var showDatePicker by remember { mutableStateOf(false) }
                        
                        Box {
                            OutlinedTextField(
                                value = JalaliCalendarHelper.fromGregorian(state.date).formatFull(),
                                onValueChange = { },
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = true,
                                shape = RoundedCornerShape(16.dp),
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = Color(0xFF0D631B)
                                    )
                                },
                                colors = textFieldColors()
                            )
                            // Transparent overlay for date picker
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showDatePicker = true }
                            )
                        }

                        if (showDatePicker) {
                            JalaliDatePickerDialog(
                                initialDate = state.date,
                                onDateSelected = { 
                                    onIntent(AddTransactionContract.Intent.DateChanged(it))
                                    showDatePicker = false 
                                },
                                onDismiss = { showDatePicker = false }
                            )
                        }
                    }
                }

                // Notes Input
                InputWrapper(label = stringResource(R.string.label_notes_optional_caps)) {
                    OutlinedTextField(
                        value = state.note,
                        onValueChange = { onIntent(AddTransactionContract.Intent.NoteChanged(it)) },
                        placeholder = {
                            Text(
                                stringResource(R.string.placeholder_notes),
                                color = Color(0xFF40493D).copy(alpha = 0.4f)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        colors = textFieldColors()
                    )
                }

                // Save Button
                Button(
                    onClick = { onIntent(AddTransactionContract.Intent.SaveTransaction) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !state.isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0D631B),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(stringResource(R.string.btn_save_transaction_caps), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun InputWrapper(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF40493D),
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        content()
    }
}

@Composable
private fun JalaliDatePickerDialog(
    initialDate: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val today = JalaliCalendarHelper.fromGregorian(System.currentTimeMillis())
    val jalali = JalaliCalendarHelper.fromGregorian(initialDate)
    
    var year by remember { mutableIntStateOf(jalali.year.coerceAtMost(today.year)) }
    var month by remember { mutableIntStateOf(jalali.month) }
    var day by remember { mutableIntStateOf(jalali.day) }

    // Validate month and day when year changes
    LaunchedEffect(year) {
        val maxMonth = if (year == today.year) today.month else 12
        if (month > maxMonth) month = maxMonth
    }

    // Validate day when year or month changes
    LaunchedEffect(year, month) {
        val maxDay = when {
            year == today.year && month == today.month -> today.day
            month <= 6 -> 31
            month <= 11 -> 30
            else -> 29 // Simplified Jalali month lengths
        }
        if (day > maxDay) day = maxDay
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.label_date), fontWeight = FontWeight.Bold) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Year
                NumberPicker(
                    value = year,
                    onValueChange = { year = it },
                    range = 1390..today.year,
                    modifier = Modifier.weight(1.2f)
                )
                // Month
                val maxMonth = if (year == today.year) today.month else 12
                NumberPicker(
                    value = month,
                    onValueChange = { month = it },
                    range = 1..maxMonth,
                    modifier = Modifier.weight(1f),
                    label = { JalaliCalendarHelper.JalaliDate(0, it, 0).getMonthName() }
                )
                // Day
                val maxDay = when {
                    year == today.year && month == today.month -> today.day
                    month <= 6 -> 31
                    month <= 11 -> 30
                    else -> 29
                }
                NumberPicker(
                    value = day,
                    onValueChange = { day = it },
                    range = 1..maxDay,
                    modifier = Modifier.weight(0.8f)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { 
                onDateSelected(JalaliCalendarHelper.toGregorian(year, month, day))
            }) {
                Text(stringResource(R.string.action_save), color = Color(0xFF0D631B), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_back), color = Color.Gray)
            }
        },
        containerColor = Color.White
    )
}

@Composable
private fun NumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    modifier: Modifier = Modifier,
    label: (Int) -> String = { it.toString() }
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = { if (value < range.last) onValueChange(value + 1) }) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = null)
        }
        Text(
            text = label(value),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0D631B)
        )
        IconButton(onClick = { if (value > range.first) onValueChange(value - 1) }) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
        }
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = Color(0xFF0D631B),
    unfocusedBorderColor = Color(0xFFDBF1FE),
    focusedLabelColor = Color(0xFF0D631B),
    unfocusedLabelColor = Color(0xFF40493D),
    disabledBorderColor = Color(0xFFDBF1FE),
    disabledTextColor = Color.Black,
    focusedPlaceholderColor = Color(0xFF40493D).copy(alpha = 0.4f),
    unfocusedPlaceholderColor = Color(0xFF40493D).copy(alpha = 0.4f)
)
