# 🛡️ Parental Control & Family Safety Android Application

A production-grade, commercial Parental Control application built natively for Android using **Jetpack Compose (Material 3)**, **Kotlin Coroutines/Flows**, **Firebase Auth**, **Cloud Firestore**, **Firebase Cloud Messaging (FCM)**, and **Google Maps Compose**.

---

## ✨ Features Overview (24 Core Modules)

### 🔒 Device Protection & Anti-Tamper
* **Settings Anti-Bypass Guard:** Automatically blocks access to Android System Settings (`com.android.settings`) to prevent children from force-stopping or revoking permissions.
* **4-Digit Parent Security PIN:** SHA-256 hashed PIN protection allowing parents to unlock settings or overlay blocks on-device.
* **Tamper Resistance:** Device Admin Receiver (`MyDeviceAdminReceiver`) prevents unauthorized uninstallation.
* **Auto-Boot Recovery:** `BootReceiver` restarts background monitoring automatically on device reboot.

### 📱 Screen Time & App Management
* **Customizable Daily Screen Time Limits:** Slider-based daily allowances (15 mins to 8 hours).
* **App-Specific Limits:** Set individual daily usage allowances per app.
* **Category-Based App Limits:** Group apps into *Games*, *Social Media*, *Entertainment*, and *Education* with group allowances.
* **Always-Allowed Whitelist:** Exempt emergency apps (Phone, Calculator, Messages) from screen time limits.
* **Bedtime & Schedule Mode:** Block device access during overnight or school hours.
* **Instant Remote Lock:** One-tap remote switch to lock/unlock the child device instantly.

### 🌐 Content Filtering & Search Safety
* **Chrome Web Filtering:** Real-time URL inspection to block parent-defined website domains.
* **YouTube Keyword Content Filtering:** Accessibility node traversal scans video titles and blocks inappropriate content.
* **Forced SafeSearch & Restricted Mode:** Enforces `safe=active` parameters on search engines (Google, Bing, DuckDuckGo) and blocks unfiltered results.

### 📍 GPS Location & Geofence Alerts
* **Live GPS Tracking:** Interactive Google Maps view showing real-time location.
* **Circular Geofencing:** Create circular safe/restricted zones on the map.
* **FCM Push Notifications:** Triggers instant push notifications via serverless Firebase Cloud Functions when geofences are crossed.
* **Panic / SOS Emergency Button:** One-tap emergency alert sending live coordinates and high-priority FCM notifications to parents.

### 📹 Remote Monitoring & Media Check-Ins
* **Remote Live Screen Streaming:** 1.5-second fast-frame live video streaming of the child's display using Android 11+ `AccessibilityService.takeScreenshot()`.
* **Quick Snapshot Mode:** Instant 1-second single screen capture.
* **Remote Ambient Audio Check-In:** Record 10 seconds of background mic audio and play back via an in-dashboard player.
* **Child Device Health & Live Status:** Live battery percentage (color-coded), charging state (⚡), network type (Wi-Fi vs Mobile Data), screen state (ON/OFF), active app name, and "Last Active" timestamp.

### 📊 Analytics, History & Rewards
* **Multi-Range Historical Analytics:** Query trends across **11 ranges** (5d, 7d, 15d, 1m, 6m, 12m, 24m, 36m, 48m, 60m, All Time) with custom Compose `Canvas` bar charts and top-app rankings.
* **Call & SMS Activity Logging Feed:** Log incoming/outgoing calls and text messages.
* **App Install/Uninstall Alerts:** Instant alerts when new apps are installed or removed.
* **Bonus Screen Time Rewards ("Chores for Minutes"):** Assign tasks (+15m, +30m, +45m, +60m) that auto-credit to the child's daily allowance upon parent approval.
* **Multi-Lingual Support:** Runtime language switcher for English, Spanish (Español), and Hindi (हिंदी).
* **Monetization & 14-Day Free Trial:** Auto-assigned Pro trial with subscription gating for advanced features.

---

## 🛠️ Tech Stack & Architecture

* **UI Framework:** Jetpack Compose (Material 3), Compose Navigation, Google Maps Compose
* **Language:** 100% Idiomatic Kotlin (Coroutines, StateFlow, Callbacks)
* **Backend:** Firebase Auth, Cloud Firestore (Date-partitioned documents), FCM
* **Services:** AccessibilityService (`AppMonitorService`), Foreground Service (`LocationService`), ContentObserver (`CallLogObserver`), BroadcastReceivers
* **Serverless Backend:** Node.js Firebase Cloud Function (`firebase_cloud_function.js`)
* **Security:** SHA-256 Hashing, `FLAG_IMMUTABLE`, `exported="false"`, `allowBackup="false"`, NoSQL Path Traversal Escaping (`sanitizeDocId`)

---

## 🚀 Setup & Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Nitish622003/Parental-control-android-app.git
   ```
2. **Open in Android Studio** (2024.1+ recommended).
3. **Connect Firebase:** Place your `google-services.json` inside the `app/` folder.
4. **Build & Run:** Deploy to an Android device running API 26+ (Android 8.0+).

---

## 📄 License
This project is open-source and available under the MIT License.