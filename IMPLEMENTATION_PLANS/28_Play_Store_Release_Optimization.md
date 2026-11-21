# Play Store Release & ProGuard / R8 Build Optimization Implementation Plan

This plan details how to configure ProGuard/R8 rules, optimize release APK/AAB builds, and prepare complete Google Play Store policy declaration disclosures.

## Proposed Changes

### 1. ProGuard / R8 Optimization Rules
Keep reflection metadata for Firebase, Gson, and Compose data models.
#### [NEW] `proguard-rules.pro`
- Add keep rules for Firestore models (`AppInfo`, `GeofenceRule`, `ChoreTask`, `DeviceHealth`, `WellbeingStreak`).
- Add keep rules for Coroutines, FCM Services, and Google Maps Compose.

### 2. Gradle Release Configuration
Enable minification and resource shrinking for optimized release builds.
#### [MODIFY] `build.gradle.kts`
- Configure `buildTypes.release`:
  - `isMinifyEnabled = true`
  - `isShrinkResources = true`
  - Add ProGuard rules files (`getDefaultProguardFile("proguard-android-optimize.txt")`, `"proguard-rules.pro"`).

### 3. Google Play Store Policy Declaration Document
Document permission justifications for Google Play Store review submission.
#### [NEW] `PLAY_STORE_COMPLIANCE.md`
- Complete Google Play Policy domain disclosures for `ACCESSIBILITY_SERVICE`, `RECORD_AUDIO`, `READ_CALL_LOG`, `RECEIVE_SMS`, `READ_CONTACTS`, `ACCESS_FINE_LOCATION`, and `SYSTEM_ALERT_WINDOW`.