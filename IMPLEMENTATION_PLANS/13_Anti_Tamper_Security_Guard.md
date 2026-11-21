# Anti-Tamper Security & Settings Guard Implementation Plan

This plan details how to implement a **Parent PIN Lock** and an **Anti-Bypass Settings Guard** to prevent children from force-stopping the app, revoking permissions, or modifying parental control settings.

## Proposed Changes

### 1. Data Layer & Local Storage
Store and verify a secure 4-digit Parent PIN.
#### [MODIFY] `PrefsManager.kt`
- Add `saveParentPin(context: Context, pin: String)` and `getParentPin(context: Context): String?`.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateParentPin(familyId: String, pin: String)` and `getParentPinFlow(familyId: String): Flow<String?>` to sync the PIN across devices.

### 2. Settings Anti-Bypass Guard (Child Monitor)
Prevent child from accessing Android System Settings.
#### [MODIFY] `AppMonitorService.kt`
- Listen to `getParentPinFlow(familyId)`.
- In `onAccessibilityEvent`: Add a check for `packageName == "com.android.settings"`.
- Immediately trigger `showBlockScreen("com.android.settings")` whenever System Settings is launched, preventing children from revoking accessibility or usage permissions.

### 3. Parent PIN Unlock on Block Overlay
Allow parents to unlock blocked apps or system settings directly on the child device.
#### [MODIFY] `res/layout/block_screen_overlay.xml`
- Add an "Enter Parent PIN" button to the overlay layout.
#### [MODIFY] `AppMonitorService.kt`
- Handle the PIN button click on the overlay view.
- Display a System Overlay Dialog for the PIN input. If the entered PIN matches `parentPin`, temporarily remove the block screen.

### 4. Parent Dashboard UI (PIN Management)
Allow parents to set or update their 4-digit PIN.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add a new "Parent Security PIN" card.
- Allow setting/editing a 4-digit PIN that syncs to Firestore and local preferences.