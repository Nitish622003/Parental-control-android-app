# Dark / Light Theme & Material You Dynamic Colors Implementation Plan

This plan details how to implement runtime theme switching (Light Mode, Dark Mode, System Default) with Material 3 dynamic color scheme support for Android 12+ wallpaper colors.

## Proposed Changes

### 1. Preferences & Theme Management
Store theme mode preferences locally.
#### [MODIFY] `PrefsManager.kt`
- Add `saveThemeMode(context: Context, mode: String)` ("LIGHT", "DARK", "SYSTEM").
- Add `getThemeMode(context: Context): String`.

### 2. Material 3 Theme Component
Support dynamic color schemes and runtime theme switching.
#### [MODIFY] `Theme.kt`
- Update `MyApplicationTheme` composable to accept `themeMode: String`.
- Support `dynamicLightColorScheme` and `dynamicDarkColorScheme` on Android 12+ (API 31+).
- Dynamically toggle dark colors vs. light colors based on user selection or system default `isSystemInDarkTheme()`.

### 3. Theme Selector UI Component
Dropdown for switching themes on the TopAppBar.
#### [MODIFY] `MainActivity.kt`
- Create `ThemeSelectorDropdown(currentTheme: String, onThemeSelected: (String) -> Unit)`.
- Wrap the main app contents in `MyApplicationTheme(themeMode = currentTheme)`.
- Render `ThemeSelectorDropdown` inside TopAppBar across `RoleSelectionScreen` and main navigation.