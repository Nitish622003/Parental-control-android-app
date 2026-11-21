# Historical Activity Logs & Range Analytics Implementation Plan

This plan details how to implement multi-range historical tracking (5 Days, 7 Days, 15 Days, 1 Month, 6 Months, up to 60 Months & All Time) with aggregated usage stats and adaptive Compose charts for the Parent Dashboard.

## Proposed Changes

### 1. Data Layer (Firestore Time-Range Aggregation)
Add range-based query methods for historical analytics.
#### [MODIFY] `FirestoreManager.kt`
- Update `updateUsageStats`: Save daily stats under `stats/YYYY-MM-DD` and `stats/daily`.
- Create `getUsageStatsForRangeFlow(familyId: String, daysLimit: Int)`:
  - Supports ranges: `5`, `7`, `15`, `30` (1 Mo), `180` (6 Mo), `365` (12 Mo), `730` (24 Mo), `1095` (36 Mo), `1460` (48 Mo), `1825` (60 Mo), and `-1` (All Time).
  - Queries Firestore for documents between the calculated start date and today.
  - Returns aggregated total screen time, daily average, per-app totals, and daily totals map.

### 2. Child Monitoring Service (Date Persistence)
#### [MODIFY] `AppMonitorService.kt`
- Save daily usage stats under today's date key (`YYYY-MM-DD`).

### 3. Parent Dashboard History UI (Multi-Range Selector & Adaptive Chart)
Build the range-filtered analytics UI.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add a "Historical Analytics" Card.
- **Time-Range Dropdown Selector:** Options for `5 Days`, `7 Days`, `15 Days`, `1 Month (30d)`, `6 Months`, `12 Months (1 yr)`, `24 Months (2 yrs)`, `36 Months (3 yrs)`, `48 Months (4 yrs)`, `60 Months (5 yrs)`, and `All Time`.
- **Range Summary Header:** Displays "Total Usage" and "Daily Average" for the chosen timeframe.
- **Adaptive Compose Bar Chart:** Draws a Canvas bar chart reflecting usage trends across the selected range.
- **Aggregated App Breakdown:** Shows total hours/minutes spent on each app during the selected timeframe with progress bars.