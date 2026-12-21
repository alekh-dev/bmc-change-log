# TS-021 - Display Punishment Order details in Review process for revision or retention.

- Module / area: Review
- Training session: 11-Sep-2026, point 21
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Review List › open the case (…/ebe/ReviewDetail/…) › Actions › Review step.

## Actual result
Review of closed test DE DE-CELL-...-017560 (as alekhdev): Request Review, Submit to CA, Accept Review, Appoint Review Officer and Hearing (Review) submitted; Request Review and Hearing Completed (Review) both show 'Punishment Order Details' (order 23, '3 - ठपका'); the officer records the revised or retained order in 'Review Order Description'.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Difference from Appeal: Review Order Description is a free-text box, while the Appeal form (TS-051) has a dropdown of the 118 codes; Department may want the same dropdown here. Accept Review table shows raw/misspelt keys REVIEW_DISPATCH_DATE, REWIEW_SANCTION_NUMBER. Hearing Completed (Review) not submitted.

## Screenshots
- 00_appeal017494_EBE-10014_actions_menu.png
- 00_appeal017494_EBE-10017_actions_menu.png
- 00_appeal017494_alekhdev_actions_menu.png
- 01_review_017560_no_actions.png
- 02_review_017560_EBE-10017_no_actions.png
- 02_review_017560_alekhdev_actions_menu.png
- 03_request_review_actions_menu.png
- 03_request_review_form_opened.png
- 04_request_review_punishment_details.png
- 05_request_review_actions_menu.png
- 05_request_review_form_opened.png
- 06_request_review_after_submit_message.png
- 06_request_review_filled.png
- 07_next_actions_menu.png
- 10_Appoint_Review_Officer_after_submit_message.png
- 10_Appoint_Review_Officer_filled.png
- 10_form_actions_menu.png
- 10_form_form_opened.png
- 10_menu_actions_menu.png
- 11_Hearing__Review__after_submit_message.png
- 11_Hearing__Review__filled.png
- 11_form_actions_menu.png
- 11_form_form_opened.png
- 11_menu_actions_menu.png
- 12_menu_actions_menu.png
- 13_hearing_completed_review_actions_menu.png
- 13_hearing_completed_review_form_opened.png
- 14_hearing_completed_review_punishment_details.png
- 15_review_order_description_revise_or_keep_options.png
- 8_Submit_To_Competent_Authority__Review__after_submit_message.png
- 8_Submit_To_Competent_Authority__Review__filled.png
- 8_form_actions_menu.png
- 8_form_form_opened.png
- 8_menu_actions_menu.png
- 9_Accept_Review_after_submit_message.png
- 9_Accept_Review_filled.png
- 9_form_actions_menu.png
- 9_form_form_opened.png
- 9_menu_actions_menu.png
