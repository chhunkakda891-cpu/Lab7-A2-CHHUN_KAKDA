package com.example.lab3.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lab3.R
import com.example.lab3.data.Currency
import com.example.lab3.data.Expense
import com.example.lab3.nav.categoryLabel
import com.example.lab3.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenses: SnapshotStateList<Expense>,
    currency: Currency,
    budgetUsd: Double?,
    onSettingsClick: () -> Unit,
    onExpenseClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onDeleteExpense: (String, (Expense?) -> Unit) -> Unit,
    onUndoDelete: (Expense) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    val filtered = if (selectedCategory == null) expenses else expenses.filter { it.category == selectedCategory }

    val thisMonth = YearMonth.now()
    fun isThisMonth(expense: Expense) = YearMonth.from(
        Instant.ofEpochMilli(expense.dateMillis).atZone(ZoneId.systemDefault())
    ) == thisMonth

    // The budget counts every expense this month, whatever the filter.
    val monthSpentKhr = expenses.filter { isThisMonth(it) }.sumOf { it.amountInKhr }
    val monthFiltered = filtered.filter { isThisMonth(it) }

    val targetTotal = monthFiltered.sumOf { it.amountInKhr }.toFloat()
    val animatedTotal by animateFloatAsState(
        targetValue = targetTotal, animationSpec = tween(500), label = "total"
    )

    val categoryTotals = monthFiltered.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amountInKhr } }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }

    //  GET THE TRANSLATED STRINGS
    val deletedMessage = stringResource(R.string.expense_deleted)
    val undoLabel = stringResource(R.string.undo)

    if (expenseToDelete != null) {
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = { Text(stringResource(R.string.delete_confirm)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    val selected = expenseToDelete!!
                    expenseToDelete = null
                    onDeleteExpense(selected.id) { deleted ->
                        if (deleted != null) scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = deletedMessage,
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) onUndoDelete(deleted)
                        } else scope.launch { snackbarHostState.showSnackbar("Could not delete expense") }
                    }
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, stringResource(R.string.settings))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) { Icon(Icons.Default.Add, stringResource(R.string.add_expense)) }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.monthly_total), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            formatMoney(animatedTotal.toDouble(), currency),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            item {
                BudgetCard(budgetUsd, monthSpentKhr, currency)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = { selectedCategory = null },
                        label = { Text(stringResource(R.string.filter_all)) },
                        colors = if (selectedCategory == null) AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else AssistChipDefaults.assistChipColors()
                    )
                    listOf("Food", "Gasoline", "Sport", "Lunch", "Education", "Entertainment").forEach { cat ->
                        AssistChip(
                            onClick = { selectedCategory = cat },
                            label = { Text(stringResource(categoryLabel(cat))) },
                            colors = if (selectedCategory == cat) AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else AssistChipDefaults.assistChipColors()
                        )
                    }
                }
            }

            if (categoryTotals.isNotEmpty()) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.spending_by_category), style = MaterialTheme.typography.titleMedium)
                            categoryTotals.forEach { (category, total) ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(categoryLabel(category)), style = MaterialTheme.typography.bodyMedium)
                                    Text(formatMoney(total, currency), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(stringResource(R.string.recent_expenses), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(filtered, key = { it.id }) { expense ->
                val cardColor = when(expense.category) {
                    "Food" -> CatFood
                    "Gasoline" -> CatGas
                    "Sport" -> CatSport
                    "Lunch" -> CatLunch
                    "Education" -> CatEducation
                    else -> CatEntertainment
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onExpenseClick(expense.id) },
                    colors = CardDefaults.cardColors(containerColor = cardColor.copy(alpha = 0.15f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(categoryLabel(expense.category)), fontWeight = FontWeight.Bold, color = cardColor)
                            Text(
                                text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(expense.dateMillis)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (expense.remark.isNotBlank()) {
                                Text(
                                    text = expense.remark,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${expense.amount} ${expense.currency.label}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(8.dp))

                            IconButton(onClick = { expenseToDelete = expense }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}