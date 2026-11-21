# Call & SMS Logging Implementation Plan

This plan details how to log incoming/outgoing calls and SMS messages on the child's device and display them on the Parent Dashboard.

## Proposed Changes

### 1. Permissions & Manifest
Declare sensitive telephony permissions.
#### [MODIFY] `AndroidManifest.xml`
- Add permissions: `READ_CALL_LOG`, `RECEIVE_SMS`, `READ_SMS`.
- Register `SmsReceiver` to listen for incoming text messages.

### 2. Data Layer (Firestore)
Add methods to write and read Call and SMS records.
#### [MODIFY] `FirestoreManager.kt`
- Create `logSms(familyId: String, sender: String, body: String, isIncoming: Boolean)`.
- Create `logCall(familyId: String, number: String, durationSec: Long, callType: String)`.
- Add `getSmsLogsFlow(familyId: String)` and `getCallLogsFlow(familyId: String)` for real-time streaming.

### 3. Child App Components (Logging Listeners)
Capture calls and messages in real-time.
#### [NEW] `SmsReceiver.kt`
- A `BroadcastReceiver` listening for `android.provider.Telephony.SMS_RECEIVED`.
#### [NEW] `CallLogObserver.kt`
- A `ContentObserver` attached to `CallLog.Calls.CONTENT_URI` registered in `LocationService`.

### 4. Child Onboarding Updates
Prompt parent to grant call/SMS permissions on the child's phone.
#### [MODIFY] `ChildSetupScreen.kt`
- Add a new permission card for "Call & SMS Access".

### 5. Parent Dashboard UI
Display call and text activity to the parent.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add a new `ElevatedCard` for "Call & SMS Logs".
- Display two sub-sections showing the latest incoming/outgoing calls and SMS messages with formatted timestamps.