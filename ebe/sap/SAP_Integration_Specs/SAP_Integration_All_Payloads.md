# SAP Integration — All Payloads (eBinder → SAP)

**Project:** BMC – Enquiry Binder (EBE), backend `ebinder-v1`
**For:** SAP team
**Written:** 2026-11-05

---

## Overview

The **Department Enquiry (DE)** step is already integrated: when a DE is initiated, eBinder sends its record to SAP and
SAP accepted it live (HTTP 201).

This document gives the **JSON payload for each of the five later steps**, so SAP can build the matching endpoints.
Field names are eBinder's own (the same names we hold and send).

| # | Step | Top-level key |
|---|---|---|
| 1 | Chargesheet | `chargesheet` |
| 2 | 7.8 Order | `order78` |
| 3 | Punishment Order | `punishmentOrder` |
| 4 | Appeal Order | `appealOrder` |
| 5 | Review Order | `reviewOrder` |

**All five examples use the same DE number — `Z1-MH-DE-ENQ-2026-10-30-017652` — and the same charged employee
(`8955902`).** So the five payloads are five steps of **one** case; the DE number ties every step back to the
Department Enquiry record already sent to SAP.

### Common conventions

| Point | Rule |
|---|---|
| **`deCode`** | the DE (departmental enquiry) code — the same value as the DE record already sent |
| **`ChargedEmployee[]`** | array — one DE can have more than one charged employee, so every step groups its data per employee |
| **Arrays** | `requiredDataList` (charges) and `punishments` are arrays — a chargesheet / order can carry several |
| **Dates** | `yyyy-MM-dd` |
| **Empty values** | a field with no value is sent empty (`""`), not left out |

### What eBinder needs back from SAP

For each of the five steps: the endpoint that will receive the payload, and confirmation of the field names SAP expects
(so we can match ours to them, exactly as was done for the DE record).

---

## 1. Chargesheet

**eBinder step:** Chargesheet (workflow action `CASE_CHARGESHEET_SDE` / `CASE_CHARGESHEET_FFDE`)

The charges are **not** fixed columns. Each charge belongs to a **category**, and a chargesheet carries **only the
categories that apply** — so the charges come as a list (`requiredDataList`), one entry per charge, each with its
category. The number of entries varies from one chargesheet to the next.

```json
{
  "chargesheet": {
    "deCode": "Z1-MH-DE-ENQ-2026-10-30-017652",
    "ChargedEmployee": [
      {
        "employeeCode": "8955902",
        "noOfCharges": 3,
        "fileBinary": "",
        "enquiryDate": "2026-11-05",
        "requiredDataList": [
          { "chargeId": 3,  "chargeCategory": "Breach of Municipal Conduct Rule -MC", "chargeName": "Duty of corporation employee to maintain integrity, devotion to duty, etc." },
          { "chargeId": 30, "chargeCategory": "Breach Of any Other Rules",            "chargeName": "MRTP Act 1966" },
          { "chargeId": 31, "chargeCategory": "Punishable Under -MMC Act",            "chargeName": "Municipal ACT 1888 83(3)" }
        ]
      }
    ]
  }
}
```

### Field meaning

| Field | Meaning |
|---|---|
| `deCode` | DE code — links the chargesheet to its case |
| `ChargedEmployee[]` | one entry per charged employee |
| `employeeCode` | charged employee's code |
| `noOfCharges` | number of charges |
| `fileBinary` | binary content of the chargesheet document (empty if none) |
| `enquiryDate` | chargesheet / enquiry date |
| `requiredDataList[]` | the charges — **one entry per charge** (varies in length, category-wise) |
| `chargeId` | charge code (id in the charges master) |
| `chargeCategory` | the charge's category — this is what the screen turns into a column |
| `chargeName` | the charge's name (the text shown under its category column) |

### Notes

- `requiredDataList` is dynamic: a chargesheet sends only the categories that apply. SAP should store the charges as a
  **child list** (one row per charge, keyed by `chargeCategory`), **not** as a fixed set of category columns.
- Possible categories: `Breach of Municipal Conduct Rule -MC`, `Breach of Pension Rule`, `Breach Of any Other Rules`,
  `Punishable Under -MMC Act`.

---

## 2. 7.8 Order

**eBinder step:** 7.8 Order (workflow action `REVIEW`)

These are the exact fields the 7.8 Order Details screen holds. One entry per charged employee.

```json
{
  "order78": {
    "deCode": "Z1-MH-DE-ENQ-2026-10-30-017652",
    "ChargedEmployee": [
      {
        "chargesheetDispatchNumber": "UAT",
        "dispatchdate": "2026-10-30",
        "designationOfCompetentAuthority": "Addl. Municipal Commissioner (City)",
        "nameOfCompetentAuthority": "UAT",
        "employeeCode": "8955902",
        "orderNumberOf78Order": "UAT",
        "orderDateOf78Order": "2026-10-30",
        "enquirytype": "FFDE",
        "punishments": [
          { "code": "104", "description": "Reduction to a lower stage in the time-scale of pay" }
        ]
      }
    ]
  }
}
```

### Field meaning

| Field | Screen column | Meaning |
|---|---|---|
| `deCode` | — | DE code — links the order to its case |
| `ChargedEmployee[]` | — | one entry per charged employee |
| `chargesheetDispatchNumber` | Chargesheet Dispatch Number | dispatch number |
| `dispatchdate` | Dispatch Date | dispatch date |
| `designationOfCompetentAuthority` | Designation of Competent Authority | designation |
| `nameOfCompetentAuthority` | Name of Competent Authority | name |
| `employeeCode` | Employee Code | charged employee's code |
| `orderNumberOf78Order` | Order Number of 7.8 Order | 7.8 order number |
| `orderDateOf78Order` | Order Date of 7.8 Order | 7.8 order date |
| `enquirytype` | Enquirytype | enquiry type (`SDE` / `FFDE`) |
| `punishments[]` | Punishments | one entry per punishment |
| `code` | — | punishment code |
| `description` | — | punishment description |

---

## 3. Punishment Order

**eBinder step:** Punishment / Order (workflow action `PUNISHMENT_ORDER` for SDE, `PUNISHMENT_ORDER_REVIEW` / `PUNISHMENT_ORDER_FFDE` for FFDE)

These are the exact fields the Order / Punishment Order Details screen holds. One entry per charged employee.

```json
{
  "punishmentOrder": {
    "deCode": "Z1-MH-DE-ENQ-2026-10-30-017652",
    "ChargedEmployee": [
      {
        "employeeCode": "8955902",
        "sanctionNumber": "QA-ORD-02NOV",
        "sanctionDate": "2026-11-02",
        "punishments": [
          { "code": "3", "description": "ठपका" }
        ]
      }
    ]
  }
}
```

### Field meaning

| Field | Screen column | Meaning |
|---|---|---|
| `deCode` | — | DE code — links the order to its case |
| `ChargedEmployee[]` | — | one entry per charged employee |
| `employeeCode` | Employee Code | charged employee's code |
| `sanctionNumber` | Order Number | the punishment / sanction order number |
| `sanctionDate` | Order Date | the order date |
| `punishments[]` | Punishment Code | one entry per punishment |
| `code` | — | punishment code (e.g. `3`) |
| `description` | — | punishment name (e.g. `ठपका`) — shown on screen as `code - description` |

---

## 4. Appeal Order

**eBinder step:** Appeal Order (Hearing Completed — Appeal)

These are the exact fields the Hearing Completed (Appeal) Details screen holds. One entry per charged employee.

```json
{
  "appealOrder": {
    "deCode": "Z1-MH-DE-ENQ-2026-10-30-017652",
    "ChargedEmployee": [
      {
        "employeeCode": "8955902",
        "appealAuthorityOrderNumber": "Hearing (Appeal)",
        "appealAuthorityOrderDate": "2026-11-05",
        "appealOrderDescription": "4 - दंड",
        "appealOrderDispatchNumber": "Appeal Order Dispatch TEST",
        "appealOrderDispatchDate": "2026-11-05",
        "appealHearingRemark": "Appeal Hearing Remark DEMO"
      }
    ]
  }
}
```

### Field meaning

| Field | Screen column | Meaning |
|---|---|---|
| `deCode` | — | DE code — links the appeal to its case |
| `ChargedEmployee[]` | — | one entry per charged employee |
| `employeeCode` | Employee Code | charged employee's code |
| `appealAuthorityOrderNumber` | Appeal Authority Order Number | order number |
| `appealAuthorityOrderDate` | Appeal Authority Order Date | order date |
| `appealOrderDescription` | Appeal Order Description | punishment description (e.g. `4 - दंड`) |
| `appealOrderDispatchNumber` | Appeal Order Dispatch Number | dispatch number |
| `appealOrderDispatchDate` | Appeal Order Dispatch Date | dispatch date |
| `appealHearingRemark` | Appeal Hearing Remark | remark entered at hearing |

---

## 5. Review Order

**eBinder step:** Review Order (Hearing Completed — Review)

These are the exact fields the Hearing Completed (Review) Details screen holds. One entry per charged employee.

```json
{
  "reviewOrder": {
    "deCode": "Z1-MH-DE-ENQ-2026-10-30-017652",
    "ChargedEmployee": [
      {
        "employeeCode": "8955902",
        "reviewAuthorityOrderNumber": "HCREV/2026/3023",
        "revieAuthorityOrderDate": "2026-11-06",
        "reviewOrderDescription": "Demo Description",
        "reviewOrderDispatchNumber": "DISPATCH/2026/323",
        "reviewOrderDispatchDate": "2026-11-05",
        "reviewHearingRemark": "Review Hearing Remark Test"
      }
    ]
  }
}
```

### Field meaning

| Field | Screen column | Meaning |
|---|---|---|
| `deCode` | — | DE code — links the review to its case |
| `ChargedEmployee[]` | — | one entry per charged employee |
| `employeeCode` | Employee Code | charged employee's code |
| `reviewAuthorityOrderNumber` | Review Authority Order Number | order number |
| `revieAuthorityOrderDate` | Revie Authority Order Date | order date |
| `reviewOrderDescription` | Review Order Description | order description |
| `reviewOrderDispatchNumber` | Review Order Dispatch Number | dispatch number |
| `reviewOrderDispatchDate` | Review Order Dispatch Date | dispatch date |
| `reviewHearingRemark` | Review Hearing Remark | remark entered at hearing |
