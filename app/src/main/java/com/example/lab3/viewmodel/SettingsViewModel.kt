package com.example.lab3.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab3.data.Currency
import com.example.lab3.data.local.ExpenseDatabase
import com.example.lab3.data.local.toExpense
import com.example.lab3.data.settings.SettingsRepository
import com.example.lab3.data.settings.ThemeMode
import com.example.lab3.export.exportCsv
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)
    private val dao = ExpenseDatabase.get(application).expenseDao()

    // null until the saved settings have been read
    val settings = repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun setCurrency(currency: Currency) {
        viewModelScope.launch { repository.setCurrency(currency) }
    }

    fun setTheme(theme: ThemeMode) {
        viewModelScope.launch { repository.setTheme(theme) }
    }

    fun setBudget(usd: Double?) {
        viewModelScope.launch { repository.setBudget(usd) }
    }

    fun export() {
        viewModelScope.launch {
            try {
                val name = withContext(Dispatchers.IO) {
                    val expenses = dao.observeAll().first().map { it.toExpense() }
                    exportCsv(getApplication(), expenses)
                }
                repository.setLastExport(System.currentTimeMillis())
                _messages.send("Export complete: Downloads/$name")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("EXPORT", "Export failed", e)
                _messages.send("Export failed. Please try again.")
            }
        }
    }
}
