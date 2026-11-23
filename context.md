# Parental Guard (Family Guardian) — Comprehensive Project Context & Architecture Guide

> **Target Audience**: Any AI Agent, Developer, or Reviewer working on this codebase.  
> **Last Updated**: November 2026  
> **Status**: Active, Tested & Verified on Physical Device (`Samsung Galaxy F12 / SM-F127G`).

---

## 1. Executive Summary & Project Purpose

**Parental Guard** (internally titled *Family Guardian* or *My Application*, package: `com.example.myapplication`) is a modern, enterprise-grade Android parental control and digital wellbeing ecosystem.

The application operates as a **dual-node system**:
1. **Parent Control Center (Parent Mode)**: A clean, premium dashboard where parents can monitor screen time, configure app quotas, enforce bedtime and study modes, view live GPS location & geofences, receive real-time screen stream snapshots and ambient audio check-ins, review AI cyberbullying alerts, examine telephony logs (calls & SMS), and assign screen-time rewarding chores.
2. **Child Companion Node (Child Mode)**: An invisible, resilient background enforcement engine running on the child's device. It enforces app blocklists, daily category/app quotas, browser domain filtering, geofencing, and speed-limit alerts, while synchronizing device telemetry (battery, charging state, active app, Wi-Fi) with the parent in real time via Firebase Firestore.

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
    - `pairing_codes/{code}`: 6-digit ephemeral pairing codes with 15-minute validity (`code`, `parentEmail`, `expiresAt`, `isClaimed`, `claimedByDeviceId`).
    - Subcollections under family record: `telephony_logs`, `bullying_alerts`, `chores`, `wellbeing`.
  - Implements `generatePairingCode()`, `getActivePairingCodeFlow()`, `verifyAndClaimPairingCode()`, and `isDeviceLinkedFlow()`.

### 4.3 Parent Control Center (Modular Clean Architecture)
The parent dashboard is composed of clean, modular files under `app/src/main/java/com/example/myapplication/`:

- **[ParentDashboardScreen.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ParentDashboardScreen.kt)**:
  - High-level coordinator with top app bar (showing `CountryBadge` and language switcher), sub-header device switcher bar (`DeviceSelectorDropdown`), auth state gate, and docked 48dp bottom navigation bar coordinating the 5 tabs.
- **[DeviceSelectorDropdown.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DeviceSelectorDropdown.kt)**:
  - Microservice-style isolated UI component for multi-child device switching. Shows active child name with country flag, live online/offline color indicator, battery level, network type, and a direct "Pair New Device..." trigger.
- **[AppInstallApprovalCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AppInstallApprovalCard.kt)**:
  - Micro-component card notifying parents of newly installed or uninstalled child apps with instant 1-tap "Allow App" and "Block Instantly" controls.
- **[TimeExtensionApprovalCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/TimeExtensionApprovalCard.kt)**:
  - Micro-component card for instant approval/denial of child screen time extension requests (+15m).
- **[WebCategoryFilterCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/WebCategoryFilterCard.kt)**:
  - Micro-component providing 1-tap toggles for zero-cost on-device domain category blocking (Adult, Gambling, Social Media, Gaming).
- **[SafeZoneManagerCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SafeZoneManagerCard.kt)**:
  - Micro-component managing geofence safe zones (School, Home, Library) and rendering real-time arrival/departure transition events.
- **[DailyWellbeingDigestCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DailyWellbeingDigestCard.kt)**:
  - Micro-component rendering daily digital wellbeing digests with 1-tap system share sheet triggers.
- **[WebCategoryFilterEngine.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/WebCategoryFilterEngine.kt)**:
  - Zero-cost, high-performance on-device domain and URL categorization engine replacing expensive LLM/AI APIs.
- **[BatteryOptimizationHelper.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/BatteryOptimizationHelper.kt)**:
  - Utility requesting OEM battery optimization whitelist (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) so child companion service survives Samsung/Xiaomi/Oppo aggressive task-killers.
- **[LoginSection.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/LoginSection.kt)**:
  - Dedicated authentication UI component for email/password sign-in and Google Sign-In.
- **[ProUpgradeModal.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ProUpgradeModal.kt)**:
  - Upgraded with country-aware Purchasing Power Parity (PPP) pricing card showing the user's localized monthly and annual pricing tiers.
- **[ChildDeviceDetailModal.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ChildDeviceDetailModal.kt)**:
  - Material 3 dialog modal displaying detailed hardware specs (Model, OS version, API level, app version, **Hardware Country (Verified)**), real-time battery & network telemetry, protection module status indicators, device nickname editing, and unlinking.
- **[DeviceInfoHelper.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DeviceInfoHelper.kt)**:
  - Hardware, OS, battery, network, app version, and country info collector utility for child companion nodes.
- **[OverviewTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OverviewTab.kt)**:
  - **Tab 0**:
    - **Email Verification Banner**: Warns unverified parents and provides "Resend Email" and "I Have Verified" actions.
    - **6-Digit Pairing Code Card**: Generates and displays active 6-digit codes with countdown timer (e.g. `849 201`, expires in 15m), copy button, and regenerate button.
    - **Connected Child Devices Fleet Carousel**: Shows paired devices with country flag (`🇮🇳 Alex's Phone`), real-time online/offline status dots, hardware info, and detail inspection modals.
    - Live protection badge; live battery/Wi-Fi health card; circular SVG/Canvas screen-time usage ring gauge; tactile time allowance control; Instant Remote Lock switch card; Active App & Pulse bento card; and Pro subscription upgrade banner.
- **[RulesTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/RulesTab.kt)**:
  - **Tab 1**: Category Allowances with steppers and live progress bars, Bedtime Mode schedule card with start/end time pickers, Study Focus Mode, Forced SafeSearch toggle, Chrome domain blacklist URL input/chips, and Installed Apps Manager with search filter and custom quotas.
- **[SafetyTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SafetyTab.kt)**:
  - **Tab 2**: Real-time GPS location banner that launches `LocationTrackerScreen`, and Driving & Speed Safety tactile speed threshold stepper.
- **[SurveillanceTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SurveillanceTab.kt)**:
  - **Tab 3**: Live screen streaming snapshot viewer, 10-second ambient audio recording trigger with integrated `MediaPlayer` playback, Cyberbullying watchdog with sensitivity filter chips, and telephony logs.
- **[AnalyticsTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AnalyticsTab.kt)**:
  - **Tab 4**: Multi-day historical usage bar chart, PDF and CSV report exporters via `ActivityReportExporter`, Chores for Minutes task board, Wellbeing streaks & trophies, 4-digit Parent Security PIN configuration, and Sign Out.

### 4.4 Child Companion Node & Background Services
- **[ChildSetupScreen.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ChildSetupScreen.kt)**:
  - Companion onboarding flow verifying all mandatory Android permissions:
    - App Usage Stats (`ACTION_USAGE_ACCESS_SETTINGS`)
    - Display Over Other Apps (`ACTION_MANAGE_OVERLAY_PERMISSION`)
    - Device Administrator (`ACTION_ADD_DEVICE_ADMIN` via `MyDeviceAdminReceiver`)
    - Background GPS Location (`ACCESS_FINE_LOCATION`, `ACCESS_BACKGROUND_LOCATION`)
    - Telephony & SMS (`READ_CALL_LOG`, `RECEIVE_SMS`, `READ_SMS`)
    - Ambient Audio Check-in (`RECORD_AUDIO`)
    - Address Book (`READ_CONTACTS`)
  - **6-Digit Pairing Input**: Streamlined pairing replaces tedious email entry with Device Name + 6-digit PIN input, validating against Firestore and binding the device.
  - **Strict One-Way Child Lockout**: The old unpair PIN dialog has been completely removed from the child device. Once paired, the child UI displays a read-only "Tamper-Proof Managed Companion" card indicating unpairing can only be performed remotely from the Parent Dashboard.
- **[AppMonitorService.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AppMonitorService.kt)**:
  - Core Accessibility Service running on the child's device.
  - Enforces app blocking, bedtime schedules, URL detection in browsers, and SafeSearch.
  - Listens to Firestore `isDeviceLinkedFlow`: if the parent remotely unlinks the device from the dashboard, `AppMonitorService` clears local pairing state and unblocks the device.
  - Inspects screen captures with `OnDeviceVisionClassifier` before uploading frames, alerting parents and blurring explicit adult content on-device.

### 4.6 Microservice Zero-Cost Engines & Specialized Cards
- **[WebCategoryFilterEngine.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/WebCategoryFilterEngine.kt)**: Zero-cost rule and keyword filter classifying URLs into Adult, Gambling, Social Media, Gaming, or Safe.
- **[WebCategoryFilterCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/WebCategoryFilterCard.kt)**: Interactive toggle card in Rules tab for category-based filtering.
- **[TimeExtensionService.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/TimeExtensionService.kt)**: Microservice handling child extension requests (15m, 30m, 1h).
- **[TimeExtensionApprovalCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/TimeExtensionApprovalCard.kt)**: Parent dashboard approval card with one-tap approve or decline actions.
- **[SafeZoneDataService.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SafeZoneDataService.kt)**: Geofence safe-zone state management and boundary checks.
- **[SafeZoneManagerCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SafeZoneManagerCard.kt)**: Radius configuration card in Safety tab.
- **[DailyWellbeingDigestService.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DailyWellbeingDigestService.kt)**: Generates on-device analytical daily executive digests without paid LLM APIs.
- **[DailyWellbeingDigestCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/DailyWellbeingDigestCard.kt)**: Wellbeing digest summary card in Analytics tab.
- **[BatteryOptimizationHelper.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/BatteryOptimizationHelper.kt)**: Whitelist helper to prevent OEM background killing (Samsung/Xiaomi).

### 4.7 On-Device Neural Network Mini-Engines (Zero Cloud Cost)
- **[OnDeviceVisionClassifier.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OnDeviceVisionClassifier.kt)**:
  - On-device vision neural classifier (MobileNetV3 / LiteRT / TFLite) running on child phone.
  - Automatically analyzes screenshots before upload for adult, explicit, or inappropriate content.
  - Features high-fidelity Perceptual Chrominance & Skin Cluster Distribution fallback when `.tflite` model asset is not yet cached.

### 4.8 Ultra-Premium Glassmorphic UI/UX Architecture & Multi-Theme Engine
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
- **Transformed Components**:
  - `RoleSelectionScreen` with ambient glow shield emblem and glass role cards with inner highlights.
  - `LoginSection` with glass card portal, ambient backlight, and theme-adaptive button styling.
  - `PremiumSwitchCard` and `QuickFocusPresetCard` elevated with glassmorphic borders and theme-aware accents.
  - Includes `blurSensitiveBitmap` box blur to sanitize sensitive content and preserve child privacy.
  - Employs lazy lifecycle management: models and buffers close immediately after inference to keep idle RAM under 30 MB.
- **[OnDeviceToxicTextClassifier.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OnDeviceToxicTextClassifier.kt)**:
  - On-device NLP mini-neural network (MobileBERT / DistilBERT / TFLite) for nuanced cyberbullying detection.
  - Evaluates slang ("touch grass", "ratio", "clown", "kys"), sarcasm, hostile intent vectors, and contextual banter softeners.
  - Includes leetspeak normalization and repeated character collapsing.
  - Fully integrated into [BullyingDetectionEngine.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/BullyingDetectionEngine.kt) and [SmsReceiver.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SmsReceiver.kt).

### 4.8 Emergency Safety & Remote Action Micro-Components
- **Emergency SOS Lock Overlay & Persistent Parent Banner**:
  - Adds a prominent Emergency SOS button to the child lock screen overlay ([block_screen_overlay.xml](file:///D:/android_Project/app/src/main/res/layout/block_screen_overlay.xml)) so a child can always request help even when locked out due to expired quotas or bedtime.
  - Bursts high-accuracy GPS coordinates to Firestore and displays a high-visibility persistent pulsing red SOS banner across all tabs on [ParentDashboardScreen.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/ParentDashboardScreen.kt) with direct Google Maps navigation and a Resolve action.
- **Remote Child Device Finder / Siren**:
  - Allows parents to trigger a loud alert siren on the child device directly from [SurveillanceTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/SurveillanceTab.kt) to locate misplaced phones or get immediate attention even if set to Silent or Vibrate.
  - Handled by [AppMonitorService.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/AppMonitorService.kt) with auto-silence timeout to preserve battery.
- **[QuickFocusPresetCard.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/QuickFocusPresetCard.kt)**:
  - 1-tap temporary focus session cards on [OverviewTab.kt](file:///D:/android_Project/app/src/main/java/com/example/myapplication/OverviewTab.kt) ("Dinner Time (45m)", "Study Mode (60m)", "Quick Pause (30m)").
  - Pauses distracting games, social media, and entertainment apps while keeping emergency phone/educational tools accessible.
  - Automatically unlocks and expires when the countdown timer ends with zero manual parent intervention required.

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
| **[ChildDeviceModelTest.kt](file:///D:/android_Project/app/src/test/java/com/example/myapplication/devices/ChildDeviceModelTest.kt)** | Validates multi-device fleet model integrity, 2-minute online/offline heartbeat threshold calculation, and data immutability. |

Run all unit tests via Gradle:
```bash
./gradlew testDebugUnitTest
```
*(All 70 unit tests pass with 0 failures).*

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
