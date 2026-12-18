# Lab 6 – Expense Tracker API (A2)

This project continues the Lab 4 Expense Tracker and connects it to the class Expense API.

## API configuration

- Base URL: `https://expense-tracker-db.vercel.app/`
- Database header: `X-DB-NAME`
- Database GUID used by this project: `8c3d7a91-6f24-4e8b-9a52-1d7c0f6b3e45`

The GUID is configured once in `network/NetworkModule.kt`. Use the exact same GUID in the Postman collection's `db_name` variable and keep it for Labs 6–8.

## Implemented

- Retrofit + kotlinx.serialization (`ignoreUnknownKeys = true`)
- OkHttp interceptor adds `X-DB-NAME` to every request
- Repository and ViewModel own all network work; Compose screens do not call the API
- GET, POST, PUT and DELETE `/expenses` requests
- Undo delete restores the removed expense with POST
- UUID generation for new expenses
- ISO-8601 `createdDate` timestamps with a time and UTC offset
- Dashboard loading view (D10) and error/retry view (D11)
- Lab 4 feedback: Detail navigation slides in from the right
- Lab 4 feedback: all form field values and touched flags are held in `FormUiState`
- Existing `Expense` model is unchanged

## Run

1. Open the project folder in Android Studio.
2. Allow Gradle sync and install dependencies.
3. Confirm internet access on the emulator/device.
4. Run the app. The first load retrieves the expenses associated with the GUID above.
5. In Postman, set `db_name` to the same GUID before testing the collection.

## Demo checklist

1. Open the app and show the expenses loading from the API.
2. Add an expense and show it appears in the list.
3. Edit the expense, delete it, then tap Undo.
4. Enable airplane mode and reopen/retry to show the error state; disable airplane mode and tap Retry.
5. Keep Android Studio Network Inspector visible throughout the demo.

Note: Build verification could not be completed in this environment because the Gradle distribution could not be downloaded. Open in Android Studio with internet access and run `:app:assembleDebug` to verify locally.
