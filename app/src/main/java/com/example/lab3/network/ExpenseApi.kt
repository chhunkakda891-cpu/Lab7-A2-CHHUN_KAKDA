package com.example.lab3.network

import com.example.lab3.data.Currency
import com.example.lab3.data.Expense
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.*
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Serializable
data class ExpenseDto(
    val id: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val remark: String? = null,
    val createdDate: String
)

interface ExpenseApi {
    @GET("expenses") suspend fun getExpenses(): List<ExpenseDto>
    @GET("expenses/{id}") suspend fun getExpense(@Path("id") id: String): ExpenseDto
    @POST("expenses") suspend fun createExpense(@Body expense: ExpenseDto): Response<ExpenseDto>
    @PUT("expenses/{id}") suspend fun updateExpense(@Path("id") id: String, @Body expense: ExpenseDto): Response<ExpenseDto>
    @DELETE("expenses/{id}") suspend fun deleteExpense(@Path("id") id: String): Response<Unit>
}

fun ExpenseDto.toExpense(): Expense = Expense(
    id = id,
    amount = amount,
    currency = runCatching { Currency.valueOf(currency) }.getOrDefault(Currency.KHR),
    category = category,
    dateMillis = runCatching { OffsetDateTime.parse(createdDate).toInstant().toEpochMilli() }
        .getOrElse { Instant.parse(createdDate).toEpochMilli() },
    remark = remark.orEmpty()
)

fun Expense.toDto(): ExpenseDto = ExpenseDto(
    id = id,
    amount = amount,
    currency = currency.name,
    category = category,
    remark = remark.ifBlank { null },
    createdDate = Instant.ofEpochMilli(dateMillis).atOffset(ZoneOffset.UTC).toString()
)
