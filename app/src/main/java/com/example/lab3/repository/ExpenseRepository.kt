package com.example.lab3.repository

import com.example.lab3.data.Expense
import com.example.lab3.data.local.ExpenseDao
import com.example.lab3.data.local.toEntity
import com.example.lab3.data.local.toExpense
import com.example.lab3.network.ExpenseApi
import com.example.lab3.network.toDto
import com.example.lab3.network.toExpense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepository(
    private val api: ExpenseApi,
    private val dao: ExpenseDao
) {
    // The screens only ever see what is in Room.
    val expenses: Flow<List<Expense>> =
        dao.observeAll().map { list -> list.map { it.toExpense() } }

    // If the API call throws, Room is never touched.
    suspend fun refresh() {
        val remote = api.getExpenses().map { it.toExpense() }
        dao.replaceAll(remote.map { it.toEntity() })
    }

    // For every change: the API first, then only that one row in Room.
    suspend fun add(expense: Expense) {
        check(api.createExpense(expense.toDto()).isSuccessful) { "Could not add expense" }
        dao.upsert(expense.toEntity())
    }

    suspend fun update(expense: Expense) {
        check(api.updateExpense(expense.id, expense.toDto()).isSuccessful) { "Could not update expense" }
        dao.upsert(expense.toEntity())
    }

    suspend fun delete(id: String) {
        check(api.deleteExpense(id).isSuccessful) { "Could not delete expense" }
        dao.deleteById(id)
    }
}
