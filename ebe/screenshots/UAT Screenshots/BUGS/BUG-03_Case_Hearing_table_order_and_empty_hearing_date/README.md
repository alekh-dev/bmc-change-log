# UAT BUG-03 – Case Hearing table: Date of Hearing last and empty for Hearing-1

- **Found:** 04-Nov-2026, UAT
- **Items:** TS-047, TS-046
- **Severity:** Medium

**Steps**
1. DE List › Z7-MH-DE-ENQ-2026-09-16-003703 › employee 3620689 › Workflow Timeline › Case Hearing 1.
2. Same on Z1-MH-DE-ENQ-2026-09-17-003707 › employee 4022062.

**Expected (as on DEV, TS-047 passed there):** columns Hearing Number, Date of Hearing, Hearing Stage, Description, Next Hearing Date;
Hearing-1 has its Date of Hearing.

**Actual on UAT:** columns Hearing Number, Hearing Stage, Description of Hearing, Next Hearing Date, **Date of Hearing** (last);
Hearing-1 shows "—" for Date of Hearing, so the timeline card "Case Hearing 1" has no date badge (Case Hearing 2 has one).

**Note:** the UAT cases were created in September; check whether the UAT backend has the DEV fix for the hearing date
(the frontend on UAT is the current one). Re-check with a new hearing once a Level 3 account is available.
