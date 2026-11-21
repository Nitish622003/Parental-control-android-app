# Vehicle Speed & Driving Safety Alert System Implementation Plan

This plan details how to calculate the child's movement speed using GPS location updates, enforce a parent-defined max speed threshold (in km/h or mph), and log high-speed alerts when the child travels in a fast-moving vehicle.

## Proposed Changes

### 1. Data Layer (Firestore Speed Rules & Alerts)
Store speed thresholds and speeding alert logs.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateMaxSpeedLimit(familyId: String, speedLimitKmH: Int)`.
- Create `getMaxSpeedLimitFlow(familyId: String): Flow<Int>`.
- Create `logSpeedAlert(familyId: String, currentSpeedKmH: Int, speedLimitKmH: Int)`.
- Update `updateLocation` & `getLocationFlow` to include `speedKmH`.

### 2. Child Foreground Location Service (Speed Calculation & Enforcement)
Calculate movement speed in real-time.
#### [MODIFY] `LocationService.kt`
- Collect `getMaxSpeedLimitFlow`.
- In `onLocationResult`: Extract location speed (`location.speed * 3.6f` to convert m/s to km/h).
- Push `speedKmH` alongside coordinates to Firestore.
- If `currentSpeedKmH > maxSpeedLimitKmH` and speed limit is active, invoke `logSpeedAlert()`.

### 3. Parent Dashboard UI (Speedometer & Speed Limit Controls)
Display live speed meter, speed threshold slider, and speeding alert feed.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getMaxSpeedLimitFlow`.
- Add a "Vehicle Speed & Driving Safety" Card (tagged with `👑 PRO` badge if on Free plan).
- Slider to configure maximum allowed speed (range 30 km/h to 140 km/h).

#### [MODIFY] `LocationTrackerScreen.kt`
- Display live movement speed snippet on the child's location marker.