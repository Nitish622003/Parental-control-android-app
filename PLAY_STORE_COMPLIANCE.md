# 📋 Google Play Store Policy & Permission Compliance Disclosures

This document provides official Google Play Policy compliance declarations and justifications for all sensitive permissions and API surfaces requested by the Parental Control Application.

---

## 1. Accessibility Service (`ACCESSIBILITY_SERVICE`)

* **Declared Purpose:** Core Parental Control & Child Safety Monitoring.
* **Justification:** `AppMonitorService` uses the Android Accessibility API strictly to detect foreground app launches, scrape browser URLs (Chrome) for web filtering, scan YouTube video titles for parent-configured blocked keywords, enforce forced SafeSearch, and block access to Android System Settings (`com.android.settings`) to prevent anti-tampering/uninstallation by the child.
* **Data Privacy:** Accessibility data is processed locally on-device in real-time and is **NEVER** sold, shared with third parties, or used for advertising.
* **Prominent Disclosure:** A mandatory prominent disclosure card is presented during the child device setup onboarding screen (`ChildSetupScreen.kt`) explaining why Accessibility access is required before the user is directed to Android Settings.

---

## 2. Sensitive Permissions Audit

### A. Location Permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `ACCESS_BACKGROUND_LOCATION`)
* **Purpose:** Real-time child GPS tracking, circular geofence boundary monitoring, and high-speed driving safety warnings.
* **Justification:** Required for child physical safety features (e.g., location map, geofence alerts, and emergency SOS alerts).
* **Usage:** `LocationService` operates as a foreground service with a persistent notification.

### B. Microphone Access (`RECORD_AUDIO`)
* **Purpose:** Remote Emergency Ambient Audio Check-In.
* **Justification:** Allows parents to trigger a short 10-second background ambient audio check-in when safety concerns arise or when the SOS panic button is pressed.
* **Usage:** Operates strictly on-demand when requested by the paired parent account. Audio files are processed securely for parent playback only.

### C. Telephony & Communication (`READ_CALL_LOG`, `RECEIVE_SMS`, `READ_SMS`, `READ_CONTACTS`)
* **Purpose:** Call and SMS activity logging feed, trusted contacts management, and call blocking.
* **Justification:** Enables parents to monitor incoming/outgoing calls and text messages to protect children against strangers, spammers, and cyberbullying.
* **Compliance:** Aligns with Google Play's "Default SMS/Call Handler or Parental Control" exception guidelines.

### D. Overlay Permission (`SYSTEM_ALERT_WINDOW`)
* **Purpose:** On-screen block overlay when screen time limits, bedtime schedules, or blocked apps are launched.
* **Justification:** Renders a full-screen block overlay preventing child access to restricted apps. Includes an "Enter Parent PIN" unlock button for parent maintenance.

---

## 3. Data Safety & Encryption

* **Data Encryption in Transit:** All device logs, locations, and rules are encrypted using TLS 1.3 / HTTPS.
* **Data Encryption at Rest:** Firestore database documents and SHA-256 hashed Parent PINs are stored securely with Google Cloud infrastructure encryption.
* **Data Retention & Deletion:** Parents can delete family data at any time by signing out or deleting their account.

---

## 4. User Account & Identity Policy

* **Auth Methods:** Firebase Authentication (Email/Password & Google Sign-In via Credential Manager).
* **Family Linking:** Cryptographically secure 6-character family linkage tokens prevent unauthorized account pairing.