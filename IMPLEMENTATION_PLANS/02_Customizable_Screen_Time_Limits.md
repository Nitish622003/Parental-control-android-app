# Customizable Screen Time Limits Implementation Plan

This plan outlines the steps to replace the hardcoded 2-hour daily screen time limit with a customizable limit that parents can control from the dashboard.

## Proposed Changes

### 1. Data Layer (Firestore)
Add functionality to read and write the customizable daily limit.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateDailyLimit(familyId: String, limitMinutes: Int)` to save the limit to Firestore.
- Create `getDailyLimitFlow(familyId: String): Flow<Int>` to stream the current limit (defaulting to 120 minutes).

### 2. Child Monitoring Service
Update the service to enforce the dynamic limit instead of the hardcoded one.
#### [MODIFY] `AppMonitorService.kt`
- Launch a new coroutine to collect `firestoreManager.getDailyLimitFlow(familyId)`.
- Update the enforcement loop to use the dynamic `dailyLimitMinutes` variable.

### 3. Parent Dashboard
Update the UI so the parent can view and change the limit.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add state for `dailyLimitMinutes` collected from Firestore.
- Update the "Today's Screen Time" card to display `Total: X / Y minutes`.
- Add a Compose `Slider` to let the parent adjust the `dailyLimitMinutes` and push the update to Firestore.