package com.example.lab3.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.lab3.data.Currency
import com.example.lab3.data.Expense

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val dateMillis: Long,
    val remark: String
)

fun ExpenseEntity.toExpense() =
    Expense(id, amount, Currency.valueOf(currency), category, dateMillis, remark)

fun Expense.toEntity() =
    ExpenseEntity(id, amount, currency.name, category, dateMillis, remark)
