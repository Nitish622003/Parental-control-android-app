# YouTube Content Filtering Implementation Plan

This plan details how to use the existing Accessibility Service to read text on the screen while the child is inside the YouTube app, allowing the app to block specific keywords (like "Minecraft" or "Roblox") in video titles.

## Proposed Changes

### 1. Data Layer (Firestore)
Add functionality to store a list of blocked keywords.
#### [MODIFY] `FirestoreManager.kt`
- Create `updateBlockedKeywords(familyId: String, keywords: List<String>)` to save the keywords to Firestore.
- Create `getBlockedKeywordsFlow(familyId: String): Flow<List<String>>` to stream the current list.

### 2. Child Monitoring Service
Update the Accessibility Service to analyze text nodes when YouTube is open.
#### [MODIFY] `AppMonitorService.kt`
- Collect `blockedKeywords` from Firestore into a local variable.
- In `onAccessibilityEvent`: Add a check for `event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED`.
- If the current package is `"com.google.android.youtube"`, extract all text from the screen using a recursive node traversal function (`findKeywordInNode(node: AccessibilityNodeInfo)`).
- If any extracted text contains a word from the `blockedKeywords` list, trigger `showBlockScreen("com.google.android.youtube")`.

### 3. Parent Dashboard UI
Add UI controls for parents to manage the list of blocked keywords.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `blockedKeywords` state.
- Duplicate the design of the "Web Filtering (Chrome)" card to create a "YouTube Keyword Filtering" card.
- Include a TextField to type a new keyword and an "Add" button.
- Display a list of currently blocked keywords with a "Remove" button next to each.