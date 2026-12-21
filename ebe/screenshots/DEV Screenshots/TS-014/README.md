# TS-014 - Case Received Date to be greyed out for Level 3; after assignment, Enquiry Officer enters Case Received Date in their login and workflow proceeds.

- Module / area: Case Assigning
- Training session: 11-Sep-2026, point 14
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE page of a DE in your own zone > Actions > Case Assigning form (after 7.8 Order)

## Actual result
Re-check 30-Oct: as Level 3 (EBE-10015), Case Assigning of FFDE 017652 (employees 8955901/8955902): 'Case Receive Date' is grey, empty, without '*' and disabled, while 'Enquiry Officer Appointment Order*' is editable.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Enquiry Officer part (filling Case Receive Date) still not testable: no ENQUIRY_OFFICER-only login.

## Screenshots
- R01_level3_case_receive_date_grey_no_star.png
- step01_alekhdev-login_DE-017640-HO-zone-1-of-12-steps_159.png
- step02_Neeraj-Level3_DE-017558-Z1-status-DISPATCH-FFDE_160.png
- step03_Acknowledge-form-filled_161.png
- step04_Employee-Reply-form-filled_162.png
- step05_7.8-Order-form-punishment-code-2-closes-case_163.png
- step06_7.8-Order-form-punishment-code-25-closes-case_164.png
- step07_7.8-Order-punishment-code-list-only-2-20-23-25_165.png
- step08_7.8-Order-form-punishment-code-EMPTY_166.png
- step09_PASS_Case-Assigning-form-Case-Receive-Date-grey-empty_167.png
