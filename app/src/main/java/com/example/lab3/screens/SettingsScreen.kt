package com.example.lab3.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.lab3.R
import com.example.lab3.data.Currency
import com.example.lab3.data.settings.AppSettings
import com.example.lab3.data.settings.ThemeMode
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onCurrencyChange: (Currency) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onBudgetChange: (Double?) -> Unit,
    onExport: () -> Unit
) {
    var budgetText by rememberSaveable {
        mutableStateOf(
            settings.budgetUsd?.let { BigDecimal.valueOf(it).stripTrailingZeros().toPlainString() }.orEmpty()
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsCard(stringResource(R.string.default_currency)) {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    Currency.entries.forEachIndexed { i, currency ->
                        SegmentedButton(
                            selected = settings.currency == currency,
                            onClick = { onCurrencyChange(currency) },
                            shape = SegmentedButtonDefaults.itemShape(i, Currency.entries.size)
                        ) { Text(currency.label) }
                    }
                }
            }

            SettingsCard(stringResource(R.string.theme)) {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { i, mode ->
                        val label = when (mode) {
                            ThemeMode.SYSTEM -> R.string.theme_system
                            ThemeMode.LIGHT -> R.string.theme_light
                            ThemeMode.DARK -> R.string.theme_dark
                        }
                        SegmentedButton(
                            selected = settings.theme == mode,
                            onClick = { onThemeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(i, ThemeMode.entries.size)
                        ) { Text(stringResource(label)) }
                    }
                }
            }

            SettingsCard(stringResource(R.string.monthly_budget)) {
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { text ->
                        // Digits with at most one dot
                        if (text.matches(Regex("\\d{0,9}(\\.\\d{0,2})?"))) {
                            budgetText = text
                            onBudgetChange(text.toDoubleOrNull())
                        }
                    },
                    prefix = { Text("$ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SettingsCard(stringResource(R.string.export_expenses)) {
                Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.export_expenses))
                }
                val last = settings.lastExportMillis?.let {
                    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(it))
                } ?: stringResource(R.string.never)
                Text(stringResource(R.string.last_export, last), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
