# Remote Screen Streaming & Quick Screenshot Capture Implementation Plan

This plan details how to implement both **Continuous Live Screen Streaming** (1-2 FPS live video feed) and **Quick On-Demand Screenshots** on the Parent Dashboard, powered by Android's native `AccessibilityService.takeScreenshot()` API (Android 11+).

## Proposed Changes

### 1. Data Layer (Firestore Screen Streaming & Capture Controls)
Add controls for both continuous streaming and single-frame capture.
#### [MODIFY] `FirestoreManager.kt`
- Create `setLiveStreamActive(familyId: String, isActive: Boolean)`.
- Create `requestQuickScreenshot(familyId: String)`.
- Create `getLiveStreamStatusFlow(familyId: String)` and `getQuickScreenshotRequestFlow(familyId: String)`.
- Create `uploadScreenFrame(familyId: String, base64Jpeg: String)`.
- Create `getLiveStreamFrameFlow(familyId: String): Flow<Pair<String, Long>?>`.

### 2. Child App Engine (Dual-Mode Capture Engine)
Handle both single-frame requests and continuous streaming loops.
#### [MODIFY] `AppMonitorService.kt`
- Listen to `getQuickScreenshotRequestFlow`: On a single request, immediately execute `takeScreenshot()`, compress the `HardwareBuffer` to JPEG, and call `uploadScreenFrame()`.
- Listen to `getLiveStreamStatusFlow`: When `isLiveStreamingActive` is true, start a continuous coroutine loop capturing display frames every 1–2 seconds until `isLiveStreamingActive` turns false.

### 3. Parent Dashboard UI (Dual Action Screen Viewer)
Offer parents options for both quick snapshots and live video streams.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add a new "Remote Screen View & Stream" Card (tagged with `👑 PRO` badge if on Free plan).
- **Two Action Controls:**
  - **"📸 Quick Snapshot"** button -> Triggers a single instant screenshot.
  - **"🔴 Start Live Stream" / "⏹️ Stop Stream"** button -> Toggles continuous 1-2 FPS live video feed.
- **Render View:** Displays the child's screen image in real-time with an indicator badge (*"📸 Snapshot - 2s ago"* vs *"🔴 LIVE STREAM - 2 FPS"*).