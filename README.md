# Daily Discipline – Habit & Routine Tracker

A complete, offline-first native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room Database**, **DataStore Preferences**, **AlarmManager**, and **WorkManager**.

## Features Implemented

### 1. Design & UI
- Modern, minimalistic dark charcoal theme (deep navy `#0B1020`, purple `#8B5CF6`, green `#10B981`) and crisp light theme, plus System default option.
- Smooth animated circular progress rings, animated weekly bar charts, 30-day trend area chart, and interactive transitions.
- Adaptive launcher icon and custom monochrome notification vector icon.
- Edge-to-edge responsive layout with a 5-tab bottom navigation bar: **Home**, **Habits**, **Routine**, **Progress**, and **Profile**.

### 2. Home Dashboard
- Dynamic time-of-day greeting (`Good Morning!`, `Good Afternoon!`, `Good Evening!`, `Good Night!`) with user name and current date/day.
- Hero progress card displaying daily completion percentage ring, completed vs total count, remaining count, and longest streak.
- Current streak badge.
- Daily motivational quote card (tap to cycle through curated quotes).
- Quick access cards to **Daily Journal** and **Personal Goals**.
- Interactive Today's Habits list with icon, scheduled time, reminder indicator, streak count, **Skip** button, and instant animated completion toggle.
- Upcoming Routine timeline preview with live "Happening now" indicator.
- Quick Add Habit FAB.

### 3. Daily Habit Tracker (`Habits` tab)
- Full CRUD: Create, Edit, Delete (with confirmation), Activate/Pause, Complete, Skip, and view individual Habit History.
- Search bar plus status (`All`, `Active`, `Paused`) and Category filter chips.
- Full habit editor bottom sheet: name, description, icon picker (26 icons), accent color picker, category, frequency (`Daily`, `Weekdays`, `Weekends`, `Custom Days`), target time picker, start date picker, reminder toggle & time picker, and active status.
- Individual Habit History sheet showing current streak, best streak, success rate, completed/skipped/missed totals, and an interactive 28-day completion grid.
- Pre-populated with all 10 default habits:
  1. Wake Up Early (04:30 AM)
  2. Morning Meditation (05:00 AM)
  3. Naam Jap (05:15 AM)
  4. Exercise (05:30 AM)
  5. Reading Books (06:00 AM)
  6. Drink Water (07:30 AM)
  7. Study / Learn New Skills (08:00 AM)
  8. Work on Personal Goals (02:00 PM)
  9. Avoid Social Media (08:30 PM)
  10. Sleep on Time (09:30 PM)

### 4. Daily Routine Planner (`Routine` tab)
- Vertical chronological timeline view with time badges, durations, status dots, connector lines, progress bar, and live "Active now" highlighting.
- Full CRUD for routine activities, time pickers, duration chips, icon & category selection, individual reminder toggles, daily completion check-off persisted in Room, and option to reset to the default template.
- Pre-populated with all 15 default blocks from `04:30 AM – Wake Up` through `09:30 PM – Sleep`.

### 5. Reminder & Notification System
- Three notification channel groups (**Habit Reminders**, **Routine Reminders**, **Wake-Up & Bedtime**) with **Default**, **Gentle Alarm**, and **Silent** sound variants plus vibration toggle.
- Runtime `POST_NOTIFICATIONS` permission flow (Android 13+) and exact alarm permission shortcut (Android 12+).
- `AlarmManager` scheduling (`setExactAndAllowWhileIdle` with graceful `setAndAllowWhileIdle` fallback) that works when the app is closed.
- Rich notification actions: **Mark Done** (updates Room DB directly via `NotificationActionReceiver`) and **Snooze 10m**.
- `BootReceiver` handles `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, and `TIMEZONE_CHANGED`.
- `WorkManager` periodic safety net (`DailyRescheduleWorker`) keeps alarms synced every 12 hours.
- **Test Alert** button in Settings for instant verification.

### 6. Progress, Calendar & Reports (`Progress` tab)
- **Overview**: Current streak, longest streak, total completed all-time, weekly %, animated Weekly Bar Chart, 30-day Monthly Trend chart, and Habit-wise success rate list.
- **Calendar**: Interactive monthly grid honoring your Start-of-Week setting (`Monday`/`Sunday`), color-coded Completed / Partial / Missed / Future states, and tap-any-date breakdown with inline toggling for past days.
- **Reports**: Overall Consistency Score gauge (blends 30-day avg, weekly avg, and streak bonus), week-over-week comparison, Best-Performing Habit, Needs Most Attention (most missed), and Performance by Category breakdown.

### 7. Journal & Daily Reflection
- Accessible from both Home Dashboard and Profile.
- Date selector to write/edit today's or any past date's reflection.
- 5-level Mood selector (`Great`, `Good`, `Okay`, `Low`, `Tough`).
- All 5 reflection prompts:
  - What did I accomplish today?
  - What did I learn today?
  - What mistakes did I make?
  - What should I improve tomorrow?
  - How was my day?
- Full local persistence and scrollable entry history with edit & delete.

### 8. Personal Goals
- Accessible from both Home Dashboard and Profile.
- Create, Edit, Delete goals with title, description, category, target, current value, unit, and accent color.
- Interactive `Log +1` / `-1` buttons, progress bars, percentage, days remaining, and Achieved badge.
- Pre-populated with 5 starter goals (30-day discipline, wake up early 30 days, 100 days meditation, learn a new skill, improve physical fitness).

### 9. Profile & Settings (`Profile` tab)
- Editable user name & motto card with quick stats.
- Dark / Light / System theme switcher.
- Full notification preferences & permission status card.
- Start-of-week setting (Monday / Sunday).
- Custom daily reset time (properly shifts logical "today" for late-night routines).
- Full JSON **Backup & Restore** via Android Storage Access Framework (no extra storage permissions needed).
- **Reset App Data** (restore defaults or start blank).
- About App dialog.

### 10. Offline Local Persistence
- Room SQLite database (`daily_discipline.db`) with foreign keys (`ON DELETE CASCADE`) and unique composite indices on `(habitId, date)`, `(routineItemId, date)`, and `journal_entries(date)` to guarantee zero duplicate completion records.
- DataStore Preferences for settings.
- Timezone-aware logical date helper (`DateUtils.getLogicalToday`).

## Project Structure

```text
DailyDiscipline/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/ (strings, colors, themes, adaptive icon, notification icon)
        │   └── java/com/dailydiscipline/app/
        │       ├── DailyDisciplineApp.kt
        │       ├── MainActivity.kt
        │       ├── data/
        │       │   ├── local/ (DailyDisciplineDatabase, Entities, Daos, DefaultDataProvider)
        │       │   ├── preferences/ (UserPreferences.kt)
        │       │   ├── backup/ (BackupManager.kt)
        │       │   └── repository/ (DisciplineRepository.kt)
        │       ├── domain/
        │       │   ├── model/ (Enums.kt)
        │       │   └── analytics/ (StatsCalculator.kt)
        │       ├── notifications/ (NotificationChannels, ReminderScheduler, Receivers, Worker)
        │       ├── util/ (DateUtils.kt, QuotesProvider.kt)
        │       └── ui/
        │           ├── MainViewModel.kt
        │           ├── DailyDisciplineRoot.kt
        │           ├── theme/ (Theme.kt)
        │           ├── components/ (CommonComponents.kt, IconRegistry.kt)
        │           └── screens/ (Home, Habits, Routine, Progress, Journal, Goals, ProfileSettings)
        └── test/java/com/dailydiscipline/app/
            └── DailyDisciplineUnitTest.kt
```

## Build & Run Instructions

### Requirements
- Android Studio Ladybug (2024.2+) or newer, **or** JDK 17/21 + Android SDK 35 + Gradle 8.8
- Internet access on the build machine to download Android Gradle Plugin, Compose, Room, DataStore, and WorkManager dependencies from `dl.google.com`, `repo.maven.apache.org`, and `plugins.gradle.org`.

### Build Debug APK & Run Unit Tests
```bash
cd DailyDiscipline
gradle testDebugUnitTest assembleDebug
```
The compiled APK will be generated at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Install on Device / Emulator
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Open in Android Studio
1. Open `/home/antigravity/DailyDiscipline` (or copy the folder to your machine).
2. Let Gradle sync.
3. Run **Build → Build Bundle(s) / APK(s) → Build APK(s)** or click **Run**.

## Verification Notes
- Android resources, adaptive launcher icons, monochrome notification vector, `strings.xml`, `colors.xml`, `themes.xml`, and `AndroidManifest.xml` were compiled and linked with `aapt2` against `android-35/android.jar` cleanly.
- All 32 Kotlin source and test files passed static brace/parenthesis/bracket balance checks.
- **Note on APK & Gradle test execution in this sandbox:** Outbound internet access to `dl.google.com` / Maven Central / Gradle Plugin Portal is unavailable in this remote container, and no local Maven cache is preinstalled, so `gradle testDebugUnitTest assembleDebug` could not fetch AGP `8.6.1` or Compose/Room dependencies here. Run the command above in an environment with access to Google Maven and Maven Central to execute the JUnit suite and produce `app-debug.apk`.
