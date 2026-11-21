# Location Tracking & Geofencing Implementation Plan

This plan details the steps to add real-time location tracking and geofencing capabilities to the parental control app.

## Proposed Changes

### 1. Build & Dependencies
Add required Google Play Services for location and maps.
#### [MODIFY] `build.gradle.kts`
- Add `play-services-location` for tracking and geofencing.
- Add `play-services-maps` and `maps-compose` for the Parent Dashboard map UI.

### 2. Permissions & Manifest Updates
Declare necessary permissions and register new services/receivers.
#### [MODIFY] `AndroidManifest.xml`
- Add `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`, and `ACCESS_BACKGROUND_LOCATION`.
- Add `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_LOCATION` permissions.
- Register `LocationService` (foreground service) and `GeofenceBroadcastReceiver`.
- Add `<meta-data>` for the Google Maps API Key.

### 3. Data Layer (Firestore)
Update the Firestore manager to handle coordinates and geofences.
#### [MODIFY] `FirestoreManager.kt`
- Add functions to push real-time location (`updateLocation`).
- Add functions to sync Geofences (`updateGeofences`, `getGeofencesFlow`).
- Add function to log geofence alerts.

### 4. Child App (Location & Geofencing)
Components running on the child's device to gather location data.
#### [NEW] `LocationService.kt`
- A foreground service using `FusedLocationProviderClient` to get location updates every few minutes and push them to Firestore.
#### [NEW] `GeofenceBroadcastReceiver.kt`
- Receives `GEOFENCE_TRANSITION_ENTER` and `GEOFENCE_TRANSITION_EXIT` intents and logs events to Firestore.
#### [NEW] `GeofenceManager.kt`
- Wrapper around `GeofencingClient` to add/remove monitored regions based on Firestore rules.

### 5. Parent Dashboard (Map UI)
Components for the parent to view location and set geofences.
#### [NEW] `LocationTrackerScreen.kt`
- Uses `GoogleMap` from Compose to show a marker at the child's current location.
- Allows long-pressing the map to define a new 100m Geofence boundary.
#### [MODIFY] `ParentDashboardScreen.kt` & `MainActivity.kt`
- Add a navigation button to open the new `LocationTrackerScreen`.

### 6. Onboarding Updates
Ensure the child grants the necessary permissions.
#### [MODIFY] `ChildSetupScreen.kt`
- Add permission requests for Location and Background Location.