# TS-007 - On initiating SDE/FFDE, push records to SAP for Chargesheet, 7.8, Punishment Order, Appeal Order and Review Order.

- Module / area: SAP Integration
- Training session: 11-Sep-2026, point 7
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Home › E-Binder Enquiry card › SAP Approvals (…/ebe/sapApprovals). Create a DE first; the new line shows 'View data' with the 8 fields.

## Actual result
Re-check 30-Oct: SAP Approvals > View data of FFDE 017652 shows exactly the 8 fields DeeqCode, PreqCode (Z1-ENQ-2026-10-30-001953), SanctionNo, SanctionDate (11.01.2027), ChargeType (Marathi), OrderType FFDE, EmpcaType Other, EnqSub.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Sending verified on 29-Oct (Sent to SAP). BUG-16: some DEs have duplicate DE_INITIATE records.

## Screenshots
- R01_view_data_8_fields_DE_017652.png
- TS-007_29-Oct_SAP-Approvals_DE-017640-Sent-to-SAP.png
- TS-007_29-Oct_SAP-list_record-017640-saved-in-SAP.png
