# Multi-Lingual Support & Pro Tier Architecture Implementation Plan

This plan details the implementation of internationalization (multi-lingual support) and a Pro/Free Tier monetization architecture with a 14-day free trial.

## Proposed Changes

### 1. Multi-Lingual Support (Localization)
Move hardcoded strings to XML resources and add translation support.
#### [MODIFY] `res/values/strings.xml`
- Populate `strings.xml` with strings for all UI screens (`RoleSelectionScreen`, `ParentDashboardScreen`, `ChildSetupScreen`, `LocationTrackerScreen`).
#### [NEW] `res/values-es/strings.xml` (Spanish) & `res/values-hi/strings.xml` (Hindi)
- Add translated string resources for Spanish and Hindi.
#### [MODIFY] `RoleSelectionScreen.kt`, `ParentDashboardScreen.kt`, `ChildSetupScreen.kt`, `LocationTrackerScreen.kt`
- Replace hardcoded string literals with `stringResource(R.string.x)`.
- Add an in-app language picker dropdown (English, Spanish, Hindi) in the top app bar to allow manual locale switching at runtime.

### 2. Pro/Premium Tier Data Layer (Firestore)
Define tier structures and automatic 14-day trial initialization.
#### [MODIFY] `FirestoreManager.kt`
- Add data class `UserSubscription(val tier: String, val trialEndTimestamp: Long)` (tiers: `"FREE"`, `"PRO_TRIAL"`, `"PRO"`).
- Create `getSubscriptionStatusFlow(familyId: String): Flow<UserSubscription>`
- Create `initializeOrGetSubscription(familyId: String): UserSubscription` (automatically assigns a 14-day `"PRO_TRIAL"` for new signups).
- Create `upgradeToPro(familyId: String)` to simulate upgrading to the Paid tier.

### 3. Pro Tier Gating on Parent Dashboard
Show Pro badges, trial countdown banners, and gate advanced features.
#### [MODIFY] `ParentDashboardScreen.kt`
- Display a "PRO Trial: X days remaining" banner at the top of the dashboard.
- Provide a "Upgrade to Pro" button.
- Enforce Free Tier restrictions when Pro/Trial is inactive:
  - Max 3 blocked apps.
  - Max 3 blocked websites.
  - Show "👑 PRO" badges on advanced feature cards: Location Map, Bedtime Schedule, YouTube Keyword Filtering, Call/SMS Logs, App-Specific Limits, and Instant Remote Lock.

### 4. Pro Tier Enforcement on Child Device
Enforce free tier limits on the child's monitoring service.
#### [MODIFY] `AppMonitorService.kt`
- Collect `getSubscriptionStatusFlow(familyId)`.
- If on Free tier and trial has expired:
  - Only enforce global screen time limit and first 3 blocked apps/websites.
  - Ignore Bedtime schedules, YouTube keywords, and App-specific limits.
  - Keep Panic/SOS button functioning (always free for safety).