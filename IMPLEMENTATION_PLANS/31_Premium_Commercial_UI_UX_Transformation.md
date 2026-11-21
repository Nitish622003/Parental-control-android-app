# Premium Commercial UI/UX & Aesthetic Transformation Plan

This plan details a complete visual overhaul to elevate the app UI from basic layout cards into a sleek, top-tier, commercial-grade product (competing with Google Family Link, Bark, and Apple Screen Time) using Material 3 Expressive design, soft gradient backdrops, hero status dashboards, and refined typography.

## Proposed Changes

### 1. Modern Color Tokens & Gradient Surfaces
Define rich, premium color gradients and surface tokens.
#### [MODIFY] `Color.kt` & `Theme.kt`
- Added premium color palette (`EmeraldPrimary`, `OceanSecondary`, `PremiumSoftBackground`).
- Defined dark and light color schemes with rounded card elevations.

### 2. Premium Role Selection & Onboarding Experience
Overhaul `RoleSelectionScreen` with a high-end consumer aesthetic.
#### [MODIFY] `MainActivity.kt`
- Upgraded `RoleCard` with `24.dp` rounded corners, circular emoji containers, and clean typography.

### 3. Hero Status Dashboard & Polished Tab Components
Re-architect `ParentDashboardScreen.kt` with premium commercial UI patterns.
#### [MODIFY] `ParentDashboardScreen.kt`
- **Hero Status Dashboard Card (Overview Tab):**
  - Live status indicator badge (*🟢 Live Protection Active*).
  - Circular Ring Canvas progress meter for daily screen time usage.
  - Floating rounded bottom navigation bar (`28.dp` corners).
- **Refined Component Cards:**
  - Standardized cards with `20.dp` rounded corners, subtle elevations, and clean spacing.

### 4. Child Setup & Dashboard Visual Polish
Upgrade the Child screen into a sleek, reassuring safety dashboard.
#### [MODIFY] `ChildSetupScreen.kt`
- Styled permission cards with `16.dp` rounded corners and clean status indicators.