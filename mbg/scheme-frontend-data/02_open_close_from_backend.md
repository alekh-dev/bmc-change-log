# 2. Opening / Closing a Pension Scheme from the Backend

Three independent levers control what the citizen sees. They act at different granularities.

| Lever | Granularity | Effect on the citizen UI |
|-------|-------------|--------------------------|
| **Event date window** (`startDate` / `endDate`) | whole event (all its schemes) | Section shows **0 cards** when the window is not open today. |
| **Scheme `isActive` flag** | one scheme | Card still shows but is marked **Disabled**; Apply is blocked. |
| **`Status: "PRESENT"`** search filter | query | Sent by the frontend; only "present" schemes are returned at all. |

## 1. Close/open the whole section — event date window (most common)

The frontend filter `isEventActive(event)` keeps a scheme only when, for the event that holds the
`"Pension Schemes"` head:

```
startDate ≤ today ≤ endDate
```

So:
- **To CLOSE** the pension section → set the event's **end date to a date in the past**.
- **To (re)OPEN** it → set the end date to today or later (or clear it), and make sure the start date is not
  in the future.

### Important: a missing end date means "never closes"

The read query defaults a missing end date far into the future:

```sql
to_timestamp(coalesce(ev.enddt, 4102444799))::date as endDate   -- 4102444799 ≈ year 2100
```
(`SchemeDetailQueryBuilder.java`)

So an event with **no** end date is treated as permanently open. Closing therefore means *actively setting*
`enddt` in the past, not leaving it blank.

## 2. Disable a single scheme — `isActive`

The card component reads `schemeDetail.isActive`:

```js
isDisabled: schemeDetail.isActive === false
```
(`FeaturedPensionSchemes.js` via `transformSchemeData`)

When a scheme's `isActive` is `false`, the card **still renders** but shows a "Disabled" badge and the
"scheme temporarily disabled" notice instead of the apply flow. Use this to keep a scheme visible but stop
new applications, without closing the whole event.

## 3. What the frontend sends

```
POST /bmc-service-v1/scheme/_search
{ "RequestInfo": { ... }, "SchemeSearchCriteria": { "Status": "PRESENT" } }
```

Only schemes grouped under the head **`Pension Schemes`** (`eg_bmc_scheme_group.name`) are rendered — see
[01_pension_schemes.md](01_pension_schemes.md).

## Backend tables involved

| Table | Holds |
|-------|-------|
| `eg_bmc_event` | event name + `startdt` / `enddt` (the date-window lever) |
| `eg_bmc_schemeevent` | links schemes to an event |
| `eg_bmc_schemes` | scheme name, description, active flag |
| `eg_bmc_scheme_group` | `name` → the `schemeHead` the UI matches on (`"Pension Schemes"`) |
| `eg_bmc_scheme_criteria` / `eg_bmc_criteria` | eligibility criteria (fetched but **not rendered** — the card uses hard-coded eligibility; see [01](01_pension_schemes.md)) |

## Quick decision guide

- "Hide the whole pension block after a deadline" → set the **event end date** in the past.
- "Stop applications for just the ₹36,000 scheme but keep it visible" → set that scheme's **`isActive = false`**.
- "Change the eligibility / amount text on the card" → **code change** in `FeaturedPensionSchemes.js`
  (it is static, not backend-driven).
