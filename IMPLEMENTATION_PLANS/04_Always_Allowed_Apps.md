# Always-Allowed Apps Implementation Plan

This plan outlines the steps to add an "Always-Allowed" feature, ensuring essential apps (e.g., Phone, Messages) bypass global screen time limits.

## Proposed Changes

### 1. Data Layer (Firestore)
Store which package names are exempted.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateAlwaysAllowedApps(familyId: String, apps: List<String>)`.
- Create `getAlwaysAllowedAppsFlow(familyId: String): Flow<List<String>>`.

### 2. Child Monitoring Service
Update the accessibility service to respect the "Always-Allowed" list when enforcing limits.
#### [MODIFY] `AppMonitorService.kt`
- Collect `alwaysAllowedApps` from Firestore into a local variable.
- In the 1-minute looping coroutine: when the global `totalScreenTimeMinutes >= dailyLimitMinutes` is met, check if the `currentlyBlockedPackage` is in the `alwaysAllowedApps` list. If it is, *do not* trigger `showBlockScreen`.
- In `onAccessibilityEvent`: if the global limit is already reached, immediately block the newly opened app *unless* it is in the `alwaysAllowedApps` list.

### 3. Parent Dashboard
Add UI controls for parents to star/exempt apps.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `alwaysAllowedApps` state.
- Update the `items(installedApps)` list UI: Add a `Checkbox` to toggle the app's presence in the `alwaysAllowedApps` list.
- Show an "⭐ Always Allowed" text and disable the "Set Time Limit" button if the app is marked as exempt.