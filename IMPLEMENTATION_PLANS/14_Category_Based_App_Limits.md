# Category-Based App Limits Implementation Plan

This plan details how to group installed apps into categories (Games, Social Media, Entertainment, Education) and allow parents to set a combined daily time allowance for an entire category.

## Proposed Changes

### 1. Data Layer (Firestore & AppInfo)
Classify installed apps and store category time allowances.
#### [MODIFY] `FirestoreManager.kt`
- Update `AppInfo` data class to include `category: String`.
- Create `updateCategoryTimeLimits(familyId: String, limits: Map<String, Int>)` to store allowances for "Games", "Social Media", "Entertainment", "Education".
- Create `getCategoryTimeLimitsFlow(familyId: String): Flow<Map<String, Int>>`.

### 2. App Category Auto-Classification (Child Service)
Categorize apps on the child's device using Android's `ApplicationInfo.category` API and package heuristics.
#### [MODIFY] `AppMonitorService.kt`
- Update `syncInstalledApps()`: Use `applicationInfo.category` to assign each installed app a category ("Games", "Social Media", "Entertainment", "Education", "Other").
- Collect `getCategoryTimeLimitsFlow`.
- In the usage tracking loop: Aggregate daily screen time for all apps belonging to each category.
- If the cumulative time for a category exceeds the category limit, block any app launched within that category.

### 3. Parent Dashboard UI
Add UI controls for setting category limits.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getCategoryTimeLimitsFlow` state.
- Add a new "Category Time Limits" Card with sliders for Games, Social Media, Entertainment, and Education.
- Show current combined usage vs. allowance for each category (e.g., *"Games Used: 45m / 60m"*).