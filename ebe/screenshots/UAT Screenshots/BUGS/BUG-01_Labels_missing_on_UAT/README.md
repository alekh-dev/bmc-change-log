# UAT BUG-01 – E-Binder labels missing on UAT (raw keys on screen)

- **Found:** 04-Nov-2026, uat.tattvafoundation.org, user alekhuat, language English
- **Items:** TS-024, TS-063 (and every screen that uses one of the missing labels)
- **Severity:** Medium

**Steps**
1. DE List › open Z1-MH-DE-ENQ-2026-09-11-003688 (or any DE).
2. Look at the field next to "Designation of Ordering Authority".
3. Open employee 4011404 › Workflow Timeline › 7.8 Order (on DE-CELL-…-003702).

**Expected:** "Designation of Sanctioning Authority" (Marathi "मंजुरी देणाऱ्या प्राधिकाऱ्याचे पदनाम"), "Enquiry Type" – as on DEV.

**Actual:** the raw keys "EBE_DESIGNATION_OF_SANCTIONING_AUTHORITY" and "ENQUIRYTYPE" are shown.

**Cause:** the labels were uploaded on DEV only. Compared with DEV (localization service, tenant mh):
missing on UAT – rainmaker-common: 285 en_IN / 293 mr_IN (53 / 57 of them EBE_*); rainmaker-ebe: all 15 (en_IN and mr_IN).

**Fix:** upload the missing labels to UAT (ebinder-v1/migration/localisation/upload_labels.sh with HOST=uat.tattvafoundation.org,
plus the DEV-only labels). Needs approval – writes to the UAT server.
