# Bilingual Support & Localized Seeding

This plan implements full bilingual (Persian/English) support across the app and ensures that default database categories are seeded with localized names.

## User Review Required

> [!IMPORTANT]
> The app will now rely on Android's localization system. Seeding will happen in the language active during the first launch.

## Proposed Changes

### 1. Resources (Localization)
Add all UI strings and category names to `strings.xml` and create the Persian translation in `values-fa/strings.xml`.

#### [NEW] [strings.xml (Persian)](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/res/values-fa/strings.xml)
#### [MODIFY] [strings.xml (English)](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/res/values/strings.xml)

---

### 2. Database Seeding
Update Hilt's `DatabaseModule` to seed categories using localized names from resources.

#### [MODIFY] [DatabaseModule.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/di/DatabaseModule.kt)
- Add `RoomDatabase.Callback`.
- Fetch localized strings for categories using the `ApplicationContext`.
- Insert default categories on database creation.

#### [MODIFY] [AppDatabase.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/data/local/database/AppDatabase.kt)
- Remove companion object `getDatabase` (cleanup).

---

### 3. UI Refactoring
Replace hardcoded strings with `stringResource()` in all Compose screens.

#### Screens to update:
- `MainScaffold.kt` (Bottom bar labels, Top bar title)
- `DashboardScreen.kt` (Balance, Stats, Quick Actions)
- `HistoryScreen.kt`
- `StatsScreen.kt`
- `ProfileScreen.kt`
- `LoginScreen.kt`
- `SignUpScreen.kt`
- `SettingsScreen.kt`
- `AddTransactionScreen.kt`
- `TransactionDetailScreen.kt`

---

### 4. RTL & Fonts (Optional but Recommended)
- Ensure layouts handle RTL correctly (default behavior for M3).
- (Optional) Suggest adding a Persian font like Vazirmatn for better UX.

## Verification Plan

### Automated Tests
- Build the app to ensure no resource ID errors.

### Manual Verification
1. **English Test:**
   - Set device language to English.
   - Install the app and verify strings are in English.
   - Verify categories are seeded in English.
2. **Persian Test:**
   - Set device language to Persian.
   - Reinstall the app and verify strings are in Persian.
   - Verify categories are seeded in Persian.
   - Verify layout direction is RTL.
