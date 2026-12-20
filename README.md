# HOLD. — Notification Time-Capsule

An Android focus utility that silently intercepts and suppresses incoming notifications during deep-work sessions, storing them locally in SQLite for calm, batched review.

## Features
- **Silent Interception:** Suppresses non-ongoing alerts via `NotificationListenerService` without deleting original app messages.
- **VIP App Whitelist:** Per-app bypass rules allowing critical notifications (calls, OTPs, urgent apps) to ring through during focus mode.
- **Auto-Release Timer:** Scheduled `25m / 45m / 60m` sessions powered by `AlarmManager` and `BroadcastReceiver` that end with a single digest notification.
- **Search & Deep-Link:** Real-time SQLite filtering (`app_name`, sender, message) with tap-to-open launching into the original app.

## Tech Stack
- Java · XML · SQLite (`SQLiteOpenHelper`) · `NotificationListenerService` · `AlarmManager` · `BroadcastReceiver` · `SharedPreferences` · `RecyclerView`
