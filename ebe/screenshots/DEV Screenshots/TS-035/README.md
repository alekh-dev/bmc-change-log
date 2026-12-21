# TS-035 - Provide preview of uploaded file before proceeding.

- Module / area: Chargesheet
- Training session: 16-Sep-2026, point 10
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Chargesheet form › upload the PDF: preview before Submit.

## Actual result
Chargesheet form (SDE 017645A): after uploading a PDF the form shows 'File uploaded successfully', the file name and a Preview button; Preview opens the uploaded PDF in a new tab before Submit.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Test PDF 'UAT_TEST_preview.pdf' uploaded to the filestore only; the Chargesheet was not submitted.

## Screenshots
- 00_chargesheet_form_before_upload.png
- 01_after_upload_preview.png
- 02_preview_opens_uploaded_pdf_in_new_tab.png
- 03_cancel_clicked_not_submitted.png
