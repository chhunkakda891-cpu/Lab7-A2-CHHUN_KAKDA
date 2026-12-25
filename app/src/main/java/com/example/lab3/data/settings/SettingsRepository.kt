package com.example.lab3.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.lab3.data.Currency
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val currency: Currency = Currency.KHR,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val budgetUsd: Double? = null,
    val lastExportMillis: Long? = null
)

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {

    private val store = context.applicationContext.dataStore

    private val currencyKey = stringPreferencesKey("currency")
    private val themeKey = stringPreferencesKey("theme")
    private val budgetKey = doublePreferencesKey("budget_usd")
    private val lastExportKey = longPreferencesKey("last_export")

    val settings = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs: Preferences ->
            AppSettings(
                currency = Currency.entries.firstOrNull { it.name == prefs[currencyKey] } ?: Currency.KHR,
                theme = ThemeMode.entries.firstOrNull { it.name == prefs[themeKey] } ?: ThemeMode.SYSTEM,
                budgetUsd = prefs[budgetKey],
                lastExportMillis = prefs[lastExportKey]
            )
        }

    suspend fun setCurrency(currency: Currency) {
        store.edit { it[currencyKey] = currency.name }
    }

    suspend fun setTheme(theme: ThemeMode) {
        store.edit { it[themeKey] = theme.name }
    }

    suspend fun setBudget(usd: Double?) {
        store.edit {
            if (usd == null) {
                it.remove(budgetKey)
            } else {
                it[budgetKey] = usd
            }
        }
    }

    suspend fun setLastExport(millis: Long) {
        store.edit { it[lastExportKey] = millis }
    }
}
