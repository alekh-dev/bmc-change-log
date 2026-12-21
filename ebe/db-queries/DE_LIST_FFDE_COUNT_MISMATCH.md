# DE List: "FFDE Initiated" card (480) vs "INITIATE FFDE" status filter (483)

## Problem
On `/employee/ebe/DEList` (Departmental Enquiry list) the top card **FFDE Initiated** shows **480**,
but filtering the table by Status = **INITIATE FFDE** lists **483** records.

## Cause (UI code, `DEListPage.js`)
The two numbers count different fields:

| Where | Counts | Field |
|---|---|---|
| FFDE Initiated card | `item.orderType === "FFDE"` | DB column `eg_ebinder_de_enquiry.ordertype` |
| Status filter | `item.currentState === "INITIATE FFDE"` | latest workflow action in `eg_wf_processinstance_v2` (`DE-Service`) |

Cases whose workflow state is INITIATE FFDE but whose `ordertype` is empty / not `FFDE` (or the reverse) make the numbers differ.
The same gap can exist for the SDE card (53).

## How to check (run on the DB)

### 1. Count by order type (source of the card number)
```sql
SELECT upper(trim(ordertype)) AS ordertype, count(*)
FROM eg_ebinder_de_enquiry
GROUP BY 1
ORDER BY 2 DESC;
```

### 2. Count by current workflow state (source of the filter number)
```sql
WITH latest AS (
  SELECT DISTINCT ON (businessid) businessid, action
  FROM eg_wf_processinstance_v2
  WHERE businessservice = 'DE-Service'
  ORDER BY businessid, createdtime DESC
)
SELECT l.action AS current_state, count(*)
FROM eg_ebinder_de_enquiry e
JOIN latest l ON l.businessid = e.decode
GROUP BY 1
ORDER BY 2 DESC;
```

### 3. The mismatching cases (state has FFDE but ordertype is not FFDE)
```sql
WITH latest AS (
  SELECT DISTINCT ON (businessid) businessid, action
  FROM eg_wf_processinstance_v2
  WHERE businessservice = 'DE-Service'
  ORDER BY businessid, createdtime DESC
)
SELECT e.decode, e.ordertype, l.action
FROM eg_ebinder_de_enquiry e
JOIN latest l ON l.businessid = e.decode
WHERE l.action ILIKE '%FFDE%'
  AND upper(coalesce(trim(e.ordertype), '')) <> 'FFDE';
```

## Result
_Not filled in yet: add the output of the three queries here._

## Possible fixes (pending decision)
- Backfill `ordertype` for the cases found by query 3, or
- Make the cards count by `currentState` (same rule as the filter) so card and filter always match.
