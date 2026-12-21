# Mahila Bachat Gat (MBG) — Module Documentation

Mahila Bachat Gat is a DAY-NULM sub-scheme that gives an **additional revolving fund (working capital)**
to women's **Self Help Groups (SHG)** and **Area Level Federations (ALF)**. It is built as a standalone
service + micro-ui module, in the same style as the BMC (Gender Budget Scheme) module, and its employee
links appear inside the existing **Gender Budget Scheme** home tile.

## Pieces

MBG is **not a separate service**. Its backend lives inside the existing Gender Budget Scheme service
`bmc-service-v1`, so it builds and deploys through the existing **BMC** Jenkins job (no new CI job).

| Layer | Location |
|-------|----------|
| Backend (inside `bmc-service-v1`) | `BMC/bmc-service-v1/src/main/java/digit/mbg/...`; endpoints under context `/bmc-service-v1` → `/bmc-service-v1/mbg/shg|alf/_create|_update|_search` |
| DB migrations | `BMC/bmc-service-v1/src/main/resources/db/migration/main/` (MBG tables) |
| Frontend module | `BMC/frontend/.../packages/modules/mbg` (`@tattvafoundation/digit-ui-module-mbg`, React 17) |
| Persister config | `bmc-configs/egov-persister/mbg-persister.yml` |
| Workflow config | `BMC/bmc-service-v1/migration/workflow/MBG-BusinessService.json` (POST to egov-workflow-v2) |
| MDMS (roles, actions, role-actions, citymodule) | `bmc-mdms-data/data/mh/...` |

## Document index

- [01_scheme_overview.md](01_scheme_overview.md) — what the scheme is, the amount rules
- [02_backend_service.md](02_backend_service.md) — API contract, DB schema, Kafka topics, idgen
- [03_frontend_module.md](03_frontend_module.md) — package structure, routes, forms, labels, language switch (updated: citizen module)
- [04_mdms_and_workflow.md](04_mdms_and_workflow.md) — roles, actions, role-actions, citymodule, workflow states (updated: CITIZEN + MBG_CITIZEN roles)
- [05_deployment.md](05_deployment.md) — ordered deployment / migration steps
- [06_scheme_management.md](06_scheme_management.md) — Gender Budget Scheme active/inactive toggle from the employee card

## Why the module is gated

A DIGIT employee module only mounts when its code is in the MDMS `tenant/citymodule` (active) **and** in the
app's `enabledModules`. MBG is added to both. Without the citymodule entry the `/digit-ui/employee/mbg/*`
routes do not exist and the home page is shown instead. See [05_deployment.md](05_deployment.md).
