<div align="center">

# 📘 BMC Change Log

**Change logs · audits · release notes · test evidence · reference data**

`E-Binder (EBE)` &nbsp;•&nbsp; `Mahila Bachat Gat (MBG)` &nbsp;•&nbsp; `E-Market` &nbsp;•&nbsp; `Infra`

</div>

---

## 📑 Table of Contents

- [Quick Overview](#-quick-overview)
- [Latest Updates](#-latest-updates)
- [Folder Structure](#-folder-structure)
- [Folder Details](#-folder-details)
- [Conventions](#-conventions)

---

## 🧭 Quick Overview

| Folder | Purpose | Start here |
|---|---|---|
| 📂 [`ebe/`](ebe/) | E-Binder (Enquiry Binder) docs, UAT, SAP, screenshots | [EBE_CHANGE_LOG.md](ebe/EBE_CHANGE_LOG.md) |
| 📂 [`mbg/`](mbg/) | Mahila Bachat Gat module documentation | [mbg/README.md](mbg/README.md) |
| 📂 [`ebinder-audit/`](ebinder-audit/) | E-Binder audit, test cases, issues | [EBINDER_PROJECT_AUDIT.pdf](ebinder-audit/EBINDER_PROJECT_AUDIT.pdf) |
| 📂 [`project-audit/`](project-audit/) | Whole-project audit and security reports | [PROJECT_AUDIT.pdf](project-audit/PROJECT_AUDIT.pdf) |
| 📂 [`infra/`](infra/) | Infrastructure notes and service configs | [BMC_Planning_FAQ_Summary.md](infra/BMC_Planning_FAQ_Summary.md) |
| 📂 [`legecy-data/`](legecy-data/) | Legacy data upload spreadsheets | — |

---

## 🆕 Latest Updates

| Date | Document | Description |
|---|---|---|
| 2026-12-24 | [Daily Log – alekh](2026-12-24-alekh-daily.md) | BMC inbox `_getAll` performance; ebinder analytics legacy chunk size |
| 2026-12-18 | [Security Audit Report](project-audit/SECURITY_AUDIT_REPORT_2026-12-18.md) | Latest security audit |
| 2026-12-15 | [Production Release Notes](2026-12-15-prod-release-notes.md) | `PROD-RELEASE-15-12-2026` |
| 2026-12-15 | [Daily Log – alekh](2026-12-15-alekh-daily.md) | Daily change summary |
| 2026-12-03 | [Security Audit Report](project-audit/SECURITY_AUDIT_REPORT_2026-12-03.md) | Earlier security audit |

---

## 🌳 Folder Structure

```text
change-log/
├── 📄 README.md
├── 📄 2026-12-15-prod-release-notes.md
├── 📄 2026-12-15-alekh-daily.md
├── 📄 2026-12-24-alekh-daily.md
├── 📄 analytics_api_analysis.docx
├── 📊 de_enquiry_compare.xlsx
├── 🧾 Designation.json
├── 🧾 boundary-data.json
├── 🧾 sap_localisation_payload.json
├── 📕 Ward_Split_Handover.pdf
├── 🖼️ zone_ward.jpeg
│
├── 📂 ebe/                          E-Binder module
│   ├── EBE_CHANGE_LOG.md
│   ├── EBINDER_MODULE_COMPLETE_DOCUMENTATION.md
│   ├── EBE_Manual_Test_Steps.md
│   ├── EBE_Charges_Marathi_Localization.json
│   ├── UAT_Fixes_2026-10-30.md
│   ├── UAT_Report_2026-10-30.md
│   ├── UAT_Test_Guide.docx
│   ├── Ebinder Demo – UAT Observations 25_11_2026.docx
│   ├── eBinder_Workflow_Missing_Actions_Prod.md
│   ├── eBinder_Workflow_UAT_vs_Prod_Comparison.docx
│   ├── userrole.md
│   ├── analytics/
│   │   ├── README.md
│   │   ├── EBE_Analytics_Records_API.pdf
│   │   └── EBE_Analytics_Refresh_Cooldown.pdf
│   ├── master-data/                 8 department / designation / code sheets
│   ├── reports/                     4 enquiry & case-type reports
│   ├── sap/
│   │   ├── sap_integration.md
│   │   ├── EBE_SAP_Integration_Field_Spec.xlsx
│   │   ├── Final Punishment Code in SAP.xlsx
│   │   ├── SAP_Integration_Specs/   payloads v1 / v2 (.md + .pdf)
│   │   └── TS-007_new_sap_api_paused/
│   ├── screenshots/
│   │   ├── DEV Screenshots/         TS-xxx, BUGS, BUGS_retest, CR_CHECK, UI_*
│   │   ├── UAT Screenshots/         TS-xxx, BUGS, _setup
│   │   └── UI_DROPDOWN_DEMO/        DE / PE / Appeal status filters
│   ├── trace-id/
│   │   ├── TRACE_ID_ANALYSIS.md
│   │   └── *_TRACE_ID_SETUP.md      EBE, Inventory, E-Market, Aadhar,
│   │                                Deonar, BMC, Employee service
│   └── workflow-localization/
│       ├── prod/   (en, mr)
│       ├── uat/    (en, mr)
│       └── *_payload_*.json
│
├── 📂 mbg/                          Mahila Bachat Gat module
│   ├── README.md
│   ├── 01_scheme_overview.md
│   ├── 02_backend_service.md
│   ├── 03_frontend_module.md
│   ├── 04_mdms_and_workflow.md
│   ├── 05_deployment.md
│   ├── 06_scheme_management.md
│   ├── MBG_WORKFLOW.md
│   ├── GENDER BUDGET SCHEME MODULE .md
│   ├── Employee Portal Wireframes (English, Marathi).pdf
│   ├── scheme-frontend-data/
│   └── training/
│
├── 📂 ebinder-audit/
│   ├── EBINDER_PROJECT_AUDIT.pdf
│   ├── EBINDER_TEST_CASES.pdf
│   ├── EBINDER_RECOMMENDATIONS.pdf
│   └── EBINDER_ISSUES_AND_BUGS.xlsx
│
├── 📂 project-audit/
│   ├── PROJECT_AUDIT.pdf
│   ├── RECOMMENDATIONS.pdf
│   ├── CRITICAL_ISSUES.xlsx
│   ├── FUNCTIONAL_ISSUES.xlsx
│   ├── PERFORMANCE_ISSUES.xlsx
│   ├── SECURITY_AUDIT_REPORT_2026-12-03.md
│   ├── SECURITY_AUDIT_REPORT_2026-12-18.md
│   └── modules/                     per-service SECURITY_*.md
│
├── 📂 infra/
│   ├── BMC_Planning_FAQ.pdf
│   ├── BMC_Planning_FAQ_Summary.md
│   ├── Services.zip
│   └── Services/                    k9s, README, uat/, new-devb/
│
├── 📂 legecy-data/                  legacy upload spreadsheets
└── 📂 .github/modernize/            tooling hooks
```

---

## 🔍 Folder Details

### 🗂️ `ebe/` — E-Binder (Enquiry Binder)

| Sub-folder | Contents |
|---|---|
| `analytics/` | Analytics dashboard change docs and API PDFs |
| `master-data/` | Department, designation, personnel and BMC code spreadsheets |
| `reports/` | DE/PE enquiry comparisons, case-type changes |
| `sap/` | SAP integration specs, payloads, paused TS-007 new API |
| `screenshots/` | DEV and UAT test evidence per `TS-xxx` item, plus `BUGS` |
| `trace-id/` | Trace ID setup guide for each backend service |
| `workflow-localization/` | English / Marathi workflow localisation for UAT and PROD |

### 🗂️ `mbg/` — Mahila Bachat Gat

Numbered docs `01`–`06` walk through overview → backend → frontend → MDMS/workflow → deployment → scheme management. Also holds wireframes and training trackers.

### 🗂️ `project-audit/` & `ebinder-audit/`

Audit PDFs, issue trackers (`.xlsx`) and dated security reports, with per-service breakdowns under `project-audit/modules/`.

### 🗂️ `infra/`

Planning FAQ and service configuration bundles (UAT and new DEV).

---

## 📏 Conventions

- **Dated files** use `YYYY-MM-DD-` prefix (e.g. `2026-12-15-prod-release-notes.md`).
- **Screenshots** are grouped by environment (`DEV` / `UAT`) and then by tracker item `TS-xxx`; bug evidence lives in `BUGS/`.
- **Localisation** payloads end in `_en` / `_mr` for English / Marathi.
