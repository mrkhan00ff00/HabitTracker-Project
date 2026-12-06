# Habit Tracker — Native Android Application (Java + XML)

## Overview
A complete, native Android Studio application built in **Java** and **XML** following the approved dark-navy, electric-purple, and turquoise/cyan visual design.

## Implemented Screens
1. **Splash Screen** (`SplashActivity`) — Animated target-and-arrow logo, Habit Tracker title with cyan accent, tagline, wave backdrops, and animated cyan loading progress bar.
2. **Authentication Suite** (`LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, `ResetPasswordActivity`) — Local SQLite authentication with SHA-256 password hashing, input validation, password visibility toggles, and local 6-digit reset verification flow. Demo account: `demo` / `demo123`.
3. **Home Dashboard** (`MainActivity`) — Green leaf logo, Navigation Drawer, Options Menu, Today's Progress purple gradient card with golden trophy & dynamic completion percentage, 3 metric cards (Day Streak, Total Days, Avg. Progress), 3-tab `TabLayout` + `ViewPager2` (`Daily Habits`, `Weekly Habits`, `Completed Habits`), `RecyclerView` with Context Menu & Popup Menu, `+ Add Habit` CTA, and 4-item bottom navigation.
4. **Add / Edit Habit** (`AddEditHabitActivity`) — Target-and-arrow hero, Habit Name & Description inputs, 4 selectable Category cards (`Health`, `Study`, `Mindset`, `Other`), Goal selector, purple Reminder switch with `TimePickerDialog`, and `AlarmManager` notification scheduling.
5. **Calendar** (`CalendarActivity`) — Interactive monthly `GridLayoutManager(7)` calendar, previous/next month arrows, completion indicator dots, purple selected-date circle, and date-specific completion list.
6. **Statistics** (`StatisticsActivity`) — `Week | Month | Year` segmented tabs, animated custom `CircularProgressRingView`, Done/Missed/Total breakdown, and habit-by-habit progress bars.
7. **Habit Details** (`HabitDetailsActivity`) — Habit hero card, Streak / Total Done / Success Rate cards, 14-day Activity History list, Mark as Done toggle, Edit/Delete actions, and Share sheet.
8. **Settings, Profile & About** (`SettingsActivity`, `ProfileActivity`, `AboutActivity`) — Profile card, Dark Mode toggle, Notifications toggle, Local SQLite Backup & Restore, Reset Progress, About App, Privacy Policy, and pink Logout button.

## Architecture & Packages
- `activities/` — All 13 Android `AppCompatActivity` classes
- `adapters/` — `HabitAdapter`, `HabitTabsPagerAdapter`, `CalendarAdapter`, `HabitStatAdapter`, `ActivityHistoryAdapter`
- `fragments/` — `HabitListFragment`
- `models/` — `User`, `Habit`, `HabitCompletion`, `HabitHistoryItem`, `HabitStatItem`, `CalendarDay`
- `database/` — `HabitDatabaseHelper` (`USERS`, `HABITS`, `HABIT_COMPLETIONS`, `SETTINGS` tables with foreign keys & `UNIQUE(habit_id, completion_date)`)
- `repositories/` — `UserRepository`, `HabitRepository`
- `managers/` — `SessionManager`, `ReminderManager`, `ThemeManager`, `BackupManager`
- `utilities/` — `PasswordUtils`, `DateUtils`, `HabitConstants`, `BottomNavHelper`, `NotificationHelper`, `ReminderReceiver`, `BootReceiver`
- `views/` — `CircularProgressRingView`

## Opening & Running in Android Studio
1. Extract the ZIP archive to a folder.
2. Open **Android Studio** → **Open** → select the extracted `HabitTracker` folder.
3. Let Android Studio sync Gradle (uses Android Gradle Plugin `8.2.2`, Gradle `8.2`, `compileSdk 34`, `minSdk 26`, Java `17`).
4. Run on an Android 8.0+ (API 26+) emulator or physical device.

> Note: This project was authored and packaged in a Node.js web environment without an installed Android SDK/JDK; run Gradle sync and `assembleDebug` in Android Studio upon extraction.
