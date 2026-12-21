# Citizen Frontend — Pension Scheme Cards: Data Reference

**Audience:** developers and config/ops who maintain the citizen portal pension schemes.
**Question this answers:** for every pension scheme a citizen sees, which values are **live from the backend
(dynamic)** and which are **hard-coded in the React component (static)** — and how to open/close a scheme.

Last reviewed: 2026-11-19 · Branch: `alekhdev`.

## Where a citizen sees pension schemes

| Section | Route(s) | Rendering file | Fed by |
|---------|----------|----------------|--------|
| **Featured Pension Schemes** (Divyang ₹12,000 / ₹36,000) | `/digit-ui/citizen` (home) **and** `/digit-ui/citizen/bmc/avilablescheme` | `FeaturedPensionSchemes.js` | **Live API** `POST /bmc-service-v1/scheme/_search` |

Both routes run the same fetch + filter, so they stay in sync.

## Document index

- [01_pension_schemes.md](01_pension_schemes.md) — the fetch, the filter, every dynamic vs static field, and the gotchas
- [02_open_close_from_backend.md](02_open_close_from_backend.md) — how to actually show/hide a scheme from the backend (event dates, `isActive`, DB tables)

## 30-second summary

- The backend decides *which* pension schemes show and *whether the section shows at all*
  (name, id, description, disabled flag, event date window).
- The *amount, eligibility rules, and document list are hard-coded* in the component per a ₹12,000 / ₹36,000
  template — they are **not** read from the backend.
- **To close a pension section from the backend**, set its **event's end date in the past**
  (see [02](02_open_close_from_backend.md)).

## Files referenced (frontend)

```
modules/core/src/pages/citizen/Home/index.js           # home page: fetch + transform + isEventActive, renders the cards
modules/bmc/src/components/currentScheme.js            # /avilablescheme page: same fetch + transform, plus a stats row
modules/bmc/src/components/FeaturedPensionSchemes.js   # the pension card + modal UI (all static templates live here)
```

Root: `BMC/frontend/micro-ui/web/micro-ui-internals/packages`.
