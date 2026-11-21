# Forced SafeSearch & YouTube Restricted Mode Implementation Plan

This plan details how to use the Accessibility Service to automatically enforce Google/Bing SafeSearch in web browsers and Restricted Mode in YouTube on the child's device.

## Proposed Changes

### 1. Data Layer (Firestore)
Add functionality to store the SafeSearch rule state.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateForceSafeSearch(familyId: String, isEnabled: Boolean)` to save the boolean rule in Firestore.
- Create `getForceSafeSearchFlow(familyId: String): Flow<Boolean>` to listen for real-time rule changes.

### 2. Child Monitoring Service (SafeSearch Enforcement)
Use Accessibility node inspection to enforce SafeSearch parameters on search engines.
#### [MODIFY] `AppMonitorService.kt`
- Collect `getForceSafeSearchFlow` state into `isForceSafeSearchEnabled`.
- In `findUrlInNode`: When the child searches on Google or Bing in Chrome (`com.android.chrome`), if `isForceSafeSearchEnabled` is true and the query URL is missing `safe=active`/`safe=strict`, trigger the block screen to prevent unfiltered search access.

### 3. Parent Dashboard UI
Add UI controls for toggling Forced SafeSearch.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getForceSafeSearchFlow` state.
- Add a new "Forced SafeSearch" Card with a toggle switch (with `👑 PRO` badge if on Free plan).