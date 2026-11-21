# School & Study Focus Mode ("Classroom DND") Implementation Plan

This plan details how to implement recurring study/school hours (e.g. Monday–Friday 8:00 AM to 3:00 PM), automatically blocking games, social media, and distracting entertainment apps on the child's device during focus time.

## Proposed Changes

### 1. Data Layer (Firestore Schedule Rules)
Store focus schedules with day-of-week recurrence.
#### [MODIFY] `FirestoreManager.kt`
- Create data class `FocusSchedule(val isEnabled: Boolean = false, val startHour: Int = 8, val startMinute: Int = 0, val endHour: Int = 15, val endMinute: Int = 0, val daysOfWeek: List<Int> = listOf(2, 3, 4, 5, 6))`.
- Create `updateFocusSchedule(familyId: String, schedule: FocusSchedule)`.
- Create `getFocusScheduleFlow(familyId: String): Flow<FocusSchedule?>`.

### 2. Child Monitoring Service (Focus Enforcement)
Enforce app blocks during active focus hours.
#### [MODIFY] `AppMonitorService.kt`
- Collect `getFocusScheduleFlow`.
- Implement `isCurrentlyFocusTime()`: Evaluate current `Calendar.DAY_OF_WEEK` and current time against the focus schedule.
- When Focus Mode is active, block any launched app categorized as *Games*, *Social Media*, or *Entertainment*.

### 3. Parent Dashboard UI (Focus Schedule Builder)
Provide recurring schedule controls and day-of-week chips.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getFocusScheduleFlow`.
- Add a "School & Study Focus Mode" Card (tagged with `👑 PRO` badge if on Free plan).
- Include an ON/OFF toggle switch, day-of-week selection chips (Mon – Sun), and study hours display.