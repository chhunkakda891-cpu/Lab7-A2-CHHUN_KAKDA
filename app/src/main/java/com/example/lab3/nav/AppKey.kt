package com.example.lab3.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import com.example.lab3.R // Needed to access R.string

@Serializable data object DashboardKey : NavKey
@Serializable data object SettingsKey : NavKey
@Serializable data class DetailKey(val expenseId: String) : NavKey
@Serializable data class FormKey(val expenseId: String? = null) : NavKey

// Category data class: holds internal key + display string resource
data class CategoryOption(val key: String, val labelRes: Int)

val ALL_CATEGORIES = listOf(
    CategoryOption("Food", R.string.category_food),
    CategoryOption("Gasoline", R.string.category_gasoline),
    CategoryOption("Sport", R.string.category_sport),
    CategoryOption("Lunch", R.string.category_lunch),
    CategoryOption("Education", R.string.category_education),
    CategoryOption("Entertainment", R.string.category_entertainment)
)

// Helper to get localized label from key
fun categoryLabel(key: String): Int =
    ALL_CATEGORIES.firstOrNull { it.key == key }?.labelRes ?: R.string.category_food