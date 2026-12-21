# 1. Featured Pension Schemes — Data Reference

The Divyang pension cards (`₹12,000` and `₹36,000`) shown on the citizen home page and on the
"Available Schemes" page.

## The pipeline

Two sibling files run the **identical** fetch + transform, then pass a list of schemes to the shared card
component:

| Step | Home page | Available-schemes page |
|------|-----------|------------------------|
| Fetch + transform | `modules/core/src/pages/citizen/Home/index.js` | `modules/bmc/src/components/currentScheme.js` |
| Card / modal UI | `modules/bmc/src/components/FeaturedPensionSchemes.js` | same |

Request (both files):

```
POST /bmc-service-v1/scheme/_search
{
  "RequestInfo": { ... authToken, userInfo ... },
  "SchemeSearchCriteria": { "Status": "PRESENT" }
}
```

Response shape (relevant part):

```
SchemeDetails: [                       // one entry per EVENT
  {
    eventName, startDate, endDate,
    schemeshead: [                     // groups within the event
      {
        schemeHead: "Pension Schemes", // ← only this head is picked up
        schemeDetails: [               // the actual schemes
          { schemeID, schemeName, schemeDesc, isActive,
            criteria: [...], machines: [{ machDesc, machAmount }] }
        ]
      }
    ]
  }
]
```

Transform logic (`transformSchemeData` + `isEventActive`):
1. `isEventActive()` keeps only events whose `startDate ≤ today ≤ endDate`.
2. Find the active event whose `schemeshead` contains `schemeHead === "Pension Schemes"`.
3. For each scheme under that head, build a card object: `name, id, description, criteriaDetails, machines,
   isDisabled`.

## DYNAMIC — live from `scheme/_search`

| Field on screen | Backend source | Effect |
|-----------------|----------------|--------|
| **Does the section show any cards?** | event `startDate` / `endDate` | `isEventActive()` drops closed/expired events. No active "Pension Schemes" event → 0 cards, "0 schemes available". **This is the backend on/off switch.** |
| **Which schemes appear** | `schemeshead[].schemeHead === "Pension Schemes"` → `schemeDetails[]` | Only schemes under the "Pension Schemes" head are shown. |
| Scheme **name** | `schemeDetail.schemeName` | Also selects the static template (see below). |
| Scheme **id** | `schemeDetail.schemeID` | React key + used by Apply flow. |
| **Description** paragraph | `machines[0].machDesc` → else `schemeDesc` → else "No description available" | The long paragraph on card + modal. |
| **Disabled** badge + blocked Apply | `schemeDetail.isActive === false` | Shows "Disabled", opens the "scheme temporarily disabled" notice instead of the apply flow. |
| **Eligibility criteria rows** | `schemeDetail.criteria[]` → `criteriaDetails` | **Now rendered live** on the card bar + modal, as raw rows (`Disability >= 40`, `Age >= 18`, `Income <= ₹1,00,000`, `Document = ...`). Stored across `eg_bmc_criteria` + `eg_bmc_criteriatype` + `eg_bmc_criteriacondition`, linked via `eg_bmc_scheme_criteria`. |
| **Count** ("N schemes available") | `schemes.length` | |

## STATIC — hard-coded in `FeaturedPensionSchemes.js`

All of the money and eligibility UI is hard-coded and selected **only by whether the scheme name contains the
string `"36000"`** (`getSchemeColors` → `SCHEME_COLORS`; documents → `DOCUMENT_KEYS`):

| Field on screen | Where (static) | Value |
|-----------------|----------------|-------|
| **Annual amount** `₹12,000` / `₹36,000` | `SCHEME_COLORS[*].amount` | Not read from API `machAmount`. |
| **Disbursement** ("Every 6 months") | `SCHEME_COLORS[*].disbursementKey` | i18n label. |
| **Required documents** (7 items) | `DOCUMENT_KEYS` | Same fixed list for every pension scheme. |
| Colors, tag pill, amount band | `SCHEME_COLORS[*]` | Blue for 12000, red for 36000. |
| Section heading, "Apply Now", modal chrome | i18n `BMC_*` keys | |

## ⚠️ Gotchas

1. **Eligibility is now live; amount is still static.** As of 2026-11-19 the card bar + modal render the
   backend `criteria[]` (`criteriaDetails`) **as raw rows** — editing criteria in `eg_bmc_criteria` now
   changes what the citizen sees. Rendering is done via `buildEligRows()` in `FeaturedPensionSchemes.js`.
   The **annual amount** (₹12,000 / ₹36,000) and **required documents** are still hard-coded in
   `SCHEME_COLORS` / `DOCUMENT_KEYS` — those are not read from the backend.
2. **The card template is chosen by a name string match** (`name.includes("36000")`). Anything not literally
   containing "36000" falls back to the **12000** template (₹12,000, 40–80% disability, blue). A *third*
   pension scheme would silently render as a 12,000 card until the component is extended.
3. **Home and Available-schemes pages are now in sync** — both use the same fetch + `isEventActive` filter.
   (Earlier bug: the home page ignored the backend and always rendered hard-coded mock data, so closed events
   still showed. Fixed in commit `730fa811a`.)
4. See [03_open_close_from_backend.md](03_open_close_from_backend.md) for exactly how to open/close a scheme.
