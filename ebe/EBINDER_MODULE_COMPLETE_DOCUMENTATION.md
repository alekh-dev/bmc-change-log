# E-Binder Module — Complete Project Documentation

**Project:** BMC — Enquiry Binder (EBE)  
**Backend:** `ebinder-v1`  
**Frontend:** `frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe`  
**Last updated:** 2026-11-25

## 1. Purpose

E-Binder manages disciplinary enquiry cases for BMC. It covers:

- Preliminary Enquiries (PE)
- Departmental Enquiries (DE)
- Chargesheets
- Hearings and enquiry reports
- SDE and FFDE orders
- Show-cause notices and punishment orders
- Appeal and review processes
- Case closure and reopening
- Legacy and live-case migration
- Analytics and SLA tracking
- SAP event verification and authorisation
- Employee, department and designation master data

The module has two main components:

| Component | Location |
|---|---|
| Backend | `ebinder-v1/` |
| Frontend | `frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/` |

## 2. Backend Architecture

### Technology stack

- Java 21
- Spring Boot 3.3.5
- PostgreSQL
- Apache Kafka
- Redis
- Spring JDBC/JPA
- egov-workflow-v2
- egov-persister
- egov-mdms
- egov-idgen
- egov-filestore
- SAP OData
- Apache POI for XLSX imports
- Swagger/OpenAPI annotations

Backend dependencies are defined in `ebinder-v1/pom.xml`.

Runtime configuration:

| Setting | Value |
|---|---|
| Main class | `digit.Main` |
| Context path | `/ebinder-v1` |
| Default port | `8088` |
| Configuration file | `ebinder-v1/src/main/resources/application.properties` |

### Request flow

```text
Client
  -> E-Binder REST API
  -> Controller
  -> Service
  -> Kafka or JdbcTemplate
  -> egov-persister / PostgreSQL
```

Write operations normally go through Kafka and egov-persister. Read operations normally use `JdbcTemplate`, repositories and query builders.

Workflow transitions go through `egov-workflow-v2`. Any new or renamed Kafka topic must have a matching persister mapping or the write will be silently lost.

## 3. Preliminary Enquiry (PE)

Main controller:

```text
ebinder-v1/src/main/java/digit/web/controllers/PeEnquiryController.java
```

### Main APIs

| API | Purpose |
|---|---|
| `POST /peEnquiry/_save` | Create a preliminary enquiry |
| `POST /ceList/_save` | Add charged employees |
| `POST /peEnquiry/_get` | Search or list PE enquiries |
| `POST /peEnquiry/_process` | Execute PE workflow actions |
| `POST /peEnquiry/_update` | Update PE information |
| `POST /peEnquiry/io/_save` | Save Inquiry Officer / Employee Officer details |
| `POST /peEnquiry/io/_delete` | Remove IO/EO details |
| `POST /peEnquiry/_getDates` | Get form and action dates |
| `POST /peEnquiry/_reverseClosure` | Reverse PE closure |
| `POST /submissionReport/_save` | Save the PE submission report |

### Main tables

- `eg_ebinder_pe_enquiry`
- `eg_ebinder_ce_list`
- `eg_ebinder_pe_io_details`
- `eg_ebinder_pe_actions`
- `eg_ebinder_pe_actions_empwise`
- `eg_ebinder_pe_submission_report`
- `eg_ebinder_pe_submission_to_de`
- `eg_ebinder_pe_first_approval`
- `eg_ebinder_pe_final_approval`
- `eg_ebinder_pe_closures`

### Kafka topics

- `save-pe-enquiry`
- `save-eBinder-ceList`
- `upsert-pe-enq-records`
- `save-pe-submission-report`
- `add-ce-employee`

## 4. Departmental Enquiry (DE)

Main controller:

```text
ebinder-v1/src/main/java/digit/web/controllers/DeEnquiryController.java
```

### Main APIs

| API | Purpose |
|---|---|
| `POST /deEnquiry/_save` | Create a departmental enquiry |
| `POST /deEnquiry/_get` | Search or list DE enquiries |
| `POST /deEnquiry/_process` | Execute DE workflow actions |
| `POST /get/deEnquiry/history` | Get DE timeline/history |
| `POST /get/assignment/_details` | Get case-assignment details |
| `POST /deEnquiry/_getDates` | Get workflow dates |
| `POST /deEnquiry/_getHearingNotificationLogs` | Get hearing notification history |
| `POST /deEnquiry/_reverseClosure` | Reverse DE closure |

### Major DE stages

1. DE creation from PE or directly
2. Chargesheet dispatch
3. Employee acknowledgement
4. Employee reply
5. Reply extension
6. SDE or FFDE order
7. Case assignment
8. Hearing scheduling
9. Officer report
10. Enquiry report
11. Show-cause notice
12. Punishment order
13. Order 7.8
14. Appeal
15. Review
16. Case closure

### Main tables

- `eg_ebinder_de_enquiry`
- `eg_ebinder_de_ce_list`
- `eg_ebinder_de_actions`
- `eg_ebinder_charge_sheet`
- `eg_ebinder_charge_sheet_details`
- `eg_ebinder_charge_sheet_attachment`
- `eg_ebinder_case_assignment`
- `eg_ebinder_case_hearing`
- `eg_ebinder_case_officer_report`
- `eg_ebinder_sde_order`
- `eg_ebinder_ffde_order`
- `eg_ebinder_78_order`
- `eg_ebinder_case_close`

## 5. Appeal and Review

Appeal and review operations are sub-actions of `POST /deEnquiry/_process`.

E-Binder uses the `Appeal-Review-Service` workflow business service. Its business ID is:

```text
<DE Number>-<Employee Code>
```

Example:

```text
MH-DE-ENQ-2026-05-29-017254-4026688
```

The employee business ID is first minted by the chargesheet SDE/FFDE action.

### Appeal tables

- `eg_ebinder_case_appeal`
- `eg_ebinder_appeal_submission`
- `eg_ebinder_appeal_appointment`
- `eg_ebinder_appeal_hearing`
- `eg_ebinder_appeal_order`

### Review tables

- `eg_ebinder_case_review`
- `eg_ebinder_case_review_submitted`
- `eg_ebinder_case_apt_of_review_auth`
- `eg_ebinder_case_review_appeal_order`

## 6. Workflow and Analytics Architecture

E-Binder uses three workflow business services:

| Business service | Business ID |
|---|---|
| `PE-Service` | PE number |
| `DE-Service` | DE number |
| `Appeal-Review-Service` | `<DE Number>-<Employee Code>` |

### Workflow flow

```text
E-Binder API
  -> egov-workflow-v2 process transition
  -> save-wf-transitions Kafka topic
  -> egov-persister
  -> eg_wf_processinstance_v2
  -> trg_only_ebinder trigger
  -> eg_ebinder_wf_analytics
  -> Materialized dashboard views
```

The workflow `status` stores a state UUID. The `action` stores the action name.

Important database migrations:

- `V20260211150737__eBinder_Analytics_view_ddl.sql`
- `V20260323140700__eBinder_updated_wf_analytics_function_ddl.sql`
- `V20260618093000__eBinder_migration_aware_wf_analytics_fn_ddl.sql`

## 7. Analytics and Reports

Main controller:

```text
ebinder-v1/src/main/java/digit/web/controllers/CommonApiController.java
```

| API | Purpose |
|---|---|
| `POST /analytics/_summary` | PE/DE summary and dashboard counts |
| `GET /analytics/_report` | Download an employee or DE analytics report |
| `POST /charges/_get` | Get discipline and charge definitions |
| `POST /common/_get` | Search common master data |
| `POST /common/department/_create` | Create a custom department |
| `POST /common/designation/_create` | Create a custom designation |

Analytics objects include:

- `eg_ebinder_wf_analytics`
- `eg_ebinder_current_application_sla_`
- `eg_ebinder_full_report`

The analytics summary API can refresh materialized views using `refresh=true`.

## 8. SAP Integration

SAP integration is implemented under:

```text
ebinder-v1/src/main/java/digit/sap
```

| API | Purpose |
|---|---|
| `POST /sap/event/_search` | Search SAP events |
| `POST /sap/event/_verify` | Level 2 verification |
| `POST /sap/event/_authorise` | Level 1 / 1A authorisation |
| `POST /sap/event/_reject` | Reject an SAP event |

### Approval flow

```text
DE created
  -> SAP event recorded
  -> Level 2 verifies
  -> Level 1 or 1A authorises
  -> SAP OData dispatch
```

The verifier and authoriser must be different users.

Supported authentication:

- Basic authentication
- OAuth2 client credentials
- No authentication

SAP settings use the `sap.integration.*` property prefix and environment-variable overrides.

Default setting:

```properties
sap.integration.approval-required=true
```

Event status values include:

- `SKIPPED`
- `AWAITING_VERIFICATION`
- `AWAITING_AUTHORISATION`
- `REJECTED`
- `PENDING`
- `SENT`
- `FAILED`
- `DEAD`

Detailed information is maintained in `ebe/sap/sap_integration.md`.

## 9. Legacy Migration

Main migration controller:

```text
ebinder-v1/src/main/java/digit/web/controllers/MigrationController.java
```

| API | Purpose |
|---|---|
| `GET /migration/legacy/_template` | Download the XLSX template |
| `POST /migration/legacy/_validate` | Validate XLSX or ZIP/CSV data |
| `POST /migration/legacy/_import` | Import legacy cases asynchronously |
| `POST /migration/livecases/_validate` | Validate live PE/DE records |
| `POST /migration/livecases/_import` | Import live records |
| `GET /migration/livecases/_list` | List live DE migrations |
| `GET /migration/livecases/_pelist` | List live PE migrations |

Migration documentation:

- `ebinder-v1/legacy-migration/README.md`
- `ebinder-v1/legacy-migration/docs/01-dependency-analysis.md`
- `ebinder-v1/legacy-migration/docs/02-legacy-to-ebinder-mapping.md`
- `ebinder-v1/legacy-migration/docs/04-execution-guide.md`

### Migration guarantees

- One import uses one database transaction
- Failure rolls back all inserts
- Transient failures retry up to `ebinder.migration.retry.max`
- Natural keys prevent duplicates
- Original timestamps are preserved
- Workflow history is imported chronologically
- Migration mode calculates SLA from real state durations

## 10. Closed-Case Migration

Main controller:

```text
ebinder-v1/src/main/java/digit/web/controllers/ClosedCasesController.java
```

This handles historic 3743 closed-case workbooks.

APIs include:

- `/migration/closed/_validate`
- `/migration/closed/_errorReport`
- `/migration/closed/_import`
- `/migration/closed/_enrich`
- `/migration/closed/_syncEmployees`
- `/migration/closed/_syncEmployees/_status`
- `/migration/closed/_syncEmployees/_stop`
- `/migration/closed/_search`
- `/migration/closed/_stats`
- `/migration/closed/_export/_count`
- `/migration/closed/_export`

## 11. Frontend Architecture

Frontend package:

```text
@tattvafoundation/digit-ui-module-ebe
```

Primary files:

- `src/Module.js`
- `src/pages/employee/index.js`
- `src/components/EBECard.js`
- `src/components/Workflow.js`
- `src/redux/store.js`

### Technology

- React 17
- React Router 5
- Redux / Redux Thunk
- React Query
- React Hook Form
- i18next
- XLSX
- Recharts
- jsPDF
- DIGIT React components

### Major frontend screens

| Route | Page |
|---|---|
| `/PECreate` | Create preliminary enquiry |
| `/PEList` | PE list |
| `/PEUpdate/:type/:id` | PE detail/update |
| `/DECreate` | DE preparation list |
| `/DeptCreate` | Create departmental enquiry |
| `/DEList` | DE list |
| `/DEUpdate/:type/:id` | DE detail/update |
| `/AppealList` | Appeal list |
| `/AppealDetail/:type/:id` | Appeal details |
| `/ReviewList` | Review list |
| `/ReviewDetail/:type/:id` | Review details |
| `/legacy-equ` | Legacy punishment records |
| `/legacy-upload` | Legacy case upload |
| `/master/employees` | Employee master |
| `/sapApprovals` | SAP approval queue |
| `/analytics` | Analytics dashboard |
| `/workflow-diagram` | Workflow visualisation |
| `/inbox` | E-Binder inbox |

### Frontend role groups

- `EBE_DEPT_USER`
- `EMPLOYEE`
- `LEVEL_1_OFFICER`
- `LEVEL_1A_OFFICER`
- `LEVEL_2_OFFICER`
- `LEVEL_3_OFFICER`
- `SUPERUSER`

Access is enforced by module checks, route checks, component role filtering and backend authority checks.

## 12. Frontend State and Components

The frontend contains:

- Redux actions and reducers
- React Hook Form definitions
- Dynamic form components
- Modal form definitions
- Workflow rendering components
- Timeline components
- Table and pagination components
- Role mapping utilities
- SAP approval utilities
- Closed-case utilities
- Hearing batch utilities
- 7.8 order utilities
- Session-backed scratch state in `src/utils/ebeScratch.js`

Direct `localStorage` use is prohibited for workflow state. Use `ebeScratch` instead.

## 13. Database Migrations

Database migrations are stored in:

```text
ebinder-v1/src/main/resources/db/migration/main
```

The migrations cover:

- Core PE and DE tables
- Chargesheet tables
- Appeal and review tables
- SDE / FFDE orders
- Punishment orders
- Order 7.8
- Hearing notifications
- Closure and reversal
- Legacy and live-case tables
- Analytics views
- SAP event tables
- Employee authority master data
- Custom departments and designations
- Persister schema alignment
- Migration-aware SLA calculation

Flyway is disabled inside the application:

```properties
spring.flyway.enabled=false
```

Migrations are applied by the separate migration Docker process.

## 14. Notifications and Scheduling

E-Binder supports:

- SMS notifications
- Email notifications
- Employee in-app notifications
- Hearing reminders
- PE SLA breach reminders
- Chargesheet dispatch emails
- Lower-level workflow notifications

Scheduler settings:

```properties
scheduler.enabled=true
ebinder.pe.sla.breach.enabled=true
ebinder.pe.sla.breach.cron=0 0 9 * * *
```

## 15. Backend Testing

Backend tests are in `ebinder-v1/src/test/java/digit`.

Test groups include:

- Controller tests
- Service tests
- SAP tests
- Migration tests
- Closed-case parser tests
- Live-case converter tests
- Workflow utility tests
- Persister-field validation
- PostgreSQL migration shape tests
- Repository query tests

Commands:

```bash
cd ebinder-v1
mvn test
mvn test -Dtest=PersisterFieldNamesTest
mvn test -Dtest='SapApprovalServiceTest#onlyLevelOfficersSeeTheList'
```

## 16. Frontend Testing

Frontend tests are in:

```text
packages/modules/ebe/src/__tests__
```

Test areas include:

- SAP approvals
- Appeals and orders
- Workflow wiring
- Hearing batches
- Closed enquiries
- 7.8 reports
- Employee selection
- Role mapping
- Form wiring
- Hardcoded messages
- Translation labels
- Designations
- Workflow errors

Commands:

```bash
cd frontend/micro-ui/web/micro-ui-internals
npx jest --config packages/modules/ebe/jest.config.js
npx eslint "packages/modules/ebe/src/**/*.js"
```

## 17. Running the Backend

Requirements:

- JDK 21
- PostgreSQL
- Kafka
- Redis
- DIGIT support services

```bash
cd ebinder-v1
mvn clean package -DskipTests
java -jar target/e-binder-1.0.0.jar
```

The backend defaults to port `8088`.

## 18. Running the Frontend

Requirements:

- Node.js 20.19 or newer
- Yarn

```bash
cd frontend/micro-ui/web/micro-ui-internals
yarn start
```

Do not run `yarn build` while `yarn start` is running because it can replace files used by the development server.

## 19. Documentation Gaps

The existing `ebinder-v1/README.md` is mostly an old generated Swagger template and should be replaced or expanded with:

- REST API reference
- Workflow state/action matrix
- PE/DE database entity diagrams
- Appeal/review business-ID rules
- Kafka topic and persister mapping matrix
- SAP event payload specification
- Role-action matrix
- Migration workbook specification
- Analytics refresh procedure
- Environment-variable reference
- Deployment and backup procedures
- End-to-end operational test scenarios

## 20. Primary Source Locations

| Area | Location |
|---|---|
| Backend | `BMC/ebinder-v1/` |
| Controllers | `BMC/ebinder-v1/src/main/java/digit/web/controllers/` |
| Services | `BMC/ebinder-v1/src/main/java/digit/service/` |
| SAP integration | `BMC/ebinder-v1/src/main/java/digit/sap/` |
| Migration | `BMC/ebinder-v1/src/main/java/digit/migration/` |
| Database migrations | `BMC/ebinder-v1/src/main/resources/db/migration/main/` |
| Frontend module | `BMC/frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/` |
| Frontend routes | `.../ebe/src/pages/employee/index.js` |
| Legacy migration guide | `BMC/ebinder-v1/legacy-migration/` |
| Existing SAP tracker | `change-log/ebe/sap/sap_integration.md` |
| Existing EBE change log | `change-log/ebe/EBE_CHANGE_LOG.md` |
