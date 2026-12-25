package com.example.lab3.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lab3.R
import com.example.lab3.data.Currency
import java.util.Locale

// Turn an amount in KHR into text in the chosen currency.
fun formatMoney(khr: Double, currency: Currency): String =
    if (currency == Currency.USD) String.format(Locale.US, "%,.2f USD", khr / 4000.0)
    else String.format(Locale.US, "%,.0f KHR", khr)

@Composable
fun BudgetCard(budgetUsd: Double?, spentKhr: Double, currency: Currency) {
    // Nothing to show until a budget is set in Settings.
    if (budgetUsd == null) return

    // Worked out every time, never saved.
    val budgetKhr = budgetUsd * 4000.0
    val leftKhr = budgetKhr - spentKhr
    val isOver = leftKhr < 0

    val colors = if (isOver) {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        )
    } else {
        CardDefaults.cardColors()
    }

    Card(Modifier.fillMaxWidth(), colors = colors) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(if (isOver) R.string.over_budget else R.string.budget_left),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                formatMoney(kotlin.math.abs(leftKhr), currency),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            val used = when {
                budgetKhr > 0 -> (spentKhr / budgetKhr).toFloat().coerceIn(0f, 1f)
                spentKhr > 0 -> 1f
                else -> 0f
            }
            LinearProgressIndicator(
                progress = { used },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (isOver) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.primary
            )
        }
    }
}
