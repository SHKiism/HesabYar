# Bilingual Support & Localized Seeding Walkthrough

We have successfully implemented full bilingual support (English/Persian) and localized database seeding in **HesabYar**.

## Changes Made

### 1. Localization Infrastructure
- **Resources:**
    - Created/Updated [strings.xml (English)](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/res/values/strings.xml) with all app strings.
    - Created [strings.xml (Persian)](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/res/values-fa/strings.xml) with complete translations.
- **UI Refactoring:** Replaced all hardcoded strings with `stringResource()` in:
    - `MainScaffold.kt`
    - `DashboardScreen.kt`
    - `HistoryScreen.kt`
    - `StatsScreen.kt`
    - `ProfileScreen.kt`
    - `LoginScreen.kt`
    - `SignUpScreen.kt`
    - `SettingsScreen.kt`
    - `AddTransactionScreen.kt`
    - `TransactionDetailScreen.kt`

### 2. Localized Database Seeding
- **Smart Seeding:** Updated [DatabaseModule.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/di/DatabaseModule.kt) to use a `RoomDatabase.Callback`.
- **Context-Aware:** The seeding logic now fetches localized category names from resources using the `ApplicationContext`. This ensures that if a user's phone is in Persian during the first launch, categories like "Food" will be stored as "خوراک" in the database.

### 3. App Architecture Cleanup
- **Room Builder:** Moved the Room database builder logic into Hilt's `DatabaseModule` for better consistency.
- **AppDatabase:** Cleaned up [AppDatabase.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/data/local/database/AppDatabase.kt) by removing the manual singleton implementation.

## Verification Results

### Build Success
- The project compiles successfully with `./gradlew assembleDebug`.

### RTL Support
- Since the app uses Material 3 and standard Compose components, RTL layout mirroring for Persian is handled automatically by the Android system.

## Manual Verification Steps
> [!TIP]
> To see the changes in action:
> 1. **Uninstall** the current app (to trigger database creation).
> 2. Set your device language to **Persian (فارسی)**.
> 3. Install and launch the app.
> 4. Verify that the UI is in Persian and the default categories are also in Persian.
> 5. Repeat the process for **English** to verify the alternative.

render_diffs(file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/di/DatabaseModule.kt)
render_diffs(file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/res/values-fa/strings.xml)
