# UAT BUG-02 – Marathi step counter reads "12 out of 9"

- **Found:** 04-Nov-2026, UAT (also on DEV – same code)
- **Item:** TS-039 (and TS-024 Marathi)
- **Severity:** Low

**Steps**
1. Language मराठी. DE List › DE-CELL-MH-DE-ENQ-2026-09-16-003702 › employee 1689987.
2. Look at the badge on the Workflow Timeline.

**Expected:** "12 पैकी 9 टप्पे पूर्ण" (9 out of 12), like English "9 OF 12 STEPS COMPLETED".

**Actual:** "9 पैकी 12 टप्पे पूर्ण" – in Marathi this means 12 out of 9.

**Cause:** WorkflowTimeline.jsx builds `${done} ${t("EBE_OF")} ${total} ${t("EBE_STEPS_COMPLETED")}`; Marathi needs the total first.
Fix in code (one label with both numbers, e.g. EBE_STEPS_PROGRESS = "{{done}} of {{total}} steps completed" / "{{total}} पैकी {{done}} टप्पे पूर्ण").
