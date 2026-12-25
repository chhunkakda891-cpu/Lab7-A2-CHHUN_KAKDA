package com.example.lab3.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    // Room sends a new list every time the table changes.
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    // Insert a new row, or update the row with the same id.
    @Upsert
    suspend fun upsert(expense: ExpenseEntity)

    @Upsert
    suspend fun upsertAll(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()

    // Both steps happen together, or neither does.
    @Transaction
    suspend fun replaceAll(expenses: List<ExpenseEntity>) {
        deleteAll()
        upsertAll(expenses)
    }
}
