# Digital Wellbeing Badges & Streak Rewards Implementation Plan

This plan details how to implement gamified digital wellbeing tracking, calculating consecutive day streaks for healthy phone habits and awarding achievement badges to the child.

## Proposed Changes

### 1. Data Layer (Firestore Streak & Badge Model)
Define data structures to track streaks and unlocked badges.
#### [MODIFY] `FirestoreManager.kt`
- Create data class `WellbeingStreak(val underLimitStreakDays: Int = 0, val bedtimeStreakDays: Int = 0, val earnedBadges: List<String> = emptyList())`.
- Create `updateWellbeingStreak(familyId: String, streak: WellbeingStreak)`.
- Create `getWellbeingStreakFlow(familyId: String): Flow<WellbeingStreak>`.

### 2. Child Monitoring Service (Streak Evaluator)
Calculate habit streaks and unlock achievement badges.
#### [MODIFY] `AppMonitorService.kt`
- Evaluate screen time usage in periodic loop.
- Increment `underLimitStreakDays` and `bedtimeStreakDays`.
- Unlock badges:
  - 🏆 *"3-Day Screen Time Master"* (Streak >= 3 days)
  - 🌟 *"7-Day Digital Wellbeing Champion"* (Streak >= 7 days)
  - 🌙 *"Bedtime Hero"* (Bedtime streak >= 5 days)

### 3. Child Dashboard (Badge Showcase)
Display earned badges and active streak progress.
#### [MODIFY] `ChildSetupScreen.kt`
- Add a "🏆 My Achievements & Badges" card to the Child Dashboard showing active streaks and unlocked trophies.

### 4. Parent Dashboard UI (Wellbeing Tracker)
Render child achievement badges and streak counters.
#### [MODIFY] `ParentDashboardScreen.kt`
- Collect `getWellbeingStreakFlow`.
- Add a "Digital Wellbeing & Achievement Badges" Card displaying active habit streaks and unlocked badges.