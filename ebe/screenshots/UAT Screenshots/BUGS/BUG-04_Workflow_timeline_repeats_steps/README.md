# UAT BUG-04 – Workflow Timeline shows every step two or three times

- **Found:** 04-Nov-2026, UAT
- **Items:** TS-039, TS-046
- **Severity:** Medium

**Steps**
1. DE List › Z1-MH-DE-ENQ-2026-09-11-003688 › employee 4011404 (FFDE, appeal completed).
2. Look at the Workflow Timeline.

**Expected:** each step once (Case Chargesheet, Dispatch, …, Hearing Completed (Appeal)), hearings numbered 1, 2.

**Actual:** CASE CHARGESHEET ×3, DISPATCH ×3, ACKNOWLEDGE ×3, 7.8 ORDER ×3 … HEARING COMPLETED (APPEAL) ×3;
only 2 hearings exist but the cards are numbered Case Hearing 1, 3, 4, 5, and Case Hearing 4/5 open "Next Case Hearing Details".
The badge still says "12 OF 12 STEPS COMPLETED".

On DEV, DE 017558 / 1689987 also showed "Case Close" three times after an appeal – smaller form of the same problem.
