# App-Specific Time Limits Implementation Plan

This plan outlines the steps to introduce per-app time limits (e.g., limiting YouTube to 30 minutes daily), allowing granular control alongside the global device limit.

## Proposed Changes

### 1. Data Layer (Firestore)
Store a map of package names to their allowed minutes.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateAppTimeLimits(familyId: String, limits: Map<String, Int>)`.
- Create `getAppTimeLimitsFlow(familyId: String): Flow<Map<String, Int>>`.

### 2. Child Monitoring Service
Update the accessibility service to enforce both the global limit and per-app limits.
#### [MODIFY] `AppMonitorService.kt`
- Collect `appTimeLimits` from Firestore into a local variable.
- In `onAccessibilityEvent` (when an app opens), check if the app's individual time limit has already been reached today. If so, block it.
- In the 1-minute looping coroutine, additionally check if the *currently open app* has just crossed its individual limit, and trigger the block screen if needed.

### 3. Parent Dashboard
Add UI controls for parents to set limits on individual apps.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `appTimeLimits` state.
- Update the `items(installedApps)` list: add a "Set Limit" button next to the Block/Unblock switch.
- Create a Compose `AlertDialog` that pops up when "Set Limit" is clicked, containing a slider to choose the specific minute allowance for that app.