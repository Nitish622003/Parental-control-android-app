# Bedtime / Schedule Mode Implementation Plan

This plan outlines the steps to introduce a Bedtime/Schedule feature, automatically blocking the device during specific hours (e.g., 9:00 PM to 7:00 AM) based on parent-defined rules.

## Proposed Changes

### 1. Data Layer (Firestore)
Define the data structure for a bedtime schedule and add Firestore sync.
#### [MODIFY] `FirestoreManager.kt`
- Create a data class `BedtimeSchedule(val isEnabled: Boolean, val startHour: Int, val startMinute: Int, val endHour: Int, val endMinute: Int)`.
- Create `updateBedtimeSchedule(familyId: String, schedule: BedtimeSchedule)` to save the schedule.
- Create `getBedtimeScheduleFlow(familyId: String): Flow<BedtimeSchedule?>` to listen for changes.

### 2. Child Monitoring Service
Update the accessibility service to enforce the bedtime schedule.
#### [MODIFY] `AppMonitorService.kt`
- Collect `bedtimeSchedule` from Firestore.
- Add a helper function `isCurrentlyBedtime(schedule: BedtimeSchedule): Boolean` that compares the current device time against the start/end times (handling overnight wrapping).
- Update the 1-minute looping coroutine: If `isCurrentlyBedtime()` is true, block the device (unless the app is in `alwaysAllowedApps`).
- Update `onAccessibilityEvent`: Enforce the bedtime block immediately upon launch.

### 3. Parent Dashboard
Add UI controls for parents to configure the bedtime schedule.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `bedtimeSchedule` state.
- Add a new `ElevatedCard` for "Bedtime Schedule".
- Include a `Switch` to toggle the schedule on/off.
- Display the default start and end times.