# ProGuard / R8 Rules for Parental Control Application

# Keep Firebase Firestore Data Models (Prevents reflection minification errors)
-keepclassmembers class com.example.myapplication.FirestoreManager$** {
    <fields>;
    <methods>;
}
-keep class com.example.myapplication.AppInfo { *; }
-keep class com.example.myapplication.FirestoreManager$BedtimeSchedule { *; }
-keep class com.example.myapplication.FirestoreManager$FocusSchedule { *; }
-keep class com.example.myapplication.FirestoreManager$UserSubscription { *; }
-keep class com.example.myapplication.FirestoreManager$RangeUsageStats { *; }
-keep class com.example.myapplication.FirestoreManager$GeofenceRule { *; }
-keep class com.example.myapplication.FirestoreManager$SmsLogEntry { *; }
-keep class com.example.myapplication.FirestoreManager$CallLogEntry { *; }
-keep class com.example.myapplication.FirestoreManager$ContactItem { *; }
-keep class com.example.myapplication.FirestoreManager$ChoreTask { *; }
-keep class com.example.myapplication.FirestoreManager$DeviceHealth { *; }
-keep class com.example.myapplication.FirestoreManager$WellbeingStreak { *; }

# Firebase Services
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Google Play Services & Maps
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Kotlin Coroutines
-keep class kotlinx.coroutines.** { *; }

# Android Accessibility Service
-keep class com.example.myapplication.AppMonitorService { *; }
-keep class com.example.myapplication.LocationService { *; }
