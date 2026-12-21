# Production Release Notes — 2026-12-15

**Release branch:** `PROD-RELEASE-15-12-2026`
**Base:** `hotfix-oauth-enabled-bmc-service` (= UAT + OAuth security hotfix)
**Previous production:** `PROD-release-2026-12-11`
**GitHub:** https://github.com/tattvafoundationrepo/BMC/tree/PROD-RELEASE-15-12-2026

---

## Why this deployment is needed

Teen major reasons production pe naya deployment chahiye:

1. **Security hotfix (OAuth / password / session)** — kal apply hua, abhi tak prod pe nahi gaya.
2. **PROD inbox "Failed to fetch applications" bug** — SUPERUSER / ACCOUNTS / APP_ACCOUNTS users ko inbox load nahi ho raha tha. Root cause fixed.
3. **eMarket arrears program workflow + 8 MARKET fixes** — users ko blockers the (arrears, transfers, letters printing issues).

Plus: EBE analytics dashboard performance, retired employee handling, GL reports optimization.

---

## 1. Security — OAuth, Password, Session (hotfix branch se)

**Commit:** `a225e4e4e` — fix(bmc-service): restore OAuth login and password endpoints

Naye files (`bmc-service-v1`):
- `AuthCryptoService.java` — crypto helpers
- `CaptchaService.java` — captcha integration
- `SessionRegistryService.java` — session tracking
- `OAuthController.java` — OAuth login + password endpoints (462 lines)
- `PasswordUpdateValidator.java` — password update rules
- `PasswordUpdateError.java` + `PasswordUpdateErrorTranslator.java` — error handling
- DTO / model classes (`CitizenRegisterRequest`, `LoggedInUserUpdatePasswordRequest`, `NonLoggedInUserUpdatePasswordRequest`, `OAuthRequestDTO`, `OAuthResponse`, `UserType`)
- `application.properties` — config
- Tests: `SessionEnforcementTest`, `SessionRegistryRedisTest`, `PasswordUpdateValidatorTest`, `OAuthControllerPasswordTest`, `PasswordUpdateErrorTranslatorTest`

Frontend wiring:
- `urls.js`, `User/index.js`, `employee/Login/login.js` — login flow updates

---

## 2. BMC Service — PROD inbox fix

**Commits:** `e79e11e4e`, `18086b23b`

- **Bug:** PROD pe SUPERUSER / ACCOUNTS / APP_ACCOUNTS users ko GBS inbox pe "Failed to fetch applications" error aa raha tha.
- **Root cause:** Pagination commit (`339fcb6f2`) ne `ORDER BY ewsv.lastmodifiedtime` lagaya, par new transaction view `eg_bmc_application_transaction_record` mein `lastmodifiedtime` column hai hi nahi (`state_entry_time` / `state_exit_time` hai).
- **Fix:** ORDER BY ko `ewsv.state_entry_time` kiya (dono views mein available). Saath mein `BmcApplicationService.getAllApplications` enrichment loop mein null-safety.
- Test file bhi update ki (6 assertions old column reference se naye column pe).

Files: `SchemeApplicationQueryBuilder.java`, `BmcApplicationService.java`, `SchemeApplicationQueryBuilderTest.java`

---

## 3. EBE (ebinder) — Analytics dashboard + retired employees

### Analytics dashboard performance (commit `d69c17df7`)
- Case Hierarchy counts ab auto-load hote hain + 60 s mein silently refresh.
- Applications table lazy ho gayi — page open pe pura case list nahi aata, click pe one server-paged page aata hai (naya `POST /analytics/_records` endpoint).
- Counts-only visit ab heavy nahi hai.

### Retired / separated employees (EBE-1058, commits `8b0148021`, `45b98c5af`)
- Add Employee ab retired / separated employees accept karta hai (SAP mein department "विभक्त कर्मचारी", no designation).
- Department aur Designation manual selection ke liye open hain with a note.
- Active employees ka flow unchanged.

Files: `EmployeeAdd.js`, `EmployeeDetails.js`, `AnalyticsPage.js`, `separatedEmployee.js`, `InventoryRegister.js`

---

## 4. eMarket — 8 MARKET tickets + arrears workflow

| Ticket | Change |
|---|---|
| **MARKET-249** | Long values (vide numbers, emails, names, firm names) ab Transfer, Permission, Name Change, Business Partner Change, Commodity Change ke preview screens pe boxes ke andar wrap hote hain (pehle next column mein overflow ho rahe the). |
| **MARKET-250** | Vide AC / JT-JC market numbers Transfer aur Allotment pe max 50 characters (Licence form ke same limit pe). |
| **MARKET-251** | Letters print "Administrative Charges"; Legal letter "Legal Heir Basis" padhta hai; cheque report column renamed. |
| **MARKET-252** | Notices aur revocation letter ab zone number ke bina sign hote hain; revocation endorsement mein licence ka naam. |
| **MARKET-253** | License Holders list mein License No (read-only); columns reorder — Application No, License No, Name, License Status first. |
| **MARKET-254** | Arrears program workflow screens, License field label, fee periods From/To dates tak limited, "In Process" aur "Completed" tabs. |
| **MARKET-255** | Arrears remarks (revenue no.) list mein, view description aur arrears CSV export mein. |
| **MARKET-256** | Transfers ab optional GSTIN le sakti hain under Individual Details. |

### Non-ticket eMarket changes
- **Arrears Workflow + Program** (commit `ad8b45353`) — complete workflow implementation.
- **Business partner change** — verify stage pe rejection tests + REJECT action view mein (commit `cc525cc47`).
- **Payment status** — blocking alert hata, navigation issue fixed (commit `c30c16151`).
- **ShowCauseChargeService** — market dimensions handling (commit `8ef9f6984`).
- **Fee tax period validation** — `feeLinesWithoutPeriod` utility (commit `46907229f`).

---

## 5. GL / Reports

**Commits:** `6eae824b8`, `7e1ae40c3`

- `ReportsQueryBuilder` — GL projection handling optimized + tests updated.
- GL: `NAME_BOARD_ILLUMINATED` ke liye alias; penalty receivable logic implemented.

---

## Full file change summary (vs last prod `PROD-release-2026-12-11`)

**125 files changed, +7,303 / −2,095 lines**

Grouped by module:
- `bmc-service-v1` — OAuth/security new files (~2,900 lines) + inbox SQL fix
- `frontend/micro-ui` — ebe analytics, emarket forms/tables/previews/letters, login
- `emarket/__tests__` — 5 new/updated test files
- `inventory` — logback config + exception handler
- `ebinder-v1` — analytics repository/service/controller

---

## Branch state at deployment time

| Branch | HEAD | Status |
|---|---|---|
| `DEV` | `8f8f4c340` | Same code as UAT |
| `UAT` | `030f3b10b` | Same code as DEV |
| `PROD-RELEASE-15-12-2026` | `feb1d37e8` | UAT + OAuth hotfix — **ready to deploy** |
| `PROD-release-2026-12-11` | — | Current live production |

**Verified:** DEV ↔ UAT = 0 file diff. PROD-RELEASE = UAT + OAuth security files only.

---

## Pending follow-up (post-deployment)

- OAuth hotfix ko DEV aur UAT mein bhi merge karna hai taaki teenon branches sync ho jayen (abhi sirf prod release branch pe hai).
- Known bug (not in this release): `SchemeApplicationQueryBuilder.getEmployeeWard(...)` only reads `result.get(0)` — multi-ward employees (e.g. H-East + H-West) only see first ward's data in inbox list. Tile counts correct (use EXISTS). Separate ticket.
