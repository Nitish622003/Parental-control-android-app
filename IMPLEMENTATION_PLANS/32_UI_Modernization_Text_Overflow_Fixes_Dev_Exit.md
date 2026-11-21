# UI Modernization, Text Overflow Prevention & Dev Exit Mode Plan

This plan details a comprehensive UI overhaul to eliminate text breaking/overflows, modernize card & typography layouts, and provide an instant 1-tap Developer Exit button on the Child screen.

## Proposed Changes

### 1. Developer Exit & Role Switcher (Child Screen)
Provide an instant, unblocked way out of Children Mode for development and testing.
#### [MODIFY] `ChildSetupScreen.kt`
- Added a prominent **"🚪 Dev Exit"** top header button at the top of `ChildSetupScreen.kt`.
- Allows 1-tap instant return to Role Selection during testing.

### 2. Text Overflow & Layout Wrapping Fixes
Prevent text clipping, line breaks, and squished UI components on all mobile screen sizes.
#### [MODIFY] `ParentDashboardScreen.kt` & `ChildSetupScreen.kt`
- Added `maxLines = 1` or `2` and `overflow = TextOverflow.Ellipsis` to all card titles, app names, URLs, keywords, and status labels.
- Wrapped all title/subtitle text blocks in `Column(modifier = Modifier.weight(1f))` to ensure trailing switches, buttons, and badges never get squished or pushed off-screen.

### 3. Sleek Modern Card & Typography Redesign
Upgrade visual hierarchy with clean Material 3 design tokens.
#### [MODIFY] `ParentDashboardScreen.kt`
- **TopAppBar:** Modernized header with clean title truncation and quick action buttons.
- **Card Containers:** Upgraded cards with `20.dp` rounded corners, subtle elevations, and clean row weights.
- **List Items & Controls:** Uniform spacing, rounded pill chips, and clean aligned toggle controls.