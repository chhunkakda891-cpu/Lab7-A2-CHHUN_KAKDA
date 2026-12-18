
package com.example.lab3.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

object NetworkModule {

    // Keep the same database GUID for Labs 6–8.
    const val DB_NAME = "8c3d7a91-6f24-4e8b-9a52-1d7c0f6b3e45"

    private const val BASE_URL =
        "https://expense-tracker-db.vercel.app/"

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = true
    }

    // Log HTTP requests and responses in Logcat.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Configure OkHttp.
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(Interceptor { chain ->

            val request = chain.request()
                .newBuilder()
                .header("X-DB-NAME", DB_NAME)
                .build()

            chain.proceed(request)
        })
        .build()

    // Configure Retrofit.
    val api: ExpenseApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
            .create(ExpenseApi::class.java)
    }
}
