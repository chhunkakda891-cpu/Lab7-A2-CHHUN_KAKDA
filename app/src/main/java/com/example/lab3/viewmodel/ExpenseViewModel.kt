
package com.example.lab3.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab3.data.Expense
import com.example.lab3.network.NetworkModule
import com.example.lab3.repository.ExpenseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class DashboardUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ExpenseViewModel : ViewModel() {

    private val repository = ExpenseRepository(NetworkModule.api)

    val expenses = mutableStateListOf<Expense>()

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Allow Network Inspector to attach.
            delay(2000)
            loadExpenses()
        }
    }

    // GET /expenses
    fun loadExpenses() {
        viewModelScope.launch {

            _uiState.value = DashboardUiState(
                isLoading = true,
                errorMessage = null
            )

            Log.d("EXPENSE_API", "Starting GET /expenses")

            try {
                val result = repository.getAll()

                expenses.clear()
                expenses.addAll(result)

                Log.d(
                    "EXPENSE_API",
                    "GET /expenses successful: ${result.size} expenses"
                )

                _uiState.value = DashboardUiState(
                    isLoading = false,
                    errorMessage = null
                )

            } catch (e: Exception) {

                Log.e("EXPENSE_API", "GET /expenses failed", e)

                expenses.clear()

                _uiState.value = DashboardUiState(
                    isLoading = false,
                    errorMessage = getErrorMessage(e)
                )
            }
        }
    }

    // Convert exceptions into user-friendly messages.
    private fun getErrorMessage(e: Exception): String {
        return when (e) {
            is UnknownHostException ->
                "No internet connection. Please check your network."

            is SocketTimeoutException ->
                "Connection timed out. Please try again."

            is ConnectException ->
                "Unable to connect to the server. Please try again later."

            else ->
                "Something went wrong. Please try again."
        }
    }

    // POST /expenses or PUT /expenses/{id}
    fun saveExpense(
        expense: Expense,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val existing = expenses.any { it.id == expense.id }

                if (existing) {
                    repository.update(expense)
                } else {
                    repository.add(expense)
                }

                val index = expenses.indexOfFirst {
                    it.id == expense.id
                }

                if (index >= 0) {
                    expenses[index] = expense
                } else {
                    expenses.add(0, expense)
                }

                onComplete(true)

            } catch (e: Exception) {
                Log.e("EXPENSE_API", "Save expense failed", e)
                onComplete(false)
            }
        }
    }

    // DELETE /expenses/{id}
    fun deleteExpense(
        id: String,
        onComplete: (Expense?) -> Unit
    ) {
        viewModelScope.launch {

            val item = expenses.firstOrNull { it.id == id }

            if (item == null) {
                onComplete(null)
                return@launch
            }

            try {
                repository.delete(id)

                expenses.removeAll { it.id == id }

                onComplete(item)

            } catch (e: Exception) {
                Log.e("EXPENSE_API", "Delete expense failed", e)
                onComplete(null)
            }
        }
    }

    // Restore deleted expense.
    fun undoDelete(
        expense: Expense,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.add(expense)

                expenses.add(0, expense)

                onComplete(true)

            } catch (e: Exception) {
                Log.e("EXPENSE_API", "Undo delete failed", e)
                onComplete(false)
            }
        }
    }
}
