package com.example.lab3.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.lab3.R
import com.example.lab3.data.Currency
import com.example.lab3.data.Expense
import com.example.lab3.nav.categoryLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class FormUiState(
    val amountText: String = "",
    val currency: Currency = Currency.KHR,
    val category: String? = null,
    val dateMillis: Long = System.currentTimeMillis(),
    val remark: String = "",
    val amountTouched: Boolean = false,
    val categoryTouched: Boolean = false,
    val remarkTouched: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    expenses: SnapshotStateList<Expense>,
    expenseId: String?,
    defaultCurrency: Currency,
    onCancel: () -> Unit,
    onSaveExpense: (Expense) -> Unit
) {
    val editing = remember(expenseId) { expenseId?.let { id -> expenses.firstOrNull { it.id == id } } }

    if (expenseId != null && editing == null) {
        Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.add_edit_expense)) }) }) { p ->
            Box(Modifier.padding(p).fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.expense_not_found)) }
        }
        return
    }

    var formState by remember(expenseId) {
        mutableStateOf(FormUiState(
            amountText = editing?.amount?.toString() ?: "",
            currency = editing?.currency ?: defaultCurrency,
            category = editing?.category,
            dateMillis = editing?.dateMillis ?: System.currentTimeMillis(),
            remark = editing?.remark.orEmpty()
        ))
    }
    val amountText = formState.amountText
    val currency = formState.currency
    val category = formState.category
    val dateMillis = formState.dateMillis
    val remark = formState.remark
    val amountTouched = formState.amountTouched
    val categoryTouched = formState.categoryTouched
    val remarkTouched = formState.remarkTouched

    val amountError = amountText.toDoubleOrNull()?.let { it <= 0.0 } ?: true
    val categoryError = category == null
    val remarkError = remark.length > 60
    val isValid = !amountError && !categoryError && !remarkError

    var showDatePicker by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    val hasChanges = if (editing == null) {
        amountText.isNotBlank() || category != null || remark.isNotBlank()
    } else {
        amountText != editing.amount.toString() || currency != editing.currency ||
                category != editing.category || remark != editing.remark || dateMillis != editing.dateMillis
    }

    BackHandler { if (hasChanges) showDiscard = true else onCancel() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editing == null) stringResource(R.string.add_edit_expense) else stringResource(R.string.edit)) },
                navigationIcon = {
                    IconButton(onClick = { if (hasChanges) showDiscard = true else onCancel() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Box(Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding()) {
                    Button(
                        onClick = {
                            val newExpense = Expense(
                                id = editing?.id ?: UUID.randomUUID().toString(),
                                amount = amountText.toDouble(),
                                currency = currency,
                                category = category!!,
                                dateMillis = dateMillis,
                                remark = remark
                            )
                            onSaveExpense(newExpense)
                        },
                        enabled = isValid,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text(stringResource(R.string.save)) }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { formState = formState.copy(amountText = it, amountTouched = true) },
                        label = { Text(stringResource(R.string.amount)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        isError = amountTouched && amountError,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AnimatedVisibility(visible = amountTouched && amountError, enter = expandVertically(), exit = shrinkVertically()) {
                        Text(stringResource(R.string.amount_error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
                    }
                }
                Spacer(Modifier.width(8.dp))
                SingleChoiceSegmentedButtonRow(Modifier.padding(top = 8.dp)) {
                    Currency.entries.forEachIndexed { i, c ->
                        SegmentedButton(selected = currency == c, onClick = { formState = formState.copy(currency = c) }, shape = SegmentedButtonDefaults.itemShape(i, Currency.entries.size)) { Text(c.label) }
                    }
                }
            }

            Column {
                Text(stringResource(R.string.category), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Food", "Gasoline", "Sport", "Lunch", "Education", "Entertainment").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { formState = formState.copy(category = cat, categoryTouched = true) },
                            //  TRANSLATES THE CHIPS
                            label = { Text(stringResource(categoryLabel(cat))) }
                        )
                    }
                }
                AnimatedVisibility(visible = categoryTouched && categoryError, enter = expandVertically(), exit = shrinkVertically()) {
                    Text(stringResource(R.string.category_error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                }
            }

            OutlinedTextField(
                value = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dateMillis)),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.date)) },
                trailingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.CalendarMonth, stringResource(R.string.pick_date)) } },
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                OutlinedTextField(
                    value = remark,
                    onValueChange = { if (it.length <= 60) formState = formState.copy(remark = it, remarkTouched = true) else formState = formState.copy(remarkTouched = true) },
                    label = { Text(stringResource(R.string.remark)) },
                    minLines = 2,
                    isError = remarkTouched && remarkError,
                    supportingText = { Text("${remark.length}/60") },
                    modifier = Modifier.fillMaxWidth()
                )
                AnimatedVisibility(visible = remarkTouched && remarkError, enter = expandVertically(), exit = shrinkVertically()) {
                    Text(stringResource(R.string.remark_error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
    }

    if (showDatePicker) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { dpState.selectedDateMillis?.let { formState = formState.copy(dateMillis = it) }; showDatePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) } }
        ) { DatePicker(state = dpState) }
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text(stringResource(R.string.discard_changes)) },
            text = { Text(stringResource(R.string.discard_message)) },
            confirmButton = { TextButton(onClick = { showDiscard = false; onCancel() }) { Text(stringResource(R.string.discard)) } },
            dismissButton = { TextButton(onClick = { showDiscard = false }) { Text(stringResource(R.string.keep_editing)) } }
        )
    }
}