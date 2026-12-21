# SAP Integration — All Payloads (eBinder → SAP)

**Project:** BMC – Enquiry Binder (EBE), backend `ebinder-v1`
**For:** SAP team
**Written:** 2026-11-05
**Version:** 2

---

| # | Step | Top-level key |
|---|---|---|
| 1 | Chargesheet | `chargesheet` |
| 2 | 7.8 Order | `order78` |
| 3 | Punishment Order | `punishmentOrder` |
| 4 | Appeal Order | `appealOrder` |
| 5 | Review Order | `reviewOrder` |

### Common conventions

| Point | Rule |
|---|---|
| **OData V2 wrapper** | Every payload is wrapped in `{"d": {...}}` |
| **HTTP method** | `POST` to the respective SAP endpoint |
| **Headers** | `Content-Type: application/json`, `X-Requested-With: X` |
| **`deCode`** | the DE (departmental enquiry) code |
| **`ChargedEmployee[]`** | array — one entry per charged employee |
| **Arrays** | `requiredDataList` (charges) and `punishments` are arrays |
| **Dates** | `yyyy-MM-dd` |
| **Base64** | `fileBinaryBase64` (Chargesheet only) is a Base64-encoded string of the document file |
| **Empty values** | a field with no value is sent empty (`""`), not left out |

---

## 1. Chargesheet

```json
{
  "d": {
    "chargesheet": {
      "deCode": "Z1DEENQ017652",
      "ChargedEmployee": [
        {
          "employeeCode": "8955902",
          "noOfCharges": 3,
          "fileBinaryBase64": "JVBERi0xLjQKJ...",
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
}
```

---

## 2. 7.8 Order

```json
{
  "d": {
    "order78": {
      "deCode": "Z1DEENQ017652",
      "ChargedEmployee": [
        {
          "chargesheetDispatchNumber": "UAT",
          "dispatchDate": "2026-10-30",
          "designationOfCompetentAuthority": "Addl. Municipal Commissioner (City)",
          "nameOfCompetentAuthority": "UAT",
          "employeeCode": "8955902",
          "orderNumberOf78Order": "UAT",
          "orderDateOf78Order": "2026-10-30",
          "enquirytype": "FFDE",
          "punishments": [
            { "code": "104", "amount": "", "unit": "Years", "duration": "3" }
          ]
        }
      ]
    }
  }
}
```

---

## 3. Punishment Order

```json
{
  "d": {
    "punishmentOrder": {
      "deCode": "Z1DEENQ017652",
      "ChargedEmployee": [
        {
          "employeeCode": "8955902",
          "sanctionNumber": "QA-ORD-02NOV",
          "sanctionDate": "2026-11-02",
          "punishments": [
            { "code": "3", "amount": "", "unit": "", "duration": "" }
          ]
        }
      ]
    }
  }
}
```

---

## 4. Appeal Order

```json
{
  "d": {
    "appealOrder": {
      "deCode": "Z1DEENQ017652",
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
}
```

---

## 5. Review Order

```json
{
  "d": {
    "reviewOrder": {
      "deCode": "Z1DEENQ017652",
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
}
```
