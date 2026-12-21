# TS-067 - Remove Dispatch No./Date of 7.8 Order; move Order No./Order Date of 7.8 Order in their place.

- Module / area: FFDE – 7.8 Order
- Training session: 23-Sep-2026 (Additional Obs.), point 9
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail (FFDE) › Actions › 7.8 Order form: Order No. and Order Date at the top, no Dispatch No. / Date.

## Actual result
Re-check 30-Oct on FFDE 017495: 7.8 Order form starts with 'Order Number of 7.8 Order' / 'Order Date of 7.8 Order', no Dispatch No./Date; after saving, the Case Assigning details table shows Order no./date, CA, 'Chargesheet Dispatch Number' = UAT-78D-040 (from 7.8 Report Dispatch) and no empty dispatch columns.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Re-checked on live UAT.

## Screenshots
- R01_78_order_form_order_no_date_at_top.png
- R02_78_details_table_dispatch_number_from_report_dispatch.png
- TS-067_28-Oct_7.8-order-form_empty.png
- TS-067_28-Oct_7.8-order-form_filled.png
- TS-067_28-Oct_Case-Close_7.8-order-details-recap.png
