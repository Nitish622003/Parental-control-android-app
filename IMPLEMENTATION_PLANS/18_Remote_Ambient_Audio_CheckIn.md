# Remote Ambient Audio Check-In Implementation Plan

This plan details how to implement an Ambient Audio Check-In feature, allowing parents to request a 10-second ambient audio recording from the child's microphone and listen to the audio snippet directly on the Parent Dashboard.

## Proposed Changes

### 1. Permissions & Manifest
Declare audio recording permissions.
#### [MODIFY] `AndroidManifest.xml`
- Add `RECORD_AUDIO` permission.

### 2. Data Layer (Firestore Audio Sync)
Add controls for triggering audio check-ins and uploading audio snippets.
#### [MODIFY] `FirestoreManager.kt`
- Create `requestAudioCheckIn(familyId: String)`.
- Create `getAudioCheckInRequestFlow(familyId: String): Flow<Long>`.
- Create `uploadAudioSnippet(familyId: String, base64M4a: String)` to write the audio recording to Firestore (`family_rules/{familyId}/device/audio_checkin`).
- Create `getAudioSnippetFlow(familyId: String): Flow<Pair<String, Long>?>`.

### 3. Child App Component (Audio Recorder)
Record 10 seconds of background audio when requested.
#### [MODIFY] `AppMonitorService.kt`
- Listen to `getAudioCheckInRequestFlow`.
- When triggered, initialize `MediaRecorder` (AAC/M4A format), record 10 seconds in the background, convert to Base64, and call `uploadAudioSnippet()`.

### 4. Child Onboarding Updates
#### [MODIFY] `ChildSetupScreen.kt`
- Add a permission request card for Microphone / Audio Recording.

### 5. Parent Dashboard UI (Audio Player)
Render the audio player and request controls.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add a "Remote Audio Check-In" Card (tagged with `👑 PRO` badge if on Free plan).
- Include a "🎙️ Request 10s Ambient Audio" button.
- When an audio snippet arrives, decode the Base64 bytes and provide a "▶️ Play Audio" button using `MediaPlayer`.