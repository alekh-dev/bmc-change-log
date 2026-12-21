# TS-008 - SAP does not accept alphanumeric DE numbers; confirm whether SAP validation is to be removed.

- Module / area: SAP Integration
- Training session: 11-Sep-2026, point 8
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: SAP Approvals page (…/ebe/sapApprovals): the status of the line for a DE whose number has letters. Shows 'Sent to SAP' only after SAP fixes their side.

## Actual result
Re-check 30-Oct: 'Sent to SAP' tab lists HO-MH-DE-ENQ-2026-10-29-017640 (alphanumeric DE number) as Sent to SAP (verified EBE-10014, authorised EBE-10017).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Re-checked on live UAT (no new record sent today).

## Screenshots
- R01_sent_to_SAP_tab.png
- TS-008_29-Oct_DE-number-with-letters-Sent-to-SAP.png
- TS-008_29-Oct_SAP-list_record-017640-saved-in-SAP.png
