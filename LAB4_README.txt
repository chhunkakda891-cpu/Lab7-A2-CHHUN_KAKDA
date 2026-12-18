LAB 4 - Theme, Resources and State
Package: com.example.lab3

Open this folder in Android Studio and let Gradle sync.

Implemented:
- Expense model uses String UUID id and java.time.LocalDate.
- Existing 10 sample expenses retained with LocalDate conversion.
- Material 3 light/dark theme follows system setting.
- Dynamic colors enabled on Android 12+; custom teal/amber fallback.
- English strings and Khmer strings resources.
- Spacing values in dimens.xml.
- DashboardScreen receives expenses and event callbacks (stateless).
- Add expense, delete expense, undo last deletion.
- Total and category totals are calculated from the list.
- Empty-state value uses derivedStateOf.
- Log.d records add/delete actions using KakdaExpense tag.

To test Khmer, change Android device language to Khmer and reopen the app.
