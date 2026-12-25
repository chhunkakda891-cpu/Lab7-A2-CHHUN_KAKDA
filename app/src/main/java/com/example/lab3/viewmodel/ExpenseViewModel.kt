package com.example.lab3.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab3.data.Expense
import com.example.lab3.data.local.ExpenseDatabase
import com.example.lab3.network.NetworkModule
import com.example.lab3.repository.ExpenseRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ExpenseRepository(
        NetworkModule.api,
        ExpenseDatabase.get(application).expenseDao()
    )

    // A copy of what is in Room. Only the collector below changes it.
    val expenses = mutableStateListOf<Expense>()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // One-time messages for the snackbar.
    private val _loadErrors = Channel<String>(Channel.CONFLATED)
    val loadErrors = _loadErrors.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.expenses.collect { saved ->
                expenses.clear()
                expenses.addAll(saved)
            }
        }
        loadExpenses()
    }

    // GET /expenses, then save in Room
    fun loadExpenses() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("EXPENSE_API", "GET /expenses failed", e)
                _loadErrors.send("Load failed. ${getErrorMessage(e)}")
            } finally {
                _isLoading.value = false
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

                onComplete(true)

            } catch (e: Exception) {
                Log.e("EXPENSE_API", "Undo delete failed", e)
                onComplete(false)
            }
        }
    }
}
