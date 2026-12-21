# MBG — Backend (inside `bmc-service-v1`)

MBG is **not a separate service** — its backend is integrated into the Gender Budget Scheme service
`bmc-service-v1` (Spring Boot 3.3.5, Java 21, context path `/bmc-service-v1`, port `8085`). MBG classes live
under `digit.mbg.*`; it reuses bmc's existing `digit.kafka.Producer`, config, workflow and idgen infra.
Pattern: controller → service → enrichment/validator → workflow → Kafka `Producer.push(topic, request)`; reads
via JdbcTemplate (repository + querybuilder + rowmapper). Writes go through Kafka to **egov-persister**, not
direct DB writes. It builds and deploys with the existing **BMC** Jenkins job.

Build: `cd bmc-service-v1 && mvn clean compile -q`.

## REST API

Context `/bmc-service-v1`. Request wrapper key is capitalized exactly.

| Method | Path | Body | Response |
|--------|------|------|----------|
| POST | `/bmc-service-v1/mbg/shg/_create` | `{ RequestInfo, MbgShgApplication }` | `{ ResponseInfo, MbgShgApplication }` |
| POST | `/bmc-service-v1/mbg/shg/_update` | `{ RequestInfo, MbgShgApplication }` (with `workflow.action`) | `{ ResponseInfo, MbgShgApplication }` |
| POST | `/bmc-service-v1/mbg/shg/_search?tenantId=&applicationNumber=&status=&ids=&shgRegistrationNo=&ward=&zone=&offset=&limit=` | `{ RequestInfo }` | `{ ResponseInfo, MbgShgApplications[], totalCount }` |
| POST | `/bmc-service-v1/mbg/alf/_create` | `{ RequestInfo, MbgAlfApplication }` | `{ ResponseInfo, MbgAlfApplication }` |
| POST | `/bmc-service-v1/mbg/alf/_update` | `{ RequestInfo, MbgAlfApplication }` (with `workflow.action`) | `{ ResponseInfo, MbgAlfApplication }` |
| POST | `/bmc-service-v1/mbg/alf/_search?...` | `{ RequestInfo }` | `{ ResponseInfo, MbgAlfApplications[], totalCount }` |

Enrichment sets `id` (UUID), `applicationNumber` (idgen), child-row ids and parent fks (`shgId`/`alfId`),
`auditDetails`. `workflow.action` drives the egov-workflow-v2 transition (business services `MBG-SHG` / `MBG-ALF`).

### Payload shape (camelCase fields)

`MbgShgApplication`: tenantId, shgName, dateOfEstablishment (epoch), nulmRegistrationNo, nulmRegistrationDate,
nulmRegistrationLetterFilestore, address, vibhag, prabhag, zone, ward, contactNumber, panOfShg,
panCardShgFilestore, panOfPresident, panCardPresidentFilestore, nulmFundReceived (bool), nulmAmountReceived,
nulmDateOfReceipt, nulmPassbookFilestore, ifscCode, bankName, branch, micrCode, accountNumber, accountType,
cancelledChequeFilestore, bankStatementFilestore, netAmountPayable, status, **members[]** (`MbgShgMember`:
memberName, designation PRESIDENT/SECRETARY/TREASURER/MEMBER, serNo).

`MbgAlfApplication`: tenantId, alfName, dateOfEstablishment, charityCommissionerNo, ccRegistrationDate,
ccRegistrationCertFilestore, address, vibhag, zone, ward, contactNumber, panOfAlf, panCardFilestore, ifscCode,
bankName, branch, micrCode, accountNumber, accountType, cancelledChequeFilestore, bankStatementFilestore, status,
**shgs[]** (`MbgAlfShg`: shgName, serNo), **committeeMembers[]** (`MbgAlfCommitteeMember`: shgName, memberName,
dateOfBirth, contactNo, address, designationInAlf, serNo).

## Kafka topics (property → value)

| Property | Topic |
|----------|-------|
| `mbg.kafka.save.shg.topic` | `save-mbg-shg` |
| `mbg.kafka.update.shg.topic` | `update-mbg-shg` |
| `mbg.kafka.save.shg.members.topic` | `save-mbg-shg-members` |
| `mbg.kafka.update.shg.members.topic` | `update-mbg-shg-members` |
| `mbg.kafka.save.alf.topic` | `save-mbg-alf` |
| `mbg.kafka.update.alf.topic` | `update-mbg-alf` |
| `mbg.kafka.save.alf.shgs.topic` | `save-mbg-alf-shgs` |
| `mbg.kafka.save.alf.committee.topic` | `save-mbg-alf-committee` |
| `mbg.kafka.update.alf.committee.topic` | `update-mbg-alf-committee` |

Each topic must have a matching mapping in `bmc-configs/egov-persister/mbg-persister.yml` or **nothing is
saved and no error is raised**.

## DB tables (migrations)

In `bmc-service-v1/src/main/resources/db/migration/main/` (timestamped after the newest bmc migration):
- `eg_mbg_shg`, `eg_mbg_shg_member`
- `eg_mbg_alf`, `eg_mbg_alf_shg`, `eg_mbg_alf_committee`

All PKs `varchar(64)`; `applicationno` UNIQUE; child FKs `ON DELETE CASCADE`; `status` default `DRAFT`. Flyway is
disabled in-app (same as bmc); migrations are applied by the DB migration image.

## idgen

`MBG-SHG-[cy:yyyy]-[SEQ_MBG_SHG]` (idName `mbg.shg.applicationid`),
`MBG-ALF-[cy:yyyy]-[SEQ_MBG_ALF]` (idName `mbg.alf.applicationid`). The sequences must exist in idgen config.

## Known simplifications (v1)

- `_search` `totalCount` is the size of the returned page, not a separate COUNT(*) over the full filtered set.
- Child-row updates use `INSERT ... ON CONFLICT (id) DO UPDATE` (upsert). A member/SHG removed on edit is not
  deleted from the table by the persister; add an explicit delete path if hard removal is needed.
