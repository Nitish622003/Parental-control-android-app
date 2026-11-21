# Panic / SOS Button Implementation Plan

This plan details how to add a Panic/SOS feature to the child's app that instantly alerts the parent via an FCM push notification containing the child's current location.

## Proposed Changes

### 1. Data Layer (Firestore)
Add functionality to write an emergency alert.
#### [MODIFY] `FirestoreManager.kt`
- Create `sendSosAlert(familyId: String, lat: Double, lng: Double)` to write a new document to `family_rules/{familyId}/alerts/`.
- The document will include a special `type` field set to `"SOS"`.

### 2. Child UI Updates
Give the child a button to trigger the alert.
#### [MODIFY] `ChildSetupScreen.kt`
- Add an observer to check if the child has completed setup (i.e., `familyId` is set and permissions are granted).
- If setup is complete, hide the permission list and instead show a "Monitoring Active" status screen.
- Add a large, red "Send SOS Alert" button to this screen.
- When clicked, fetch the most recent location from the `FusedLocationProviderClient` and call `sendSosAlert()`.

### 3. Backend (Cloud Function)
Update the serverless function to distinguish between Geofence alerts and SOS alerts.
#### [MODIFY] `firebase_cloud_function.js`
- Update the `sendGeofenceAlert` function to check the payload.
- If it's a Geofence alert, keep the existing behavior.
- If it's an SOS alert (`type === "SOS"`), format a high-priority push notification saying "SOS ALERT: Your child needs help! Location: [Lat, Lng]" and push it to the parent's FCM token.