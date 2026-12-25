package com.example.lab3.export

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import com.example.lab3.data.Expense
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FILE_NAME = "expenses-kakda.csv"

// Quote a value so commas, quotes and new lines stay in one column.
private fun cell(value: String) = "\"" + value.replace("\"", "\"\"") + "\""

private fun buildCsv(expenses: List<Expense>): String {
    val date = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val lines = expenses.map {
        listOf(
            date.format(Date(it.dateMillis)),
            cell(it.category),
            it.amount.toString(),
            it.currency.name,
            cell(it.remark)
        ).joinToString(",")
    }
    // The first character helps Excel read Khmer text.
    return "\uFEFF" + (listOf("date,category,amount,currency,remark") + lines).joinToString("\n")
}

/** Returns the name of the copy in Downloads. */
fun exportCsv(context: Context, expenses: List<Expense>): String {
    // 1. The app's private storage
    val file = File(context.filesDir, FILE_NAME)
    file.writeText(buildCsv(expenses))

    // 2. A copy in Downloads. No permission is needed on Android 10+.
    val resolver = context.contentResolver

    // Remove this app's previous export so the name stays the same.
    resolver.delete(
        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
        "${MediaStore.Downloads.DISPLAY_NAME} = ?",
        arrayOf(FILE_NAME)
    )
    val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME)
        put(MediaStore.Downloads.MIME_TYPE, "text/csv")
        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.Downloads.IS_PENDING, 1)
    }
    val uri = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)) {
        "Could not create the file in Downloads"
    }
    try {
        checkNotNull(resolver.openOutputStream(uri)).use { output ->
            file.inputStream().use { it.copyTo(output) }
        }
        resolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        throw e
    }

    // Android adds (1), (2) ... if the name is taken, so read the real name.
    return resolver.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null)
        ?.use { if (it.moveToFirst()) it.getString(0) else null }
        ?: FILE_NAME
}
