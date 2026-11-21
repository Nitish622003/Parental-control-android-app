# Remote Device Lock Implementation Plan

This plan details how to implement a Remote Lock feature, allowing parents to instantly lock or unlock the child's device from the Parent Dashboard in real-time.

## Proposed Changes

### 1. Data Layer (Firestore)
Add functionality to read and write the remote lock state.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateRemoteLockStatus(familyId: String, isLocked: Boolean)` to save the boolean flag in Firestore.
- Create `getRemoteLockStatusFlow(familyId: String): Flow<Boolean>` to listen for real-time lock status changes.

### 2. Child Monitoring Service
Update the accessibility service to enforce the instant lock override.
#### [MODIFY] `AppMonitorService.kt`
- Collect `getRemoteLockStatusFlow` into a variable `isRemoteLocked`.
- When `isRemoteLocked` becomes true, immediately call `showBlockScreen("REMOTE_LOCK")`.
- In `onAccessibilityEvent` and the periodic loop: if `isRemoteLocked` is true, prevent any app from unblocking.

### 3. Parent Dashboard UI
Add a remote control card for parents.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getRemoteLockStatusFlow` state.
- Add a new `ElevatedCard` titled "Instant Remote Lock".
- Include a prominent Switch / Lock Button to instantly lock or unlock the child's phone.
- Display a status indicator ("Device Unlocked" vs "🚨 Device Remotely Locked").