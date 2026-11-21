# Application Architecture, Navigation & UI/UX Modernization Plan

This plan details a comprehensive architectural refactoring to convert the monolithic single-page dashboard into a modular, beautifully styled, multi-tab Jetpack Compose navigation system with seamless role switching, device admin deactivation safety, and polished Material 3 design.

## Proposed Changes

### 1. Navigation & Tab Architecture (Parent Dashboard)
Replace the monolithic single-column list with a modern 5-Tab Material 3 `NavigationBar` & `NavigationBarItem` layout.
#### [MODIFY] `ParentDashboardScreen.kt`
- Created a 5-Tab Navigation Bar:
  - 🏠 **Tab 1: Overview** (Logged-In Profile, Live Active Status, Device Health/Battery Gauge, Instant Remote Lock, Screen Time Allowance).
  - 🛡️ **Tab 2: Protection Rules** (App Blocker, Category Limits, Whitelist, Chrome Web Filtering, Forced SafeSearch, YouTube Filtering, Bedtime Schedule, Focus Mode).
  - 📍 **Tab 3: Location & Safety** (View Live Map Button, Geofencing, Driving Speed Alerts, SOS Alerts Feed).
  - 📹 **Tab 4: Live Surveillance** (Remote Screen Streaming / Quick Snapshots, Ambient Audio Check-In, Call & SMS Logs, Trusted Contacts & Call Blocker, Anti-Bullying Feed).
  - 📊 **Tab 5: Analytics & Chores** (Multi-Range Charts 5d-60m, PDF/CSV Report Exporters, Chores Rewards, Parent Security PIN, Sign Out & Switch Role).

### 2. Device Admin Safety & Deactivation Control (Child Screen)
Prevent developer/parent lockout by providing a PIN-guarded Device Admin deactivation option.
#### [MODIFY] `ChildSetupScreen.kt`
- Added a "Deactivate Protection & Switch Role" button guarded by the 4-digit Parent PIN.
- Allows developers and parents to safely deactivate Device Admin and return to Role Selection without getting stuck.

### 3. UI/UX Aesthetic Polish & Design Tokens
Elevate visual aesthetics to market-ready standards.
#### [MODIFY] `Color.kt` & `Theme.kt`
- Defined a soothing, modern Material 3 color palette with Teal & Indigo primary tones, elevated surface cards, rounded container shapes, and polished status badges.