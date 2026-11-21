# Context-Aware Anti-Bullying & Harassment Protection Implementation Plan

This plan details how to implement an intelligent, context-aware Anti-Bullying & Harassment Detection Engine that filters out casual friendly banter while accurately flagging targeted cyberbullying, repeated harassment, and severe threats.

## Proposed Changes

### 1. Smart Bullying Detection Algorithm Component
Create the multi-factor context & sentiment analysis engine.
#### [NEW] `BullyingDetectionEngine.kt`
- **Banter & Laughter Filter:** Detects banter softeners (`lol`, `lmao`, `haha`, `jk`, `😂`, `🤣`, `😭`). If present, lowers severity unless severe threat phrases are detected.
- **Targeted Attack Phrase Classifier:** Classifies severe non-negotiable threats (*"go die"*, *"nobody likes you"*, *"kill yourself"*, *"I will hurt you"*).
- **Insult Clustering & Frequency Evaluator:** Tracks message frequency per sender. Multiple hostile messages within a 10-minute window escalate the threat level to "Persistent Targeted Harassment".

### 2. Data Layer (Firestore Bullying Alerts & Sensitivity Rules)
#### [MODIFY] `FirestoreManager.kt`
- Create `updateBullyingSensitivity(familyId: String, sensitivity: String)` ("STRICT", "BALANCED", "SEVERE_ONLY").
- Create `getBullyingSensitivityFlow(familyId: String)` and `getBullyingAlertsFlow(familyId: String)`.
- Create `logBullyingAlert(familyId: String, alert: BullyingAlert)`.

### 3. SMS & Screen Chat Inspector Integration
Integrate the detection engine with background listeners.
#### [MODIFY] `SmsReceiver.kt`
- Pass incoming SMS text to `BullyingDetectionEngine.evaluateMessage()`.
#### [MODIFY] `AppMonitorService.kt`
- Pass on-screen chat/comment text to `BullyingDetectionEngine.evaluateMessage()`.

### 4. Parent Dashboard UI (Anti-Bullying Feed & Sensitivity Controls)
Provide a dedicated safety feed and sensitivity slider.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add an "Anti-Bullying & Harassment Protection" Card.
- **Sensitivity Selector:** Chips for `Strict` (Zero Tolerance), `Balanced` (Ignores playful banter with `lol`/`haha`), and `Severe Only` (Only alerts on threats/persistent campaigns).
- **Flagged Bullying Feed:** Displays sender, threat level (HIGH / MEDIUM), message snippet, and detected category.