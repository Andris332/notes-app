# MyAndroidApp

Minimal Android Studio-compatible project (Java).

How to open and run:

1. Open Android Studio.
2. Choose "Open" and select the project folder `MyAndroidApp`.
3. Let Android Studio sync Gradle. If it asks to install SDK/Gradle components, follow prompts.
4. Run on an emulator or connected device.

Notes:
- This is a minimal Java-based app. If you prefer Kotlin, I can convert it.
- If you want the Gradle wrapper included, I can add it so CI/CLI builds work without extra setup.

Added: To-Do Notes app features

- Room DB with `tasks` table: fields `id, title, details, dueAt, completed, photoPath, synced`.
- Activities: `TaskListActivity` (list) and `TaskEditActivity` (create/edit).
- Reminder: `ReminderReceiver` scheduled with `AlarmManager` for `dueAt`.
- When marking completed the app POSTs JSON to `https://httpbin.org/post` and shows a short response toast.
- Photo attachment via system picker saved as URI string in DB and previewed in the list.

Recorded POST example (successful) using `curl`:

```bash
curl -X POST https://httpbin.org/post -H "Content-Type: application/json" -d '{"taskId":1,"completedAt":"1673625600000","userNotes":"Done"}'
```

Sample httpbin response contains a `json` object echoing your payload; the app shows a short confirmation when it receives the response.

Open the project in Android Studio and let Gradle sync. If you want the Gradle wrapper added, tell me and I'll include it.
