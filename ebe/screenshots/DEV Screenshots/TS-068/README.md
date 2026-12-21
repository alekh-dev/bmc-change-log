# TS-068 - Rename Sanction No./Date to Order No./Order Date; auto-fetch from Final Enquiry Report Approval form.

- Module / area: Punishment Order – FFDE
- Training session: 23-Sep-2026 (Additional Obs.), point 17
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail (FFDE) › Actions › Punishment Ordered (FFDE): Order No. and Order Date prefilled; add punishments and save. Needs a case where the 7.8 Order code is not 2, 20, 23 or 25.

## Actual result
FFDE 017558: after Enquiry Report Approval (CA order UAT-CA-ORDER-068, 30/10/2026) the Order/Punishment Order form shows 'Order Number' and 'Order Date' already filled with those values. Saved with codes 3 and 4; reopened: Punishment Order Details shows 'UAT-CA-ORDER-068', '3 - ठपका, 4 - दंड', 30 Oct 2026.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Submitted as Level 3 with the user's OK (test DE 017558, subject 'Test2'). Case now at PUNISHMENT ORDER REVIEW.

## Screenshots
- 01_DE017558_enquiry_report_approval_actions_menu.png
- 01_DE017558_enquiry_report_approval_form_opened.png
- 02_enquiry_report_approval_filled.png
- 03_enquiry_report_approval_after_submit_message.png
- 04_DE017558_actions_menu.png
- 05_punishment_order_two_codes_filled.png
- 06_punishment_order_after_submit_message.png
- 07_reopened_punishment_order_saved.png
