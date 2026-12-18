package com.example.lab3.repository

import com.example.lab3.data.Expense
import com.example.lab3.network.ExpenseApi
import com.example.lab3.network.toDto
import com.example.lab3.network.toExpense

class ExpenseRepository(private val api: ExpenseApi) {
    suspend fun getAll(): List<Expense> = api.getExpenses().map { it.toExpense() }
    suspend fun add(expense: Expense) { check(api.createExpense(expense.toDto()).isSuccessful) { "Could not add expense" } }
    suspend fun update(expense: Expense) { check(api.updateExpense(expense.id, expense.toDto()).isSuccessful) { "Could not update expense" } }
    suspend fun delete(id: String) { check(api.deleteExpense(id).isSuccessful) { "Could not delete expense" } }
}
