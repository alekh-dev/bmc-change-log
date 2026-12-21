# UAT BUG-05 – Dates shown as raw numbers in "Enq Report Submission/CA First Approval Details"

- **Found:** 04-Nov-2026, UAT (DEV shows the same – e.g. DE 017558: 1792002600000)
- **Item:** TS-048
- **Severity:** Medium

**Steps**
1. DE List › Z1-MH-DE-ENQ-2026-09-17-003707 › employee 4022062 › Workflow Timeline › Enq Report Submission/CA First Approval.
2. Scroll the table to the right.

**Expected:** dates like "29 Oct 2024".

**Actual:** "Report Sanction by CA Order Date" = 1730226600000 and "Acknowledgement of Enquiry Report by Employee" = 1726079400000
(epoch milliseconds); the other dates in the same row are formatted ("23 Oct 2024", "11 Nov 2024").
