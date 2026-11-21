# Bonus Screen Time Rewards System ("Chores for Minutes") Implementation Plan

This plan details how to implement a task and reward system, allowing parents to assign chores/tasks (e.g. "Clean your room", "Finish homework") with bonus minute rewards that automatically credit to the child's daily screen time allowance upon parent approval.

## Proposed Changes

### 1. Data Layer (Firestore Chore & Reward Model)
Define structures for chores, completion states, and bonus minute credits.
#### [MODIFY] `FirestoreManager.kt`
- Create data class `ChoreTask(val id: String, val title: String, val bonusMinutes: Int, val isCompletedByChild: Boolean = false, val isApprovedByParent: Boolean = false)`.
- Create `addChoreTask(familyId: String, title: String, bonusMinutes: Int)`.
- Create `updateChoreStatus(familyId: String, taskId: String, isCompleted: Boolean, isApproved: Boolean)`.
- Create `getChoreTasksFlow(familyId: String): Flow<List<ChoreTask>>`.

### 2. Child Dashboard (Chore Checklist)
Allow children to view assigned chores and mark them as done.
#### [MODIFY] `ChildSetupScreen.kt`
- Add a "📋 My Chores & Bonus Time" checklist section.
- Display assigned chores and bonus rewards (e.g., *"Clean your room - Reward: +30 mins"*).
- Include a "Mark Done" button that updates `isCompletedByChild = true`.

### 3. Parent Dashboard UI (Chore Manager & Grant Rewards)
Allow parents to create chores and approve completed tasks to grant extra screen time.
#### [MODIFY] `ParentDashboardScreen.kt`
- Add a "Screen Time Rewards (\"Chores for Minutes\")" Card.
- Include input field and chip selector for +15m, +30m, +45m, +60m reward minutes.
- When child marks a chore completed, display a prominent **"Approve & Grant +X Mins"** button.
- Approving automatically credits `bonusMinutes` directly to the child's daily screen time allowance!