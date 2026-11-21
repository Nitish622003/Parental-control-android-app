# Child Device Health, Battery & Live Activity Status Implementation Plan

This plan details how to monitor and report the child's live battery level, charging status, network connection type (Wi-Fi vs Cellular), screen state (ON vs OFF), active app name, and "Last Active" timestamp to the Parent Dashboard.

## Proposed Changes

### 1. Data Layer (Firestore Device Health & Activity Model)
Define data structures to store device health and live usage status.
#### [MODIFY] `FirestoreManager.kt`
- Create data class `DeviceHealth(val batteryLevel: Int = 100, val isCharging: Boolean = false, val connectionType: String = "Wi-Fi", val isScreenOn: Boolean = true, val activeAppName: String = "", val lastActiveTimestamp: Long = System.currentTimeMillis())`.
- Create `updateDeviceHealth(familyId: String, health: DeviceHealth)` to update `family_rules/{familyId}/device/health`.
- Create `getDeviceHealthFlow(familyId: String): Flow<DeviceHealth?>`.

### 2. Child App Service (Battery, Network & Active Screen Monitor)
Track battery, connection, screen state (ON/OFF), and active app.
#### [MODIFY] `AppMonitorService.kt`
- Register a dynamic `BroadcastReceiver` for `Intent.ACTION_BATTERY_CHANGED`, `Intent.ACTION_SCREEN_ON`, and `Intent.ACTION_SCREEN_OFF`.
- Read battery percentage, charging state, connection type (Wi-Fi vs Mobile Data), and screen ON/OFF status.
- In `onAccessibilityEvent` (when child opens/uses an app), update `lastActiveTimestamp` and `activeAppName`.
- Periodically sync `DeviceHealth` to Firestore.

### 3. Parent Dashboard UI (Health & Active Status Widget)
Display battery gauge, charging badge, network status, active app status, and "Last Active" time.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getDeviceHealthFlow`.
- Add a new "Device Health & Activity Status" Card at the top of the Parent Dashboard.
- **Activity Status Badge:**
  - 🟢 **"Currently Active"** (Using *App Name* - 5s ago) if screen is ON.
  - 💤 **"Idle / Screen OFF"** (*"Last active 15 mins ago"*) if screen is OFF or locked.
- **Battery & Network Gauge:** Color-coded battery meter, charging bolt ⚡, connection status ("Wi-Fi" vs "Mobile Data"), and low battery warning alert (*"⚠️ Low Battery Warning: Child's battery is at X%"*).