# TS-012 - Send SMS along with email to the accused employee regarding the Chargesheet.

- Module / area: Notifications
- Training session: 11-Sep-2026, point 12
- UAT status: **Blocked** (30-Oct-2026, Alekh Banshwar)
- Where to test: Employee Master, then DE page > Actions > Chargesheet. Check your own email and mobile.

## Actual result
App part works (CASE CHARGESHEET FFDE reached); email and SMS not received.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Blocked): Not re-run (already tried 30-Oct on DE HO-MH-DE-ENQ-2026-10-29-017640, employee 8955837). Blocked by the UAT mail/SMS service setup (mail service topic, sms.enabled, DLT template id); see EBE_Manual_Test_Steps.md TS-012.

## Screenshots
- step1_new-employee-8955837-added_148.png
- step2_DE-017640-employee-8955837-added_152.png
- step3_chargesheet-form-filled_153.png
- step4_chargesheet-submitted-processed-list_154.png
