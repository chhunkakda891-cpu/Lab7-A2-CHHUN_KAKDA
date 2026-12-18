package com.example.lab3.data

import java.util.UUID

enum class Currency(val label: String) {
    KHR("KHR"), USD("USD")
}

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val currency: Currency,
    val category: String,
    val dateMillis: Long,
    val remark: String = ""
) {
    val amountInKhr: Double
        get() = if (currency == Currency.USD) amount * 4000.0 else amount
}

val sampleExpenses = listOf(
    Expense(amount = 12.50, currency = Currency.USD, category = "Food", dateMillis = System.currentTimeMillis() - 8L * 24 * 60 * 60 * 1000, remark = "Breakfast"),
    Expense(amount = 3.00, currency = Currency.USD, category = "Gasoline", dateMillis = System.currentTimeMillis() - 8L * 24 * 60 * 60 * 1000),
    Expense(amount = 5.50, currency = Currency.USD, category = "Sport", dateMillis = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000, remark = "Football"),
    Expense(amount = 8.75, currency = Currency.USD, category = "Lunch", dateMillis = System.currentTimeMillis() - 6L * 24 * 60 * 60 * 1000),
    Expense(amount = 20.00, currency = Currency.USD, category = "Education", dateMillis = System.currentTimeMillis() - 5L * 24 * 60 * 60 * 1000, remark = "Online course"),
    Expense(amount = 5.50, currency = Currency.USD, category = "Sport", dateMillis = System.currentTimeMillis() - 4L * 24 * 60 * 60 * 1000),
    Expense(amount = 15.00, currency = Currency.USD, category = "Entertainment", dateMillis = System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000, remark = "Cinema"),
    Expense(amount = 9.40, currency = Currency.USD, category = "Food", dateMillis = System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000),
    Expense(amount = 30.00, currency = Currency.USD, category = "Education", dateMillis = System.currentTimeMillis() - 1L * 24 * 60 * 60 * 1000, remark = "Books"),
    Expense(amount = 5.00, currency = Currency.USD, category = "Gasoline", dateMillis = System.currentTimeMillis(), remark = "Today's gas")
)