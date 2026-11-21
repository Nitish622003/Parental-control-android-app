# FCM Push Notifications Implementation Plan

This plan details how to add Firebase Cloud Messaging (FCM) so parents receive instant push notifications when their child enters or leaves a Geofence.

## Proposed Changes

### 1. App Build & Dependencies
Add the Firebase Messaging SDK.
#### [MODIFY] `build.gradle.kts`
- Add `implementation("com.google.firebase:firebase-messaging")`.

### 2. App Permissions & Manifest
#### [MODIFY] `AndroidManifest.xml`
- Add `POST_NOTIFICATIONS` permission (for Android 13+).
- Register a custom `FirebaseMessagingService` to handle incoming data payloads while the app is in the foreground.

### 3. Data Layer (Firestore)
The parent's device needs to store its FCM token in Firestore so the Cloud Function knows where to send the alert.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateParentFcmToken(familyId: String, token: String)` to save the token.

### 4. FCM Service & Token Management
Create the service to handle token refreshes and foreground notifications.
#### [NEW] `MyFirebaseMessagingService.kt`
- Override `onNewToken` to sync new tokens to Firestore.
- Override `onMessageReceived` to show a standard Android Notification if the parent has the app open.

### 5. Parent Dashboard Updates
Request permission and fetch the token on startup.
#### [MODIFY] `ParentDashboardScreen.kt`
- Use `rememberLauncherForActivityResult` to request the `POST_NOTIFICATIONS` permission.
- Fetch the FCM Token via `FirebaseMessaging.getInstance().token` and call `updateParentFcmToken`.

### 6. Cloud Function Script (Backend)
Generate the necessary backend code for deployment via the Firebase CLI.
#### [NEW] `firebase_cloud_function.js` (Root directory)
- A Node.js script that triggers when a new document is added to `family_rules/{familyId}/alerts/{alertId}`.
- It will read the `fcmToken` from the parent's document and use the Firebase Admin SDK to push the notification.