# Scheme Management — Active / Inactive Control

> **Scope:** Gender Budget Scheme (BMC module) — pension scheme application gating  
> **Route:** `/digit-ui/employee/bmc/allSchemes` ("Manage Scheme Status" link in the Gender Budget Scheme card)

## Overview

The "Manage Scheme Status" link in the **Gender Budget Scheme** employee card opens `AllSchemesPage`.  
It has two levels of control:

| Level | What it controls | Storage |
|-------|-----------------|---------|
| **Master toggle** (top of page) | Enables/disables ALL schemes at once | Backend DB + localStorage cache |
| **Per-scheme toggles** (table rows) | Enables/disables individual pension sub-schemes | Backend DB (`eg_bmc_schemes.isactive`) |

## Backend-Driven Flow (current implementation)

```
Admin toggles scheme ON/OFF
  → POST /bmc-service-v1/scheme/_update  { schemeId, isActive }
  → UPDATE eg_bmc_schemes SET isactive = ? WHERE id = ?

Citizen visits home page
  → POST /bmc-service-v1/scheme/_search  { SchemeSearchCriteria: { onlyActive: true } }
  → If any active scheme found → "New Application" button is enabled
  → If no active schemes → button shows warning toast
```

## Admin Side (employee portal)

1. SUPERUSER opens **Gender Budget Scheme card → Manage Scheme Status**
2. Page loads scheme list from backend (`/scheme/_search`), gets `isActive` per scheme
3. **Master toggle** at the top: ON = enable all schemes, OFF = disable all schemes (batch update)
4. **Per-row toggles**: toggle individual scheme active/inactive (single update call)
5. Each toggle call: `POST /bmc-service-v1/scheme/_update { schemeId, isActive }`
6. UI shows a "saving" dimmed state on the row while the call is in flight

## Citizen Side

- `BMCLinks` on mount calls `/scheme/_search` with `{ onlyActive: true }`
- If response contains any active scheme → `ARE_PENSION_SCHEMES_DISABLED = false` → button active
- If no active schemes → `ARE_PENSION_SCHEMES_DISABLED = true` → button shows warning
- localStorage key `bmc_pension_schemes_enabled` is kept as a cache (updated after each backend check)
- The citizen router (`pages/citizen/index.js`) still reads localStorage for instant gating on route entry

## Default State

New schemes inserted into `eg_bmc_schemes` default to `isactive = TRUE` (DB default).  
On first load, if no backend check has occurred, localStorage defaults to `"false"` (disabled).  
After the first backend check, localStorage is updated to match the real DB state.

## Files Changed

### Backend (`bmc-service-v1`)

| File | Change |
|------|--------|
| `web/models/scheme/SchemeDetails.java` | Added `isActive` Boolean field |
| `web/models/scheme/SchemeUpdateRequest.java` | **NEW** — request model for `_update` |
| `web/controllers/SchemeApiController.java` | Added `POST /scheme/_update` endpoint |
| `repository/SchemeSearchCriteria.java` | Added `onlyActive` Boolean filter |
| `repository/querybuilder/SchemeDetailQueryBuilder.java` | Added `sch.isactive as isActive` to SELECT; added `onlyActive` WHERE clause |
| `repository/rowmapper/SchemeRowMapper.java` | Maps `isactive` → `SchemeDetails.isActive` |
| `repository/SchemesRepository.java` | Added `updateSchemeIsActive(schemeId, isActive)` |
| `service/SchemeService.java` | Added `updateSchemeIsActive(schemeId, isActive)` |

### Frontend (`bmc` module)

| File | Change |
|------|--------|
| `pages/master/AllSchemesPage.js` | Per-scheme toggles now call backend; master toggle batches all; loads isActive from backend on mount |
| `Module.js` (BMCLinks) | Checks `/scheme/_search?onlyActive=true` on mount; enables/disables "New Application" based on backend response |

### Libraries

| File | Change |
|------|--------|
| `libraries/src/services/atoms/urls.js` | Added `updateScheme: "/bmc-service-v1/scheme/_update"` |
| `libraries/src/services/elements/Scheme.js` | Added `updateScheme(data)` method |

### MDMS (`bmc-mdms-data`)

| File | Change |
|------|--------|
| `ACCESSCONTROL-ACTIONS-TEST/actions-test.json` | Added action ID 10284 for `/bmc-service-v1/scheme/_update` |
| `ACCESSCONTROL-ROLEACTIONS/roleactions.json` | Added SUPERUSER → 10284 roleaction |

## Deployment Steps

1. Deploy backend (`bmc-service-v1`) — the `isactive` column already exists (migration `V202609091200000__BMC_Scheme_add_is_active.sql`)
2. Deploy frontend BMC module
3. Push MDMS changes and reload MDMS cache (or restart mdms-service)
4. SUPERUSER logs in → opens Manage Scheme Status → enables desired schemes

## MBG Schemes

MBG (Mahila Bachat Gat) SHG/ALF schemes are **not** managed here — they are always available via the  
MBG citizen portal (`/citizen/mbg/`) and the employee module (`/employee/mbg/`), independent of this toggle.
