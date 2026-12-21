# MBG — Frontend Module

`@tattvafoundation/digit-ui-module-mbg`, React 17, built with rslib (mirrors the BMC module). Lives at
`frontend/micro-ui/web/micro-ui-internals/packages/modules/mbg`.

## Structure

```
src/
  Module.js                 # MBGModule (citizen+employee) + MBGLinks (citizen home card) + initMBGComponents
  components/Ui.js          # ModernTextInput/Dropdown/TextArea/Radio/FileUpload/Button/Section/Grid (inline-styled)
  services/MBGService.js    # fetch() calls to /bmc-service-v1/mbg/* (create/update/search for SHG & ALF)
  utils/mbgLinks.js         # MBG roles (employee + citizen) + the 4 employee sidebar links
  utils/mbgLabels.js        # static en/mr i18n labels incl. citizen portal keys (see "Language switch" below)
  pages/citizen/
    index.js                # MBGCitizenHome — routes under /digit-ui/citizen/mbg/*
  pages/employee/
    index.js                # routes + breadcrumb (shg/create, alf/create, search, inbox)
    shg/SHGCreatePage.js     # SHG form, sections A–G, react-hook-form Controller
    alf/ALFCreatePage.js     # ALF form, sections A–G
    search/SearchApplicationsPage.js
    InboxPage.js
```

## Routes — Employee (under `/digit-ui/employee/mbg`)

| Path | Page | Roles |
|------|------|-------|
| `/shg/create` | SHG application form | MBG_DATA_ENTRY, SUPERUSER |
| `/alf/create` | ALF application form | MBG_DATA_ENTRY, SUPERUSER |
| `/search` | search applications | all MBG roles |
| `/inbox` | role-based pending list | all MBG roles |

## Routes — Citizen (under `/digit-ui/citizen/mbg`)

| Path | Page |
|------|------|
| `/mbg-home` | Scheme landing page (`MBGLinks`) — hero banner + Apply SHG/ALF/Track buttons |
| `/shg` | SHG application form (reuses SHGCreatePage) |
| `/alf` | ALF application form (reuses ALFCreatePage) |
| `/track` | Application status search |

## Citizen setup

`MBGLinks` is exported from `Module.js` and registered via `setupRegistry({..., MBGLinks})` in both
`web/src/App.js` and `example/src/index.js`. DigitUI mounts it at `/digit-ui/citizen/mbg/mbg-home`.

`MBGModule` now checks `userType`:
- `"citizen"` → `MBGCitizenHome` (no role check — open to all logged-in citizens)
- `"employee"` → role-gated `MBGEmployeeHome`

## Home tile links

The four links are defined **once** in `libraries/src/utils/bmcLinks.js` (`MBG_LINKS`, `getAllowedMBGLinks`,
`hasMBGAccess`), exposed on `Digit.Utils`, and merged into the Gender Budget Scheme tile by
`modules/bmc/src/components/BMCCard.js` (shown only when the user has an MBG role).

## react-hook-form note (IMPORTANT)

The repo pins **react-hook-form 6.15.8**. v6 ≠ v7:
- Use `Controller` with `render={({ onChange, value }) => ...}` (v6 signature), **not** `{...register(name)}`
  spread (that is v7 and silently no-ops in v6).
- `errors` is returned **top-level** from `useForm()` (`const { errors } = useForm()`), not `formState.errors`.

## Language switch

All visible text uses `t("MBG_*")` keys. DIGIT's i18next uses default namespace **`translations`** — so
`utils/mbgLabels.js` registers the English + Marathi bundles into the `translations` namespace (for `en_IN`/`en`
and `mr_IN`/`mr`) at module init, with `overwrite=false` so uploaded localisation wins later. Because of this,
the DIGIT language toggle switches all MBG text between English and Marathi with no extra code. To move the
labels to the localisation service, upload the same keys under module `rainmaker-mbg`.

## File uploads

`ModernFileUpload` holds the File object; on submit it is uploaded via `Digit.UploadServices.Filestorage("MBG", file, tenantId)`
and the returned `fileStoreId` is sent in the payload (`*Filestore` fields).

## Validate changes (do NOT run `yarn build` at micro-ui-internals root while `yarn start` is running)

```
npx eslint --no-eslintrc --config packages/modules/ebe/.eslintrc.js --resolve-plugins-relative-to packages/modules/ebe "packages/modules/mbg/src/**/*.js"
cd packages/modules/mbg && yarn build      # builds only this package's dist
```
