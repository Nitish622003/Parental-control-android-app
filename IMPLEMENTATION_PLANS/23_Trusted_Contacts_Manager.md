# Trusted Contacts Manager & Call Blocker Implementation Plan

This plan details how to sync the child's contacts to the cloud, allowing parents to view saved contacts remotely and block suspicious or unknown phone numbers.

## Proposed Changes

### 1. Permissions & Manifest
Declare contacts reading permissions.
#### [MODIFY] `AndroidManifest.xml`
- Add `READ_CONTACTS` permission.

### 2. Data Layer (Firestore Contacts & Blocklist Sync)
Manage contact lists and blocked number sets.
#### [MODIFY] `FirestoreManager.kt`
- Create data class `ContactItem(val name: String, val number: String, val isBlocked: Boolean = false)`.
- Create `updateContactsList(familyId: String, contacts: List<ContactItem>)`.
- Create `updateBlockedContacts(familyId: String, blockedNumbers: List<String>)`.
- Create `getContactsFlow(familyId: String)` and `getBlockedContactsFlow(familyId: String)`.

### 3. Child Background Service (Contact List Sync)
Read and sync saved contacts from the child's device.
#### [MODIFY] `LocationService.kt`
- Query `ContentResolver` on `ContactsContract.CommonDataKinds.Phone.CONTENT_URI` to fetch saved contact names and phone numbers.
- Sync the contact list to Firestore.

### 4. Child Onboarding Updates
#### [MODIFY] `ChildSetupScreen.kt`
- Add a permission request card for Contacts Access.

### 5. Parent Dashboard UI (Contact Manager Widget)
Display contacts list with individual block switches.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getContactsFlow` and `getBlockedContactsFlow`.
- Add a "Trusted Contacts & Call Blocker" Card (tagged with `👑 PRO` badge if on Free plan).
- Display contacts list with name, phone number, and a "Block" toggle switch.