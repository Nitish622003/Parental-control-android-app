/**
 * ============================================================================
 * FIREBASE CLOUD FUNCTION FOR PARENTAL CONTROL APP (Geofence Alerts)
 * ============================================================================
 *
 * IMPORTANT: This script needs to be deployed to Firebase Cloud Functions.
 *
 * Prerequisites:
 * 1. Install Node.js
 * 2. Run: `npm install -g firebase-tools`
 * 3. Run: `firebase login`
 * 4. Run: `firebase init functions` (Choose JavaScript)
 * 5. Copy the contents of this file into the generated `functions/index.js`
 * 6. Make sure your Firebase project is on the "Blaze" plan.
 * 7. Run: `firebase deploy --only functions`
 */

const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

/**
 * Trigger: Fires whenever a new document is created in the `alerts` subcollection
 * Path: family_rules/{familyId}/alerts/{alertId}
 */
exports.sendGeofenceAlert = functions.firestore
    .document("family_rules/{familyId}/alerts/{alertId}")
    .onCreate(async (snap, context) => {
        const alertData = snap.data();
        const familyId = context.params.familyId;

        console.log(`New alert for family ${familyId}:`, alertData);

        try {
            // 1. Fetch the parent's FCM token from the root family document
            const familyDocRef = admin.firestore().collection("family_rules").doc(familyId);
            const familyDocSnap = await familyDocRef.get();

            if (!familyDocSnap.exists) {
                console.log(`No family document found for ID: ${familyId}`);
                return null;
            }

            const fcmToken = familyDocSnap.data().fcmToken;
            if (!fcmToken) {
                console.log(`No FCM token found for family ${familyId}. Parent might not have logged in yet or denied permissions.`);
                return null;
            }

            // 2. Format the push notification message based on the alert type
            let payload = {};

            if (alertData.type === "SOS") {
                payload = {
                    notification: {
                        title: "🚨 SOS EMERGENCY ALERT 🚨",
                        body: `Your child needs help NOW! Location: ${alertData.lat}, ${alertData.lng}`,
                    },
                    token: fcmToken,
                };
            } else if (alertData.type === "APP_CHANGE") {
                const actionText = alertData.isInstall ? "installed" : "uninstalled";
                const appName = alertData.appName || alertData.packageName;
                payload = {
                    notification: {
                        title: "App Alert 📱",
                        body: `Your child just ${actionText} ${appName}.`,
                    },
                    token: fcmToken,
                };
            } else {
                // Default to Geofence behavior
                const transitionText = alertData.transitionType === "ENTER" ? "entered" : "left";
                const geofenceName = alertData.geofenceId || "a monitored area";

                payload = {
                    notification: {
                        title: "Geofence Alert! 📍",
                        body: `Your child has just ${transitionText} ${geofenceName}.`,
                    },
                    token: fcmToken,
                };
            }

            // 3. Send the message via FCM Admin SDK
            const response = await admin.messaging().send(payload);
            console.log("Successfully sent push notification:", response);

            return null;

        } catch (error) {
            console.error("Error sending push notification:", error);
            return null;
        }
    });