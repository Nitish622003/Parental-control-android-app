# App Install/Uninstall Alerts Implementation Plan

This plan details how to notify parents in real-time via Push Notifications whenever their child installs a new application from the Play Store or deletes an existing app.

## Proposed Changes

### 1. Data Layer (Firestore)
Add functionality to write an app-change alert.
#### [MODIFY] `FirestoreManager.kt`
- Create `sendAppChangeAlert(familyId: String, appName: String, packageName: String, isInstall: Boolean)` to write a new document to the `alerts` subcollection.
- The document includes `type: "APP_CHANGE"`.

### 2. Broadcast Receiver (Device Event Listener)
Create a background listener that Android OS wakes up when packages change.
#### [NEW] `AppChangeReceiver.kt`
- Create a `BroadcastReceiver`.
- Check if `Intent.EXTRA_REPLACING` is true (to ignore standard app updates).
- Try to resolve the human-readable `appName` using Android's `PackageManager`.
- Call `FirestoreManager.sendAppChangeAlert`.

### 3. Permissions & Manifest
Register the receiver so the OS knows to send it the intents.
#### [MODIFY] `AndroidManifest.xml`
- Register `AppChangeReceiver` with an `<intent-filter>` listening for `android.intent.action.PACKAGE_ADDED` and `android.intent.action.PACKAGE_REMOVED`.
- Set the `<data android:scheme="package" />` requirement.

### 4. Backend (Cloud Function)
Update the serverless function to format the new app change alerts.
#### [MODIFY] `firebase_cloud_function.js`
- Update the Firebase Function to handle `type === "APP_CHANGE"`.
- Format the FCM Push Notification: "App Alert 📱: Your child just [installed/uninstalled] [AppName]".