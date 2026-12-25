package com.example.lab3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.lab3.data.settings.AppSettings
import com.example.lab3.data.settings.ThemeMode
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab3.nav.*
import com.example.lab3.screens.*
import com.example.lab3.ui.theme.Lab3Theme
import com.example.lab3.viewmodel.ExpenseViewModel
import com.example.lab3.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settingsVm: SettingsViewModel = viewModel()
            val settings by settingsVm.settings.collectAsState()

            // Wait for the saved theme so the wrong one never flashes.
            settings?.let { current ->
                val dark = when (current.theme) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }

                // Keep the status bar icons readable in the chosen theme.
                val view = LocalView.current
                SideEffect {
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }

                Lab3Theme(darkTheme = dark) {
                    AppRoot(settingsVm, current)
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppRoot(settingsVm: SettingsViewModel, latestSettings: AppSettings) {

    // Navigation entries can keep old values, so give them a State to read.
    val settings by rememberUpdatedState(latestSettings)

    val backStack = rememberNavBackStack(DashboardKey)
    val vm: ExpenseViewModel = viewModel()
    val isLoading by vm.isLoading.collectAsState()

    val snackbar = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    // Export result
    LaunchedEffect(Unit) {
        settingsVm.messages.collect { snackbar.showSnackbar(it) }
    }

    // Show a short message each time a load fails.
    LaunchedEffect(Unit) {
        vm.loadErrors.collect { message ->
            val result = snackbar.showSnackbar(
                message = message,
                actionLabel = "Retry",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) vm.loadExpenses()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar)
        }
    ) { outerPadding ->

        Box(
            Modifier
                .padding(outerPadding)
                .fillMaxSize()
        ) {

            NavDisplay(
                backStack = backStack,

                onBack = {
                    if (backStack.size > 1) {
                        backStack.removeLastOrNull()
                    }
                },

                // Slide forward when opening a screen
                transitionSpec = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeIn() togetherWith
                            slideOutHorizontally(
                                targetOffsetX = { -it / 3 },
                                animationSpec = tween(250)
                            ) + fadeOut()
                },

                // Slide backward when returning
                popTransitionSpec = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = tween(250)
                    ) + fadeIn() togetherWith
                            slideOutHorizontally(
                                targetOffsetX = { it },
                                animationSpec = tween(300)
                            ) + fadeOut()
                },

                modifier = Modifier.fillMaxSize(),

                entryProvider = { key ->

                    when (key) {

                        // DASHBOARD
                        is DashboardKey -> NavEntry(key) {

                            Box(Modifier.fillMaxSize()) {
                                DashboardScreen(
                                    expenses = vm.expenses,
                                    currency = settings.currency,
                                    budgetUsd = settings.budgetUsd,
                                    onSettingsClick = {
                                        if (backStack.lastOrNull() != SettingsKey) backStack.add(SettingsKey)
                                    },

                                    onExpenseClick = {
                                        backStack.add(DetailKey(it))
                                    },

                                    onAddClick = {
                                        backStack.add(FormKey(null))
                                    },

                                    onDeleteExpense = { id, done ->
                                        vm.deleteExpense(id, done)
                                    },

                                    onUndoDelete = { expense ->
                                        vm.undoDelete(expense) { success ->
                                            scope.launch {
                                                snackbar.showSnackbar(
                                                    if (success) {
                                                        "Expense restored"
                                                    } else {
                                                        "Could not undo delete"
                                                    }
                                                )
                                            }
                                        }
                                    }
                                )

                                // Saved expenses stay visible while loading.
                                if (isLoading) {
                                    LinearProgressIndicator(
                                        Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                                    )
                                }
                            }
                        }

                        // SETTINGS
                        is SettingsKey -> NavEntry(key) {
                            SettingsScreen(
                                settings = settings,
                                onBack = { backStack.removeLastOrNull() },
                                onCurrencyChange = settingsVm::setCurrency,
                                onThemeChange = settingsVm::setTheme,
                                onBudgetChange = settingsVm::setBudget,
                                onExport = settingsVm::export
                            )
                        }

                        // DETAIL
                        is DetailKey -> NavEntry(key) {

                            DetailScreen(
                                expenses = vm.expenses,
                                expenseId = key.expenseId,

                                onBack = {
                                    backStack.removeLastOrNull()
                                },

                                onEdit = {
                                    backStack.add(FormKey(key.expenseId))
                                },

                                onDelete = { id ->

                                    vm.deleteExpense(id) { deleted ->

                                        backStack.removeLastOrNull()

                                        if (deleted != null) {

                                            scope.launch {

                                                val result = snackbar.showSnackbar(
                                                    message = "Expense deleted",
                                                    actionLabel = "Undo",
                                                    withDismissAction = true
                                                )

                                                if (
                                                    result == SnackbarResult.ActionPerformed
                                                ) {
                                                    vm.undoDelete(deleted) { }
                                                }
                                            }

                                        } else {

                                            scope.launch {
                                                snackbar.showSnackbar(
                                                    "Could not delete expense"
                                                )
                                            }
                                        }
                                    }
                                }
                            )
                        }

                        // FORM
                        is FormKey -> NavEntry(key) {

                            FormScreen(
                                expenses = vm.expenses,
                                expenseId = key.expenseId,
                                defaultCurrency = settings.currency,

                                onCancel = {
                                    backStack.removeLastOrNull()
                                },

                                onSaveExpense = { expense ->

                                    vm.saveExpense(expense) { success ->

                                        if (success) {

                                            scope.launch {
                                                snackbar.showSnackbar(
                                                    "Expense saved"
                                                )
                                            }

                                            backStack.removeLastOrNull()

                                        } else {

                                            scope.launch {
                                                snackbar.showSnackbar(
                                                    "Could not save expense. Please try again."
                                                )
                                            }
                                        }
                                    }
                                }
                            )
                        }

                        else -> {
                            throw IllegalStateException(
                                "Unknown route: $key"
                            )
                        }
                    }
                }
            )
        }
    }
}
