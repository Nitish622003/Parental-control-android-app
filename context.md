# Parental Guard (Family Guardian) — Comprehensive Project Context & Architecture Guide

> **Target Audience**: Any AI Agent, Developer, or Reviewer working on this codebase.  
> **Last Updated**: November 2026  
> **Status**: Active, Tested & Verified on Physical Device (`Samsung Galaxy F12 / SM-F127G`).  
> **Test Suite**: 113/113 Unit Tests Passing (`:app:testDebugUnitTest`) + 6 Instrumented UI Tests (`androidTest`).

---

## 1. Executive Summary & Project Purpose

**Parental Guard** (internally titled *Family Guardian* or *My Application*, package: `com.example.myapplication`) is a modern, enterprise-grade Android parental control and digital wellbeing ecosystem.

The application operates as a **dual-node system**:
1. **Parent Control Center (Parent Mode)**: A clean, premium dashboard where parents can monitor screen time, configure app quotas, enforce bedtime and study modes, view live GPS location & geofences, receive real-time screen stream snapshots and ambient audio check-ins, review AI cyberbullying alerts, examine telephony logs (calls & SMS), manage multi-child device fleets, assign screen-time rewarding chores, and revoke child administrative privileges remotely.
2. **Child Companion Node (Child Mode)**: An invisible, resilient background enforcement engine running on the child's device paired with an interactive **Child Companion Hub**. It enforces app blocklists, daily category/app quotas, universal multi-browser domain filtering, geofencing, and speed-limit alerts, while synchronizing device telemetry (battery, charging state, active app, Wi-Fi) with the parent in real time via Firebase Firestore.

---

## 2. Hardware & Environment Specifications

- **Physical Test Device**: Samsung Galaxy F12 (`SM-F127G`), One UI (Android 11/12).
- **Physical Screen Resolution**: $720 \times 1600$ px.
- **Viewport Dimension**: $720 \times 1459$ px (accounting for system bars).
- **Display Density**: 320 dpi ($\text{scale factor} = 2.0\text{ px per dp}$).
  - $1\text{ dp} = 2\text{ px}$.
  - Screen width in dp: $360\text{ dp}$.
  - Screen height in dp: $\sim 730\text{ dp}$.
- **Java / Kotlin Target**: Java 11 bytecode compatibility.
- **Android SDK Versions**:
  - `minSdk`: 24 (Android 7.0 Nougat)
  - `compileSdk`: 37
  - `targetSdk`: 37
- **UI Framework**: Modern Jetpack Compose using Material 3 and Compose Compiler Gradle plugin.
- **Icons**: `androidx.compose.material:material-icons-extended` (**Strict Rule: Zero raw emojis anywhere in UI**, except Unicode country flags in country badges).

---

## 3. Technology Stack & Key Dependencies

Defined in [app/build.gradle.kts](file:///D:/android_Project/app/build.gradle.kts):

| Dependency | Version / BOM | Purpose |
| :--- | :--- | :--- |
| **Compose BOM** | Platform BOM | Jetpack Compose core, UI, Foundation |
| **Material 3** | Latest BOM | M3 Surfaces, Buttons, Text, Sliders, Cards |
| **Material Icons Extended** | Latest | 2,000+ vector icons for modern UX |
| **Firebase BOM** | `33.7.0` | Cloud backend services |
| **Firebase Auth** | `33.7.0` | Email/Password & Google Sign-In with Email Verification |
| **Firebase Firestore** | `33.7.0` | Real-time bi-directional synchronization |
| **Firebase Messaging** | `33.7.0` | Push notifications and remote silent push commands |
| **Play Billing Library** | `7.1.1` (`billing-ktx`) | Production Google Play In-App Subscriptions & native checkout flow |
| **Credential Manager** | `1.3.0` | Modern OTP-less Google Sign-In authentication |
| **Play Services Location** | `21.1.0` | FusedLocationProvider & Geofencing API |
| **Play Services Maps** | `18.2.0` | Google Maps SDK for Android |
| **Maps Compose** | `4.3.0` | Declarative Google Maps composable container |
| **Lifecycle ViewModel** | `2.6.2` | Lifecycle-aware coroutine state management |
| **TensorFlow Lite API** | `2.16.1` | 16 KB & 4 KB adaptive on-device neural API interface |

---

## 4. File-by-File Architectural Breakdown

All application source code resides under `app/src/main/java/com/example/myapplication/`:

### 4.1 Entry Point, Regionalization & Authentication
- **[MainActivity.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/MainActivity.kt)**:
  - App bootstrap, runtime permission requests, and state orchestrator.
  - Modern Welcome screen ("Who will be using this device?") presenting interactive **Parent** and **Child** role cards with custom badges (`CONTROL CENTER` vs `COMPANION NODE`).
  - Top bar features in-app runtime internationalization via `LocaleHelper` and `LanguageSelectorDropdown` supporting 14 global & regional languages: English, Spanish, Hindi, Portuguese, Arabic, French, Indonesian, German, Russian, Turkish, Italian, Bengali, Marathi, Telugu, and Tamil, with Dark/Light theme toggles.
  - Displays hardware anti-fraud verified `CountryBadge` displaying the detected country code and flag.
  - Dynamically routes to `ParentDashboardScreen` or `ChildSetupScreen` based on saved preferences or user choice.
- **[CountryDetector.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/CountryDetector.kt)**:
  - Anti-fraud country detection engine using a 4-tier cascade:
    1. Primary: Hardware SIM card ISO (`TelephonyManager.simCountryIso`, immune to VPN bypass).
    2. Secondary: Cellular network registration ISO (`TelephonyManager.networkCountryIso`).
    3. Fallback: System configuration locale.
    4. Fallback: Default timezone mapping.
  - Exposes `getFlagEmoji()` and localized country display names.
- **[CountryBadge.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/CountryBadge.kt)**:
  - Reusable Compose chip displaying flag emoji and ISO code (`[ 🇮🇳 IN ]`).
- **[SubscriptionPricingManager.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SubscriptionPricingManager.kt)**:
  - Purchasing Power Parity (PPP) dynamic regional pricing engine:
    - Tier 1 (US, CA, GB, DE, FR, JP, etc.): $4.99/mo, $39.99/yr
    - Tier 2 (ES, IT, PL, TR, MX, BR, etc.): $2.99/mo, $24.99/yr
    - Tier 3 India (IN): ₹99/mo, ₹799/yr (33% annual discount)
    - Tier 3 Emerging (ID, VN, PH, etc.): $1.29/mo, $9.99/yr
- **[BillingManager.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/BillingManager.kt)**:
  - Production Google Play In-App Billing manager connecting to Google Play Services (`BillingClient`).
  - Queries active subscription product details (`guardian_pro_monthly`, `guardian_pro_annual`).
  - Launches official Google Play native bottom-sheet checkout (`launchBillingFlow`).
  - Listens for purchases, acknowledges transactions with Google Play, and syncs verified entitlement tokens to Firestore via `recordVerifiedPlayStorePurchase`.
- **[AuthViewModel.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AuthViewModel.kt)**:
  - Firebase Authentication state machine (`AuthState.Initial`, `Loading`, `Success`, `Error`).
  - Implements Email/Password login, registration with automatic verification email triggering, and Credential Manager Google Sign-In.
  - Exposes `isEmailVerified` StateFlow, `sendEmailVerification()`, and `reloadVerificationStatus()`.
- **[LocaleHelper.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/LocaleHelper.kt)**:
  - Handles runtime locale changes without requiring application reboot across all 14 supported languages.

### 4.2 State Management & Cloud Backend
- **[FirestoreManager.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/FirestoreManager.kt)**:
  - The single source of truth for cloud state. Connects to Firestore collections:
    - `users/{email}`: User profile, subscription status (`isProActive()`), parent security PIN.
    - `family_rules/{familyId}`: Remote lock state (`isLocked`), daily screen time limit, bedtime schedules, study focus schedules, app time quotas, blocked apps, always-allowed apps, domain blacklists, speed limit thresholds, active pairing code (`activePairingCode`, `pairingCodeExpiresAt`).
    - `family_rules/{familyId}/devices/{deviceId}`: Connected fleet registry storing hardware specs, online status, and verified `countryCode` / `countryFlag`.
    - `family_rules/{familyId}/device_commands/{commandId}`: Remote command queue for parent-to-child actions (`REVOKE_ADMIN`, `PAUSE_MONITORING`, `RESUME_MONITORING`, `UNLINK_AND_RESET`).
    - `pairing_codes/{code}`: 6-digit ephemeral pairing codes with expiration timestamps (`code`, `parentEmail`, `expiresAt`, `isClaimed`, `claimedByDeviceId`).
    - Subcollections under family record: `telephony_logs`, `bullying_alerts`, `chores`, `wellbeing`.
  - Implements `generatePairingCode()`, `getActivePairingCodeFlow()`, `verifyAndClaimPairingCode()`, `sendDeviceCommand()`, `getDeviceCommandsFlow()`, and `isDeviceLinkedFlow()`.

### 4.3 Parent Control Center (Modular Clean Architecture)
The parent dashboard is composed of clean, modular files under `app/src/main/java/com/example/myapplication/`:

- **[ParentDashboardScreen.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ParentDashboardScreen.kt)**:
  - Single unified `Scaffold` coordinator with consolidated glass top bar (`DeviceSelectorDropdown`, live status pill, Theme trigger, and unified Preferences/Quick-Controls bottom sheet), floating frosted glass bottom navigation bar (5 tabs), auth state gate, and `BillingManager` integration.
- **[GuardianUiComponents.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ui/components/GuardianUiComponents.kt)**:
  - Shared 360dp-safe Compose UI primitive library (`GuardianCard`, `GuardianSectionHeader`, `StatusPillBadge`, `SegmentedTabBar`, `OptionPillRow`, `CompactActionButton`, `CompactOutlinedButton`, `KeyValueInfoRow`, `EqualHeightMetricRow` / `MetricStatTile`, `EmptyStatePanel`) eliminating text clipping, crowded filter chips, and mismatched card heights.
- **[GuardianUiPreviews.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ui/components/GuardianUiPreviews.kt)**:
  - 360dp × 730dp `@Preview` suite (`RoleSelectionDarkPreview360`, `RoleSelectionLightPreview360`, `LoginSectionPreview360`, `GuardianUiComponentsPreview360`) for visual Layoutlib verification of responsive layouts across themes.
- **[DeviceSelectorDropdown.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DeviceSelectorDropdown.kt)**:
  - Microservice-style isolated UI component for multi-child device switching. Shows active child name with country flag, live online/offline color indicator, battery level, network type, and a direct "Pair New Device..." trigger.
- **[AppInstallApprovalCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AppInstallApprovalCard.kt)**:
  - Micro-component card notifying parents of newly installed or uninstalled child apps with instant 1-tap "Allow App" and "Block Instantly" controls.
- **[TimeExtensionApprovalCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/TimeExtensionApprovalCard.kt)**:
  - Micro-component card for instant approval/denial of child screen time extension requests (+15m, +30m, +60m).
- **[WebCategoryFilterCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/WebCategoryFilterCard.kt)**:
  - Micro-component providing 1-tap toggles for zero-cost on-device domain category blocking (Adult, Gambling, Social Media, Gaming).
- **[SafeZoneManagerCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SafeZoneManagerCard.kt)**:
  - Geofence safe zone management with a spacious `ModalBottomSheet` creation workflow, real worldwide address search via Android `Geocoder(context).getFromLocationName()`, 1-tap "Use My Current Location (Home Shortcut)" GPS fix, adjustable radius (`OptionPillRow`: 100m–2km), Google Maps preview, and transition logs.
- **[DailyWellbeingDigestCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DailyWellbeingDigestCard.kt)**:
  - Micro-component rendering daily digital wellbeing digests with 1-tap system share sheet triggers.
- **[WebCategoryFilterEngine.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/WebCategoryFilterEngine.kt)**:
  - Zero-cost, high-performance on-device domain and URL categorization engine (`Adult`, `Age-Restricted 18+` for alcohol/vaping/weapons/18+ dating & chat, `Gambling`, `Social Media`, `Gaming`).
- **[ExtensionAutoApproveCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ExtensionAutoApproveCard.kt)**:
  - Parent configuration card for hands-free auto-review & approval of child time extensions by duration cap, daily cap, reason keywords, specific apps, and sections.
- **[FamilyChatComponents.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/FamilyChatComponents.kt)**:
  - Shared real-time Parent ↔ Child Family Chat panel with quick status chips, safe check-ins, and urgent message alerts.
- **[GuardianNotificationHelper.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/GuardianNotificationHelper.kt)**:
  - Local Android notification dispatcher with `FLAG_IMMUTABLE` deep-linking for SOS, Family Chat, extension requests/approvals, daily screen-time pre-alerts, app installs, geofences, and cyberbullying alerts.
- **[BatteryOptimizationHelper.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/BatteryOptimizationHelper.kt)**:
  - Utility requesting OEM battery optimization whitelist (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) so child companion service survives Samsung/Xiaomi/Oppo aggressive task-killers.
- **[LoginSection.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/LoginSection.kt)**:
  - Keyboard-safe (`verticalScroll` + `imePadding`) authentication UI component for email/password sign-in and Google Sign-In.
- **[ProUpgradeModal.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ProUpgradeModal.kt)**:
  - Regional Purchasing Power Parity (PPP) `ModalBottomSheet` with equal-height selectable Monthly and Annual plan cards and real Google Play Billing integration.
- **[ChildDeviceDetailModal.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ChildDeviceDetailModal.kt)**:
  - `ModalBottomSheet` displaying detailed hardware specs (Model, OS version, API level, app version, **Hardware Country (Verified)**), equal-height battery & network telemetry tiles, protection module status indicators, active **"Revoke Access"** Device Admin button, device nickname editing, and unlinking.
- **[DeviceInfoHelper.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DeviceInfoHelper.kt)**:
  - Hardware, OS, battery, network, app version, and country info collector utility for child companion nodes.
- **[OverviewTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OverviewTab.kt)**:
  - **Tab 0** — Fragmented via `SegmentedTabBar` into **Overview** (pending inbox alerts, live protection & telemetry bar, illuminated screen-time ring gauge + tactile allowance control, Instant Remote Lock, Quick Focus presets, Active App & Pulse, Top Apps, Membership tier) and **Devices** (6-digit pairing code card + connected child fleet cards).
- **[RulesTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/RulesTab.kt)**:
  - **Tab 1** — Fragmented via `SegmentedTabBar` into **Apps** (searchable installed apps manager & custom quotas), **Schedules** (category allowances, bedtime schedule, study focus mode with circular day pills), and **Web Filter** (Forced SafeSearch, domain blacklist, zero-cost category filter).
- **[SafetyTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SafetyTab.kt)**:
  - **Tab 2** — Fragmented via `SegmentedTabBar` into **Safe Zones** (`SafeZoneManagerCard`) and **GPS & Speed** (live map launcher & overspeed threshold stepper with `OptionPillRow` presets).
- **[SurveillanceTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SurveillanceTab.kt)**:
  - **Tab 3** — Fragmented via `SegmentedTabBar` into **Live Tools** (live screen streaming/snapshots, 10-second ambient audio check-in & playback, Remote Siren) and **Alerts & Logs** (cyberbullying watchdog with `OptionPillRow` sensitivity selector & telephony call/SMS logs).
- **[AnalyticsTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AnalyticsTab.kt)**:
  - **Tab 4** — Fragmented via `SegmentedTabBar` into **Wellbeing** (daily digest, multi-day bar chart, PDF/CSV export, equal-height streaks), **Chores** (task board & bonus approvals), and **Account** (4-digit Parent Security PIN & Sign Out).

### 4.4 Child Companion Node & Background Services
- **[ChildSetupScreen.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ChildSetupScreen.kt)**:
  - **Setup Wizard View (Before Pairing)**:
    - 6-digit Pairing Code Card pinned at the very top.
    - Companion onboarding flow verifying all mandatory Android permissions:
      - App Usage Stats (`ACTION_USAGE_ACCESS_SETTINGS`)
      - Display Over Other Apps (`ACTION_MANAGE_OVERLAY_PERMISSION`)
      - Device Administrator (`ACTION_ADD_DEVICE_ADMIN` via `MyDeviceAdminReceiver`)
      - Background GPS Location (`ACCESS_FINE_LOCATION`, `ACCESS_BACKGROUND_LOCATION`)
      - Telephony & SMS (`READ_CALL_LOG`, `RECEIVE_SMS`, `READ_SMS`)
      - Ambient Audio Check-in (`RECORD_AUDIO`)
      - Address Book (`READ_CONTACTS`)
  - **Child Active Mode View (After Pairing - Child Companion Hub)**:
    - **Screen Time Remaining & Progress Gauge**: Shows used vs daily allowed minutes with color-coded progress.
    - **Emergency SOS & 112 Direct Dial**: High-impact SOS button querying GPS to burst emergency alerts, plus emergency dialer button (`tel:112`).
    - **Quick Focus / Study Session Banner**: Displays active study mode and remaining focus time.
    - **Bedtime & Sleep Downtime Card**: Dynamic schedule indicator showing active sleep lock or scheduled sleep times.
    - **App Rules & Daily Limits Card**: Lists parent-enforced app usage allowances and restricted apps.
    - **Ask Parents for Extra Time Card**: Child can select +15m, +30m, +60m with a custom reason and submit an extension request directly to the parent's dashboard.
    - **My Chores & Screen Time Rewards Board**: Real-time synchronized chore list where the child can tap "Mark Done" to claim bonus screen time.
    - **Streaks & Wellbeing Trophies**: Tracks consecutive days staying under daily limits and meeting bedtime goals.
    - **Tamper-Proof Managed Companion Policy**: Explains that protection is active and can only be released remotely by the parent.
- **[AppMonitorService.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AppMonitorService.kt)**:
  - Core Accessibility Service running on the child's device.
  - Enforces app blocking, bedtime schedules, and SafeSearch via the shared pure [PolicyEvaluator.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/PolicyEvaluator.kt) decision engine.
  - **Multi-Browser Web Category Engine**: Monitors Chrome, Chrome Beta, Samsung Internet, Edge, Firefox, Firefox Focus, Brave, DuckDuckGo, Opera, Opera Mini, Opera GX, Kiwi, and Vivaldi, extracting URLs from their respective address bar view IDs and blocking restricted categories.
  - **Parent Remote Command Listener**: Listens to Firestore `device_commands` collection. When `REVOKE_ADMIN` is received, it accesses `DevicePolicyManager.removeActiveAdmin()` to strip administrator privileges immediately.
  - **Remote Unlink & Reset**: When parent releases or unlinks the device, `AppMonitorService` strips Device Admin, resets pairing state, and unblocks the screen.
  - Inspects screen captures with `OnDeviceVisionClassifier` before uploading frames, alerting parents and blurring explicit adult content on-device.
- **[PolicyEvaluator.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/PolicyEvaluator.kt)**:
  - Pure, deterministic policy & schedule evaluation engine shared across `AppMonitorService`, `ChildSetupScreen`, and unit tests (covers bedtime windows, focus mode days/hours, banking/UPI immunity, tamper guard, Pro gating, daily/app/category quotas, and SafeSearch filtering).

### 4.5 On-Device Neural Network Mini-Engines (Zero Cloud Cost)
- **[OnDeviceVisionClassifier.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OnDeviceVisionClassifier.kt)**:
  - On-device vision neural classifier (MobileNetV3 / LiteRT / TFLite) running on child phone.
  - Automatically analyzes screenshots before upload for adult, explicit, or inappropriate content.
  - Features high-fidelity Perceptual Chrominance & Skin Cluster Distribution fallback when `.tflite` model asset is not yet cached.
- **[OnDeviceToxicTextClassifier.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OnDeviceToxicTextClassifier.kt)**:
  - On-device NLP mini-neural network (MobileBERT / DistilBERT / TFLite) for nuanced cyberbullying detection.
  - Evaluates slang ("touch grass", "ratio", "clown", "kys"), sarcasm, hostile intent vectors, and contextual banter softeners.
  - Includes leetspeak normalization and repeated character collapsing.
  - Fully integrated into [BullyingDetectionEngine.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/BullyingDetectionEngine.kt) and [SmsReceiver.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SmsReceiver.kt).

### 4.6 Ultra-Premium Glassmorphic UI/UX Architecture & Multi-Theme Engine
- **[GlassTokens.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ui/theme/GlassTokens.kt)**:
  - Bespoke glass design token system injected via `CompositionLocalProvider(LocalGlassTokens provides ...)`.
  - Custom modifiers: `Modifier.glassCard()`, `Modifier.ambientGlow()`, `Modifier.specularBorder()`, and `Modifier.innerHighlight()`.
- **[Color.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ui/theme/Color.kt)**:
  - 5 curated luxury palettes:
    1. **Midnight Obsidian** (Default luxury dark mode with matte black surfaces `#08080C` and indigo luminescence `#818CF8`).
    2. **Aurora Frost** (Pristine frosted glass light mode `#F0F4F8`).
    3. **Cosmic Violet** (Nebula deep purple `#0F0A1A` with lavender `#A78BFA` & rose `#F472B6`).
    4. **Emerald Depth** (Forest deep teal `#071210` with mint emerald `#34D399`).
    5. **Sunset Rose** (Burgundy warm dark `#120B10` with rose `#FB7185` & amber gold `#FBBF24`).
- **[Theme.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ui/theme/Theme.kt)**:
  - `AppThemes` identifier registry and dynamic `MyApplicationTheme` switching engine supporting instant reactive switching.
- **[Type.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ui/theme/Type.kt)**:
  - `AppTypography` scale featuring tight negative letter-spacing for headlines (`-0.5sp` to `-1.5sp`), proportional leading, and strong visual hierarchy.
- **[ThemePickerSheet.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ThemePickerSheet.kt)**:
  - Modal bottom sheet displaying all 5 themes with live trio-color preview swatches, active badges, and instant reactive switching.
- **Floating Frosted Glass Bottom Navigation Bar** in **[ParentDashboardScreen.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ParentDashboardScreen.kt)**:
  - Pill-shaped floating bar (height 56dp, radius 26dp) with specular vertical gradient border and animated tab indicator pill.
- **Illuminated Glass Screen Time Gauge** in **[OverviewTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OverviewTab.kt)**:
  - Opal/Apple Screen Time inspired circular dial (170dp) with radial ambient backlighting, two-tone sweep gradient arc, and large bold display digits.

---

## 5. Security Architecture & Automated Test Suite

OWASP MASVS-compliant security and domain testing suite located in `app/src/test/java/com/example/myapplication/`:

| Test Suite File | Domain & Defenses Verified |
| :--- | :--- |
| **[EmergencyAndRemoteActionFeaturesTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/EmergencyAndRemoteActionFeaturesTest.kt)** | Validates Emergency SOS status defaults, active coordinate binding, QuickFocusPreset countdown calculations, automatic expiry logic, and study mode durations. |
| **[OnDeviceNeuralClassifiersTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/OnDeviceNeuralClassifiersTest.kt)** | Validates On-Device Vision NSFW chrominance detection, safe content classification, MobileBERT cyberbullying NLP intent scoring, slang/sarcasm handling, leetspeak normalization, and BullyingDetectionEngine neural integration. |
| **[MicroservicesAndZeroCostEnginesTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/MicroservicesAndZeroCostEnginesTest.kt)** | Validates WebCategoryFilterEngine URL categorization, DailyWellbeingDigest generation, TimeExtensionService approval flows, and SafeZoneDataService boundary calculations. |
| **[BatteryOptimizationAndAppAlertsTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/BatteryOptimizationAndAppAlertsTest.kt)** | Validates BatteryOptimizationHelper intent routing, OEM battery optimization dialog states, and new app install alert generation. |
| **[MultiDeviceFleetSelectionTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/MultiDeviceFleetSelectionTest.kt)** | Validates multi-device fleet selection state, active child device switching, and dropdown rendering. |
| **[SubscriptionPricingAndPairingTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/SubscriptionPricingAndPairingTest.kt)** | Validates Tier 1, Tier 2, and Tier 3 regional PPP pricing, country flag emoji conversion, pairing code expiration logic, and `ChildDeviceInfo` country binding. |
| **[InjectionSecurityTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/security/InjectionSecurityTest.kt)** | Validates NoSQL/Firestore document ID path traversal stripping (`..`, `/`, `\`) and CSV Formula/DDE injection neutralization for export reports. |
| **[CryptoAndStorageSecurityTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/security/CryptoAndStorageSecurityTest.kt)** | Tests 4-digit PIN salted key stretching via PBKDF2/Salt, rainbow table immunity, and non-numeric validation. |
| **[ManifestAndComponentSecurityTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/security/ManifestAndComponentSecurityTest.kt)** | Audits [AndroidManifest.xml](file:///D:/android_Project/app/src/main/AndroidManifest.xml) verifying component export flags, receiver permissions, `allowBackup='false'`, and FileProvider paths. |
| **[FirestoreSecurityRulesTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/security/FirestoreSecurityRulesTest.kt)** | Validates [firestore.rules](file:///D:/android_Project/firestore.rules) enforcing strict multi-tenant isolation and pairing code claiming policies. |
| **[AdvancedSecurityTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/security/AdvancedSecurityTest.kt)** | Tests constant-time verification against side-channel timing attacks, exponential anti-brute-force lockout calculations, telephone PII data masking, and package installer anti-tampering guards. |
| **[PolicyEvaluatorTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/PolicyEvaluatorTest.kt)** | Validates bedtime/focus schedules, paused monitoring, banking/UPI immunity, tamper guard, Pro gating, daily/app/category quotas, and SafeSearch query rules. |
| **[CodeQualityAndPolicyComplianceTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/security/CodeQualityAndPolicyComplianceTest.kt)** | Static repository audit enforcing zero UI emojis, zero broken `\$` interpolations, zero `FLAG_MUTABLE` PendingIntents, `FLAG_SECURE`, anti-tapjacking, R8/ProGuard rules, and `allWarningsAsErrors`. |
| **[ChildDeviceModelTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/devices/ChildDeviceModelTest.kt)** | Validates multi-device fleet model integrity, 2-minute online/offline heartbeat threshold calculation, and data immutability. |
| **[ParentChildE2ESmokeTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/ParentChildE2ESmokeTest.kt)** | End-to-end Parent ↔ Child smoke tests covering 6-digit pairing claim lifecycle, telemetry heartbeat, app install alerts/blocks, banking/UPI immunity, time extension approvals, Quick Focus presets, SOS alerts, chore rewards, and remote Device Admin revocation / unlinking. |
| **[GuardianUiResponsivenessTest.kt](file:///D:/android_Project/app/src/androidTest/java/com/example/myapplication/GuardianUiResponsivenessTest.kt)** | Compose UI instrumented tests (`androidTest`) verifying 360dp layout integrity, non-clipping buttons, segmented sub-tab switching, option pill rows, and equal-height metric tiles. |

Run all unit tests via Gradle:
```bash
./gradlew testDebugUnitTest
```
*(All 113 unit tests pass with 0 failures).*

---

## 6. Build & Compilation Verification

### Compile Kotlin Code
```bash
./gradlew compileDebugKotlin
```

### Full Debug APK Assembly
```bash
./gradlew assembleDebug
```
