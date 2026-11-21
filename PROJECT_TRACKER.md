# Parental Control App - Project Tracker

This document tracks the progress of the Parental Control application, detailing the features currently implemented, recent architectural changes, and the roadmap for upcoming features.

## 🚀 Implemented Features

### 1. Core Onboarding & Authentication
*   **Role Selection:** Users can choose whether the device is for a **Parent** or a **Child** upon launch.
*   **Family Linking:** Secure pairing between parent and child devices using a `familyId` stored in Firebase and `PrefsManager`.
*   **Google & Email Auth:** Parent authentication managed via Firebase Authentication (`AuthViewModel`).

### 2. Parent Dashboard (Remote Management)
*   **App Visibility & Control:** View a list of user-installed apps on the child's device and remotely toggle access (Block/Unblock).
*   **Web Filtering Management:** Add specific website URLs to a blocklist for Chrome.
*   **Usage Statistics:** View total daily screen time data (time spent in the foreground per app).

### 3. Child Device Enforcement (Monitoring)
*   **Guided Setup (`ChildSetupScreen`):** Walks the child/parent through granting complex system permissions (Accessibility, Display Overlays, Usage Data, Device Admin, and Location).
*   **Real-time App Blocking:** Uses an Accessibility Service (`AppMonitorService`) to instantly detect and overlay a "Blocked!" screen when restricted apps are opened.
*   **Chrome Web Filtering:** Parses the Chrome URL bar in real-time. If the child navigates to a blocked URL, the overlay triggers immediately.
*   **Customizable Screen Time Limit:** Automatically calculates total daily screen time and applies a global device block if the child exceeds the parent-defined daily allowance (defaults to 120 minutes).
*   **App-Specific Time Limits:** Dynamically calculates individual app usage. If a specific app exceeds its limit, only that app is blocked.
*   **Always-Allowed Apps (Exemptions):** Essential apps (like Phone or Messages) can be starred by the parent to bypass the global daily screen time limits entirely.
*   **Bedtime / Schedule Mode:** Enforces a complete device block between parent-defined "Start" and "End" hours, overriding time limits. (Always-Allowed apps still bypass this).
*   **YouTube Content Filtering:** The Accessibility service reads text inside the YouTube app in real-time. If a video title contains a parent-blocked keyword, the screen is instantly blocked.
*   **Panic / SOS Button:** A prominent red button on the child's dashboard that fetches live GPS coordinates and instantly pushes a high-priority "SOS" FCM alert to the parent.
*   **App Install/Uninstall Alerts:** Automatically pushes an alert to the parent if the child installs a new app or deletes an existing app from their phone.
*   **Call & SMS Logging:** Automatically logs incoming/outgoing phone calls and text messages on the child's device and displays the activity feed on the Parent Dashboard.
*   **Instant Remote Lock:** Allows the parent to instantly lock or unlock the child's device remotely from the Parent Dashboard in real-time, overriding all app activity.
*   **Anti-Tamper Settings Guard & Parent PIN:** Automatically blocks access to Android System Settings (`com.android.settings`) on the child device to prevent force-stopping or revoking permissions. Features an "Enter Parent PIN" button on the block overlay for maintenance access.
*   **Category-Based App Limits:** Automatically classifies installed apps into categories (Games, Social Media, Entertainment, Education) and allows parents to set combined time allowances per category.
*   **Multi-Range Historical Analytics & Usage Charts:** Full date-partitioned activity tracking supporting time-range filters (`5 Days`, `7 Days`, `15 Days`, `1 Month`, `6 Months`, up to `60 Months` & `All Time`), featuring Jetpack Compose Canvas bar charts and ranked top-app breakdowns.
*   **Forced SafeSearch & Restricted Mode:** Accessibility service automatically inspects search engine URLs (Google/Bing/DuckDuckGo) and blocks unfiltered search results unless SafeSearch is active.
*   **Remote Live Screen Streaming & Quick Snapshot:** Dual-mode screen viewing powered by native Android 11+ `AccessibilityService.takeScreenshot()` API. Offers both 1-second single snapshots and continuous 1-2 FPS live video streaming.
*   **Remote Ambient Audio Check-In:** Allows parents to trigger a 10-second background microphone recording on the child's phone and play back the audio snippet directly from the Parent Dashboard.
*   **Child Device Health & Live Active Status Checker:** Live device status monitor tracking battery percentage (color-coded meter), charging state (⚡), network type (Wi-Fi vs Mobile Data), screen state (ON vs OFF), currently active app name, and "Last Active" timestamp.
*   **Vehicle Speed & Driving Safety Alert System:** Real-time GPS movement speed calculation (km/h) in `LocationService`, parent-configurable speed limit threshold slider (30 to 140 km/h), and automatic high-speed warning logs.
*   **School & Study Focus Mode ("Classroom DND"):** Recurring study schedule builder with day-of-week recurrence (Mon–Sun). Automatically blocks distracting games, social media, and entertainment apps during school hours.
*   **Trusted Contacts Manager & Call Blocker:** Automatically syncs saved contacts from the child's phone and allows parents to view contact names/numbers remotely and toggle individual number blocks.
*   **Digital Wellbeing Badges & Streak Rewards:** Gamifies phone habits by calculating consecutive days under limits and unlocking digital achievement badges (🏆 3-Day Master, 🌟 7-Day Champ, 🌙 Bedtime Hero) displayed on both Child and Parent dashboards.
*   **Smart Anti-Bullying & Harassment Protection Engine:** Context-aware sentiment analysis (`BullyingDetectionEngine.kt`) that distinguishes casual friendly banter (`lol`, `haha`, `😂`) from targeted attacks, severe threats, or persistent harassment campaigns with parent-configurable sensitivity levels (`Strict`, `Balanced`, `Severe Only`).
*   **Export Activity Reports (PDF & CSV Download):** Generates styled PDF reports (`PdfDocument`) and CSV spreadsheets of usage stats, top apps, and safety logs, shareable via `FileProvider`.
*   **Premium Commercial UI & Hero Status Dashboard:** Market-ready commercial aesthetic featuring a Hero Status card with circular screen time arc meter, live status badge (*🟢 Live Protection Active*), `20.dp` rounded cards, and zero text overflow/clipping.
*   **Developer 1-Tap Exit Mode:** Added a prominent **"🚪 Dev Exit"** button on the Child screen allowing developers and parents to instantly switch roles without getting stuck.
*   **High-Priority Critical Alert Channels (Override DND):** Dedicated FCM notification channel (`CriticalAlertsChannel`) with alarm ringtone, custom vibration pattern (`0, 500, 200, 500`), and `PRIORITY_MAX` heads-up banners for emergency SOS alerts and speeding warnings.
*   **Dark / Light Theme & Material You Dynamic Colors:** Full Material 3 theme switcher (Light, Dark, System Default) with Android 12+ wallpaper-based dynamic color scheme support.
*   **Bonus Screen Time Rewards System ("Chores for Minutes"):** Allows parents to create chores/tasks with bonus time rewards (+15m, +30m, +45m, +60m). When the child completes a task, the parent approves it to automatically credit the bonus minutes to the child's daily allowance.
*   **Modular 5-Tab Material 3 Navigation:** Re-architected Parent Dashboard from a monolithic page into 5 clean feature tabs (🏠 Overview, 🛡️ Protection Rules, 📍 Location & Safety, 📹 Live Surveillance, 📊 Analytics & Chores) with bottom `NavigationBar`.
*   **Device Admin Safety & Deactivation Control:** PIN-guarded "Deactivate Admin & Switch Role" button on Child Setup screen to prevent developer/parent lockouts during testing.
*   **Play Store Release & ProGuard / R8 Optimization:** Configured `proguard-rules.pro` with keep rules for Firestore models, enabled `isMinifyEnabled` and `isShrinkResources` in `build.gradle.kts`, and authored `PLAY_STORE_COMPLIANCE.md` for Play Store policy review.
*   **Cybersecurity & Injection Hardening:** Fully audited and patched against SQLi, NoSQL Path Traversal, Log Forgery Injection, and Unbounded Payload Attacks (`sanitizeDocId`, input length caps, Logcat sanitization, SHA-256 PIN hashing, `allowBackup="false"`).
*   **Multi-Lingual Support (Localization):** Full internationalization with runtime language switching between English, Spanish (Español), and Hindi (हिंदी).
*   **Pro / Premium Tier Architecture & Free Trial:** Automatically initializes new accounts with a 14-day Pro Trial. Gates advanced features (Map, Bedtime, YouTube Filtering, Remote Lock, Unlimited App/Web blocking) behind the Pro subscription while keeping essential safety features free.
*   **Tamper Resistance:** Uses a Device Admin Receiver (`MyDeviceAdminReceiver`) to prevent the child from easily uninstalling the app.
*   **Persistent Monitoring:** Uses a `BootReceiver` to automatically restart the monitoring service on device reboot.

### 4. Location Tracking & Geofencing
*   **Live Location Tracking:** A Foreground Service (`LocationService`) on the child's device that fetches coordinates every few minutes and syncs them to Firestore.
*   **Geofencing Engine:** `GeofenceManager` and `GeofenceBroadcastReceiver` dynamically create circular boundaries and log "ENTER" and "EXIT" events to Firestore.
*   **Push Notification Alerts:** When a Geofence is breached, a Firebase Cloud Function sends a real-time FCM Push Notification to the parent's phone.
*   **Parent Map UI (`LocationTrackerScreen`):** An interactive Google Maps Compose screen where parents can view the child's live location and long-press to create new 100m geofence zones.

---

## 🚧 Recent Technical Changes
*   **Dependencies:** Added `play-services-location`, `play-services-maps`, and `maps-compose` to `build.gradle.kts`.
*   **Manifest:** Added Background/Foreground Location permissions, registered `LocationService`, and `GeofenceBroadcastReceiver`.
*   **Firestore:** Expanded `FirestoreManager.kt` to handle real-time sync for `updateLocation` and `updateGeofences`.
*   **UI/UX:** Added navigation in `MainActivity.kt` and `ParentDashboardScreen.kt` to access the live location map. Updated `ChildSetupScreen.kt` to request Background Location permissions gracefully.

---

## ⏳ Upcoming / Planned Features

### High Effort (Advanced)
- All planned advanced features have been successfully implemented! 🎉

---

## 🛠️ User Action Items (Required by You)
To ensure all current features work correctly, you must complete the following steps outside of the app codebase:

1.  **Google Maps API Key:** 
    *   Go to the [Google Cloud Console](https://console.cloud.google.com/).
    *   Create a project (or select an existing one).
    *   Enable the **Maps SDK for Android**.
    *   Generate an API Key under APIs & Services > Credentials.
    *   Open `D:/android_Project/app/src/main/AndroidManifest.xml` and replace `"YOUR_API_KEY_HERE"` with your actual key.
2.  **Google Sign-In Configuration:**
    *   In the Google Cloud Console, configure the OAuth consent screen.
    *   Create an **OAuth 2.0 Client ID** (Web application type) to generate your Web Client ID.
    *   Open `ParentDashboardScreen.kt` and replace `"YOUR_WEB_CLIENT_ID_HERE.apps.googleusercontent.com"` with your actual Client ID.
3.  **Firebase Setup:**
    *   Ensure your `google-services.json` file (downloaded from the Firebase Console) is placed inside the `app/` directory of this project so Firestore and Auth can connect successfully.
4.  **Firebase Cloud Functions (Push Notifications):**
    *   Upgrade your Firebase project to the **Blaze (Pay-as-you-go)** plan (required to run Node.js backend functions).
    *   Install Node.js on your computer.
    *   Open your terminal and run `npm install -g firebase-tools`.
    *   Run `firebase login` and `firebase init functions` inside your project directory (Choose JavaScript).
    *   Copy the code from `D:/android_Project/firebase_cloud_function.js` into the generated `functions/index.js` file.
    *   Deploy the function by running `firebase deploy --only functions`.