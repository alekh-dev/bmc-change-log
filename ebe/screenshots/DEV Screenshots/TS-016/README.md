# TS-016 - Reduce space between Punishment Code and Description so the full description is visible.

- Module / area: Punishment Order
- Training session: 11-Sep-2026, point 16
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Punishment Ordered (Order/Punishment Order form): Punishment Code and Description.

## Actual result
Order/Punishment Order (FFDE 017558): the code list has Code and Description columns with an 8 px gap on all 118 rows; no description is cut off (longest, code 24, fully shown). The selected code shows as '3 - ठपका' with the full description.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Measured in the browser; evidence of list, long description and selected value.

## Screenshots
- 01_punishment_code_list_open.png
- 02_long_description_in_list.png
- 03_code_3_selected_description_shown.png
