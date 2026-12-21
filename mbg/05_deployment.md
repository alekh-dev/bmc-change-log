# MBG — Deployment / Migration Order

Do these in order. Items 1–5 are backend/config/MDMS (needed for the module to mount and to save data);
item 6 is the frontend.

## 1. Database

Apply the MBG migrations via the DB migration image (Flyway is disabled in-app). They live in
`bmc-service-v1/src/main/resources/db/migration/main/` (MBG tables: eg_mbg_shg, eg_mbg_shg_member, eg_mbg_alf,
eg_mbg_alf_shg, eg_mbg_alf_committee).

## 2. idgen

Ensure the sequences / formats exist in idgen config:
- `MBG-SHG-[cy:yyyy]-[SEQ_MBG_SHG]`  (idName `mbg.shg.applicationid`)
- `MBG-ALF-[cy:yyyy]-[SEQ_MBG_ALF]`  (idName `mbg.alf.applicationid`)

## 3. Persister

Deploy `bmc-configs/egov-persister/mbg-persister.yml` and add it to the persister's config path list, then
restart / refresh egov-persister. Without this, the Kafka writes are silently dropped.

## 4. Workflow

POST the business services in `bmc-service-v1/migration/workflow/MBG-BusinessService.json` to
`/egov-workflow-v2/egov-wf/businessservice/_create` (with RequestInfo).

## 5. MDMS

Deploy the `bmc-mdms-data` changes and **reload MDMS** (`/egov-mdms-service` refresh or restart):
- `ACCESSCONTROL-ROLES` (4 roles), `ACCESSCONTROL-ACTIONS-TEST` (6 actions),
  `ACCESSCONTROL-ROLEACTIONS` (role-actions), `tenant/citymodule` (MBG entry).

The frontend (even local dev) reads MDMS from the backend it proxies to (see `rspack.config.js` →
`REACT_APP_PROXY_API`, default `https://upyog.tattvagavi.org`). The module will not mount until that backend's
citymodule includes MBG.

## 6. Service + Frontend

- Build & deploy **`bmc-service-v1`** (the MBG backend is inside it now — it ships with the existing **BMC**
  Jenkins job; no separate service/CI job). `mvn clean package`, then the BMC image/deploy.
- Add the Kafka topics to the cluster if auto-create is off (see topic list in
  [02_backend_service.md](02_backend_service.md)).
- Frontend: `MBG` is wired into `App.js` (`enabledModules`, registry, `initMBGComponents`), the two
  `package.json` workspaces, and the Gender Budget Scheme tile. Restart `yarn start` so rspack bundles the new
  package. Build just the package with `cd packages/modules/mbg && yarn build` (never `yarn build` at the
  micro-ui-internals root while `yarn start` runs — it wipes `dist`).
- Upload labels (optional): the module ships static en/mr labels, so names already switch with the language
  toggle. To serve them from localisation, upload the `MBG_*` keys under module `rainmaker-mbg`.

## Quick checklist

- [ ] DB migrations applied
- [ ] idgen sequences present
- [ ] mbg-persister.yml deployed + persister restarted
- [ ] workflow business services created
- [ ] MDMS roles/actions/role-actions/citymodule deployed + MDMS reloaded
- [ ] user has an MBG role (or SUPERUSER) for the tenant
- [ ] bmc-service-v1 (with MBG) deployed, Kafka topics exist
- [ ] frontend rebuilt / yarn start restarted
