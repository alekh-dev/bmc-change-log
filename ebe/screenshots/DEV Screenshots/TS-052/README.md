# TS-052 - Wherever data is pushed to SAP, verification by Level 2; authorisation by Level 1 and 1A.

- Module / area: SAP Integration / Roles
- Training session: 16-Sep-2026, point 29
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: SAP Approvals page (…/ebe/sapApprovals). Login as Level 2 (Verify) and as Level 1 / 1A (Authorise, a different person). Create a DE first.

## Actual result
Re-check 30-Oct: tabs All / Waiting for approval / Rejected / Sent to SAP; new DEs appear as 'Waiting for verification'; Level 1A (EBE-10017) sees only View data; Level 2 verify -> 'Waiting for authorisation'; the verifier (EBE-10014, also Level 1) gets no Authorise button ('You verified this record, so another officer must authorise it.'); Level 2 reject -> Rejected tab with reason; Level 3 has no SAP Approvals link.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Final authorise by a different officer not repeated (would send test data to SAP; done on 29-Oct). Record 017650A left 'Waiting for authorisation'. BUG-16: duplicate DE_INITIATE records for the same DE.

## Screenshots
- R01_sap_approvals_EBE-10016.png
- R02_L1A_only_view_before_verify.png
- R03_L3_home_no_SAP_link.png
- R04_verified_waiting_for_authorisation.png
- R06_rejected_tab.png
- TS-052_29-Oct_SAP-Approvals_Level-2-officer-profile-EBE-10014.png
- TS-052_29-Oct_SAP-Approvals_Sent-to-SAP_verified-EBE-10014_authorised-EBE-10017.png
