
package com.example.lab3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab3.nav.*
import com.example.lab3.screens.*
import com.example.lab3.ui.theme.Lab3Theme
import com.example.lab3.viewmodel.ExpenseViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Lab3Theme {
                AppRoot()
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppRoot() {

    val backStack = rememberNavBackStack(DashboardKey)
    val vm: ExpenseViewModel = viewModel()
    val uiState by vm.uiState.collectAsState()

    val snackbar = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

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

                            when {
                                uiState.isLoading -> {
                                    LoadingView()
                                }

                                uiState.errorMessage != null -> {
                                    ErrorView(
                                        message = uiState.errorMessage.orEmpty(),
                                        onRetry = vm::loadExpenses
                                    )
                                }

                                else -> {
                                    DashboardScreen(
                                        expenses = vm.expenses,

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
                                }
                            }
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

// LOADING VIEW
@Composable
private fun LoadingView() {

    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            CircularProgressIndicator()

            Text("Loading your expenses…")
        }
    }
}

// ERROR VIEW
@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit
) {

    Box(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                "Unable to load expenses",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                message,
                color = MaterialTheme.colorScheme.error
            )

            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}
